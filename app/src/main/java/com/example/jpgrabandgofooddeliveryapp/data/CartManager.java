package com.example.jpgrabandgofooddeliveryapp.data;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Singleton class to manage cart items across the app.
 * Persists cart data using SharedPreferences.
 */
public class CartManager {
    
    private static CartManager instance;
    private static final String PREF_NAME = "cart_preferences";
    private static final String KEY_CART_ITEMS = "cart_items";
    private static final String KEY_STORE_ID = "cart_store_id";
    private static final String KEY_STORE_NAME = "cart_store_name";
    
    private List<CartItem> cartItems;
    private String currentStoreId;
    private String currentStoreName;
    private SharedPreferences preferences;
    private Gson gson;
    
    private CartManager(Context context) {
        preferences = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
        loadCart();
    }
    
    public static synchronized CartManager getInstance(Context context) {
        if (instance == null) {
            instance = new CartManager(context);
        }
        return instance;
    }
    
    private void loadCart() {
        String json = preferences.getString(KEY_CART_ITEMS, null);
        if (json != null) {
            Type type = new TypeToken<ArrayList<CartItem>>(){}.getType();
            cartItems = gson.fromJson(json, type);
            if (cartItems == null) {
                cartItems = new ArrayList<>();
            }
        } else {
            cartItems = new ArrayList<>();
        }
        currentStoreId = preferences.getString(KEY_STORE_ID, null);
        currentStoreName = preferences.getString(KEY_STORE_NAME, null);
    }
    
    private void saveCart() {
        String json = gson.toJson(cartItems);
        preferences.edit()
            .putString(KEY_CART_ITEMS, json)
            .putString(KEY_STORE_ID, currentStoreId)
            .putString(KEY_STORE_NAME, currentStoreName)
            .apply();
    }
    
    public void addItem(CartItem item) {
        // Check if item already exists
        for (CartItem existingItem : cartItems) {
            if (existingItem.getMenuItemId().equals(item.getMenuItemId())) {
                existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
                saveCart();
                return;
            }
        }
        cartItems.add(item);
        saveCart();
    }
    
    public void removeItem(CartItem item) {
        cartItems.removeIf(i -> i.getMenuItemId().equals(item.getMenuItemId()));
        saveCart();
    }
    
    public void removeItemById(String menuItemId) {
        cartItems.removeIf(i -> i.getMenuItemId().equals(menuItemId));
        saveCart();
    }
    
    public void updateQuantity(String menuItemId, int quantity) {
        for (CartItem item : cartItems) {
            if (item.getMenuItemId().equals(menuItemId)) {
                if (quantity <= 0) {
                    removeItemById(menuItemId);
                } else {
                    item.setQuantity(quantity);
                    saveCart();
                }
                return;
            }
        }
    }
    
    public List<CartItem> getCartItems() {
        return new ArrayList<>(cartItems);
    }
    
    public int getItemCount() {
        int count = 0;
        for (CartItem item : cartItems) {
            count += item.getQuantity();
        }
        return count;
    }
    
    public int getUniqueItemCount() {
        return cartItems.size();
    }
    
    public double getTotal() {
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getPrice() * item.getQuantity();
        }
        return total;
    }
    
    public void clearCart() {
        cartItems.clear();
        currentStoreId = null;
        currentStoreName = null;
        saveCart();
    }
    
    public boolean isEmpty() {
        return cartItems.isEmpty();
    }
    
    public void setCurrentStore(String storeId, String storeName) {
        // If switching stores, clear the cart
        if (currentStoreId != null && !currentStoreId.equals(storeId) && !cartItems.isEmpty()) {
            // Keep existing cart from same store
        }
        this.currentStoreId = storeId;
        this.currentStoreName = storeName;
        saveCart();
    }
    
    public String getCurrentStoreId() {
        return currentStoreId;
    }
    
    public String getCurrentStoreName() {
        return currentStoreName;
    }
    
    public boolean isFromDifferentStore(String storeId) {
        return currentStoreId != null && !currentStoreId.equals(storeId) && !cartItems.isEmpty();
    }
}
