package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.CartItem;
import com.example.jpgrabandgofooddeliveryapp.data.CartManager;
import com.example.jpgrabandgofooddeliveryapp.data.Order;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MyOrdersActivity extends AppCompatActivity implements OrdersAdapter.OnOrderClickListener {
    private RecyclerView ordersRecyclerView;
    private OrdersAdapter adapter;
    private List<Order> allOrders = new ArrayList<>();
    private List<Order> filteredOrders = new ArrayList<>();
    private FirebaseService firebaseService;
    private ListenerRegistration ordersListener;
    private ListenerRegistration ordersListenerAlt; // Fallback for userId field
    
    // For merging results from both listeners
    private Map<String, Order> ordersFromStudentId = new HashMap<>();
    private Map<String, Order> ordersFromUserId = new HashMap<>();
    
    // UI Elements
    private SwipeRefreshLayout swipeRefreshLayout;
    private LinearLayout emptyStateLayout;
    private TextView activeOrdersTab, pastOrdersTab;
    private TextView orderCountTextView, emptyTitleText, emptySubtitleText;
    private MaterialButton browseStoresButton;
    private ImageView backButton;
    
    private boolean showingActiveOrders = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_orders);

        firebaseService = new FirebaseService(this);
        initializeViews();
        setupClickListeners();
        setupRecyclerView();
        setupSwipeRefresh();
        loadOrders();
    }

    private void initializeViews() {
        ordersRecyclerView = findViewById(R.id.ordersRecyclerView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        activeOrdersTab = findViewById(R.id.activeOrdersTab);
        pastOrdersTab = findViewById(R.id.pastOrdersTab);
        orderCountTextView = findViewById(R.id.orderCountTextView);
        emptyTitleText = findViewById(R.id.emptyTitleText);
        emptySubtitleText = findViewById(R.id.emptySubtitleText);
        browseStoresButton = findViewById(R.id.browseStoresButton);
        backButton = findViewById(R.id.backButton);
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());
        
        browseStoresButton.setOnClickListener(v -> {
            startActivity(new Intent(this, StoreListActivity.class));
        });
        
        activeOrdersTab.setOnClickListener(v -> {
            if (!showingActiveOrders) {
                showingActiveOrders = true;
                updateTabSelection();
                filterOrders();
            }
        });
        
        pastOrdersTab.setOnClickListener(v -> {
            if (showingActiveOrders) {
                showingActiveOrders = false;
                updateTabSelection();
                filterOrders();
            }
        });
    }

    private void updateTabSelection() {
        if (showingActiveOrders) {
            activeOrdersTab.setBackgroundResource(R.drawable.tab_selected_background);
            activeOrdersTab.setTextColor(getResources().getColor(android.R.color.white));
            pastOrdersTab.setBackgroundResource(android.R.color.transparent);
            pastOrdersTab.setTextColor(getResources().getColor(android.R.color.darker_gray));
        } else {
            pastOrdersTab.setBackgroundResource(R.drawable.tab_selected_background);
            pastOrdersTab.setTextColor(getResources().getColor(android.R.color.white));
            activeOrdersTab.setBackgroundResource(android.R.color.transparent);
            activeOrdersTab.setTextColor(getResources().getColor(android.R.color.darker_gray));
        }
    }

    private void setupRecyclerView() {
        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrdersAdapter(filteredOrders, this);
        ordersRecyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);
        swipeRefreshLayout.setOnRefreshListener(() -> {
            loadOrders();
        });
    }

    private void loadOrders() {
        String studentId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        // Remove previous listeners
        if (ordersListener != null) {
            ordersListener.remove();
            ordersListener = null;
        }
        if (ordersListenerAlt != null) {
            ordersListenerAlt.remove();
            ordersListenerAlt = null;
        }
        
        // Clear the order maps
        ordersFromStudentId.clear();
        ordersFromUserId.clear();
        
        // Listen with studentId field (primary)
        ordersListener = FirebaseFirestore.getInstance().collection("orders")
            .whereEqualTo("studentId", studentId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener((snapshot, e) -> {
                if (isFinishing()) return;
                
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    
                    swipeRefreshLayout.setRefreshing(false);
                    
                    if (e != null) {
                        android.util.Log.w("MyOrdersActivity", "Error loading orders (studentId): " + e.getMessage());
                        return;
                    }
                    
                    if (snapshot != null) {
                        ordersFromStudentId.clear();
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            Order order = parseOrderFromDocument(doc);
                            if (order != null) {
                                ordersFromStudentId.put(order.getId(), order);
                            }
                        }
                        mergeAndDisplayOrders();
                    }
                });
            });
        
        // Also listen with userId field as fallback
        ordersListenerAlt = FirebaseFirestore.getInstance().collection("orders")
            .whereEqualTo("userId", studentId)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener((snapshot, e) -> {
                if (isFinishing()) return;
                
                runOnUiThread(() -> {
                    if (isFinishing()) return;
                    
                    swipeRefreshLayout.setRefreshing(false);
                    
                    if (e != null) {
                        android.util.Log.w("MyOrdersActivity", "Error loading orders (userId): " + e.getMessage());
                        return;
                    }
                    
                    if (snapshot != null) {
                        ordersFromUserId.clear();
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            Order order = parseOrderFromDocument(doc);
                            if (order != null) {
                                ordersFromUserId.put(order.getId(), order);
                            }
                        }
                        mergeAndDisplayOrders();
                    }
                });
            });
    }
    
    private void mergeAndDisplayOrders() {
        if (isFinishing()) return;
        
        // Merge orders from both sources, avoiding duplicates
        Map<String, Order> mergedOrders = new HashMap<>();
        mergedOrders.putAll(ordersFromStudentId);
        mergedOrders.putAll(ordersFromUserId);
        
        allOrders.clear();
        allOrders.addAll(mergedOrders.values());
        
        // Sort by timestamp (newest first)
        allOrders.sort((o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
        
        filterOrders();
        updateOrderCount();
    }

    private void filterOrders() {
        filteredOrders.clear();
        
        for (Order order : allOrders) {
            String status = order.getStatus() != null ? order.getStatus().toLowerCase() : "";
            boolean isActive = !status.equals("delivered") && !status.equals("cancelled");
            
            if (showingActiveOrders && isActive) {
                filteredOrders.add(order);
            } else if (!showingActiveOrders && !isActive) {
                filteredOrders.add(order);
            }
        }
        
        adapter.setShowActiveOrders(showingActiveOrders);
        adapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private void updateEmptyState() {
        if (filteredOrders.isEmpty()) {
            emptyStateLayout.setVisibility(View.VISIBLE);
            ordersRecyclerView.setVisibility(View.GONE);
            
            if (showingActiveOrders) {
                emptyTitleText.setText("No Active Orders");
                emptySubtitleText.setText("Your active orders will appear here");
                browseStoresButton.setVisibility(View.VISIBLE);
            } else {
                emptyTitleText.setText("No Order History");
                emptySubtitleText.setText("Your completed orders will appear here");
                browseStoresButton.setVisibility(View.GONE);
            }
        } else {
            emptyStateLayout.setVisibility(View.GONE);
            ordersRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void updateOrderCount() {
        int activeCount = 0;
        for (Order order : allOrders) {
            String status = order.getStatus() != null ? order.getStatus().toLowerCase() : "";
            if (!status.equals("delivered") && !status.equals("cancelled")) {
                activeCount++;
            }
        }
        
        if (activeCount > 0) {
            orderCountTextView.setText(activeCount + " active order" + (activeCount > 1 ? "s" : ""));
        } else {
            orderCountTextView.setText("Track your food orders");
        }
    }

    private Order parseOrderFromDocument(DocumentSnapshot doc) {
        try {
            Order order = new Order();
            order.setId(doc.getId());
            order.setStudentId(doc.getString("studentId"));
            order.setStudentName(doc.getString("studentName"));
            order.setStoreId(doc.getString("storeId"));
            order.setStoreName(doc.getString("storeName"));
            order.setTotalAmount(doc.getDouble("totalAmount") != null ? doc.getDouble("totalAmount") : 0);
            order.setStatus(doc.getString("status"));
            order.setTimestamp(doc.getLong("timestamp") != null ? doc.getLong("timestamp") : 0);
            order.setDeliveryLocation(doc.getString("deliveryLocation"));
            order.setNotes(doc.getString("notes"));
            return order;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void onOrderClick(Order order) {
        Intent intent = new Intent(this, OrderTrackingActivity.class);
        intent.putExtra("orderId", order.getId());
        startActivity(intent);
    }
    
    @Override
    public void onEditOrder(Order order) {
        showEditOrderDialog(order);
    }
    
    private void showEditOrderDialog(Order order) {
        // Create a custom dialog for editing options
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        
        // Create dialog content programmatically
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 32);
        layout.setBackgroundColor(Color.WHITE);
        
        // Title
        TextView title = new TextView(this);
        title.setText("Edit Order");
        title.setTextSize(20);
        title.setTextColor(Color.parseColor("#1E293B"));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        layout.addView(title);
        
        // Spacer
        View spacer1 = new View(this);
        spacer1.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 24));
        layout.addView(spacer1);
        
        // Message
        TextView message = new TextView(this);
        message.setText("What would you like to do with this order?");
        message.setTextSize(14);
        message.setTextColor(Color.parseColor("#64748B"));
        layout.addView(message);
        
        // Spacer
        View spacer2 = new View(this);
        spacer2.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 32));
        layout.addView(spacer2);
        
        // Button: Add to Cart (keep original order)
        com.google.android.material.button.MaterialButton addToCartBtn = new com.google.android.material.button.MaterialButton(this);
        addToCartBtn.setText("Add Items to Cart");
        addToCartBtn.setTextColor(Color.WHITE);
        addToCartBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#1E40AF")));
        addToCartBtn.setCornerRadius(24);
        LinearLayout.LayoutParams btnParams1 = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnParams1.setMargins(0, 0, 0, 16);
        addToCartBtn.setLayoutParams(btnParams1);
        layout.addView(addToCartBtn);
        
        // Button: Cancel & Reorder
        com.google.android.material.button.MaterialButton cancelReorderBtn = new com.google.android.material.button.MaterialButton(this);
        cancelReorderBtn.setText("Cancel Order & Reorder");
        cancelReorderBtn.setTextColor(Color.parseColor("#EF4444"));
        cancelReorderBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#FEE2E2")));
        cancelReorderBtn.setCornerRadius(24);
        LinearLayout.LayoutParams btnParams2 = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        btnParams2.setMargins(0, 0, 0, 16);
        cancelReorderBtn.setLayoutParams(btnParams2);
        layout.addView(cancelReorderBtn);
        
        // Button: Cancel dialog
        com.google.android.material.button.MaterialButton dismissBtn = new com.google.android.material.button.MaterialButton(this);
        dismissBtn.setText("Never Mind");
        dismissBtn.setTextColor(Color.parseColor("#64748B"));
        dismissBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#F1F5F9")));
        dismissBtn.setCornerRadius(24);
        layout.addView(dismissBtn);
        
        dialog.setContentView(layout);
        dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        
        // Add to Cart - just adds items without cancelling
        addToCartBtn.setOnClickListener(v -> {
            dialog.dismiss();
            addOrderItemsToCart(order, false);
        });
        
        // Cancel & Reorder - cancels order and adds to cart
        cancelReorderBtn.setOnClickListener(v -> {
            dialog.dismiss();
            addOrderItemsToCart(order, true);
        });
        
        dismissBtn.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }
    
    @Override
    public void onCancelOrder(Order order) {
        new AlertDialog.Builder(this)
            .setTitle("Cancel Order")
            .setMessage("Are you sure you want to cancel this order? This action cannot be undone.")
            .setPositiveButton("Yes, Cancel Order", (dialog, which) -> {
                cancelOrder(order);
            })
            .setNegativeButton("No, Keep Order", null)
            .show();
    }
    
    private void addOrderItemsToCart(Order order, boolean cancelOriginal) {
        firebaseService.getOrderItems(order.getId(), (items, error) -> {
            if (error != null || items == null || items.isEmpty()) {
                Toast.makeText(this, "Could not load order items", Toast.LENGTH_SHORT).show();
                return;
            }
            
            CartManager cartManager = CartManager.getInstance(this);
            cartManager.clearCart();
            cartManager.setCurrentStore(order.getStoreId(), order.getStoreName());
            for (CartItem item : items) {
                cartManager.addItem(item);
            }
            
            if (cancelOriginal) {
                firebaseService.cancelOrder(order.getId(), success -> {
                    if (success) {
                        Toast.makeText(this, "Order cancelled. Items added to cart.", Toast.LENGTH_LONG).show();
                        navigateToCart(order);
                    } else {
                        Toast.makeText(this, "Failed to cancel order", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "Items added to cart. Original order remains active.", Toast.LENGTH_LONG).show();
                navigateToCart(order);
            }
        });
    }
    
    private void navigateToCart(Order order) {
        Intent intent = new Intent(this, CartActivity.class);
        intent.putExtra("storeId", order.getStoreId());
        intent.putExtra("storeName", order.getStoreName());
        startActivity(intent);
    }
    
    // Keep for backward compatibility
    private void editOrder(Order order) {
        addOrderItemsToCart(order, true);
    }
    
    private void cancelOrder(Order order) {
        firebaseService.cancelOrder(order.getId(), success -> {
            if (success) {
                Toast.makeText(this, "Order cancelled successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to cancel order", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ordersListener != null) {
            ordersListener.remove();
        }
        if (ordersListenerAlt != null) {
            ordersListenerAlt.remove();
        }
    }
}



