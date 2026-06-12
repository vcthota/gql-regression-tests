package com.graphql.regression.helpers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.bson.Document;
import java.util.HashMap;
import java.util.Map;

public class RequestBuilder {
    private static final Gson gson = new Gson();

    /**
     * Build complete GraphQL request from MongoDB payload
     */
    public static GraphQLRequest buildRequest(Document mongoPayload, 
                                              ApolloHelper.ApolloOperation apolloOp) {
        GraphQLRequest request = new GraphQLRequest();
        
        // Extract headers from Apollo operation or MongoDB payload
        if (apolloOp.headers != null && apolloOp.headers.size() > 0) {
            request.headers = gson.fromJson(apolloOp.headers, Map.class);
        } else if (mongoPayload != null && mongoPayload.containsKey("headers")) {
            Document headerDoc = mongoPayload.get("headers", Document.class);
            request.headers = headerDoc.toMap();
        } else {
            request.headers = new HashMap<>();
        }
        
        // Set default headers if not present
        if (!request.headers.containsKey("Content-Type")) {
            request.headers.put("Content-Type", "application/json");
        }
        if (!request.headers.containsKey("Accept")) {
            request.headers.put("Accept", "application/json");
        }

        // Build request body
        request.body = new JsonObject();
        
        if (apolloOp.query != null && !apolloOp.query.isEmpty()) {
            request.body.addProperty("query", apolloOp.query);
        } else if (mongoPayload != null && mongoPayload.containsKey("query")) {
            request.body.addProperty("query", mongoPayload.getString("query"));
        }

        if (apolloOp.variables != null && apolloOp.variables.size() > 0) {
            request.body.add("variables", apolloOp.variables);
        } else if (mongoPayload != null && mongoPayload.containsKey("variables")) {
            Document varDoc = mongoPayload.get("variables", Document.class);
            JsonObject varJson = gson.fromJson(varDoc.toJson(), JsonObject.class);
            request.body.add("variables", varJson);
        }

        if (apolloOp.name != null && !apolloOp.name.isEmpty()) {
            request.body.addProperty("operationName", apolloOp.name);
        } else if (mongoPayload != null && mongoPayload.containsKey("operationName")) {
            request.body.addProperty("operationName", mongoPayload.getString("operationName"));
        }

        request.operationName = apolloOp.name;
        request.operationType = apolloOp.type;

        return request;
    }

    /**
     * Build request from Apollo operation only (no MongoDB payload)
     */
    public static GraphQLRequest buildRequestFromApollo(ApolloHelper.ApolloOperation apolloOp) {
        return buildRequest(null, apolloOp);
    }

    /**
     * Validate request has required fields
     */
    public static boolean isValidRequest(GraphQLRequest request) {
        if (request.body == null) {
            return false;
        }
        
        if (!request.body.has("query") || request.body.get("query").isJsonNull()) {
            return false;
        }

        String query = request.body.get("query").getAsString();
        return query != null && !query.isEmpty();
    }

    /**
     * GraphQL Request wrapper
     */
    public static class GraphQLRequest {
        public JsonObject body;
        public Map<String, Object> headers;
        public String operationName;
        public String operationType;
        public long executionTimeMs;
        public int statusCode;
        public String responseBody;
        public String error;
        public boolean success;

        @Override
        public String toString() {
            return String.format(
                "Request{op='%s', type='%s', status=%d, time=%dms, success=%b}",
                operationName, operationType, statusCode, executionTimeMs, success
            );
        }
    }
}
