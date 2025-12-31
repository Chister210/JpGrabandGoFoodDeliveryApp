package com.example.jpgrabandgofooddeliveryapp.services;

import android.content.Context;
import android.util.Log;
import com.example.jpgrabandgofooddeliveryapp.data.*;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONObject;

public class FirebaseService {
    private static final String TAG = "FirebaseService";
    private static final String FCM_V1_ENDPOINT = "https://fcm.googleapis.com/v1/projects/jpgrabandgofooddeliveryapp/messages:send";
    private FirebaseFirestore db;
    private Context context;

    public FirebaseService(Context context) {
        this.context = context;
        db = FirebaseFirestore.getInstance();
    }

    // User operations
    public void saveUser(User user, OnCompleteListener<Void> listener) {
        String collection = "student".equals(user.getUserType()) ? "students" : "stores";
        db.collection(collection).document(user.getId())
                .set(user)
                .addOnCompleteListener(listener);
    }

    public void getUserFromStudents(String userId, OnCompleteListener<DocumentSnapshot> listener) {
        db.collection("students").document(userId)
                .get()
                .addOnCompleteListener(listener);
    }

    public void getUserFromStores(String userId, OnCompleteListener<DocumentSnapshot> listener) {
        db.collection("stores").document(userId)
                .get()
                .addOnCompleteListener(listener);
    }

    // Store operations
    public void getStores(OnCompleteListener<QuerySnapshot> listener) {
        db.collection("stores")
                .get()
                .addOnCompleteListener(listener);
    }

    public void getStore(String storeId, OnCompleteListener<DocumentSnapshot> listener) {
        db.collection("stores").document(storeId)
                .get()
                .addOnCompleteListener(listener);
    }

    public void addStore(Store store, OnSuccessListener<DocumentReference> listener) {
        db.collection("stores")
                .add(store)
                .addOnSuccessListener(listener);
    }

    // Menu operations
    public void getMenuItems(String storeId, OnCompleteListener<QuerySnapshot> listener) {
        db.collection("menuItems")
                .whereEqualTo("storeId", storeId)
                .get()
                .addOnCompleteListener(listener);
    }

    public void addMenuItem(MenuItem item, OnSuccessListener<DocumentReference> listener) {
        db.collection("menuItems")
                .add(item)
                .addOnSuccessListener(listener);
    }

    public void updateMenuItem(String itemId, MenuItem item, OnCompleteListener<Void> listener) {
        db.collection("menuItems").document(itemId)
                .set(item)
                .addOnCompleteListener(listener);
    }

    public void deleteMenuItem(String itemId, OnCompleteListener<Void> listener) {
        db.collection("menuItems").document(itemId)
                .delete()
                .addOnCompleteListener(listener);
    }
    
    public void updateMenuItemAvailability(String itemId, boolean available, OnCompleteListener<Void> listener) {
        db.collection("menuItems").document(itemId)
                .update("available", available)
                .addOnCompleteListener(listener);
    }

    // Order operations
    public void createOrder(Order order, OnSuccessListener<DocumentReference> listener) {
        Map<String, Object> orderMap = new HashMap<>();
        orderMap.put("id", order.getId());
        orderMap.put("studentId", order.getStudentId());
        orderMap.put("studentName", order.getStudentName());
        orderMap.put("storeId", order.getStoreId());
        orderMap.put("storeName", order.getStoreName());
        orderMap.put("totalAmount", order.getTotalAmount());
        orderMap.put("status", order.getStatus());
        orderMap.put("timestamp", order.getTimestamp());
        orderMap.put("deliveryLocation", order.getDeliveryLocation());
        orderMap.put("notes", order.getNotes() != null ? order.getNotes() : "");
        orderMap.put("paymentMethod", order.getPaymentMethod());
        orderMap.put("building", order.getBuilding() != null ? order.getBuilding() : "");
        orderMap.put("floor", order.getFloor() != null ? order.getFloor() : "");
        orderMap.put("room", order.getRoom() != null ? order.getRoom() : "");

        List<Map<String, Object>> itemsList = new ArrayList<>();
        if (order.getItems() != null) {
            for (CartItem item : order.getItems()) {
                Map<String, Object> itemMap = new HashMap<>();
                itemMap.put("menuItemId", item.getMenuItemId());
                itemMap.put("menuItemName", item.getMenuItemName());
                itemMap.put("price", item.getPrice());
                itemMap.put("quantity", item.getQuantity());
                itemMap.put("imageUrl", item.getImageUrl() != null ? item.getImageUrl() : "");
                itemsList.add(itemMap);
            }
        }
        orderMap.put("items", itemsList);

        // Use the order ID as the document ID so we can reference it directly
        db.collection("orders")
                .document(order.getId())
                .set(orderMap)
                .addOnSuccessListener(aVoid -> {
                    // Create a mock DocumentReference for the callback
                    listener.onSuccess(db.collection("orders").document(order.getId()));
                });
    }

    public void getStudentOrders(String studentId, OnCompleteListener<QuerySnapshot> listener) {
        db.collection("orders")
                .whereEqualTo("studentId", studentId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(listener);
    }

    public void getStoreOrders(String storeId, OnCompleteListener<QuerySnapshot> listener) {
        db.collection("orders")
                .whereEqualTo("storeId", storeId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(listener);
    }

    public void updateOrderStatus(String orderId, String status, OnCompleteListener<Void> listener) {
        db.collection("orders").document(orderId)
                .update("status", status)
                .addOnCompleteListener(listener);
    }
    
    // Generic update order with multiple fields
    public void updateOrder(String orderId, Map<String, Object> updates, OnCompleteListener<Void> listener) {
        db.collection("orders").document(orderId)
                .update(updates)
                .addOnCompleteListener(listener);
    }

    // Simplified callback version for order status update
    public void cancelOrder(String orderId, OnOrderStatusUpdateListener listener) {
        db.collection("orders").document(orderId)
                .update("status", "cancelled")
                .addOnSuccessListener(aVoid -> listener.onComplete(true))
                .addOnFailureListener(e -> listener.onComplete(false));
    }
    
    // Cancel order with reason
    public void cancelOrderWithReason(String orderId, String cancelReason, OnOrderStatusUpdateListener listener) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "cancelled");
        updates.put("cancelReason", cancelReason != null ? cancelReason : "");
        updates.put("cancelledAt", System.currentTimeMillis());
        
        db.collection("orders").document(orderId)
                .update(updates)
                .addOnSuccessListener(aVoid -> listener.onComplete(true))
                .addOnFailureListener(e -> listener.onComplete(false));
    }

    public interface OnOrderStatusUpdateListener {
        void onComplete(boolean success);
    }

    // Get order items from an order
    public void getOrderItems(String orderId, OnOrderItemsListener listener) {
        db.collection("orders").document(orderId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<CartItem> items = new ArrayList<>();
                        try {
                            @SuppressWarnings("unchecked")
                            List<Map<String, Object>> itemsList = (List<Map<String, Object>>) documentSnapshot.get("items");
                            String storeId = documentSnapshot.getString("storeId");
                            String storeName = documentSnapshot.getString("storeName");
                            
                            if (itemsList != null) {
                                for (Map<String, Object> itemMap : itemsList) {
                                    CartItem item = new CartItem();
                                    // Try both possible field names for item id
                                    String itemId = itemMap.get("menuItemId") != null 
                                        ? (String) itemMap.get("menuItemId") 
                                        : (String) itemMap.get("foodId");
                                    String itemName = itemMap.get("menuItemName") != null 
                                        ? (String) itemMap.get("menuItemName") 
                                        : (String) itemMap.get("foodName");
                                    
                                    item.setMenuItemId(itemId);
                                    item.setMenuItemName(itemName);
                                    item.setPrice(itemMap.get("price") != null ? ((Number) itemMap.get("price")).doubleValue() : 0);
                                    item.setQuantity(itemMap.get("quantity") != null ? ((Number) itemMap.get("quantity")).intValue() : 1);
                                    item.setImageUrl((String) itemMap.get("imageUrl"));
                                    item.setStoreId(storeId);
                                    item.setStoreName(storeName);
                                    items.add(item);
                                }
                            }
                            listener.onComplete(items, null);
                        } catch (Exception e) {
                            listener.onComplete(null, e.getMessage());
                        }
                    } else {
                        listener.onComplete(null, "Order not found");
                    }
                })
                .addOnFailureListener(e -> listener.onComplete(null, e.getMessage()));
    }

    public interface OnOrderItemsListener {
        void onComplete(List<CartItem> items, String error);
    }

    public void getOrder(String orderId, OnCompleteListener<DocumentSnapshot> listener) {
        db.collection("orders").document(orderId)
                .get()
                .addOnCompleteListener(listener);
    }

    // Real-time order listeners
    public ListenerRegistration listenToStoreOrders(String storeId, com.google.firebase.firestore.EventListener<QuerySnapshot> listener) {
        return db.collection("orders")
                .whereEqualTo("storeId", storeId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener(listener);
    }

    public ListenerRegistration listenToStudentOrders(String studentId, com.google.firebase.firestore.EventListener<QuerySnapshot> listener) {
        return db.collection("orders")
                .whereEqualTo("studentId", studentId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener(listener);
    }

    // FCM Token operations
    public void updateUserFCMToken(String token) {
        // Check if user is logged in before trying to update token
        if (FirebaseAuth.getInstance().getCurrentUser() == null) {
            // User not logged in yet, token will be updated after login
            return;
        }
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        if (userId != null) {
            // Try students first
            db.collection("students").document(userId)
                    .update("fcmToken", token)
                    .addOnFailureListener(e -> {
                        // If not found in students, try stores
                        db.collection("stores").document(userId)
                                .update("fcmToken", token);
                    });
        }
    }

    public void updateStoreFCMToken(String storeId, String token) {
        // Use set with merge to create the document if it doesn't exist
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("fcmToken", token);
        data.put("storeId", storeId);
        db.collection("stores").document(storeId)
                .set(data, com.google.firebase.firestore.SetOptions.merge());
    }

    public void getUserFCMToken(String userId, String userType, OnCompleteListener<DocumentSnapshot> listener) {
        String collection = "student".equals(userType) ? "students" : "stores";
        db.collection(collection).document(userId)
                .get()
                .addOnCompleteListener(listener);
    }

    public void getStoreFCMToken(String storeId, OnCompleteListener<DocumentSnapshot> listener) {
        db.collection("stores").document(storeId)
                .get()
                .addOnCompleteListener(listener);
    }

    private String getAccessToken() throws Exception {
        // Load service account JSON from assets
        InputStream inputStream = context.getAssets().open("service-account.json");
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        byte[] buffer = new byte[1024];
        int length;
        while ((length = inputStream.read(buffer)) != -1) {
            result.write(buffer, 0, length);
        }
        String serviceAccountJson = result.toString(StandardCharsets.UTF_8.name());
        inputStream.close();

        JSONObject serviceAccount = new JSONObject(serviceAccountJson);
        String privateKeyPEM = serviceAccount.getString("private_key");
        String clientEmail = serviceAccount.getString("client_email");

        long now = System.currentTimeMillis() / 1000;
        long exp = now + 3600; // 1 hour

        JSONObject header = new JSONObject();
        header.put("alg", "RS256");
        header.put("typ", "JWT");

        JSONObject payload = new JSONObject();
        payload.put("iss", clientEmail);
        payload.put("scope", "https://www.googleapis.com/auth/firebase.messaging");
        payload.put("aud", "https://oauth2.googleapis.com/token");
        payload.put("exp", exp);
        payload.put("iat", now);

        String headerEncoded = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(header.toString().getBytes(StandardCharsets.UTF_8));
        String payloadEncoded = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(payload.toString().getBytes(StandardCharsets.UTF_8));

        String message = headerEncoded + "." + payloadEncoded;

        // Sign the JWT
        PrivateKey privateKey = getPrivateKey(privateKeyPEM);
        Signature signature = Signature.getInstance("SHA256withRSA");
        signature.initSign(privateKey);
        signature.update(message.getBytes(StandardCharsets.UTF_8));
        byte[] signatureBytes = signature.sign();
        String signatureEncoded = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(signatureBytes);

        String jwt = message + "." + signatureEncoded;

        // Exchange JWT for access token
        URL url = new URL("https://oauth2.googleapis.com/token");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
        conn.setDoOutput(true);

        String postData = "grant_type=urn:ietf:params:oauth:grant-type:jwt-bearer&assertion=" + jwt;
        try (OutputStream os = conn.getOutputStream()) {
            os.write(postData.getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = conn.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_OK) {
            InputStream responseStream = conn.getInputStream();
            ByteArrayOutputStream responseResult = new ByteArrayOutputStream();
            byte[] responseBuffer = new byte[1024];
            int responseLength;
            while ((responseLength = responseStream.read(responseBuffer)) != -1) {
                responseResult.write(responseBuffer, 0, responseLength);
            }
            String responseString = responseResult.toString(StandardCharsets.UTF_8.name());
            JSONObject response = new JSONObject(responseString);
            return response.getString("access_token");
        } else {
            throw new Exception("Failed to get access token: " + responseCode);
        }
    }

    private PrivateKey getPrivateKey(String privateKeyPEM) throws Exception {
        String privateKeyContent = privateKeyPEM
            .replace("-----BEGIN PRIVATE KEY-----", "")
            .replace("-----END PRIVATE KEY-----", "")
            .replaceAll("\\s", "");

        byte[] privateKeyBytes = java.util.Base64.getDecoder().decode(privateKeyContent);
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePrivate(keySpec);
    }

    // Send FCM notification using V1 API
    public void sendFCMNotification(String token, String title, String body, Map<String, String> data) {
        // For development/testing, you can temporarily disable FCM and use local notifications
        // Uncomment the line below to skip FCM and just log the notification
        // Log.d(TAG, "FCM Notification: " + title + " - " + body + " - Token: " + token);
        // return;

        new Thread(() -> {
            try {
                // Get OAuth2 access token
                String accessToken = getAccessToken();

                URL url = new URL(FCM_V1_ENDPOINT);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Authorization", "Bearer " + accessToken);

                // Build FCM V1 message format
                JSONObject notification = new JSONObject();
                notification.put("title", title);
                notification.put("body", body);

                JSONObject message = new JSONObject();
                message.put("token", token);
                message.put("notification", notification);

                if (data != null && !data.isEmpty()) {
                    JSONObject dataObj = new JSONObject();
                    for (Map.Entry<String, String> entry : data.entrySet()) {
                        dataObj.put(entry.getKey(), entry.getValue());
                    }
                    message.put("data", dataObj);
                }

                JSONObject payload = new JSONObject();
                payload.put("message", message);

                conn.setDoOutput(true);
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload.toString().getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = conn.getResponseCode();
                Log.d(TAG, "FCM V1 Response Code: " + responseCode);

                if (responseCode == HttpURLConnection.HTTP_OK) {
                    Log.d(TAG, "FCM notification sent successfully");
                } else {
                    Log.e(TAG, "Failed to send FCM notification: " + responseCode);
                }

            } catch (Exception e) {
                Log.e(TAG, "Error sending FCM notification", e);
            }
        }).start();
    }


}

