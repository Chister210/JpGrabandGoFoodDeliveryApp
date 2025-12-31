package com.example.jpgrabandgofooddeliveryapp.data;

import java.io.Serializable;

public class MenuItem implements Serializable {
    private String id;
    private String storeId;
    private String name;
    private String description;
    private double price;
    private String imageUrl;
    private String category;
    private boolean available;
    private int soldCount;

    public MenuItem() {
        this.available = true;
        this.soldCount = 0;
    }

    public MenuItem(String id, String storeId, String name, String description, double price, String imageUrl) {
        this.id = id;
        this.storeId = storeId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
        this.available = true;
        this.soldCount = 0;
    }

    public String getId() { return id; }
    public String getStoreId() { return storeId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public String getCategory() { return category != null ? category : "Other"; }
    public boolean isAvailable() { return available; }
    public int getSoldCount() { return soldCount; }

    public void setId(String id) { this.id = id; }
    public void setStoreId(String storeId) { this.storeId = storeId; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPrice(double price) { this.price = price; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setCategory(String category) { this.category = category; }
    public void setAvailable(boolean available) { this.available = available; }
    public void setSoldCount(int soldCount) { this.soldCount = soldCount; }
}
