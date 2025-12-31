package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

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
import com.example.jpgrabandgofooddeliveryapp.ui.student.OrderItemsAdapter;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.List;

public class StoreOrderTrackingActivity extends AppCompatActivity {
    private TextView orderStatusTextView, studentNameTextView, totalAmountTextView;
    private TextView deliveryLocationTextView, paymentMethodTextView, orderIdTextView;
    private RecyclerView orderItemsRecyclerView;
    private OrderItemsAdapter adapter;
    private String orderId;
    private FirebaseService firebaseService;
    private ListenerRegistration orderListener;
    
    // Progress indicators
    private View step1Indicator, step2Indicator, step3Indicator, step4Indicator;
    private View line1Indicator, line2Indicator, line3Indicator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store_order_tracking);

        firebaseService = new FirebaseService(this);
        orderId = getIntent().getStringExtra("orderId");

        // Setup back button
        ImageView backButton = findViewById(R.id.backButton);
        if (backButton != null) {
            backButton.setOnClickListener(v -> finish());
        }

        orderStatusTextView = findViewById(R.id.orderStatusTextView);
        studentNameTextView = findViewById(R.id.studentNameTextView);
        totalAmountTextView = findViewById(R.id.totalAmountTextView);
        deliveryLocationTextView = findViewById(R.id.deliveryLocationTextView);
        paymentMethodTextView = findViewById(R.id.paymentMethodTextView);
        orderIdTextView = findViewById(R.id.orderIdTextView);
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
                if (isFinishing() || isDestroyed()) return;
                
                if (e != null) {
                    android.util.Log.e("StoreOrderTracking", "Error listening to order: " + e.getMessage());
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
                    android.util.Log.e("StoreOrderTracking", "Error displaying order: " + ex.getMessage());
                }
            });
    }

    private void displayOrder(DocumentSnapshot doc) {
        if (isFinishing() || isDestroyed()) return;
        
        String status = doc.getString("status");
        String studentName = doc.getString("studentName");
        Double totalAmount = doc.getDouble("totalAmount");
        String deliveryLocation = doc.getString("deliveryLocation");
        String paymentMethod = doc.getString("paymentMethod");
        
        // Display Order ID
        String displayOrderId = orderId;
        if (displayOrderId != null && displayOrderId.length() > 8) {
            displayOrderId = displayOrderId.substring(0, 8).toUpperCase();
        }
        if (orderIdTextView != null) {
            orderIdTextView.setText("Order #" + displayOrderId);
        }
        
        // Format status
        String formattedStatus = formatStatus(status);
        orderStatusTextView.setText(formattedStatus);
        orderStatusTextView.setTextColor(getStatusColor(status));
        
        // Update progress indicators
        updateProgressIndicators(status);
        
        studentNameTextView.setText(studentName != null ? studentName : "Customer");
        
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
    }
}
