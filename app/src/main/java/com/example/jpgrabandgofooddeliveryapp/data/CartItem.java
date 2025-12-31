package com.example.jpgrabandgofooddeliveryapp.data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class CartItem implements Serializable {
    private String menuItemId;
    private String menuItemName;
    private double price;
    private int quantity;
    private String imageUrl;
    private String storeId;
    private String storeName;
    private List<Extra> extras;
    private String customRequest;

    public CartItem() {
        this.extras = new ArrayList<>();
    }

    public CartItem(String menuItemId, String menuItemName, double price, int quantity, String imageUrl) {
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
        this.extras = new ArrayList<>();
    }
    
    public CartItem(String menuItemId, String menuItemName, double price, int quantity, String imageUrl, List<Extra> extras, String customRequest) {
        this.menuItemId = menuItemId;
        this.menuItemName = menuItemName;
        this.price = price;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
        this.extras = extras != null ? extras : new ArrayList<>();
        this.customRequest = customRequest;
    }

    public String getMenuItemId() { return menuItemId; }
    public String getMenuItemName() { return menuItemName; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getImageUrl() { return imageUrl; }
    public String getStoreId() { return storeId; }
    public String getStoreName() { return storeName; }
    public List<Extra> getExtras() { return extras != null ? extras : new ArrayList<>(); }
    public String getCustomRequest() { return customRequest; }

    public void setMenuItemId(String menuItemId) { this.menuItemId = menuItemId; }
    public void setMenuItemName(String menuItemName) { this.menuItemName = menuItemName; }
    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setStoreId(String storeId) { this.storeId = storeId; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public void setExtras(List<Extra> extras) { this.extras = extras; }
    public void setCustomRequest(String customRequest) { this.customRequest = customRequest; }

    public double getExtrasTotal() {
        double total = 0;
        if (extras != null) {
            for (Extra extra : extras) {
                total += extra.getPrice();
            }
        }
        return total;
    }

    public double getTotalPrice() {
        return (price + getExtrasTotal()) * quantity;
    }
    
    // Inner class for extras/add-ons
    public static class Extra implements Serializable {
        private String name;
        private double price;
        
        public Extra() {}
        
        public Extra(String name, double price) {
            this.name = name;
            this.price = price;
        }
        
        public String getName() { return name; }
        public double getPrice() { return price; }
        public void setName(String name) { this.name = name; }
        public void setPrice(double price) { this.price = price; }
    }
}