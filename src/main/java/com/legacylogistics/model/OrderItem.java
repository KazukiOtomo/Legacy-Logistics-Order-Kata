package com.legacylogistics.model;

/**
 * 注文明細
 */
public class OrderItem {
    public String productId;
    public String productName;
    public int quantity;
    public double price;
    
    public OrderItem() {}
    
    public OrderItem(String productId, String productName, int quantity, double price) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
    }
    
    // 小計計算 - ここに書いちゃったけど本当はOrderManagerでやるべき?
    public double getSubtotal() {
        return price * quantity;
    }
    
    public String getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    
    public void setProductId(String productId) { this.productId = productId; }
    public void setProductName(String productName) { this.productName = productName; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setPrice(double price) { this.price = price; }
}
