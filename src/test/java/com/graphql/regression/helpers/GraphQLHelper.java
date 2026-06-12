package com.graphql.regression.helpers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class GraphQLHelper {

    public static JsonObject createGraphQLRequest(String query, JsonObject variables, String operationName) {
        JsonObject request = new JsonObject();
        request.addProperty("query", query);
        
        if (variables != null) {
            request.add("variables", variables);
        }
        
        if (operationName != null && !operationName.isEmpty()) {
            request.addProperty("operationName", operationName);
        }
        
        return request;
    }

    public static boolean hasErrors(JsonObject response) {
        return response.has("errors") && response.getAsJsonArray("errors").size() > 0;
    }

    public static String getErrorMessage(JsonObject response) {
        if (hasErrors(response)) {
            JsonArray errors = response.getAsJsonArray("errors");
            if (errors.size() > 0) {
                return errors.get(0).getAsJsonObject().get("message").getAsString();
            }
        }
        return null;
    }

    public static JsonObject getDataFromResponse(JsonObject response) {
        if (response.has("data") && !response.get("data").isJsonNull()) {
            return response.getAsJsonObject("data");
        }
        return null;
    }

    public static boolean validateResponseSchema(JsonObject response, JsonObject expectedSchema) {
        // Basic schema validation
        JsonObject data = getDataFromResponse(response);
        if (data == null) {
            return false;
        }
        
        for (String key : expectedSchema.keySet()) {
            if (!data.has(key)) {
                return false;
            }
        }
        return true;
    }

    public static JsonArray getOperationsList(JsonObject response) {
        JsonObject data = getDataFromResponse(response);
        if (data != null && data.has("operations")) {
            return data.getAsJsonArray("operations");
        }
        return new JsonArray();
    }
}
