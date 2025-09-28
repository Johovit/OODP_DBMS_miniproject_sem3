package com.example.supermarket.models;

import java.util.Date;
import java.util.List;

public class Bill {
    private String id;
    private Date date;
    private List<BillingItem> items;
    private double subtotal;
    private double taxPercent;
    private double taxAmount;
    private double discountPercent;
    private double discountAmount;
    private double total;

    public Bill() {}

    public Bill(List<BillingItem> items, double subtotal, double taxPercent, double discountPercent) {
        this.date = new Date();
        this.items = items;
        this.subtotal = subtotal;
        this.taxPercent = taxPercent;
        this.taxAmount = subtotal * taxPercent / 100.0;
        this.discountPercent = discountPercent;
        this.discountAmount = subtotal * discountPercent / 100.0;
        this.total = subtotal + taxAmount - discountAmount;
    }

    // getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Date getDate() { return date; }
    public List<BillingItem> getItems() { return items; }
    public double getSubtotal() { return subtotal; }
    public double getTaxPercent() { return taxPercent; }
    public double getTaxAmount() { return taxAmount; }
    public double getDiscountPercent() { return discountPercent; }
    public double getDiscountAmount() { return discountAmount; }
    public double getTotal() { return total; }
}
