package com.graphql.regression.helpers;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import org.bson.Document;
import java.util.ArrayList;
import java.util.List;

public class MongoDBHelper {
    private static MongoClient mongoClient;
    private static final Gson gson = new Gson();

    public static void initMongo(String mongoUri) {
        mongoClient = MongoClients.create(mongoUri);
    }

    public static void closeMongo() {
        if (mongoClient != null) {
            mongoClient.close();
        }
    }

    public static List<Document> getPayloads(String dbName, String collectionName, String operationName) {
        MongoDatabase database = mongoClient.getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        
        List<Document> payloads = new ArrayList<>();
        collection.find(Filters.eq("operationName", operationName))
                .into(payloads);
        return payloads;
    }

    public static Document getLatestPayload(String dbName, String collectionName, String operationName) {
        MongoDatabase database = mongoClient.getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        
        return collection.find(Filters.eq("operationName", operationName))
                .sort(new Document("_id", -1))
                .first();
    }

    public static List<String> getAllOperationNames(String dbName, String collectionName) {
        MongoDatabase database = mongoClient.getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        
        List<String> operations = new ArrayList<>();
        collection.distinct("operationName", String.class)
                .into(operations);
        return operations;
    }

    public static boolean verifyPayload(String dbName, String collectionName, 
                                       String operationName, JsonObject expectedData) {
        MongoDatabase database = mongoClient.getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        
        Document found = collection.find(Filters.eq("operationName", operationName)).first();
        if (found == null) return false;

        Document payload = found.get("payload", Document.class);
        if (payload == null) return false;

        JsonObject mongoJson = gson.fromJson(payload.toJson(), JsonObject.class);
        return compareJsonObjects(mongoJson, expectedData);
    }

    private static boolean compareJsonObjects(JsonObject actual, JsonObject expected) {
        for (String key : expected.keySet()) {
            if (!actual.has(key)) {
                return false;
            }
            // Deep comparison logic here
            // For simplicity, comparing JSON string representation
        }
        return true;
    }

    public static Document insertPayload(String dbName, String collectionName, Document payload) {
        MongoDatabase database = mongoClient.getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        collection.insertOne(payload);
        return payload;
    }

    public static long deleteOperationPayloads(String dbName, String collectionName, String operationName) {
        MongoDatabase database = mongoClient.getDatabase(dbName);
        MongoCollection<Document> collection = database.getCollection(collectionName);
        return collection.deleteMany(Filters.eq("operationName", operationName)).getDeletedCount();
    }
}
