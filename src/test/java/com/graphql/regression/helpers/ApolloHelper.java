package com.graphql.regression.helpers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class ApolloHelper {
    private static final String APOLLO_API_URL = "http://apollo.graphql.com/listoperations";
    private static final HttpClient httpClient = HttpClient.newHttpClient();

    /**
     * Fetch all operations from Apollo Platform API
     * @return List of operations with metadata
     */
    public static List<ApolloOperation> fetchOperationsFromApollo() throws Exception {
        List<ApolloOperation> operations = new ArrayList<>();
        
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(APOLLO_API_URL))
                    .GET()
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                JsonObject jsonResponse = JsonParser.parseString(response.body()).getAsJsonObject();
                
                if (jsonResponse.has("operations")) {
                    JsonArray operationsArray = jsonResponse.getAsJsonArray("operations");
                    
                    for (int i = 0; i < operationsArray.size(); i++) {
                        JsonObject opJson = operationsArray.get(i).getAsJsonObject();
                        ApolloOperation op = parseApolloOperation(opJson);
                        operations.add(op);
                    }
                }
            } else {
                throw new Exception("Failed to fetch from Apollo API. Status: " + response.statusCode());
            }
        } catch (Exception e) {
            System.err.println("Error fetching from Apollo API: " + e.getMessage());
            throw e;
        }
        
        return operations;
    }

    /**
     * Parse individual operation from Apollo response
     */
    private static ApolloOperation parseApolloOperation(JsonObject opJson) {
        ApolloOperation op = new ApolloOperation();
        
        op.id = getString(opJson, "id");
        op.name = getString(opJson, "operationName");
        op.type = getString(opJson, "operationType");  // QUERY, MUTATION, SUBSCRIPTION
        op.query = getString(opJson, "query");
        op.variables = opJson.has("variables") ? opJson.getAsJsonObject("variables") : new JsonObject();
        op.headers = opJson.has("headers") ? opJson.getAsJsonObject("headers") : new JsonObject();
        op.executionCount = getLong(opJson, "executionCount");
        op.errorRate = getDouble(opJson, "errorRate");
        op.avgDuration = getDouble(opJson, "avgDuration");
        op.lastExecuted = getString(opJson, "lastExecuted");
        
        return op;
    }

    /**
     * Get total operation count from Apollo
     */
    public static int getTotalOperationCount() throws Exception {
        List<ApolloOperation> operations = fetchOperationsFromApollo();
        return operations.size();
    }

    /**
     * Get operations by type (QUERY, MUTATION, SUBSCRIPTION)
     */
    public static List<ApolloOperation> getOperationsByType(String type) throws Exception {
        List<ApolloOperation> allOperations = fetchOperationsFromApollo();
        List<ApolloOperation> filtered = new ArrayList<>();
        
        for (ApolloOperation op : allOperations) {
            if (op.type.equalsIgnoreCase(type)) {
                filtered.add(op);
            }
        }
        
        return filtered;
    }

    /**
     * Get operations by error rate threshold
     */
    public static List<ApolloOperation> getOperationsByErrorRate(double threshold) throws Exception {
        List<ApolloOperation> allOperations = fetchOperationsFromApollo();
        List<ApolloOperation> filtered = new ArrayList<>();
        
        for (ApolloOperation op : allOperations) {
            if (op.errorRate >= threshold) {
                filtered.add(op);
            }
        }
        
        return filtered;
    }

    // Helper methods
    private static String getString(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsString() : "";
    }

    private static long getLong(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsLong() : 0L;
    }

    private static double getDouble(JsonObject obj, String key) {
        return obj.has(key) && !obj.get(key).isJsonNull() ? obj.get(key).getAsDouble() : 0.0;
    }

    /**
     * ApolloOperation data class
     */
    public static class ApolloOperation {
        public String id;
        public String name;
        public String type;
        public String query;
        public JsonObject variables;
        public JsonObject headers;
        public long executionCount;
        public double errorRate;
        public double avgDuration;
        public String lastExecuted;

        @Override
        public String toString() {
            return String.format(
                "Operation{id='%s', name='%s', type='%s', errorRate=%.2f%%, execCount=%d}",
                id, name, type, errorRate * 100, executionCount
            );
        }
    }
}
