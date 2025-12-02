package com.legacylogistics.model;

import java.util.ArrayList;
import java.util.List;

/**
 * 注文エンティティ
 */
public class Order {
    public String orderId;
    public Customer customer;
    public List<OrderItem> items;
    public double totalAmount;    // 税込合計
    public String status;         // "PENDING", "COMPLETED", "FAILED" など文字列で管理
    
    public Order() {
        this.items = new ArrayList<>();
        this.status = "PENDING";  // デフォルトは保留中
    }
    
    public Order(String orderId, Customer customer) {
        this.orderId = orderId;
        this.customer = customer;
        this.items = new ArrayList<>();
        this.status = "PENDING";
        this.totalAmount = 0.0;
    }
    
    // 商品追加
    public void addItem(OrderItem item) {
        items.add(item);
    }
    
    public String getOrderId() { return orderId; }
    public Customer getCustomer() { return customer; }
    public List<OrderItem> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public void setCustomer(Customer customer) { this.customer = customer; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public void setStatus(String status) { this.status = status; }
}
