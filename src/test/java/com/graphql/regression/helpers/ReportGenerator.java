package com.graphql.regression.helpers;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;

public class ReportGenerator {
    private List<TestResult> results = new ArrayList<>();
    private String reportPath;
    private Gson gson = new GsonBuilder().setPrettyPrinter().create();

    public ReportGenerator(String reportPath) {
        this.reportPath = reportPath;
    }

    /**
     * Add test result to report
     */
    public void addResult(RequestBuilder.GraphQLRequest request, 
                         ApolloHelper.ApolloOperation apolloOp,
                         String response,
                         boolean success) {
        TestResult result = new TestResult();
        result.timestamp = new Date();
        result.operationName = apolloOp.name;
        result.operationType = apolloOp.type;
        result.request = request.body.toString();
        result.response = response;
        result.statusCode = request.statusCode;
        result.executionTime = request.executionTimeMs;
        result.success = success;
        result.error = request.error;
        
        results.add(result);
    }

    /**
     * Generate HTML report
     */
    public void generateHtmlReport() throws IOException {
        StringBuilder html = new StringBuilder();
        
        html.append("<!DOCTYPE html>\n");
        html.append("<html>\n");
        html.append("<head>\n");
        html.append("<meta charset=\"UTF-8\">\n");
        html.append("<title>GraphQL Regression Test Report</title>\n");
        html.append(getStyles());
        html.append("</head>\n");
        html.append("<body>\n");
        
        // Header
        html.append("<div class=\"header\">\n");
        html.append("<h1>GraphQL Regression Test Report</h1>\n");
        html.append("<p class=\"timestamp\">Generated: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())).append("</p>\n");
        html.append("</div>\n");
        
        // Summary
        html.append(generateSummary());
        
        // Statistics
        html.append(generateStatistics());
        
        // Detailed Results
        html.append(generateDetailedResults());
        
        html.append("</body>\n");
        html.append("</html>\n");
        
        writeFile(html.toString(), reportPath + "/report.html");
    }

    /**
     * Generate JSON report
     */
    public void generateJsonReport() throws IOException {
        Map<String, Object> report = new HashMap<>();
        report.put("timestamp", new Date());
        report.put("totalTests", results.size());
        report.put("passed", getPassedCount());
        report.put("failed", getFailedCount());
        report.put("passRate", getPassRate());
        report.put("avgExecutionTime", getAverageExecutionTime());
        report.put("results", results);
        
        String json = gson.toJson(report);
        writeFile(json, reportPath + "/report.json");
    }

    /**
     * Generate CSV report
     */
    public void generateCsvReport() throws IOException {
        StringBuilder csv = new StringBuilder();
        
        // Header
        csv.append("Timestamp,Operation Name,Operation Type,Status Code,Execution Time (ms),Success,Error\n");
        
        // Data
        for (TestResult result : results) {
            csv.append(String.format(
                "\"%s\",\"%s\",\"%s\",%d,%d,%s,\"%s\"\n",
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(result.timestamp),
                result.operationName,
                result.operationType,
                result.statusCode,
                result.executionTime,
                result.success ? "PASS" : "FAIL",
                result.error != null ? result.error.replace("\"", "") : ""
            ));
        }
        
        writeFile(csv.toString(), reportPath + "/report.csv");
    }

    /**
     * Generate summary section
     */
    private String generateSummary() {
        int passed = getPassedCount();
        int failed = getFailedCount();
        double passRate = getPassRate();
        
        StringBuilder html = new StringBuilder();
        html.append("<div class=\"summary\">\n");
        html.append("<h2>Summary</h2>\n");
        html.append("<table class=\"summary-table\">\n");
        html.append("<tr><td>Total Tests:</td><td class=\"value\">").append(results.size()).append("</td></tr>\n");
        html.append("<tr><td>Passed:</td><td class=\"value success\">").append(passed).append("</td></tr>\n");
        html.append("<tr><td>Failed:</td><td class=\"value failure\">").append(failed).append("</td></tr>\n");
        html.append("<tr><td>Pass Rate:</td><td class=\"value\">").append(String.format("%.2f%%", passRate)).append("</td></tr>\n");
        html.append("<tr><td>Avg Execution Time:</td><td class=\"value\">").append(String.format("%.0f ms", getAverageExecutionTime())).append("</td></tr>\n");
        html.append("</table>\n");
        html.append("</div>\n");
        
        return html.toString();
    }

    /**
     * Generate statistics section
     */
    private String generateStatistics() {
        StringBuilder html = new StringBuilder();
        html.append("<div class=\"statistics\">\n");
        html.append("<h2>Statistics</h2>\n");
        
        // By Type
        Map<String, Long> byType = new HashMap<>();
        for (TestResult result : results) {
            byType.put(result.operationType, byType.getOrDefault(result.operationType, 0L) + 1);
        }
        
        html.append("<h3>Operations by Type</h3>\n");
        html.append("<table class=\"stats-table\">\n");
        html.append("<tr><th>Type</th><th>Count</th></tr>\n");
        for (Map.Entry<String, Long> entry : byType.entrySet()) {
            html.append(String.format("<tr><td>%s</td><td>%d</td></tr>\n", entry.getKey(), entry.getValue()));
        }
        html.append("</table>\n");
        
        // Response Time Distribution
        html.append("<h3>Response Time Distribution</h3>\n");
        long min = results.stream().mapToLong(r -> r.executionTime).min().orElse(0);
        long max = results.stream().mapToLong(r -> r.executionTime).max().orElse(0);
        long avg = (long) getAverageExecutionTime();
        
        html.append("<table class=\"stats-table\">\n");
        html.append(String.format("<tr><td>Min:</td><td>%d ms</td></tr>\n", min));
        html.append(String.format("<tr><td>Max:</td><td>%d ms</td></tr>\n", max));
        html.append(String.format("<tr><td>Avg:</td><td>%d ms</td></tr>\n", avg));
        html.append("</table>\n");
        
        html.append("</div>\n");
        return html.toString();
    }

    /**
     * Generate detailed results section
     */
    private String generateDetailedResults() {
        StringBuilder html = new StringBuilder();
        html.append("<div class=\"details\">\n");
        html.append("<h2>Detailed Results</h2>\n");
        html.append("<table class=\"results-table\">\n");
        html.append("<tr><th>Operation</th><th>Type</th><th>Status</th><th>Time (ms)</th><th>Response</th></tr>\n");
        
        for (TestResult result : results) {
            String statusClass = result.success ? "success" : "failure";
            String statusText = result.success ? "✓ PASS" : "✗ FAIL";
            
            html.append(String.format(
                "<tr class=\"%s\"><td>%s</td><td>%s</td><td>%s</td><td>%d</td><td class=\"response-link\"><a href=\"#\" onclick=\"showResponse('%s')\">View</a></td></tr>\n",
                statusClass,
                result.operationName,
                result.operationType,
                statusText,
                result.executionTime,
                encodeForHtml(result.response)
            ));
        }
        
        html.append("</table>\n");
        html.append("</div>\n");
        
        // Modal for response details
        html.append("<div id=\"responseModal\" class=\"modal\" style=\"display:none;\">\n");
        html.append("<div class=\"modal-content\">\n");
        html.append("<span class=\"close\" onclick=\"closeModal()\">&times;</span>\n");
        html.append("<pre id=\"responseContent\"></pre>\n");
        html.append("</div>\n");
        html.append("</div>\n");
        
        html.append(getScripts());
        return html.toString();
    }

    /**
     * Get CSS styles
     */
    private String getStyles() {
        return "<style>\n" +
            "body { font-family: Arial, sans-serif; margin: 20px; background-color: #f5f5f5; }\n" +
            ".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px; border-radius: 5px; }\n" +
            ".header h1 { margin: 0; }\n" +
            ".timestamp { margin: 10px 0 0 0; font-size: 12px; opacity: 0.9; }\n" +
            ".summary, .statistics, .details { background: white; margin: 20px 0; padding: 20px; border-radius: 5px; box-shadow: 0 2px 5px rgba(0,0,0,0.1); }\n" +
            ".summary-table, .stats-table, .results-table { width: 100%; border-collapse: collapse; }\n" +
            ".summary-table td { padding: 10px; border-bottom: 1px solid #ddd; }\n" +
            ".summary-table .value { font-weight: bold; color: #667eea; }\n" +
            ".summary-table .success { color: #28a745; }\n" +
            ".summary-table .failure { color: #dc3545; }\n" +
            ".results-table th { background-color: #f8f9fa; padding: 12px; text-align: left; border-bottom: 2px solid #ddd; font-weight: bold; }\n" +
            ".results-table td { padding: 12px; border-bottom: 1px solid #ddd; }\n" +
            ".results-table tr.success { background-color: #f0f8f5; }\n" +
            ".results-table tr.failure { background-color: #fef5f5; }\n" +
            ".response-link a { color: #667eea; text-decoration: none; cursor: pointer; }\n" +
            ".response-link a:hover { text-decoration: underline; }\n" +
            ".modal { position: fixed; z-index: 1; left: 0; top: 0; width: 100%; height: 100%; background-color: rgba(0,0,0,0.5); }\n" +
            ".modal-content { background-color: white; margin: 5% auto; padding: 20px; border: 1px solid #888; width: 80%; border-radius: 5px; max-height: 80vh; overflow-y: auto; }\n" +
            ".close { color: #aaa; float: right; font-size: 28px; font-weight: bold; cursor: pointer; }\n" +
            ".close:hover { color: #000; }\n" +
            "pre { background-color: #f5f5f5; padding: 15px; border-radius: 3px; overflow-x: auto; }\n" +
            "h2 { color: #333; border-bottom: 2px solid #667eea; padding-bottom: 10px; }\n" +
            "h3 { color: #555; margin-top: 20px; }\n" +
            "</style>";
    }

    /**
     * Get JavaScript functions
     */
    private String getScripts() {
        return "<script>\n" +
            "function showResponse(response) {\n" +
            "  document.getElementById('responseContent').textContent = decodeURIComponent(response);\n" +
            "  document.getElementById('responseModal').style.display = 'block';\n" +
            "}\n" +
            "function closeModal() {\n" +
            "  document.getElementById('responseModal').style.display = 'none';\n" +
            "}\n" +
            "window.onclick = function(event) {\n" +
            "  var modal = document.getElementById('responseModal');\n" +
            "  if (event.target == modal) { modal.style.display = 'none'; }\n" +
            "}\n" +
            "</script>";
    }

    /**
     * Utility methods
     */
    private int getPassedCount() {
        return (int) results.stream().filter(r -> r.success).count();
    }

    private int getFailedCount() {
        return (int) results.stream().filter(r -> !r.success).count();
    }

    private double getPassRate() {
        if (results.isEmpty()) return 0;
        return (getPassedCount() * 100.0) / results.size();
    }

    private double getAverageExecutionTime() {
        if (results.isEmpty()) return 0;
        return results.stream().mapToLong(r -> r.executionTime).average().orElse(0);
    }

    private String encodeForHtml(String text) {
        if (text == null) return "";
        return text.replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;")
                   .replace("\n", "\\n").replace("\r", "\\r");
    }

    private void writeFile(String content, String path) throws IOException {
        try (FileWriter writer = new FileWriter(path)) {
            writer.write(content);
        }
    }

    /**
     * Test result data class
     */
    public static class TestResult {
        public Date timestamp;
        public String operationName;
        public String operationType;
        public String request;
        public String response;
        public int statusCode;
        public long executionTime;
        public boolean success;
        public String error;
    }
}
