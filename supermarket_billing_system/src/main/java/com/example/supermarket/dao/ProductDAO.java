package com.example.supermarket.dao;

import com.example.supermarket.MongoConnection;
import com.example.supermarket.models.Product;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.FindIterable;
import org.bson.Document;


import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.inc;


public class ProductDAO {
    private final MongoCollection<Document> products;

    public ProductDAO() {
        products = MongoConnection.getProductsCollection();
    }

    public void addProduct(Product p) {
        Document d = new Document("code", p.getCode())
                .append("name", p.getName())
                .append("price", p.getPrice())
                .append("stock", p.getStock())
                .append("category", p.getCategory());
        products.insertOne(d);
    }

    public boolean deleteByCode(String code) {
        return products.deleteOne(eq("code", code)).getDeletedCount() > 0;
    }

    public boolean updatePriceOrStock(String code, Double newPrice, Integer newStock) {
        Document update = new Document();
        if (newPrice != null) update.append("price", newPrice);
        if (newStock != null) update.append("stock", newStock);
        if (update.isEmpty()) return false;
        products.updateOne(eq("code", code), new Document("$set", update));
        return true;
    }

    public Product findByCode(String code) {
        Document d = products.find(eq("code", code)).first();
        if (d == null) return null;
        Product p = new Product();
        p.setId(d.getObjectId("_id").toHexString());
        p.setCode(d.getString("code"));
        p.setName(d.getString("name"));
        p.setPrice(d.getDouble("price"));
        p.setStock(d.getInteger("stock"));
        p.setCategory(d.getString("category"));
        return p;
    }

    public List<Product> listAll() {
        List<Product> list = new ArrayList<>();
        FindIterable<Document> docs = products.find();
        for (Document d : docs) {
            Product p = new Product();
            p.setId(d.getObjectId("_id").toHexString());
            p.setCode(d.getString("code"));
            p.setName(d.getString("name"));
            p.setPrice(d.getDouble("price"));
            p.setStock(d.getInteger("stock"));
            p.setCategory(d.getString("category"));
            list.add(p);
        }
        return list;
    }

    public boolean adjustStockByCode(String code, int delta) {
        // delta negative to reduce stock
        var result = products.updateOne(eq("code", code), inc("stock", delta));
        return result.getModifiedCount() > 0;
    }
}
