package com.graphql.regression.orchestrator;

import com.google.gson.JsonObject;
import com.graphql.regression.helpers.*;
import org.bson.Document;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;

public class ReplayOrchestrator {
    private String targetGraphqlUrl;
    private String mongoUri;
    private String mongoDb;
    private String mongoCollection;
    private String reportPath;
    
    private HttpClient httpClient;
    private ReportGenerator reportGenerator;
    private List<ReplayResult> results;

    public ReplayOrchestrator(String targetGraphqlUrl, String mongoUri, String mongoDb, 
                             String mongoCollection, String reportPath) {
        this.targetGraphqlUrl = targetGraphqlUrl;
        this.mongoUri = mongoUri;
        this.mongoDb = mongoDb;
        this.mongoCollection = mongoCollection;
        this.reportPath = reportPath;
        this.httpClient = HttpClient.newHttpClient();
        this.reportGenerator = new ReportGenerator(reportPath);
        this.results = new ArrayList<>();
    }

    /**
     * Main orchestration method - Execute replay workflow
     */
    public void executeReplay() throws Exception {
        System.out.println("\n=== Starting GraphQL Operations Replay ===");
        System.out.println("Target GraphQL URL: " + targetGraphqlUrl);
        System.out.println("Apollo API: http://apollo.graphql.com/listoperations");
        System.out.println("Report Path: " + reportPath);
        System.out.println();

        try {
            // Step 1: Fetch operations from Apollo Platform
            System.out.println("[1/4] Fetching operations from Apollo Platform API...");
            List<ApolloHelper.ApolloOperation> apolloOperations = ApolloHelper.fetchOperationsFromApollo();
            System.out.println("✓ Fetched " + apolloOperations.size() + " operations from Apollo");

            // Step 2: Initialize MongoDB
            System.out.println("[2/4] Connecting to MongoDB...");
            MongoDBHelper.initMongo(mongoUri);
            System.out.println("✓ Connected to MongoDB: " + mongoUri);

            // Step 3: Replay each operation
            System.out.println("[3/4] Replaying operations...\n");
            int successCount = 0;
            int failureCount = 0;

            for (int i = 0; i < apolloOperations.size(); i++) {
                ApolloHelper.ApolloOperation operation = apolloOperations.get(i);
                System.out.println(String.format("  [%d/%d] Replaying: %s (%s)", 
                    i + 1, apolloOperations.size(), operation.name, operation.type));

                try {
                    ReplayResult result = replayOperation(operation);
                    results.add(result);

                    if (result.success) {
                        successCount++;
                        System.out.println(String.format("         ✓ Status: %d | Time: %dms | Success", 
                            result.statusCode, result.executionTime));
                    } else {
                        failureCount++;
                        System.out.println(String.format("         ✗ Status: %d | Error: %s", 
                            result.statusCode, result.error));
                    }
                } catch (Exception e) {
                    failureCount++;
                    System.out.println("         ✗ Exception: " + e.getMessage());
                    
                    ReplayResult errorResult = new ReplayResult();
                    errorResult.operationName = operation.name;
                    errorResult.operationType = operation.type;
                    errorResult.success = false;
                    errorResult.error = e.getMessage();
                    results.add(errorResult);
                }
            }

            System.out.println();

            // Step 4: Generate reports
            System.out.println("[4/4] Generating reports...");
            MongoDBHelper.closeMongo();
            generateReports();

            // Summary
            System.out.println("\n=== Replay Summary ===");
            System.out.println("Total Operations: " + apolloOperations.size());
            System.out.println("Successful: " + successCount);
            System.out.println("Failed: " + failureCount);
            System.out.println("Pass Rate: " + String.format("%.2f%%", 
                apolloOperations.size() > 0 ? (successCount * 100.0 / apolloOperations.size()) : 0));
            System.out.println("\n✓ Reports generated at: " + reportPath);
            System.out.println("   - HTML Report: " + reportPath + "/report.html");
            System.out.println("   - JSON Report: " + reportPath + "/report.json");
            System.out.println("   - CSV Report: " + reportPath + "/report.csv");
            System.out.println("=== Replay Completed ===\n");

        } catch (Exception e) {
            System.err.println("Error during replay: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } finally {
            MongoDBHelper.closeMongo();
        }
    }

    /**
     * Replay single operation against target GraphQL endpoint
     */
    private ReplayResult replayOperation(ApolloHelper.ApolloOperation apolloOperation) throws Exception {
        ReplayResult result = new ReplayResult();
        result.operationName = apolloOperation.name;
        result.operationType = apolloOperation.type;

        try {
            // Lookup payload in MongoDB
            Document mongoPayload = MongoDBHelper.getLatestPayload(mongoDb, mongoCollection, apolloOperation.name);

            // Build complete request
            RequestBuilder.GraphQLRequest graphqlRequest = RequestBuilder.buildRequestFromApollo(apolloOperation);

            // Validate request
            if (!RequestBuilder.isValidRequest(graphqlRequest)) {
                throw new Exception("Invalid GraphQL request - missing query");
            }

            // Execute request against target endpoint
            long startTime = System.currentTimeMillis();
            HttpRequest httpRequest = buildHttpRequest(graphqlRequest);
            HttpResponse<String> httpResponse = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            long endTime = System.currentTimeMillis();

            result.statusCode = httpResponse.statusCode();
            result.executionTime = endTime - startTime;
            result.responseBody = httpResponse.body();
            result.requestBody = graphqlRequest.body.toString();
            result.headers = graphqlRequest.headers;

            // Determine success
            if (httpResponse.statusCode() == 200) {
                // Check if response has errors
                if (!httpResponse.body().contains("\"errors\"")) {
                    result.success = true;
                } else {
                    result.success = false;
                    result.error = "GraphQL errors in response";
                }
            } else {
                result.success = false;
                result.error = "HTTP Status: " + httpResponse.statusCode();
            }

            // Add to report
            reportGenerator.addResult(graphqlRequest, apolloOperation, httpResponse.body(), result.success);

        } catch (Exception e) {
            result.success = false;
            result.error = e.getMessage();
        }

        return result;
    }

    /**
     * Build HTTP request from GraphQL request
     */
    private HttpRequest buildHttpRequest(RequestBuilder.GraphQLRequest graphqlRequest) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(targetGraphqlUrl))
                .POST(HttpRequest.BodyPublishers.ofString(graphqlRequest.body.toString()))
                .header("Content-Type", "application/json");

        // Add custom headers
        if (graphqlRequest.headers != null) {
            for (Map.Entry<String, Object> header : graphqlRequest.headers.entrySet()) {
                builder.header(header.getKey(), header.getValue().toString());
            }
        }

        return builder.build();
    }

    /**
     * Generate all reports
     */
    private void generateReports() throws Exception {
        // Create reports directory if not exists
        java.nio.file.Files.createDirectories(java.nio.file.Paths.get(reportPath));

        // Generate HTML report
        reportGenerator.generateHtmlReport();

        // Generate JSON report
        reportGenerator.generateJsonReport();

        // Generate CSV report
        reportGenerator.generateCsvReport();

        // Generate summary report
        generateSummaryReport();
    }

    /**
     * Generate summary report
     */
    private void generateSummaryReport() throws Exception {
        int total = results.size();
        int successful = (int) results.stream().filter(r -> r.success).count();
        int failed = total - successful;
        double passRate = total > 0 ? (successful * 100.0 / total) : 0;

        long avgTime = results.stream().mapToLong(r -> r.executionTime).average().orElse(0);
        long minTime = results.stream().mapToLong(r -> r.executionTime).min().orElse(0);
        long maxTime = results.stream().mapToLong(r -> r.executionTime).max().orElse(0);

        StringBuilder summary = new StringBuilder();
        summary.append("GraphQL Regression Test - Replay Summary\n");
        summary.append("==========================================\n\n");
        summary.append("Date: ").append(new Date()).append("\n");
        summary.append("Target: ").append(targetGraphqlUrl).append("\n\n");
        
        summary.append("Results:\n");
        summary.append("--------\n");
        summary.append("Total Operations: ").append(total).append("\n");
        summary.append("Successful: ").append(successful).append("\n");
        summary.append("Failed: ").append(failed).append("\n");
        summary.append("Pass Rate: ").append(String.format("%.2f%%", passRate)).append("\n\n");

        summary.append("Performance:\n");
        summary.append("------------\n");
        summary.append("Min Time: ").append(minTime).append(" ms\n");
        summary.append("Max Time: ").append(maxTime).append(" ms\n");
        summary.append("Avg Time: ").append(avgTime).append(" ms\n\n");

        summary.append("Failed Operations:\n");
        summary.append("------------------\n");
        for (ReplayResult result : results) {
            if (!result.success) {
                summary.append("- ").append(result.operationName).append(" (").append(result.operationType)
                       .append("): ").append(result.error).append("\n");
            }
        }

        java.nio.file.Files.write(
            java.nio.file.Paths.get(reportPath + "/summary.txt"),
            summary.toString().getBytes()
        );
    }

    /**
     * Replay result wrapper
     */
    public static class ReplayResult {
        public String operationName;
        public String operationType;
        public int statusCode;
        public long executionTime;
        public String requestBody;
        public String responseBody;
        public Map<String, Object> headers;
        public boolean success;
        public String error;

        @Override
        public String toString() {
            return String.format(
                "ReplayResult{op='%s', status=%d, time=%dms, success=%b}",
                operationName, statusCode, executionTime, success
            );
        }
    }
}
