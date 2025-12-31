package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.CartItem;
import com.example.jpgrabandgofooddeliveryapp.data.Order;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OrderManagementActivity extends AppCompatActivity implements StoreOrdersAdapter.OnOrderActionListener {
    private RecyclerView ordersRecyclerView;
    private StoreOrdersAdapter adapter;
    private List<Order> allOrders = new ArrayList<>();
    private List<Order> filteredOrders = new ArrayList<>();
    private FirebaseService firebaseService;
    private String storeId;
    private ListenerRegistration ordersListener;
    
    // Filter Views
    private LinearLayout filterTabsContainer;
    private EditText searchOrders;
    private LinearLayout emptyState;
    private TextView emptyStateText;
    
    // Stats
    private TextView pendingCount, preparingCount, readyCount, completedCount;
    
    // Current filter
    private String currentFilter = "all";
    private boolean sortNewestFirst = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_management);

        // Ensure no action bar is shown
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        firebaseService = new FirebaseService(this);
        storeId = getIntent().getStringExtra("storeId");
        if (storeId == null) {
            // Get storeName from store session and convert to key format
            SharedPreferences prefs = getSharedPreferences("store_session", MODE_PRIVATE);
            String storeName = prefs.getString("storeName", "");
            // Convert store name to key format (e.g., "Aling Nena Store" -> "aling_nena_store")
            storeId = storeName.toLowerCase().replace("'", "").replace(" ", "_");
        }
        
        initViews();
        setupToolbar();
        setupFilterTabs();
        setupSearch();
        setupSort();

        if (storeId != null) {
            loadOrders();
        }
    }
    
    private void initViews() {
        ordersRecyclerView = findViewById(R.id.ordersRecyclerView);
        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StoreOrdersAdapter(filteredOrders, this);
        ordersRecyclerView.setAdapter(adapter);
        
        filterTabsContainer = findViewById(R.id.filterTabsContainer);
        searchOrders = findViewById(R.id.searchOrders);
        emptyState = findViewById(R.id.emptyState);
        emptyStateText = findViewById(R.id.emptyStateText);
        
        pendingCount = findViewById(R.id.pendingCount);
        preparingCount = findViewById(R.id.preparingCount);
        readyCount = findViewById(R.id.readyCount);
        completedCount = findViewById(R.id.completedCount);
    }
    
    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void setupFilterTabs() {
        String[] filters = {"All", "Pending", "Preparing", "Ready", "Completed", "Cancelled"};
        String[] filterCodes = {"all", "pending", "preparing", "ready", "delivered", "cancelled"};
        
        filterTabsContainer.removeAllViews();
        
        for (int i = 0; i < filters.length; i++) {
            final String filterCode = filterCodes[i];
            TextView tab = createFilterTab(filters[i], filterCode.equals(currentFilter));
            
            tab.setOnClickListener(v -> {
                currentFilter = filterCode;
                setupFilterTabs();
                applyFilters();
            });
            
            filterTabsContainer.addView(tab);
        }
    }
    
    private TextView createFilterTab(String text, boolean isSelected) {
        TextView tab = new TextView(this);
        tab.setText(text);
        tab.setTextSize(11);
        tab.setPadding(20, 10, 20, 10);
        
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 6, 0);
        tab.setLayoutParams(params);
        
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(50);
        
        if (isSelected) {
            bg.setColor(Color.parseColor("#1E40AF"));
            tab.setTextColor(Color.WHITE);
        } else {
            bg.setColor(Color.parseColor("#F1F5F9"));
            tab.setTextColor(Color.parseColor("#64748B"));
        }
        
        tab.setBackground(bg);
        return tab;
    }
    
    private void setupSearch() {
        searchOrders.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
    
    private void setupSort() {
        ImageButton sortButton = findViewById(R.id.sortButton);
        sortButton.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, v);
            popup.getMenu().add(0, 1, 0, "Newest First");
            popup.getMenu().add(0, 2, 0, "Oldest First");
            popup.getMenu().add(0, 3, 0, "Highest Amount");
            popup.getMenu().add(0, 4, 0, "Lowest Amount");
            
            popup.setOnMenuItemClickListener(item -> {
                switch (item.getItemId()) {
                    case 1:
                        sortNewestFirst = true;
                        sortByDate();
                        break;
                    case 2:
                        sortNewestFirst = false;
                        sortByDate();
                        break;
                    case 3:
                        sortByAmount(true);
                        break;
                    case 4:
                        sortByAmount(false);
                        break;
                }
                adapter.notifyDataSetChanged();
                return true;
            });
            
            popup.show();
        });
    }
    
    private void sortByDate() {
        Collections.sort(filteredOrders, (o1, o2) -> {
            long t1 = o1.getTimestamp();
            long t2 = o2.getTimestamp();
            return sortNewestFirst ? Long.compare(t2, t1) : Long.compare(t1, t2);
        });
    }
    
    private void sortByAmount(boolean highestFirst) {
        Collections.sort(filteredOrders, (o1, o2) -> {
            double a1 = o1.getTotalAmount();
            double a2 = o2.getTotalAmount();
            return highestFirst ? Double.compare(a2, a1) : Double.compare(a1, a2);
        });
    }

    private void loadOrders() {
        if (storeId == null) return;

        ordersListener = firebaseService.listenToStoreOrders(storeId, (snapshot, e) -> {
            // Check if activity is still valid
            if (isFinishing() || isDestroyed()) return;
            
            if (e != null) {
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(OrderManagementActivity.this, "Error loading orders", Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }
            
            try {
                // Create new list first
                final List<Order> newOrders = new ArrayList<>();
                for (DocumentSnapshot doc : snapshot.getDocuments()) {
                    Order order = parseOrderFromDocument(doc);
                    if (order != null) {
                        newOrders.add(order);
                    }
                }
                
                // Update EVERYTHING atomically on main thread in single call
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    
                    // Update data
                    allOrders.clear();
                    allOrders.addAll(newOrders);
                    
                    // Update UI
                    updateStats();
                    applyFilters();
                });
            } catch (Exception ex) {
                android.util.Log.e("OrderManagement", "Error processing orders: " + ex.getMessage());
            }
        });
    }
    
    private void updateStats() {
        int pending = 0, preparing = 0, ready = 0, completed = 0;
        
        for (Order order : allOrders) {
            String status = order.getStatus();
            if (status == null) status = "pending";
            
            switch (status.toLowerCase()) {
                case "pending":
                    pending++;
                    break;
                case "preparing":
                    preparing++;
                    break;
                case "ready":
                case "out_for_delivery":
                    ready++;
                    break;
                case "delivered":
                case "completed":
                    completed++;
                    break;
            }
        }
        
        pendingCount.setText(String.valueOf(pending));
        preparingCount.setText(String.valueOf(preparing));
        readyCount.setText(String.valueOf(ready));
        completedCount.setText(String.valueOf(completed));
    }
    
    private void applyFilters() {
        if (isFinishing() || isDestroyed()) return;
        
        try {
            String searchQuery = searchOrders.getText().toString().toLowerCase().trim();
            
            filteredOrders.clear();
            
            for (Order order : allOrders) {
                // Status filter
                if (!currentFilter.equals("all")) {
                    String status = order.getStatus();
                    if (status == null) status = "pending";
                    
                    // Handle "completed" which maps to "delivered"
                    if (currentFilter.equals("delivered")) {
                        if (!status.equalsIgnoreCase("delivered") && !status.equalsIgnoreCase("completed")) {
                            continue;
                        }
                    } else if (!status.equalsIgnoreCase(currentFilter)) {
                        continue;
                    }
                }
                
                // Search filter
                if (!searchQuery.isEmpty()) {
                    String name = order.getStudentName();
                    String orderId = order.getId();
                    
                    boolean matchesSearch = false;
                    if (name != null && name.toLowerCase().contains(searchQuery)) {
                        matchesSearch = true;
                    }
                    if (orderId != null && orderId.toLowerCase().contains(searchQuery)) {
                        matchesSearch = true;
                    }
                    
                    if (!matchesSearch) {
                        continue;
                    }
                }
                
                filteredOrders.add(order);
            }
            
            // Sort
            sortByDate();
            
            // Update UI safely
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
            
            if (filteredOrders.isEmpty()) {
            ordersRecyclerView.setVisibility(View.GONE);
            emptyState.setVisibility(View.VISIBLE);
            
            if (!searchQuery.isEmpty()) {
                emptyStateText.setText("No orders matching \"" + searchQuery + "\"");
            } else if (!currentFilter.equals("all")) {
                emptyStateText.setText("No " + currentFilter + " orders");
            } else {
                emptyStateText.setText("No orders yet");
            }
        } else {
            ordersRecyclerView.setVisibility(View.VISIBLE);
            emptyState.setVisibility(View.GONE);
        }
        } catch (Exception e) {
            android.util.Log.e("OrderManagement", "Error applying filters: " + e.getMessage());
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
            
            // Parse order items
            List<Object> itemsList = (List<Object>) doc.get("items");
            if (itemsList != null) {
                List<CartItem> items = new ArrayList<>();
                for (Object itemObj : itemsList) {
                    if (itemObj instanceof Map) {
                        Map<String, Object> itemMap = (Map<String, Object>) itemObj;
                        CartItem item = new CartItem(
                            (String) itemMap.get("menuItemId"),
                            (String) itemMap.get("menuItemName"),
                            itemMap.get("price") != null ? ((Number) itemMap.get("price")).doubleValue() : 0,
                            itemMap.get("quantity") != null ? ((Number) itemMap.get("quantity")).intValue() : 1,
                            (String) itemMap.get("imageUrl")
                        );
                        items.add(item);
                    }
                }
                order.setItems(items);
            }
            
            return order;
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void onUpdateStatus(String orderId, String newStatus) {
        // First get the order to get student info
        firebaseService.getOrder(orderId, orderTask -> {
            if (orderTask.isSuccessful() && orderTask.getResult() != null) {
                DocumentSnapshot orderDoc = orderTask.getResult();
                String studentId = orderDoc.getString("studentId");
                String storeName = orderDoc.getString("storeName");

                // Update the status
                firebaseService.updateOrderStatus(orderId, newStatus, updateTask -> {
                    if (updateTask.isSuccessful()) {
                        Toast.makeText(this, "Order status updated", Toast.LENGTH_SHORT).show();
                        
                        // Send notification to student
                        if (studentId != null) {
                            sendOrderStatusNotification(studentId, storeName, orderId, newStatus);
                        }
                    } else {
                        Toast.makeText(this, "Failed to update order status", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                Toast.makeText(this, "Failed to get order details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void sendOrderStatusNotification(String studentId, String storeName, String orderId, String newStatus) {
        firebaseService.getUserFCMToken(studentId, "student", task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                DocumentSnapshot doc = task.getResult();
                String token = doc.getString("fcmToken");
                if (token != null && !token.isEmpty()) {
                    String title;
                    String message;
                    String notificationType;
                    
                    switch (newStatus) {
                        case "preparing":
                            title = "🍳 Order Being Prepared!";
                            message = storeName + " is now preparing your order. It won't be long!";
                            notificationType = "order_preparing";
                            break;
                        case "ready":
                            title = "✅ Order Ready!";
                            message = "Your order from " + storeName + " is ready for pickup/delivery!";
                            notificationType = "order_ready";
                            break;
                        case "out_for_delivery":
                            title = "🚚 Order On The Way!";
                            message = "Your order from " + storeName + " is out for delivery. Get ready!";
                            notificationType = "order_out_for_delivery";
                            break;
                        case "delivered":
                            title = "🎉 Order Delivered!";
                            message = "Your order from " + storeName + " has been delivered. Enjoy your meal!";
                            notificationType = "order_delivered";
                            break;
                        case "cancelled":
                            title = "❌ Order Cancelled";
                            message = "Your order from " + storeName + " has been cancelled.";
                            notificationType = "order_cancelled";
                            break;
                        default:
                            title = "Order Update";
                            message = "Your order from " + storeName + " has been updated.";
                            notificationType = "order_update";
                    }
                    
                    Map<String, String> data = new HashMap<>();
                    data.put("type", notificationType);
                    data.put("storeName", storeName);
                    data.put("orderId", orderId);
                    data.put("status", newStatus);
                    
                    firebaseService.sendFCMNotification(token, title, message, data);
                }
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (ordersListener != null) {
            ordersListener.remove();
        }
    }
    
    @Override
    public void onViewDetails(Order order) {
        // Open full-screen order tracking activity
        Intent intent = new Intent(this, StoreOrderTrackingActivity.class);
        intent.putExtra("orderId", order.getId());
        startActivity(intent);
    }
    
    @Override
    public void onCancelOrder(Order order) {
        showCancelOrderDialog(order);
    }
    
    private void showOrderDetailsDialog(Order order) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        
        // Create custom layout
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(dp(24), dp(20), dp(24), dp(16));
        dialogLayout.setBackgroundColor(Color.WHITE);
        
        // Order ID Header
        TextView orderIdText = new TextView(this);
        String orderId = order.getId();
        if (orderId != null && orderId.length() > 8) {
            orderId = orderId.substring(0, 8).toUpperCase();
        }
        orderIdText.setText("Order #" + orderId);
        orderIdText.setTextSize(20);
        orderIdText.setTextColor(Color.parseColor("#1E293B"));
        orderIdText.setTypeface(null, android.graphics.Typeface.BOLD);
        dialogLayout.addView(orderIdText);
        
        // Status Badge
        TextView statusBadge = new TextView(this);
        statusBadge.setText(order.getFormattedStatus());
        statusBadge.setTextSize(12);
        statusBadge.setPadding(dp(12), dp(6), dp(12), dp(6));
        
        GradientDrawable statusBg = new GradientDrawable();
        statusBg.setCornerRadius(dp(16));
        int[] statusColors = getStatusColors(order.getStatus());
        statusBg.setColor(statusColors[0]);
        statusBadge.setTextColor(statusColors[1]);
        statusBadge.setBackground(statusBg);
        
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        badgeParams.setMargins(0, dp(8), 0, dp(16));
        statusBadge.setLayoutParams(badgeParams);
        dialogLayout.addView(statusBadge);
        
        // Divider
        View divider1 = new View(this);
        divider1.setBackgroundColor(Color.parseColor("#E2E8F0"));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        dividerParams.setMargins(0, 0, 0, dp(16));
        divider1.setLayoutParams(dividerParams);
        dialogLayout.addView(divider1);
        
        // Customer Info Section
        addSectionHeader(dialogLayout, "👤 Customer Information");
        addDetailRow(dialogLayout, "Name", order.getStudentName() != null ? order.getStudentName() : "N/A");
        addDetailRow(dialogLayout, "Location", order.getDeliveryLocation() != null ? order.getDeliveryLocation() : "No location specified");
        
        // Order Time
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy • h:mm a", Locale.getDefault());
        addDetailRow(dialogLayout, "Order Time", sdf.format(new Date(order.getTimestamp())));
        
        // Divider
        View divider2 = new View(this);
        divider2.setBackgroundColor(Color.parseColor("#E2E8F0"));
        LinearLayout.LayoutParams divider2Params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        divider2Params.setMargins(0, dp(12), 0, dp(16));
        divider2.setLayoutParams(divider2Params);
        dialogLayout.addView(divider2);
        
        // Order Items Section
        addSectionHeader(dialogLayout, "📦 Order Items");
        
        // Get items from Firebase since Order object might not have items loaded
        firebaseService.getOrder(order.getId(), task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                DocumentSnapshot doc = task.getResult();
                List<Map<String, Object>> items = (List<Map<String, Object>>) doc.get("items");
                
                if (items != null && !items.isEmpty()) {
                    for (Map<String, Object> item : items) {
                        String itemName = (String) item.get("menuItemName");
                        Long quantity = (Long) item.get("quantity");
                        Double price = item.get("price") != null ? ((Number) item.get("price")).doubleValue() : 0;
                        
                        if (itemName != null) {
                            addItemRow(dialogLayout, itemName, quantity != null ? quantity.intValue() : 1, price);
                        }
                    }
                } else {
                    TextView noItems = new TextView(this);
                    noItems.setText("No items found");
                    noItems.setTextColor(Color.parseColor("#64748B"));
                    dialogLayout.addView(noItems);
                }
            }
        });
        
        // Add placeholder text (will be replaced when Firebase loads)
        String itemsPreview = order.getOrderItemsText();
        if (itemsPreview != null && !itemsPreview.isEmpty()) {
            TextView itemsText = new TextView(this);
            itemsText.setText(itemsPreview);
            itemsText.setTextColor(Color.parseColor("#475569"));
            itemsText.setTextSize(14);
            itemsText.setLineSpacing(dp(4), 1);
            LinearLayout.LayoutParams itemsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            itemsParams.setMargins(0, dp(8), 0, 0);
            itemsText.setLayoutParams(itemsParams);
            dialogLayout.addView(itemsText);
        }
        
        // Notes Section (if any)
        if (order.getNotes() != null && !order.getNotes().isEmpty()) {
            View divider3 = new View(this);
            divider3.setBackgroundColor(Color.parseColor("#E2E8F0"));
            LinearLayout.LayoutParams divider3Params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
            divider3Params.setMargins(0, dp(12), 0, dp(16));
            divider3.setLayoutParams(divider3Params);
            dialogLayout.addView(divider3);
            
            addSectionHeader(dialogLayout, "📝 Notes");
            TextView notesText = new TextView(this);
            notesText.setText(order.getNotes());
            notesText.setTextColor(Color.parseColor("#475569"));
            notesText.setTextSize(14);
            notesText.setPadding(0, dp(8), 0, 0);
            dialogLayout.addView(notesText);
        }
        
        // Total Section
        View divider4 = new View(this);
        divider4.setBackgroundColor(Color.parseColor("#E2E8F0"));
        LinearLayout.LayoutParams divider4Params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        divider4Params.setMargins(0, dp(16), 0, dp(12));
        divider4.setLayoutParams(divider4Params);
        dialogLayout.addView(divider4);
        
        LinearLayout totalRow = new LinearLayout(this);
        totalRow.setOrientation(LinearLayout.HORIZONTAL);
        totalRow.setGravity(Gravity.CENTER_VERTICAL);
        
        TextView totalLabel = new TextView(this);
        totalLabel.setText("Total Amount");
        totalLabel.setTextSize(16);
        totalLabel.setTextColor(Color.parseColor("#1E293B"));
        totalLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        totalLabel.setLayoutParams(labelParams);
        totalRow.addView(totalLabel);
        
        TextView totalValue = new TextView(this);
        totalValue.setText(String.format("₱%.2f", order.getTotalAmount()));
        totalValue.setTextSize(20);
        totalValue.setTextColor(Color.parseColor("#1E40AF"));
        totalValue.setTypeface(null, android.graphics.Typeface.BOLD);
        totalRow.addView(totalValue);
        
        dialogLayout.addView(totalRow);
        
        // Wrap in ScrollView
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(dialogLayout);
        
        builder.setView(scrollView);
        builder.setPositiveButton("Close", null);
        
        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.white);
        dialog.show();
    }
    
    private void addSectionHeader(LinearLayout parent, String title) {
        TextView header = new TextView(this);
        header.setText(title);
        header.setTextSize(14);
        header.setTextColor(Color.parseColor("#64748B"));
        header.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, dp(8));
        header.setLayoutParams(params);
        parent.addView(header);
    }
    
    private void addDetailRow(LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(4), 0, dp(4));
        
        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextSize(14);
        labelView.setTextColor(Color.parseColor("#64748B"));
        labelView.setLayoutParams(new LinearLayout.LayoutParams(dp(100), LinearLayout.LayoutParams.WRAP_CONTENT));
        row.addView(labelView);
        
        TextView valueView = new TextView(this);
        valueView.setText(value);
        valueView.setTextSize(14);
        valueView.setTextColor(Color.parseColor("#1E293B"));
        valueView.setLayoutParams(new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(valueView);
        
        parent.addView(row);
    }
    
    private void addItemRow(LinearLayout parent, String name, int quantity, double price) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, dp(6), 0, dp(6));
        row.setGravity(Gravity.CENTER_VERTICAL);
        
        TextView qtyView = new TextView(this);
        qtyView.setText(quantity + "x");
        qtyView.setTextSize(14);
        qtyView.setTextColor(Color.parseColor("#1E40AF"));
        qtyView.setTypeface(null, android.graphics.Typeface.BOLD);
        qtyView.setLayoutParams(new LinearLayout.LayoutParams(dp(32), LinearLayout.LayoutParams.WRAP_CONTENT));
        row.addView(qtyView);
        
        TextView nameView = new TextView(this);
        nameView.setText(name);
        nameView.setTextSize(14);
        nameView.setTextColor(Color.parseColor("#1E293B"));
        nameView.setLayoutParams(new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(nameView);
        
        TextView priceView = new TextView(this);
        priceView.setText(String.format("₱%.2f", price * quantity));
        priceView.setTextSize(14);
        priceView.setTextColor(Color.parseColor("#64748B"));
        row.addView(priceView);
        
        parent.addView(row);
    }
    
    private int[] getStatusColors(String status) {
        if (status == null) return new int[]{Color.parseColor("#F1F5F9"), Color.parseColor("#64748B")};
        
        switch (status) {
            case "pending":
                return new int[]{Color.parseColor("#FEF3C7"), Color.parseColor("#D97706")};
            case "preparing":
                return new int[]{Color.parseColor("#DBEAFE"), Color.parseColor("#1D4ED8")};
            case "ready":
                return new int[]{Color.parseColor("#F3E8FF"), Color.parseColor("#7C3AED")};
            case "out_for_delivery":
                return new int[]{Color.parseColor("#ECFEFF"), Color.parseColor("#0891B2")};
            case "delivered":
                return new int[]{Color.parseColor("#D1FAE5"), Color.parseColor("#059669")};
            case "cancelled":
                return new int[]{Color.parseColor("#FEE2E2"), Color.parseColor("#DC2626")};
            default:
                return new int[]{Color.parseColor("#F1F5F9"), Color.parseColor("#64748B")};
        }
    }
    
    private void showCancelOrderDialog(Order order) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        
        // Create custom layout
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(dp(24), dp(20), dp(24), dp(16));
        
        // Title
        TextView titleText = new TextView(this);
        titleText.setText("Cancel Order");
        titleText.setTextSize(20);
        titleText.setTextColor(Color.parseColor("#DC2626"));
        titleText.setTypeface(null, android.graphics.Typeface.BOLD);
        dialogLayout.addView(titleText);
        
        // Subtitle
        TextView subtitleText = new TextView(this);
        String orderId = order.getId();
        if (orderId != null && orderId.length() > 8) {
            orderId = orderId.substring(0, 8).toUpperCase();
        }
        subtitleText.setText("Order #" + orderId + " • " + order.getStudentName());
        subtitleText.setTextSize(14);
        subtitleText.setTextColor(Color.parseColor("#64748B"));
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        subtitleParams.setMargins(0, dp(4), 0, dp(16));
        subtitleText.setLayoutParams(subtitleParams);
        dialogLayout.addView(subtitleText);
        
        // Warning message
        TextView warningText = new TextView(this);
        warningText.setText("⚠️ This action cannot be undone. The student will be notified about the cancellation.");
        warningText.setTextSize(13);
        warningText.setTextColor(Color.parseColor("#D97706"));
        warningText.setBackgroundColor(Color.parseColor("#FEF3C7"));
        warningText.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams warningParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        warningParams.setMargins(0, 0, 0, dp(16));
        warningText.setLayoutParams(warningParams);
        dialogLayout.addView(warningText);
        
        // Reason label
        TextView reasonLabel = new TextView(this);
        reasonLabel.setText("Reason for cancellation *");
        reasonLabel.setTextSize(14);
        reasonLabel.setTextColor(Color.parseColor("#1E293B"));
        reasonLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams reasonLabelParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        reasonLabelParams.setMargins(0, 0, 0, dp(8));
        reasonLabel.setLayoutParams(reasonLabelParams);
        dialogLayout.addView(reasonLabel);
        
        // Reason options
        String[] reasons = {
            "Out of stock",
            "Store is closing",
            "Unable to prepare order",
            "Customer request",
            "Other reason"
        };
        
        final int[] selectedReason = {-1};
        LinearLayout reasonsContainer = new LinearLayout(this);
        reasonsContainer.setOrientation(LinearLayout.VERTICAL);
        
        for (int i = 0; i < reasons.length; i++) {
            final int index = i;
            MaterialCardView reasonCard = new MaterialCardView(this);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, 0, dp(8));
            reasonCard.setLayoutParams(cardParams);
            reasonCard.setRadius(dp(8));
            reasonCard.setCardElevation(0);
            reasonCard.setStrokeWidth(dp(1));
            reasonCard.setStrokeColor(Color.parseColor("#E2E8F0"));
            reasonCard.setCardBackgroundColor(Color.WHITE);
            
            TextView reasonText = new TextView(this);
            reasonText.setText(reasons[i]);
            reasonText.setTextSize(14);
            reasonText.setTextColor(Color.parseColor("#1E293B"));
            reasonText.setPadding(dp(16), dp(14), dp(16), dp(14));
            reasonCard.addView(reasonText);
            
            reasonCard.setOnClickListener(v -> {
                selectedReason[0] = index;
                // Update UI
                for (int j = 0; j < reasonsContainer.getChildCount(); j++) {
                    MaterialCardView card = (MaterialCardView) reasonsContainer.getChildAt(j);
                    if (j == index) {
                        card.setStrokeColor(Color.parseColor("#DC2626"));
                        card.setStrokeWidth(dp(2));
                        card.setCardBackgroundColor(Color.parseColor("#FEF2F2"));
                    } else {
                        card.setStrokeColor(Color.parseColor("#E2E8F0"));
                        card.setStrokeWidth(dp(1));
                        card.setCardBackgroundColor(Color.WHITE);
                    }
                }
            });
            
            reasonsContainer.addView(reasonCard);
        }
        
        dialogLayout.addView(reasonsContainer);
        
        // Custom reason input (shown when "Other reason" is selected)
        TextInputLayout customReasonLayout = new TextInputLayout(this);
        customReasonLayout.setHint("Specify reason");
        customReasonLayout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        customReasonLayout.setBoxCornerRadii(dp(8), dp(8), dp(8), dp(8));
        LinearLayout.LayoutParams customParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        customParams.setMargins(0, dp(8), 0, 0);
        customReasonLayout.setLayoutParams(customParams);
        customReasonLayout.setVisibility(View.GONE);
        
        TextInputEditText customReasonInput = new TextInputEditText(customReasonLayout.getContext());
        customReasonInput.setTextSize(14);
        customReasonLayout.addView(customReasonInput);
        dialogLayout.addView(customReasonLayout);
        
        builder.setView(dialogLayout);
        builder.setNegativeButton("Keep Order", null);
        builder.setPositiveButton("Cancel Order", null);
        
        AlertDialog dialog = builder.create();
        dialog.show();
        
        // Override positive button to validate
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(Color.parseColor("#DC2626"));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            if (selectedReason[0] == -1) {
                Toast.makeText(this, "Please select a reason for cancellation", Toast.LENGTH_SHORT).show();
                return;
            }
            
            String reason;
            if (selectedReason[0] == 4) { // Other reason
                String customReason = customReasonInput.getText() != null ? 
                    customReasonInput.getText().toString().trim() : "";
                if (customReason.isEmpty()) {
                    customReasonLayout.setVisibility(View.VISIBLE);
                    Toast.makeText(this, "Please specify the reason", Toast.LENGTH_SHORT).show();
                    return;
                }
                reason = customReason;
            } else {
                reason = reasons[selectedReason[0]];
            }
            
            // Cancel the order
            cancelOrder(order, reason);
            dialog.dismiss();
        });
        
        // Show custom input when "Other reason" is selected
        for (int i = 0; i < reasonsContainer.getChildCount(); i++) {
            final int index = i;
            reasonsContainer.getChildAt(i).setOnClickListener(v -> {
                selectedReason[0] = index;
                // Update UI
                for (int j = 0; j < reasonsContainer.getChildCount(); j++) {
                    MaterialCardView card = (MaterialCardView) reasonsContainer.getChildAt(j);
                    if (j == index) {
                        card.setStrokeColor(Color.parseColor("#DC2626"));
                        card.setStrokeWidth(dp(2));
                        card.setCardBackgroundColor(Color.parseColor("#FEF2F2"));
                    } else {
                        card.setStrokeColor(Color.parseColor("#E2E8F0"));
                        card.setStrokeWidth(dp(1));
                        card.setCardBackgroundColor(Color.WHITE);
                    }
                }
                
                // Show/hide custom input
                if (index == 4) {
                    customReasonLayout.setVisibility(View.VISIBLE);
                } else {
                    customReasonLayout.setVisibility(View.GONE);
                }
            });
        }
    }
    
    private void cancelOrder(Order order, String reason) {
        String orderId = order.getId();
        String studentId = order.getStudentId();
        String storeName = order.getStoreName();
        
        // Update order status to cancelled and add cancellation reason
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "cancelled");
        updates.put("cancellationReason", reason);
        updates.put("cancelledAt", System.currentTimeMillis());
        updates.put("cancelledBy", "store");
        
        firebaseService.updateOrder(orderId, updates, task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Order cancelled", Toast.LENGTH_SHORT).show();
                
                // Send notification to student with reason
                if (studentId != null) {
                    sendCancellationNotification(studentId, storeName, orderId, reason);
                }
            } else {
                Toast.makeText(this, "Failed to cancel order", Toast.LENGTH_SHORT).show();
            }
        });
    }
    
    private void sendCancellationNotification(String studentId, String storeName, String orderId, String reason) {
        firebaseService.getUserFCMToken(studentId, "student", task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                DocumentSnapshot doc = task.getResult();
                String token = doc.getString("fcmToken");
                if (token != null && !token.isEmpty()) {
                    String title = "❌ Order Cancelled";
                    String message = "Your order from " + storeName + " has been cancelled.\nReason: " + reason;
                    
                    Map<String, String> data = new HashMap<>();
                    data.put("type", "order_cancelled");
                    data.put("storeName", storeName);
                    data.put("orderId", orderId);
                    data.put("status", "cancelled");
                    data.put("reason", reason);
                    
                    firebaseService.sendFCMNotification(token, title, message, data);
                }
            }
        });
    }
    
    private int dp(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}



