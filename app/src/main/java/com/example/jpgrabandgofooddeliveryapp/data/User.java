package com.example.jpgrabandgofooddeliveryapp.data;

public class User {
    private String id;
    private String email;
    private String name;
    private String userType; // "student" or "store"
    private String storeId; // Only for store users
    private String phoneNumber;

    public User() {}

    public User(String id, String email, String name, String userType, String phoneNumber) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.userType = userType;
        this.phoneNumber = phoneNumber;
    }

    public String getId() { return id; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public String getUserType() { return userType; }
    public String getStoreId() { return storeId; }
    public String getPhoneNumber() { return phoneNumber; }

    public void setId(String id) { this.id = id; }
    public void setEmail(String email) { this.email = email; }
    public void setName(String name) { this.name = name; }
    public void setUserType(String userType) { this.userType = userType; }
    public void setStoreId(String storeId) { this.storeId = storeId; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}


