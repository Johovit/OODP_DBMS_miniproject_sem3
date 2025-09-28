package com.example.supermarket;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class MongoConnection {
    private static MongoClient client;
    private static MongoDatabase database;
    private static MongoCollection<Document> productsCollection;
    private static MongoCollection<Document> billsCollection;

    /**
     * Initialize with your connection string and database name.
     * Replace the URI with your MongoDB URI (local or Atlas).
     */
    public static void init(String connectionString, String dbName) {
        if (client != null) return;
        client = MongoClients.create(connectionString);
        database = client.getDatabase(dbName);
        productsCollection = database.getCollection("products");
        billsCollection = database.getCollection("bills");
    }

    public static MongoCollection<Document> getProductsCollection() {
        return productsCollection;
    }

    public static MongoCollection<Document> getBillsCollection() {
        return billsCollection;
    }

    public static void close() {
        if (client != null) client.close();
    }
}

