package com.example.jpgrabandgofooddeliveryapp.data;

import java.util.List;
import java.util.Map;

public class Order {
    private String id;
    private String studentId;
    private String studentName;
    private String storeId;
    private String storeName;
    private List<CartItem> items;
    private double totalAmount;
    private String status; // "pending", "preparing", "ready", "out_for_delivery", "delivered", "cancelled"
    private long timestamp;
    private String deliveryLocation;
    private String notes;
    private String paymentMethod; // "cash_on_delivery"
    private String building;
    private String floor;
    private String room;

    public Order() {}

    public Order(String id, String studentId, String studentName, String storeId, String storeName,
                 List<CartItem> items, double totalAmount, String status, long timestamp,
                 String deliveryLocation, String notes) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.storeId = storeId;
        this.storeName = storeName;
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = status;
        this.timestamp = timestamp;
        this.deliveryLocation = deliveryLocation;
        this.notes = notes;
        this.paymentMethod = "cash_on_delivery";
    }

    public String getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getStoreId() { return storeId; }
    public String getStoreName() { return storeName; }
    public List<CartItem> getItems() { return items; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }
    public long getTimestamp() { return timestamp; }
    public String getDeliveryLocation() { return deliveryLocation; }
    public String getNotes() { return notes; }
    public String getPaymentMethod() { return paymentMethod != null ? paymentMethod : "cash_on_delivery"; }
    public String getBuilding() { return building; }
    public String getFloor() { return floor; }
    public String getRoom() { return room; }

    public void setId(String id) { this.id = id; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public void setStoreId(String storeId) { this.storeId = storeId; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public void setItems(List<CartItem> items) { this.items = items; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public void setStatus(String status) { this.status = status; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public void setDeliveryLocation(String deliveryLocation) { this.deliveryLocation = deliveryLocation; }
    public void setNotes(String notes) { this.notes = notes; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public void setBuilding(String building) { this.building = building; }
    public void setFloor(String floor) { this.floor = floor; }
    public void setRoom(String room) { this.room = room; }

    // Helper method to get formatted status
    public String getFormattedStatus() {
        if (status == null) return "Unknown";
        switch (status) {
            case "pending": return "Pending";
            case "preparing": return "Preparing";
            case "ready": return "Ready for Delivery";
            case "out_for_delivery": return "Out for Delivery";
            case "delivered": return "Delivered";
            case "cancelled": return "Cancelled";
            default: return status;
        }
    }
    
    // Helper method to get order items as text
    public String getOrderItemsText() {
        if (items == null || items.isEmpty()) {
            return null;
        }
        
        StringBuilder sb = new StringBuilder();
        int maxItems = Math.min(items.size(), 3);
        
        for (int i = 0; i < maxItems; i++) {
            CartItem item = items.get(i);
            if (i > 0) sb.append("\n");
            sb.append(item.getQuantity()).append("x ").append(item.getMenuItemName());
        }
        
        if (items.size() > 3) {
            sb.append("\n+").append(items.size() - 3).append(" more items");
        }
        
        return sb.toString();
    }
}


