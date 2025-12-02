package com.legacylogistics.model;

/**
 * 商品マスタ
 */
public class Product {
    public String productId;
    public String name;
    public double price;      // doubleで金額扱うのは良くないけどまあいいか
    public String category;
    
    public Product() {}
    
    public Product(String productId, String name, double price, String category) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.category = category;
    }
    
    public String getProductId() { return productId; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    
    public void setProductId(String productId) { this.productId = productId; }
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setCategory(String category) { this.category = category; }
}
