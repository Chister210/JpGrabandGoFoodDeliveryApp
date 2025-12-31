package com.example.jpgrabandgofooddeliveryapp.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.Order;
import com.example.jpgrabandgofooddeliveryapp.ui.cafeteria.OrderManagementActivity;
import com.example.jpgrabandgofooddeliveryapp.ui.student.OrderTrackingActivity;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import android.os.Handler;
import android.os.Looper;

public class NotificationPopupActivity extends AppCompatActivity {
    
    private static final String PREFS_READ_NOTIFICATIONS = "read_notifications";
    private static final String PREFS_CLEARED_NOTIFICATIONS = "cleared_notifications";
    
    private FirebaseFirestore db;
    private String userType; // "student" or "store"
    private String userId;
    private int storeId = -1;
    private String storeIdKey; // Store ID in key format (e.g., "aling_nena_store")
    
    // For tracking read/cleared status
    private Set<String> readNotifications = new HashSet<>();
    private Set<String> clearedNotifications = new HashSet<>();
    private LinearLayout contentLayoutRef;
    private BottomSheetDialog bottomSheetRef;
    private Handler timeoutHandler = new Handler(Looper.getMainLooper());
    private boolean bottomSheetShown = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        db = FirebaseFirestore.getInstance();
        
        // Set a semi-transparent content view as fallback
        View backgroundView = new View(this);
        backgroundView.setBackgroundColor(Color.parseColor("#80000000")); // Semi-transparent black
        backgroundView.setOnClickListener(v -> finish()); // Tap outside to dismiss
        setContentView(backgroundView);
        
        // Handle back press
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (bottomSheetRef != null && bottomSheetRef.isShowing()) {
                    bottomSheetRef.dismiss();
                } else {
                    finish();
                }
            }
        });
        
        // Get notification data from intent
        String title = getIntent().getStringExtra("title");
        
        // Determine user type based on title
        if (title != null && title.contains("Store")) {
            userType = "store";
            loadStoreData();
        } else {
            userType = "student";
            loadStudentData();
        }
        
        // Show notification list
        showNotificationList();
    }
    
    private void loadStoreData() {
        SharedPreferences prefs = getSharedPreferences("store_session", MODE_PRIVATE);
        storeId = prefs.getInt("storeId", -1);
        String storeName = prefs.getString("storeName", "");
        // Convert store name to key format (e.g., "Aling Nena Store" -> "aling_nena_store")
        storeIdKey = storeName.toLowerCase().replace("'", "").replace(" ", "_");
    }
    
    private void loadStudentData() {
        // PRIORITIZE Firebase Auth UID (matches how orders are placed in CartActivity)
        if (com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() != null) {
            userId = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
            android.util.Log.d("NotificationPopup", "Using Firebase Auth UID: " + userId);
            return;
        }
        // Fallback to SharedPreferences - check multiple possible keys
        SharedPreferences prefs = getSharedPreferences("student_session", MODE_PRIVATE);
        userId = prefs.getString("userId", null);
        if (userId == null) {
            userId = prefs.getString("studentId", null);
        }
        if (userId == null) {
            SharedPreferences userPrefs = getSharedPreferences("user_session", MODE_PRIVATE);
            userId = userPrefs.getString("userId", null);
        }
        if (userId == null) {
            SharedPreferences userPrefs = getSharedPreferences("user_session", MODE_PRIVATE);
            userId = userPrefs.getString("studentId", null);
        }
        android.util.Log.d("NotificationPopup", "Using SharedPreferences userId: " + userId);
    }
    
    private void loadReadNotifications() {
        String key = userType + "_" + (userType.equals("store") ? storeId : userId);
        SharedPreferences prefs = getSharedPreferences(PREFS_READ_NOTIFICATIONS, MODE_PRIVATE);
        Set<String> saved = prefs.getStringSet(key, new HashSet<>());
        readNotifications = new HashSet<>(saved);
        
        SharedPreferences clearedPrefs = getSharedPreferences(PREFS_CLEARED_NOTIFICATIONS, MODE_PRIVATE);
        Set<String> clearedSaved = clearedPrefs.getStringSet(key, new HashSet<>());
        clearedNotifications = new HashSet<>(clearedSaved);
    }
    
    private void saveReadNotifications() {
        String key = userType + "_" + (userType.equals("store") ? storeId : userId);
        SharedPreferences prefs = getSharedPreferences(PREFS_READ_NOTIFICATIONS, MODE_PRIVATE);
        prefs.edit().putStringSet(key, readNotifications).apply();
    }
    
    private void saveClearedNotifications() {
        String key = userType + "_" + (userType.equals("store") ? storeId : userId);
        SharedPreferences prefs = getSharedPreferences(PREFS_CLEARED_NOTIFICATIONS, MODE_PRIVATE);
        prefs.edit().putStringSet(key, clearedNotifications).apply();
    }
    
    private void markAsRead(String orderId) {
        readNotifications.add(orderId);
        saveReadNotifications();
    }
    
    private void markAllAsRead(List<String> orderIds) {
        readNotifications.addAll(orderIds);
        saveReadNotifications();
        Toast.makeText(this, "All notifications marked as read", Toast.LENGTH_SHORT).show();
        refreshNotifications();
    }
    
    private void clearAllNotifications(List<String> orderIds) {
        clearedNotifications.addAll(orderIds);
        saveClearedNotifications();
        Toast.makeText(this, "All notifications cleared", Toast.LENGTH_SHORT).show();
        refreshNotifications();
    }
    
    private boolean isRead(String orderId) {
        return readNotifications.contains(orderId);
    }
    
    private boolean isCleared(String orderId) {
        return clearedNotifications.contains(orderId);
    }
    
    private void refreshNotifications() {
        if (contentLayoutRef != null) {
            contentLayoutRef.removeAllViews();
            TextView loadingText = new TextView(this);
            loadingText.setText("Loading notifications...");
            loadingText.setTextColor(Color.parseColor("#64748B"));
            loadingText.setGravity(Gravity.CENTER);
            loadingText.setPadding(0, dp(40), 0, dp(40));
            contentLayoutRef.addView(loadingText);
            
            if ("store".equals(userType) && storeId != -1) {
                loadStoreNotifications(contentLayoutRef, loadingText);
            } else if ("student".equals(userType) && userId != null) {
                loadStudentNotifications(contentLayoutRef, loadingText);
            }
        }
    }
    
    private void showNotificationList() {
        try {
            // Set timeout to finish activity if bottom sheet doesn't show within 5 seconds
            timeoutHandler.postDelayed(() -> {
                if (!isFinishing() && !bottomSheetShown) {
                    android.util.Log.w("NotificationPopup", "Timeout - BottomSheet didn't show, finishing");
                    finish();
                }
            }, 5000);
            
            // Load read/cleared status
            loadReadNotifications();
            
            BottomSheetDialog bottomSheet = new BottomSheetDialog(this, R.style.BottomSheetDialogTheme);
            bottomSheetRef = bottomSheet;
            
            // Create main layout
            LinearLayout mainLayout = new LinearLayout(this);
            mainLayout.setOrientation(LinearLayout.VERTICAL);
            mainLayout.setBackgroundColor(Color.WHITE);
            mainLayout.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        
        // Header
        LinearLayout headerLayout = new LinearLayout(this);
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setGravity(Gravity.CENTER_VERTICAL);
        headerLayout.setPadding(dp(20), dp(20), dp(20), dp(16));
        
        // Drag handle indicator
        View dragHandle = new View(this);
        LinearLayout.LayoutParams handleParams = new LinearLayout.LayoutParams(dp(40), dp(4));
        handleParams.gravity = Gravity.CENTER_HORIZONTAL;
        handleParams.bottomMargin = dp(16);
        dragHandle.setLayoutParams(handleParams);
        GradientDrawable handleDrawable = new GradientDrawable();
        handleDrawable.setColor(Color.parseColor("#E2E8F0"));
        handleDrawable.setCornerRadius(dp(2));
        dragHandle.setBackground(handleDrawable);
        
        // Title
        TextView titleText = new TextView(this);
        titleText.setText("🔔 Notifications");
        titleText.setTextSize(20);
        titleText.setTextColor(Color.parseColor("#1E293B"));
        titleText.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleText.setLayoutParams(titleParams);
        headerLayout.addView(titleText);
        
        // Close button
        ImageView closeBtn = new ImageView(this);
        closeBtn.setImageResource(R.drawable.ic_close);
        closeBtn.setColorFilter(Color.parseColor("#64748B"));
        LinearLayout.LayoutParams closeParams = new LinearLayout.LayoutParams(dp(32), dp(32));
        closeBtn.setLayoutParams(closeParams);
        closeBtn.setPadding(dp(4), dp(4), dp(4), dp(4));
        closeBtn.setOnClickListener(v -> {
            bottomSheet.dismiss();
            finish();
        });
        headerLayout.addView(closeBtn);
        
        // Add drag handle to top
        LinearLayout topContainer = new LinearLayout(this);
        topContainer.setOrientation(LinearLayout.VERTICAL);
        topContainer.setGravity(Gravity.CENTER_HORIZONTAL);
        topContainer.setPadding(0, dp(12), 0, 0);
        topContainer.addView(dragHandle);
        mainLayout.addView(topContainer);
        
        mainLayout.addView(headerLayout);
        
        // Action buttons row
        LinearLayout actionButtonsLayout = new LinearLayout(this);
        actionButtonsLayout.setOrientation(LinearLayout.HORIZONTAL);
        actionButtonsLayout.setGravity(Gravity.CENTER_VERTICAL);
        actionButtonsLayout.setPadding(dp(20), 0, dp(20), dp(12));
        
        // Mark all as read button
        TextView markReadBtn = new TextView(this);
        markReadBtn.setText("✓ Mark all read");
        markReadBtn.setTextSize(12);
        markReadBtn.setTextColor(Color.parseColor("#3B82F6"));
        markReadBtn.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable markReadBg = new GradientDrawable();
        markReadBg.setColor(Color.parseColor("#EFF6FF"));
        markReadBg.setCornerRadius(dp(16));
        markReadBtn.setBackground(markReadBg);
        markReadBtn.setTag("markReadBtn");
        actionButtonsLayout.addView(markReadBtn);
        
        // Spacer
        View spacer = new View(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(dp(10), 1));
        actionButtonsLayout.addView(spacer);
        
        // Clear all button
        TextView clearAllBtn = new TextView(this);
        clearAllBtn.setText("🗑 Clear all");
        clearAllBtn.setTextSize(12);
        clearAllBtn.setTextColor(Color.parseColor("#EF4444"));
        clearAllBtn.setPadding(dp(12), dp(8), dp(12), dp(8));
        GradientDrawable clearAllBg = new GradientDrawable();
        clearAllBg.setColor(Color.parseColor("#FEF2F2"));
        clearAllBg.setCornerRadius(dp(16));
        clearAllBtn.setBackground(clearAllBg);
        clearAllBtn.setTag("clearAllBtn");
        actionButtonsLayout.addView(clearAllBtn);
        
        mainLayout.addView(actionButtonsLayout);
        
        // Divider
        View divider = new View(this);
        divider.setBackgroundColor(Color.parseColor("#E2E8F0"));
        divider.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
        mainLayout.addView(divider);
        
        // Scrollable content
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(400)));
        
        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(dp(16), dp(16), dp(16), dp(24));
        contentLayout.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        contentLayoutRef = contentLayout;
        
        // Loading text
        TextView loadingText = new TextView(this);
        loadingText.setText("Loading notifications...");
        loadingText.setTextColor(Color.parseColor("#64748B"));
        loadingText.setGravity(Gravity.CENTER);
        loadingText.setPadding(0, dp(40), 0, dp(40));
        contentLayout.addView(loadingText);
        
        scrollView.addView(contentLayout);
        mainLayout.addView(scrollView);
        
        bottomSheet.setContentView(mainLayout);
        bottomSheet.setOnDismissListener(d -> {
            timeoutHandler.removeCallbacksAndMessages(null);
            finish();
        });
        bottomSheet.show();
        bottomSheetShown = true;
        
        // Cancel timeout since bottom sheet is now showing
        timeoutHandler.removeCallbacksAndMessages(null);
        
        // Load notifications based on user type
        if ("store".equals(userType) && storeId != -1) {
            loadStoreNotifications(contentLayout, loadingText);
        } else if ("student".equals(userType) && userId != null) {
            loadStudentNotifications(contentLayout, loadingText);
        } else {
            // Show empty state and allow dismissal
            loadingText.setText("No notifications available");
            // Auto-dismiss after 2 seconds if no valid user
            timeoutHandler.postDelayed(() -> {
                if (!isFinishing() && bottomSheetRef != null) {
                    bottomSheetRef.dismiss();
                }
            }, 2000);
        }
        } catch (Exception e) {
            android.util.Log.e("NotificationPopup", "Error showing notifications", e);
            timeoutHandler.removeCallbacksAndMessages(null);
            Toast.makeText(this, "Unable to load notifications", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    
    private void loadStoreNotifications(LinearLayout contentLayout, TextView loadingText) {
        db.collection("orders")
            .whereEqualTo("storeId", storeIdKey)
            .limit(20)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                contentLayout.removeAllViews();
                
                if (querySnapshot.isEmpty()) {
                    showEmptyState(contentLayout, "No notifications yet", 
                        "New order updates will appear here");
                    setupActionButtons(new ArrayList<>());
                    return;
                }
                
                List<Order> pendingOrders = new ArrayList<>();
                List<Order> recentOrders = new ArrayList<>();
                List<String> allOrderIds = new ArrayList<>();
                
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    Order order = doc.toObject(Order.class);
                    if (order != null) {
                        order.setId(doc.getId());
                        
                        // Skip cleared notifications
                        if (isCleared(order.getId())) {
                            continue;
                        }
                        
                        allOrderIds.add(order.getId());
                        
                        if ("pending".equals(order.getStatus())) {
                            pendingOrders.add(order);
                        } else {
                            recentOrders.add(order);
                        }
                    }
                }
                
                // Sort by timestamp descending
                java.util.Collections.sort(pendingOrders, (o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
                java.util.Collections.sort(recentOrders, (o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
                
                // Setup action buttons with order IDs
                setupActionButtons(allOrderIds);
                
                // Show pending orders section
                if (!pendingOrders.isEmpty()) {
                    addSectionHeader(contentLayout, "🔴 New Orders (" + pendingOrders.size() + ")");
                    for (Order order : pendingOrders) {
                        addOrderNotificationCard(contentLayout, order, true);
                    }
                }
                
                // Show recent activity
                if (!recentOrders.isEmpty()) {
                    if (!pendingOrders.isEmpty()) {
                        addSectionHeader(contentLayout, "📋 Recent Activity");
                    }
                    int count = 0;
                    for (Order order : recentOrders) {
                        if (count >= 10) break;
                        addOrderNotificationCard(contentLayout, order, false);
                        count++;
                    }
                }
                
                if (pendingOrders.isEmpty() && recentOrders.isEmpty()) {
                    showEmptyState(contentLayout, "No notifications yet", 
                        "New order updates will appear here");
                }
            })
            .addOnFailureListener(e -> {
                contentLayout.removeAllViews();
                showEmptyState(contentLayout, "Unable to load notifications", 
                    "Please check your internet connection");
                setupActionButtons(new ArrayList<>());
            });
    }
    
    private void loadStudentNotifications(LinearLayout contentLayout, TextView loadingText) {
        android.util.Log.d("NotificationPopup", "Loading student notifications for userId: " + userId);
        
        // Query without orderBy to avoid index requirement, sort in memory
        db.collection("orders")
            .whereEqualTo("studentId", userId)
            .limit(20)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                android.util.Log.d("NotificationPopup", "Query success, found: " + querySnapshot.size() + " orders");
                if (querySnapshot.isEmpty()) {
                    // If no results with studentId, try userId field
                    loadStudentNotificationsByUserId(contentLayout, loadingText);
                } else {
                    displayStudentNotifications(contentLayout, querySnapshot);
                }
            })
            .addOnFailureListener(e -> {
                android.util.Log.e("NotificationPopup", "Query failed with studentId", e);
                // Try alternative field on failure
                loadStudentNotificationsByUserId(contentLayout, loadingText);
            });
    }
    
    private void loadStudentNotificationsByUserId(LinearLayout contentLayout, TextView loadingText) {
        android.util.Log.d("NotificationPopup", "Trying with userId field: " + userId);
        
        db.collection("orders")
            .whereEqualTo("userId", userId)
            .limit(20)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                android.util.Log.d("NotificationPopup", "userId query success, found: " + querySnapshot.size() + " orders");
                displayStudentNotifications(contentLayout, querySnapshot);
            })
            .addOnFailureListener(e -> {
                android.util.Log.e("NotificationPopup", "Query failed with userId", e);
                contentLayout.removeAllViews();
                showEmptyState(contentLayout, "Unable to load notifications", 
                    "Please check your internet connection");
            });
    }
    
    private void displayStudentNotifications(LinearLayout contentLayout, 
            com.google.firebase.firestore.QuerySnapshot querySnapshot) {
        contentLayout.removeAllViews();
        
        if (querySnapshot.isEmpty()) {
            showEmptyState(contentLayout, "No notifications yet", 
                "Your order updates will appear here");
            setupActionButtons(new ArrayList<>());
            return;
        }
        
        List<Order> activeOrders = new ArrayList<>();
        List<Order> completedOrders = new ArrayList<>();
        List<String> allOrderIds = new ArrayList<>();
        
        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
            Order order = doc.toObject(Order.class);
            if (order != null) {
                order.setId(doc.getId());
                
                // Skip cleared notifications
                if (isCleared(order.getId())) {
                    continue;
                }
                
                allOrderIds.add(order.getId());
                
                String status = order.getStatus();
                if ("pending".equals(status) || "preparing".equals(status) || 
                    "ready".equals(status) || "delivering".equals(status) || "out_for_delivery".equals(status)) {
                    activeOrders.add(order);
                } else {
                    completedOrders.add(order);
                }
            }
        }
        
        // Sort by timestamp descending (newest first)
        java.util.Collections.sort(activeOrders, (o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
        java.util.Collections.sort(completedOrders, (o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
        
        // Setup action buttons with order IDs
        setupActionButtons(allOrderIds);
        
        // Show active orders
        if (!activeOrders.isEmpty()) {
            addSectionHeader(contentLayout, "🔵 Active Orders (" + activeOrders.size() + ")");
            for (Order order : activeOrders) {
                addStudentOrderCard(contentLayout, order);
            }
        }
        
        // Show completed orders
        if (!completedOrders.isEmpty()) {
            addSectionHeader(contentLayout, "✅ Completed");
            int count = 0;
            for (Order order : completedOrders) {
                if (count >= 5) break;
                addStudentOrderCard(contentLayout, order);
                count++;
            }
        }
        
        if (activeOrders.isEmpty() && completedOrders.isEmpty()) {
            showEmptyState(contentLayout, "No notifications yet", 
                "Your order updates will appear here");
        }
    }
    
    private void setupActionButtons(List<String> orderIds) {
        if (bottomSheetRef == null) return;
        
        View contentView = bottomSheetRef.findViewById(android.R.id.content);
        if (contentView == null) return;
        
        // Find buttons by tag
        TextView markReadBtn = contentView.findViewWithTag("markReadBtn");
        TextView clearAllBtn = contentView.findViewWithTag("clearAllBtn");
        
        if (markReadBtn != null) {
            if (orderIds.isEmpty()) {
                markReadBtn.setAlpha(0.5f);
                markReadBtn.setOnClickListener(null);
            } else {
                markReadBtn.setAlpha(1.0f);
                markReadBtn.setOnClickListener(v -> {
                    markAllAsRead(orderIds);
                });
            }
        }
        
        if (clearAllBtn != null) {
            if (orderIds.isEmpty()) {
                clearAllBtn.setAlpha(0.5f);
                clearAllBtn.setOnClickListener(null);
            } else {
                clearAllBtn.setAlpha(1.0f);
                clearAllBtn.setOnClickListener(v -> {
                    // Show confirmation dialog
                    new AlertDialog.Builder(this)
                        .setTitle("Clear All Notifications")
                        .setMessage("Are you sure you want to clear all notifications? This action cannot be undone.")
                        .setPositiveButton("Clear All", (dialog, which) -> {
                            clearAllNotifications(orderIds);
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
                });
            }
        }
    }
    
    private void addSectionHeader(LinearLayout parent, String text) {
        TextView header = new TextView(this);
        header.setText(text);
        header.setTextSize(14);
        header.setTextColor(Color.parseColor("#64748B"));
        header.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, dp(12), 0, dp(8));
        header.setLayoutParams(params);
        parent.addView(header);
    }
    
    private void addOrderNotificationCard(LinearLayout parent, Order order, boolean isPending) {
        boolean isUnread = !isRead(order.getId());
        
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(cardParams);
        card.setRadius(dp(12));
        card.setCardElevation(isPending ? dp(4) : dp(2));
        
        // Different background for unread vs read
        if (isPending) {
            card.setCardBackgroundColor(Color.parseColor("#FEF3C7"));
        } else if (isUnread) {
            card.setCardBackgroundColor(Color.parseColor("#EFF6FF"));
        } else {
            card.setCardBackgroundColor(Color.WHITE);
        }
        
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(14), dp(14), dp(14));
        
        // Top row
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        
        // Unread indicator dot
        if (isUnread) {
            View dot = new View(this);
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(8), dp(8));
            dotParams.setMargins(0, 0, dp(8), 0);
            dot.setLayoutParams(dotParams);
            GradientDrawable dotDrawable = new GradientDrawable();
            dotDrawable.setShape(GradientDrawable.OVAL);
            dotDrawable.setColor(Color.parseColor("#3B82F6"));
            dot.setBackground(dotDrawable);
            topRow.addView(dot);
        }
        
        // Icon
        TextView icon = new TextView(this);
        icon.setText(isPending ? "🔔" : getStatusIcon(order.getStatus()));
        icon.setTextSize(18);
        topRow.addView(icon);
        
        // Title
        TextView title = new TextView(this);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.setMargins(dp(10), 0, 0, 0);
        title.setLayoutParams(titleParams);
        title.setText(isPending ? "New Order!" : "Order " + getStatusLabel(order.getStatus()));
        title.setTextSize(14);
        title.setTextColor(Color.parseColor("#1E293B"));
        title.setTypeface(null, isUnread ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        topRow.addView(title);
        
        // Time
        TextView time = new TextView(this);
        time.setText(formatTime(order.getTimestamp()));
        time.setTextSize(11);
        time.setTextColor(Color.parseColor("#64748B"));
        topRow.addView(time);
        
        content.addView(topRow);
        
        // Customer & Order info
        TextView info = new TextView(this);
        String customerName = order.getStudentName() != null ? order.getStudentName() : "Customer";
        String orderId = order.getId();
        if (orderId != null && orderId.length() > 8) {
            orderId = orderId.substring(0, 8).toUpperCase();
        }
        info.setText(customerName + " • #" + orderId);
        info.setTextSize(13);
        info.setTextColor(Color.parseColor("#64748B"));
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        infoParams.setMargins(isUnread ? dp(44) : dp(28), dp(4), 0, 0);
        info.setLayoutParams(infoParams);
        content.addView(info);
        
        // Amount
        TextView amount = new TextView(this);
        amount.setText(String.format("₱%.2f", order.getTotalAmount()));
        amount.setTextSize(15);
        amount.setTextColor(Color.parseColor("#1E293B"));
        amount.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams amountParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        amountParams.setMargins(isUnread ? dp(44) : dp(28), dp(4), 0, 0);
        amount.setLayoutParams(amountParams);
        content.addView(amount);
        
        card.addView(content);
        
        // Click to navigate to order details
        card.setOnClickListener(v -> {
            if (isUnread) {
                markAsRead(order.getId());
                // Update visual immediately
                card.setCardBackgroundColor(isPending ? Color.parseColor("#FEF3C7") : Color.WHITE);
            }
            // Navigate to OrderManagementActivity for store owners
            navigateToStoreOrderDetails(order.getId());
        });
        
        parent.addView(card);
    }
    
    private void navigateToStoreOrderDetails(String orderId) {
        if (bottomSheetRef != null) {
            bottomSheetRef.dismiss();
        }
        Intent intent = new Intent(this, OrderManagementActivity.class);
        intent.putExtra("storeId", storeIdKey);
        intent.putExtra("orderId", orderId);
        startActivity(intent);
        finish();
    }
    
    private void addStudentOrderCard(LinearLayout parent, Order order) {
        boolean isUnread = !isRead(order.getId());
        
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dp(10));
        card.setLayoutParams(cardParams);
        card.setRadius(dp(12));
        card.setCardElevation(dp(2));
        
        // Different background for unread
        if (isUnread) {
            card.setCardBackgroundColor(Color.parseColor("#EFF6FF"));
        } else {
            card.setCardBackgroundColor(Color.WHITE);
        }
        
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(14), dp(14), dp(14), dp(14));
        
        // Top row
        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        
        // Unread indicator dot
        if (isUnread) {
            View dot = new View(this);
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(8), dp(8));
            dotParams.setMargins(0, 0, dp(8), 0);
            dot.setLayoutParams(dotParams);
            GradientDrawable dotDrawable = new GradientDrawable();
            dotDrawable.setShape(GradientDrawable.OVAL);
            dotDrawable.setColor(Color.parseColor("#3B82F6"));
            dot.setBackground(dotDrawable);
            topRow.addView(dot);
        }
        
        // Icon
        TextView icon = new TextView(this);
        icon.setText(getStatusIcon(order.getStatus()));
        icon.setTextSize(18);
        topRow.addView(icon);
        
        // Title
        TextView title = new TextView(this);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        titleParams.setMargins(dp(10), 0, 0, 0);
        title.setLayoutParams(titleParams);
        title.setText(getStudentNotificationTitle(order.getStatus()));
        title.setTextSize(14);
        title.setTextColor(Color.parseColor("#1E293B"));
        title.setTypeface(null, isUnread ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        topRow.addView(title);
        
        // Status badge
        TextView badge = new TextView(this);
        badge.setText(getStatusLabel(order.getStatus()));
        badge.setTextSize(10);
        badge.setPadding(dp(8), dp(4), dp(8), dp(4));
        int[] colors = getStatusColors(order.getStatus());
        GradientDrawable badgeDrawable = new GradientDrawable();
        badgeDrawable.setColor(colors[0]);
        badgeDrawable.setCornerRadius(dp(10));
        badge.setBackground(badgeDrawable);
        badge.setTextColor(colors[1]);
        topRow.addView(badge);
        
        content.addView(topRow);
        
        // Store name & time
        TextView info = new TextView(this);
        String storeName = order.getStoreName() != null ? order.getStoreName() : "Store";
        info.setText(storeName + " • " + formatTime(order.getTimestamp()));
        info.setTextSize(12);
        info.setTextColor(Color.parseColor("#64748B"));
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        infoParams.setMargins(isUnread ? dp(44) : dp(28), dp(4), 0, 0);
        info.setLayoutParams(infoParams);
        content.addView(info);
        
        card.addView(content);
        
        // Click to navigate to order tracking
        card.setOnClickListener(v -> {
            if (isUnread) {
                markAsRead(order.getId());
                // Update visual immediately
                card.setCardBackgroundColor(Color.WHITE);
            }
            // Navigate to OrderTrackingActivity for students
            navigateToStudentOrderDetails(order.getId());
        });
        
        parent.addView(card);
    }
    
    private void navigateToStudentOrderDetails(String orderId) {
        if (bottomSheetRef != null) {
            bottomSheetRef.dismiss();
        }
        Intent intent = new Intent(this, OrderTrackingActivity.class);
        intent.putExtra("orderId", orderId);
        startActivity(intent);
        finish();
    }
    
    private void showEmptyState(LinearLayout parent, String title, String message) {
        LinearLayout emptyLayout = new LinearLayout(this);
        emptyLayout.setOrientation(LinearLayout.VERTICAL);
        emptyLayout.setGravity(Gravity.CENTER);
        emptyLayout.setPadding(dp(24), dp(48), dp(24), dp(48));
        
        TextView emptyIcon = new TextView(this);
        emptyIcon.setText("🔔");
        emptyIcon.setTextSize(48);
        emptyIcon.setGravity(Gravity.CENTER);
        emptyLayout.addView(emptyIcon);
        
        TextView emptyTitle = new TextView(this);
        emptyTitle.setText(title);
        emptyTitle.setTextSize(16);
        emptyTitle.setTextColor(Color.parseColor("#1E293B"));
        emptyTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        emptyTitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.setMargins(0, dp(16), 0, dp(8));
        emptyTitle.setLayoutParams(titleParams);
        emptyLayout.addView(emptyTitle);
        
        TextView emptyMessage = new TextView(this);
        emptyMessage.setText(message);
        emptyMessage.setTextSize(14);
        emptyMessage.setTextColor(Color.parseColor("#64748B"));
        emptyMessage.setGravity(Gravity.CENTER);
        emptyLayout.addView(emptyMessage);
        
        parent.addView(emptyLayout);
    }
    
    private String getStatusIcon(String status) {
        if (status == null) return "📋";
        switch (status) {
            case "pending": return "⏳";
            case "preparing": return "👨‍🍳";
            case "ready": return "✅";
            case "delivering":
            case "out_for_delivery": return "🚴";
            case "delivered": return "🎉";
            case "cancelled": return "❌";
            default: return "📋";
        }
    }
    
    private String getStatusLabel(String status) {
        if (status == null) return "Unknown";
        switch (status) {
            case "pending": return "Pending";
            case "preparing": return "Preparing";
            case "ready": return "Ready";
            case "delivering":
            case "out_for_delivery": return "Out for Delivery";
            case "delivered": return "Delivered";
            case "cancelled": return "Cancelled";
            default: return status;
        }
    }
    
    private String getStudentNotificationTitle(String status) {
        if (status == null) return "Order Update";
        switch (status) {
            case "pending": return "Order placed";
            case "preparing": return "Your order is being prepared";
            case "ready": return "Your order is ready!";
            case "delivering":
            case "out_for_delivery": return "Your order is out for delivery!";
            case "delivered": return "Order delivered";
            case "cancelled": return "Order cancelled";
            default: return "Order Update";
        }
    }
    
    private int[] getStatusColors(String status) {
        if (status == null) return new int[]{Color.parseColor("#F1F5F9"), Color.parseColor("#64748B")};
        switch (status) {
            case "pending":
                return new int[]{Color.parseColor("#FEF3C7"), Color.parseColor("#D97706")};
            case "preparing":
                return new int[]{Color.parseColor("#DBEAFE"), Color.parseColor("#1D4ED8")};
            case "ready":
                return new int[]{Color.parseColor("#D1FAE5"), Color.parseColor("#059669")};
            case "delivering":
            case "out_for_delivery":
                return new int[]{Color.parseColor("#E9D5FF"), Color.parseColor("#7C3AED")};
            case "delivered":
                return new int[]{Color.parseColor("#DCFCE7"), Color.parseColor("#16A34A")};
            case "cancelled":
                return new int[]{Color.parseColor("#FEE2E2"), Color.parseColor("#DC2626")};
            default:
                return new int[]{Color.parseColor("#F1F5F9"), Color.parseColor("#64748B")};
        }
    }
    
    private String formatTime(long timestamp) {
        if (timestamp == 0) return "";
        
        long now = System.currentTimeMillis();
        long diff = now - timestamp;
        
        if (diff < 60 * 1000) {
            return "Just now";
        } else if (diff < 60 * 60 * 1000) {
            int mins = (int) (diff / (60 * 1000));
            return mins + "m ago";
        } else if (diff < 24 * 60 * 60 * 1000) {
            int hours = (int) (diff / (60 * 60 * 1000));
            return hours + "h ago";
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d", Locale.getDefault());
            return sdf.format(new Date(timestamp));
        }
    }
    
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up timeout handler
        if (timeoutHandler != null) {
            timeoutHandler.removeCallbacksAndMessages(null);
        }
    }
}
