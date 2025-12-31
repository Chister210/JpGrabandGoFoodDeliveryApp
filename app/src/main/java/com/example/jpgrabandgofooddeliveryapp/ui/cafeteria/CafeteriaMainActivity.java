package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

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
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.example.jpgrabandgofooddeliveryapp.MainActivity;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.example.jpgrabandgofooddeliveryapp.services.InAppNotificationManager;
import com.example.jpgrabandgofooddeliveryapp.ui.NotificationPopupActivity;
import com.google.firebase.firestore.DocumentChange;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.messaging.FirebaseMessaging;

import java.util.HashSet;

public class CafeteriaMainActivity extends AppCompatActivity {
    private static final String TAG = "CafeteriaMainActivity";
    
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNavigationView;
    private String storeName;
    private int storeId;
    private String storeIdKey; // Store ID in key format (e.g., "aling_nena_store")
    private FirebaseService firebaseService;
    private FragmentManager fragmentManager;
    private FirebaseFirestore db;
    private ListenerRegistration pendingOrdersListener;
    
    // Notification badge
    private View notificationBadge;
    private TextView badgeText;
    private int pendingOrderCount = 0;
    
    // In-app notifications
    private InAppNotificationManager inAppNotificationManager;
    private ListenerRegistration newOrderListener;
    private HashSet<String> knownOrderIds = new HashSet<>();
    private boolean isInitialLoad = true;
    
    // Cache fragments to avoid recreating them on every tab switch
    private StoreHomeFragment homeFragment;
    private StoreOrdersFragment ordersFragment;
    private StoreProfileFragment profileFragment;
    private Fragment activeFragment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.cafeteria_activity_main);

        firebaseService = new FirebaseService(this);
        db = FirebaseFirestore.getInstance();
        toolbar = findViewById(R.id.toolbar);
        bottomNavigationView = findViewById(R.id.bottomNavigation);
        fragmentManager = getSupportFragmentManager();

        // Set the toolbar as the support action bar
        setSupportActionBar(toolbar);

        loadStoreData();

        // Check if loadStoreData triggered a finish()
        if (isFinishing()) {
            return;
        }

        updateStoreFCMToken();

        // Initialize fragments once
        initializeFragments();
        
        // Initialize in-app notification manager
        inAppNotificationManager = new InAppNotificationManager(this);
        inAppNotificationManager.setOnNotificationClickListener((type, data) -> {
            // Navigate to orders when notification is clicked
            if ("new_order".equals(type)) {
                bottomNavigationView.setSelectedItemId(R.id.nav_orders);
            }
        });
        
        // Start listening for pending orders
        startPendingOrdersListener();
        
        // Start listening for new orders (for in-app notifications)
        startNewOrderListener();

        // Set default fragment
        if (savedInstanceState == null) {
            toolbar.setTitle("Store Dashboard");
            activeFragment = homeFragment;
            fragmentManager.beginTransaction()
                .add(R.id.fragmentContainer, profileFragment, "profile").hide(profileFragment)
                .add(R.id.fragmentContainer, ordersFragment, "orders").hide(ordersFragment)
                .add(R.id.fragmentContainer, homeFragment, "home")
                .commit();
        }

        // Handle bottom navigation
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                selectedFragment = homeFragment;
                toolbar.setTitle("Store Dashboard");
            } else if (itemId == R.id.nav_orders) {
                selectedFragment = ordersFragment;
                toolbar.setTitle("Order Management");
            } else if (itemId == R.id.nav_profile) {
                selectedFragment = profileFragment;
                toolbar.setTitle("Store Profile");
            }

            if (selectedFragment != null && selectedFragment != activeFragment) {
                switchFragment(selectedFragment);
            }

            return true;
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Clean up listeners
        if (pendingOrdersListener != null) {
            pendingOrdersListener.remove();
        }
        if (newOrderListener != null) {
            newOrderListener.remove();
        }
        if (inAppNotificationManager != null) {
            inAppNotificationManager.cleanup();
        }
    }
    
    private void startPendingOrdersListener() {
        if (storeIdKey == null || storeIdKey.isEmpty()) return;
        
        // Listen for pending orders for this store
        pendingOrdersListener = db.collection("orders")
            .whereEqualTo("storeId", storeIdKey)
            .whereEqualTo("status", "pending")
            .addSnapshotListener((snapshots, error) -> {
                if (isFinishing() || isDestroyed()) return;
                
                if (error != null) {
                    Log.e(TAG, "Error listening for pending orders", error);
                    return;
                }
                
                try {
                    if (snapshots != null) {
                        pendingOrderCount = snapshots.size();
                        updateNotificationBadge();
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error processing pending orders", e);
                }
            });
    }
    
    private void startNewOrderListener() {
        if (storeIdKey == null || storeIdKey.isEmpty()) return;
        
        // Listen for all orders for this store to detect new ones
        newOrderListener = db.collection("orders")
            .whereEqualTo("storeId", storeIdKey)
            .addSnapshotListener((snapshots, error) -> {
                if (isFinishing() || isDestroyed()) return;
                
                if (error != null) {
                    Log.e(TAG, "Error listening for new orders", error);
                    return;
                }
                
                try {
                    if (snapshots != null) {
                        for (DocumentChange dc : snapshots.getDocumentChanges()) {
                            String orderId = dc.getDocument().getId();
                            
                            if (dc.getType() == DocumentChange.Type.ADDED) {
                                // Check if this is truly a new order (not from initial load)
                                if (!isInitialLoad && !knownOrderIds.contains(orderId)) {
                                    String customerName = dc.getDocument().getString("studentName");
                                    String status = dc.getDocument().getString("status");
                                    Double total = dc.getDocument().getDouble("totalAmount");
                                    
                                    // Only notify for pending orders (new orders)
                                    if ("pending".equals(status)) {
                                        showNewOrderNotification(customerName, orderId, total);
                                    }
                                }
                                knownOrderIds.add(orderId);
                            }
                        }
                        
                        // After first snapshot, we're done with initial load
                        isInitialLoad = false;
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error processing new orders", e);
                }
            });
    }
    
    private void showNewOrderNotification(String customerName, String orderId, Double total) {
        String title = "🆕 New Order Received!";
        String totalStr = total != null ? String.format("₱%.2f", total) : "";
        String message = "Order from " + (customerName != null ? customerName : "Customer") + 
                        (totalStr.isEmpty() ? "" : " - " + totalStr);
        
        if (inAppNotificationManager != null) {
            inAppNotificationManager.show(title, message, 
                InAppNotificationManager.TYPE_NEW_ORDER, "new_order", orderId);
        }
    }

    private void initializeFragments() {
        homeFragment = StoreHomeFragment.newInstance(storeId);
        ordersFragment = StoreOrdersFragment.newInstance(storeId);
        profileFragment = new StoreProfileFragment();
    }

    private void switchFragment(Fragment fragment) {
        fragmentManager.beginTransaction()
            .hide(activeFragment)
            .show(fragment)
            .commit();
        activeFragment = fragment;
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.store_toolbar_menu, menu);
        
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
            
            notificationBadge = badgeText;
            
            badgeLayout.setOnClickListener(v -> {
                Intent intent = new Intent(this, NotificationPopupActivity.class);
                intent.putExtra("title", "Store Notifications");
                intent.putExtra("message", "You have " + pendingOrderCount + " pending orders!");
                startActivity(intent);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            });
            
            notificationItem.setActionView(badgeLayout);
        }
        
        // Update badge count
        updateNotificationBadge();
        
        return true;
    }
    
    private void updateNotificationBadge() {
        runOnUiThread(() -> {
            if (badgeText != null) {
                if (pendingOrderCount > 0) {
                    badgeText.setText(pendingOrderCount > 9 ? "9+" : String.valueOf(pendingOrderCount));
                    badgeText.setVisibility(View.VISIBLE);
                } else {
                    badgeText.setVisibility(View.GONE);
                }
            }
        });
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_notifications) {
            // Open notification popup like student side
            Intent intent = new Intent(this, NotificationPopupActivity.class);
            intent.putExtra("title", "Store Notifications");
            intent.putExtra("message", "You have new order updates!");
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // --- Data and Navigation Methods ---

    private void loadStoreData() {
        SharedPreferences prefs = getSharedPreferences("store_session", MODE_PRIVATE);
        storeName = prefs.getString("storeName", "Store");
        storeId = prefs.getInt("storeId", -1);
        // Convert store name to key format (e.g., "Aling Nena Store" -> "aling_nena_store")
        storeIdKey = storeName.toLowerCase().replace("'", "").replace(" ", "_");
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

        if (!isLoggedIn || storeId == -1) {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        // Set initial toolbar title
        toolbar.setTitle(storeName + " Dashboard");
    }

    private void updateStoreFCMToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        String token = task.getResult();
                        // Save token using storeIdKey format to match order queries
                        firebaseService.updateStoreFCMToken(storeIdKey, token);
                        android.util.Log.d(TAG, "FCM token saved for store: " + storeIdKey);
                    }
                });
    }
    
    // Method to navigate to menu tab from profile
    public void navigateToMenu() {
        // Navigate to orders for now since there's no separate menu tab
        // In future, could add a dedicated menu management screen
        bottomNavigationView.setSelectedItemId(R.id.nav_orders);
    }
    
    // Method to navigate to orders tab
    public void navigateToOrders() {
        bottomNavigationView.setSelectedItemId(R.id.nav_orders);
    }
}

