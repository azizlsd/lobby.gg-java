package org.example.model;

import java.time.LocalDateTime;

public class Order {
    private int id;
    private int userId;
    private double totalAmount;
    private double tax;
    private double fees;
    private double stamp;
    private String status;
    private LocalDateTime createdAt;

    public Order() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public double getTax() { return tax; }
    public void setTax(double tax) { this.tax = tax; }

    public double getFees() { return fees; }
    public void setFees(double fees) { this.fees = fees; }

    public double getStamp() { return stamp; }
    public void setStamp(double stamp) { this.stamp = stamp; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
