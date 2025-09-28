package com.example.supermarket.dao;

import com.example.supermarket.MongoConnection;
import com.example.supermarket.models.Bill;
import com.example.supermarket.models.BillingItem;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.FindIterable;
import org.bson.Document;
import org.bson.types.ObjectId;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class BillDAO {
    private final MongoCollection<Document> bills;

    public BillDAO() {
        bills = MongoConnection.getBillsCollection();
    }

    public String saveBill(Bill b) {
        List<Document> items = new ArrayList<>();
        for (BillingItem it : b.getItems()) {
            items.add(new Document("productId", it.getProductId())
                    .append("name", it.getName())
                    .append("unitPrice", it.getUnitPrice())
                    .append("quantity", it.getQuantity())
                    .append("total", it.getTotal()));
        }
        Document d = new Document("date", new Date())
                .append("items", items)
                .append("subtotal", b.getSubtotal())
                .append("taxPercent", b.getTaxPercent())
                .append("taxAmount", b.getTaxAmount())
                .append("discountPercent", b.getDiscountPercent())
                .append("discountAmount", b.getDiscountAmount())
                .append("total", b.getTotal());
        bills.insertOne(d);
        ObjectId id = d.getObjectId("_id");
        return id != null ? id.toHexString() : null;
    }

    public List<Document> listBills() {
        List<Document> list = new ArrayList<>();
        FindIterable<Document> docs = bills.find();
        for (Document d : docs) list.add(d);
        return list;
    }
}
