package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.example.jpgrabandgofooddeliveryapp.MainActivity;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.CartManager;
import com.example.jpgrabandgofooddeliveryapp.services.InAppNotificationManager;
import com.example.jpgrabandgofooddeliveryapp.ui.NotificationPopupActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.HashMap;
import java.util.Map;

public class StudentMainActivity extends AppCompatActivity {

    private static final String TAG = "StudentMainActivity";
    
    private BottomNavigationView bottomNavigationView;
    private FragmentManager fragmentManager;
    private androidx.appcompat.widget.Toolbar toolbar;
    
    // Floating cart button
    private MaterialCardView floatingCartButton;
    private TextView floatingCartBadge;
    private TextView floatingCartTotal;
    private CartManager cartManager;
    
    // In-app notifications
    private InAppNotificationManager inAppNotificationManager;
    private FirebaseFirestore db;
    private ListenerRegistration orderStatusListener;
    private Map<String, String> lastKnownStatuses = new HashMap<>();
    private String studentId;
    
    // Notification badge
    private TextView badgeText;
    private int activeOrderCount = 0;
    private ListenerRegistration activeOrdersListener;
    
    // Cache fragments to avoid recreating them on every tab switch
    private HomeFragment homeFragment;
    private StoresFragment storesFragment;
    private OrdersFragment ordersFragment;
    private ProfileFragment profileFragment;
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.student_activity_main);

        cartManager = CartManager.getInstance(this);
        db = FirebaseFirestore.getInstance();
        
        // Initialize in-app notification manager
        inAppNotificationManager = new InAppNotificationManager(this);
        inAppNotificationManager.setOnNotificationClickListener((type, data) -> {
            // Navigate to orders when notification is clicked
            if ("order_update".equals(type)) {
                bottomNavigationView.setSelectedItemId(R.id.nav_orders);
            }
        });
        
        // Get student ID - PRIORITIZE Firebase Auth UID (matches how orders are placed in CartActivity)
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            studentId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            Log.d(TAG, "Using Firebase Auth UID as studentId: " + studentId);
        }
        // Fallback to SharedPreferences if not logged in with Firebase
        if (studentId == null) {
            SharedPreferences prefs = getSharedPreferences("student_session", MODE_PRIVATE);
            studentId = prefs.getString("studentId", null);
            if (studentId == null) {
                studentId = prefs.getString("userId", null);
            }
            if (studentId == null) {
                SharedPreferences userPrefs = getSharedPreferences("user_session", MODE_PRIVATE);
                studentId = userPrefs.getString("userId", null);
            }
            Log.d(TAG, "Using SharedPreferences studentId: " + studentId);
        }
        
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        toolbar = findViewById(R.id.toolbar);
        fragmentManager = getSupportFragmentManager();
        
        // Set the toolbar as the support action bar for menu inflation
        setSupportActionBar(toolbar);
        
        // Initialize floating cart button
        floatingCartButton = findViewById(R.id.floatingCartButton);
        floatingCartBadge = findViewById(R.id.floatingCartBadge);
        floatingCartTotal = findViewById(R.id.floatingCartTotal);
        
        if (floatingCartButton != null) {
            floatingCartButton.setOnClickListener(v -> openCart());
        }

        // Initialize fragments once
        initializeFragments();

        // Set default fragment
        if (savedInstanceState == null) {
            activeFragment = homeFragment;
            fragmentManager.beginTransaction()
                .add(R.id.fragmentContainerView, profileFragment, "profile").hide(profileFragment)
                .add(R.id.fragmentContainerView, ordersFragment, "orders").hide(ordersFragment)
                .add(R.id.fragmentContainerView, storesFragment, "stores").hide(storesFragment)
                .add(R.id.fragmentContainerView, homeFragment, "home")
                .commit();
            bottomNavigationView.setSelectedItemId(R.id.nav_home);
            updateToolbarTitle("Home");
        }

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            String title = "";

            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                selectedFragment = homeFragment;
                title = "Home";
            } else if (itemId == R.id.nav_stores) {
                selectedFragment = storesFragment;
                title = "Stores";
            } else if (itemId == R.id.nav_orders) {
                selectedFragment = ordersFragment;
                title = "My Orders";
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = profileFragment;
                title = "Profile";
            }

            if (selectedFragment != null && selectedFragment != activeFragment) {
                switchFragment(selectedFragment);
                updateToolbarTitle(title);
            }

            return true;
        });

        // Setup toolbar menu
        setupToolbar();
        
        // Update cart button
        updateFloatingCartButton();
        
        // Start listening for order status updates (for in-app notifications)
        startOrderStatusListener();
        
        // Start listening for active orders (for badge count)
        startActiveOrdersListener();

        // Handle back press
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // If not on home fragment, go to home
                if (activeFragment != homeFragment) {
                    bottomNavigationView.setSelectedItemId(R.id.nav_home);
                    switchFragment(homeFragment);
                    updateToolbarTitle("Home");
                } else {
                    // If on home fragment, let the system handle back press (exit app)
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        updateFloatingCartButton();
        // Restart listener if needed
        if (orderStatusListener == null && studentId != null) {
            startOrderStatusListener();
        }
    }
    
    /**
     * Navigate to the Stores tab programmatically
     * Called from fragments like OrdersFragment when user clicks "Browse Stores"
     */
    public void navigateToStores() {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_stores);
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up listeners
        if (orderStatusListener != null) {
            orderStatusListener.remove();
        }
        if (orderStatusListenerAlt != null) {
            orderStatusListenerAlt.remove();
        }
        if (activeOrdersListener != null) {
            activeOrdersListener.remove();
        }
        if (inAppNotificationManager != null) {
            inAppNotificationManager.cleanup();
        }
    }
    
    private ListenerRegistration orderStatusListenerAlt;
    
    private void startOrderStatusListener() {
        if (studentId == null) {
            Log.w(TAG, "Cannot start order status listener: studentId is null");
            return;
        }
        
        Log.d(TAG, "Starting order status listener for studentId: " + studentId);
        
        // Listen for changes in orders for this student using studentId field
        orderStatusListener = db.collection("orders")
            .whereEqualTo("studentId", studentId)
            .addSnapshotListener((snapshots, error) -> {
                if (isFinishing() || isDestroyed()) return;
                
                if (error != null) {
                    Log.e(TAG, "Error listening for order updates with studentId", error);
                    return;
                }
                
                if (snapshots != null) {
                    Log.d(TAG, "Received " + snapshots.size() + " orders with studentId field");
                    processOrderSnapshots(snapshots);
                }
            });
        
        // Also listen with userId field as fallback
        orderStatusListenerAlt = db.collection("orders")
            .whereEqualTo("userId", studentId)
            .addSnapshotListener((snapshots, error) -> {
                if (isFinishing() || isDestroyed()) return;
                
                if (error != null) {
                    Log.e(TAG, "Error listening for order updates with userId", error);
                    return;
                }
                
                if (snapshots != null) {
                    Log.d(TAG, "Received " + snapshots.size() + " orders with userId field");
                    processOrderSnapshots(snapshots);
                }
            });
    }
    
    private void processOrderSnapshots(com.google.firebase.firestore.QuerySnapshot snapshots) {
        if (isFinishing() || isDestroyed()) return;
        
        try {
            for (DocumentChange dc : snapshots.getDocumentChanges()) {
                String orderId = dc.getDocument().getId();
                String newStatus = dc.getDocument().getString("status");
                String storeName = dc.getDocument().getString("storeName");
                String cancelReason = dc.getDocument().getString("cancelReason");
                
                Log.d(TAG, "Document change type: " + dc.getType() + ", orderId: " + orderId + ", status: " + newStatus);
                
                if (dc.getType() == DocumentChange.Type.MODIFIED) {
                    // Check if status actually changed
                    String lastStatus = lastKnownStatuses.get(orderId);
                    Log.d(TAG, "Order modified - lastStatus: " + lastStatus + ", newStatus: " + newStatus);
                    
                    if (newStatus != null && !newStatus.equals(lastStatus)) {
                        lastKnownStatuses.put(orderId, newStatus);
                        
                        // Show notification for status change (including initial)
                        Log.d(TAG, "Showing notification for status change: " + lastStatus + " -> " + newStatus);
                        showOrderStatusNotification(storeName, newStatus, cancelReason);
                    }
                } else if (dc.getType() == DocumentChange.Type.ADDED) {
                    // Track initial status
                    String existingStatus = lastKnownStatuses.get(orderId);
                    if (existingStatus == null) {
                        lastKnownStatuses.put(orderId, newStatus);
                        Log.d(TAG, "Order added - tracking initial status: " + newStatus);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error processing order snapshots: " + e.getMessage());
        }
    }
    
    private void showOrderStatusNotification(String storeName, String status, String cancelReason) {
        // Check activity state before showing notification
        if (isFinishing() || isDestroyed() || inAppNotificationManager == null) return;
        
        String title;
        String message;
        int notificationType;
        
        switch (status.toLowerCase()) {
            case "confirmed":
                title = "✅ Order Confirmed!";
                message = storeName + " has confirmed your order.";
                notificationType = InAppNotificationManager.TYPE_SUCCESS;
                break;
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
            case "delivering":
            case "out_for_delivery":
                title = "🚴 Out for Delivery!";
                message = "Your order from " + storeName + " is on its way to you!";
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
            inAppNotificationManager.show(title, message, notificationType, "order_update", null);
        } catch (Exception e) {
            Log.e(TAG, "Error showing order status notification: " + e.getMessage());
        }
    }
    
    private void updateFloatingCartButton() {
        if (floatingCartButton == null || cartManager == null) return;
        
        int itemCount = cartManager.getItemCount();
        double total = cartManager.getTotal();
        
        if (itemCount > 0) {
            floatingCartButton.setVisibility(View.VISIBLE);
            if (floatingCartBadge != null) {
                floatingCartBadge.setText(String.valueOf(itemCount));
            }
            if (floatingCartTotal != null) {
                floatingCartTotal.setText(String.format("₱%.2f", total));
            }
        } else {
            floatingCartButton.setVisibility(View.GONE);
        }
    }
    
    private void openCart() {
        String storeId = cartManager.getCurrentStoreId();
        String storeName = cartManager.getCurrentStoreName();
        
        Intent intent = new Intent(this, CartActivity.class);
        intent.putExtra("storeId", storeId);
        intent.putExtra("storeName", storeName);
        startActivity(intent);
    }

    private void updateToolbarTitle(String title) {
        if (toolbar != null) {
            toolbar.setTitle(title);
        }
    }

    private void initializeFragments() {
        homeFragment = new HomeFragment();
        storesFragment = new StoresFragment();
        ordersFragment = new OrdersFragment();
        profileFragment = new ProfileFragment();
    }

    private void switchFragment(Fragment fragment) {
        fragmentManager.beginTransaction()
            .hide(activeFragment)
            .show(fragment)
            .commit();
        activeFragment = fragment;
    }

    private void setupToolbar() {
        // Menu will be inflated in onCreateOptionsMenu
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.student_toolbar_menu, menu);
        
        // Set up notification badge
        MenuItem notificationItem = menu.findItem(R.id.action_notifications);
        View actionView = notificationItem.getActionView();
        
        if (actionView == null) {
            // Create custom action view with badge
            FrameLayout badgeLayout = new FrameLayout(this);
            int padding = (int) (12 * getResources().getDisplayMetrics().density);
            badgeLayout.setPadding(padding, padding, padding, padding);
            
            // Notification icon
            ImageView iconView = new ImageView(this);
            iconView.setImageResource(R.drawable.ic_notification);
            iconView.setColorFilter(Color.WHITE);
            FrameLayout.LayoutParams iconParams = new FrameLayout.LayoutParams(
                (int) (24 * getResources().getDisplayMetrics().density),
                (int) (24 * getResources().getDisplayMetrics().density),
                Gravity.CENTER);
            iconView.setLayoutParams(iconParams);
            badgeLayout.addView(iconView);
            
            // Badge
            badgeText = new TextView(this);
            badgeText.setTextSize(10);
            badgeText.setTextColor(Color.WHITE);
            badgeText.setGravity(Gravity.CENTER);
            int badgeSize = (int) (18 * getResources().getDisplayMetrics().density);
            FrameLayout.LayoutParams badgeParams = new FrameLayout.LayoutParams(badgeSize, badgeSize);
            badgeParams.gravity = Gravity.TOP | Gravity.END;
            badgeParams.setMargins(0, 0, (int) (4 * getResources().getDisplayMetrics().density), 0);
            badgeText.setLayoutParams(badgeParams);
            
            GradientDrawable badgeDrawable = new GradientDrawable();
            badgeDrawable.setShape(GradientDrawable.OVAL);
            badgeDrawable.setColor(Color.parseColor("#EF4444")); // Red
            badgeText.setBackground(badgeDrawable);
            badgeText.setVisibility(View.GONE);
            badgeLayout.addView(badgeText);
            
            badgeLayout.setOnClickListener(v -> openNotifications());
            
            notificationItem.setActionView(badgeLayout);
        }
        
        // Update badge count
        updateNotificationBadge();
        
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_notifications) {
            openNotifications();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void startActiveOrdersListener() {
        if (studentId == null) {
            Log.w(TAG, "Cannot start active orders listener: studentId is null");
            return;
        }
        
        // Listen for active orders (not delivered/cancelled) to show badge count
        activeOrdersListener = db.collection("orders")
            .whereEqualTo("studentId", studentId)
            .addSnapshotListener((snapshots, error) -> {
                if (error != null) {
                    Log.e(TAG, "Error listening for active orders", error);
                    return;
                }
                
                if (snapshots != null) {
                    int count = 0;
                    for (com.google.firebase.firestore.DocumentSnapshot doc : snapshots.getDocuments()) {
                        String status = doc.getString("status");
                        // Count orders that are active (not delivered/completed/cancelled)
                        if (status != null && !status.equals("delivered") && 
                            !status.equals("completed") && !status.equals("cancelled")) {
                            count++;
                        }
                    }
                    activeOrderCount = count;
                    updateNotificationBadge();
                }
            });
    }
    
    private void updateNotificationBadge() {
        runOnUiThread(() -> {
            if (badgeText != null) {
                if (activeOrderCount > 0) {
                    badgeText.setText(activeOrderCount > 9 ? "9+" : String.valueOf(activeOrderCount));
                    badgeText.setVisibility(View.VISIBLE);
                } else {
                    badgeText.setVisibility(View.GONE);
                }
            }
        });
    }

    private void openNotifications() {
        Intent intent = new Intent(this, NotificationPopupActivity.class);
        intent.putExtra("title", "Student Notifications");
        intent.putExtra("message", "Your order updates");
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void showNotificationPopup() {
        // Deprecated - now using NotificationPopupActivity
        openNotifications();
    }
}
