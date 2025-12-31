package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.CartItem;
import com.example.jpgrabandgofooddeliveryapp.data.Order;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.example.jpgrabandgofooddeliveryapp.services.InAppNotificationManager;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.List;

public class OrderTrackingActivity extends AppCompatActivity {
    private TextView orderStatusTextView, storeNameTextView, totalAmountTextView;
    private TextView deliveryLocationTextView, paymentMethodTextView;
    private RecyclerView orderItemsRecyclerView;
    private OrderItemsAdapter adapter;
    private String orderId;
    private FirebaseService firebaseService;
    private ListenerRegistration orderListener;
    private InAppNotificationManager inAppNotificationManager;
    private String lastKnownStatus = null;
    private String currentStoreName = null;
    
    // Progress indicators
    private View step1Indicator, step2Indicator, step3Indicator, step4Indicator;
    private View line1Indicator, line2Indicator, line3Indicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_tracking);

        firebaseService = new FirebaseService(this);
        orderId = getIntent().getStringExtra("orderId");
        
        // Initialize in-app notification manager
        inAppNotificationManager = new InAppNotificationManager(this);

        // Setup back button
        ImageView backButton = findViewById(R.id.backButton);
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        orderStatusTextView = findViewById(R.id.orderStatusTextView);
        storeNameTextView = findViewById(R.id.storeNameTextView);
        totalAmountTextView = findViewById(R.id.totalAmountTextView);
        deliveryLocationTextView = findViewById(R.id.deliveryLocationTextView);
        paymentMethodTextView = findViewById(R.id.paymentMethodTextView);
        orderItemsRecyclerView = findViewById(R.id.orderItemsRecyclerView);
        
        // Progress indicators
        step1Indicator = findViewById(R.id.step1Indicator);
        step2Indicator = findViewById(R.id.step2Indicator);
        step3Indicator = findViewById(R.id.step3Indicator);
        step4Indicator = findViewById(R.id.step4Indicator);
        line1Indicator = findViewById(R.id.line1Indicator);
        line2Indicator = findViewById(R.id.line2Indicator);
        line3Indicator = findViewById(R.id.line3Indicator);

        orderItemsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderItemsAdapter(new ArrayList<>());
        orderItemsRecyclerView.setAdapter(adapter);

        loadOrder();
    }

    private void loadOrder() {
        if (orderId == null || orderId.isEmpty()) {
            return;
        }
        
        // Listen directly to the specific order document for real-time updates
        orderListener = FirebaseFirestore.getInstance()
            .collection("orders")
            .document(orderId)
            .addSnapshotListener((documentSnapshot, e) -> {
                // Critical: Check activity is not destroyed before updating UI
                if (isFinishing() || isDestroyed()) return;
                
                if (e != null) {
                    android.util.Log.e("OrderTracking", "Error listening to order: " + e.getMessage());
                    return;
                }
                
                try {
                    if (documentSnapshot != null && documentSnapshot.exists()) {
                        // Ensure UI update happens on main thread
                        runOnUiThread(() -> {
                            if (!isFinishing() && !isDestroyed()) {
                                displayOrder(documentSnapshot);
                            }
                        });
                    }
                } catch (Exception ex) {
                    android.util.Log.e("OrderTracking", "Error displaying order: " + ex.getMessage());
                }
            });
    }

    private void displayOrder(DocumentSnapshot doc) {
        if (isFinishing() || isDestroyed()) return;
        
        String status = doc.getString("status");
        String storeName = doc.getString("storeName");
        Double totalAmount = doc.getDouble("totalAmount");
        String deliveryLocation = doc.getString("deliveryLocation");
        String paymentMethod = doc.getString("paymentMethod");
        String cancelReason = doc.getString("cancelReason");
        
        // Store name for notifications
        currentStoreName = storeName;
        
        // Check if status changed and show in-app notification
        if (lastKnownStatus != null && status != null && !status.equals(lastKnownStatus)) {
            showStatusChangeNotification(storeName, status, cancelReason);
        }
        lastKnownStatus = status;

        // Format status
        String formattedStatus = formatStatus(status);
        orderStatusTextView.setText(formattedStatus);
        orderStatusTextView.setTextColor(getStatusColor(status));
        
        // Update progress indicators
        updateProgressIndicators(status);
        
        storeNameTextView.setText(storeName != null ? storeName : "Unknown Store");
        
        // Always set total amount - use 0.00 if null
        if (totalAmount != null && totalAmount > 0) {
            totalAmountTextView.setText(String.format("₱%.2f", totalAmount));
        } else {
            // Try to calculate from items if totalAmount is missing
            double calculatedTotal = 0;
            List<Object> itemsForTotal = (List<Object>) doc.get("items");
            if (itemsForTotal != null) {
                for (Object itemObj : itemsForTotal) {
                    if (itemObj instanceof java.util.Map) {
                        java.util.Map<String, Object> itemMap = (java.util.Map<String, Object>) itemObj;
                        Number price = (Number) itemMap.get("price");
                        Number quantity = (Number) itemMap.get("quantity");
                        if (price != null && quantity != null) {
                            calculatedTotal += price.doubleValue() * quantity.intValue();
                        }
                    }
                }
            }
            totalAmountTextView.setText(String.format("₱%.2f", calculatedTotal));
        }

        // Show delivery location
        if (deliveryLocation != null && !deliveryLocation.isEmpty()) {
            deliveryLocationTextView.setText(deliveryLocation);
        }

        // Show payment method
        if (paymentMethodTextView != null) {
            String paymentDisplay = "cash_on_delivery".equals(paymentMethod) ? 
                "Cash on Delivery" : "Cash on Delivery";
            paymentMethodTextView.setText(paymentDisplay);
        }

        List<CartItem> items = new ArrayList<>();
        List<Object> itemsList = (List<Object>) doc.get("items");
        if (itemsList != null) {
            for (Object itemObj : itemsList) {
                if (itemObj instanceof java.util.Map) {
                    java.util.Map<String, Object> itemMap = (java.util.Map<String, Object>) itemObj;
                    CartItem item = new CartItem(
                            (String) itemMap.get("menuItemId"),
                            (String) itemMap.get("menuItemName"),
                            ((Number) itemMap.get("price")).doubleValue(),
                            ((Number) itemMap.get("quantity")).intValue(),
                            (String) itemMap.get("imageUrl")
                    );
                    items.add(item);
                }
            }
        }
        adapter.updateItems(items);
    }
    
    private void updateProgressIndicators(String status) {
        if (status == null) status = "pending";
        
        // Reset all indicators to inactive
        if (step1Indicator != null) step1Indicator.setBackgroundResource(R.drawable.progress_dot_inactive);
        if (step2Indicator != null) step2Indicator.setBackgroundResource(R.drawable.progress_dot_inactive);
        if (step3Indicator != null) step3Indicator.setBackgroundResource(R.drawable.progress_dot_inactive);
        if (step4Indicator != null) step4Indicator.setBackgroundResource(R.drawable.progress_dot_inactive);
        if (line1Indicator != null) line1Indicator.setBackgroundResource(R.drawable.progress_line_inactive);
        if (line2Indicator != null) line2Indicator.setBackgroundResource(R.drawable.progress_line_inactive);
        if (line3Indicator != null) line3Indicator.setBackgroundResource(R.drawable.progress_line_inactive);
        
        // Activate based on status (fall through intentional)
        switch (status.toLowerCase()) {
            case "delivered":
                if (step4Indicator != null) step4Indicator.setBackgroundResource(R.drawable.progress_dot_blue_active);
                if (line3Indicator != null) line3Indicator.setBackgroundResource(R.drawable.progress_line_blue_active);
            case "out_for_delivery":
            case "ready":
                if (step3Indicator != null) step3Indicator.setBackgroundResource(R.drawable.progress_dot_blue_active);
                if (line2Indicator != null) line2Indicator.setBackgroundResource(R.drawable.progress_line_blue_active);
            case "preparing":
                if (step2Indicator != null) step2Indicator.setBackgroundResource(R.drawable.progress_dot_blue_active);
                if (line1Indicator != null) line1Indicator.setBackgroundResource(R.drawable.progress_line_blue_active);
            case "pending":
            default:
                if (step1Indicator != null) step1Indicator.setBackgroundResource(R.drawable.progress_dot_blue_active);
                break;
        }
    }

    private String formatStatus(String status) {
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

    private int getStatusColor(String status) {
        if (status == null) return Color.parseColor("#757575");
        switch (status) {
            case "pending": return Color.parseColor("#FF9800");
            case "preparing": return Color.parseColor("#2196F3");
            case "ready": return Color.parseColor("#9C27B0");
            case "out_for_delivery": return Color.parseColor("#00BCD4");
            case "delivered": return Color.parseColor("#4CAF50");
            case "cancelled": return Color.parseColor("#F44336");
            default: return Color.parseColor("#757575");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (orderListener != null) {
            orderListener.remove();
        }
        if (inAppNotificationManager != null) {
            inAppNotificationManager.cleanup();
        }
    }
    
    private void showStatusChangeNotification(String storeName, String status, String cancelReason) {
        if (isFinishing() || isDestroyed() || inAppNotificationManager == null) return;
        
        String title;
        String message;
        int notificationType;
        
        switch (status.toLowerCase()) {
            case "preparing":
                title = "🍳 Order Being Prepared!";
                message = storeName + " is now preparing your order.";
                notificationType = InAppNotificationManager.TYPE_ORDER_UPDATE;
                break;
            case "ready":
                title = "✅ Order Ready for Pickup!";
                message = "Your order from " + storeName + " is ready! Please pick it up.";
                notificationType = InAppNotificationManager.TYPE_ORDER_READY;
                break;
            case "out_for_delivery":
                title = "🚴 Order Out for Delivery!";
                message = "Your order from " + storeName + " is on its way!";
                notificationType = InAppNotificationManager.TYPE_ORDER_UPDATE;
                break;
            case "delivered":
            case "completed":
                title = "🎉 Order Completed!";
                message = "Your order from " + storeName + " has been completed. Enjoy!";
                notificationType = InAppNotificationManager.TYPE_SUCCESS;
                break;
            case "cancelled":
                title = "❌ Order Cancelled";
                if (cancelReason != null && !cancelReason.isEmpty()) {
                    message = "Your order from " + storeName + " was cancelled. Reason: " + cancelReason;
                } else {
                    message = "Your order from " + storeName + " has been cancelled.";
                }
                notificationType = InAppNotificationManager.TYPE_ORDER_CANCELLED;
                break;
            default:
                title = "📦 Order Update";
                message = "Your order from " + storeName + " has been updated to: " + status;
                notificationType = InAppNotificationManager.TYPE_INFO;
                break;
        }
        
        try {
            inAppNotificationManager.show(title, message, notificationType);
        } catch (Exception e) {
            android.util.Log.e("OrderTracking", "Error showing notification: " + e.getMessage());
        }
    }
}
