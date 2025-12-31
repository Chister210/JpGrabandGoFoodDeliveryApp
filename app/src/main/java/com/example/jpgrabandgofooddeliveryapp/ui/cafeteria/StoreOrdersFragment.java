package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.CartItem;
import com.example.jpgrabandgofooddeliveryapp.data.Order;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import android.widget.FrameLayout;

public class StoreOrdersFragment extends Fragment implements StoreOrdersAdapter.OnOrderActionListener {
    private RecyclerView ordersRecyclerView;
    private StoreOrdersAdapter adapter;
    private List<Order> allOrders = new ArrayList<>();
    private List<Order> filteredOrders = new ArrayList<>();
    private FirebaseService firebaseService;
    
    // UI Elements
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView activeOrdersTab, cancelledOrdersTab, completedOrdersTab;
    private MaterialCardView filterAll, filterPending, filterPreparing, filterReady, filterDelivery;
    private LinearLayout emptyStateLayout;
    private TextView orderCountTextView;
    private FrameLayout loadingOverlay;
    private TextView loadingText;
    
    // State
    private String currentTab = "active"; // "active", "cancelled", "completed"
    private String currentFilter = "all";
    private android.os.Handler updateHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private Runnable pendingUpdate = null;

    public static StoreOrdersFragment newInstance(int storeId) {
        StoreOrdersFragment fragment = new StoreOrdersFragment();
        Bundle args = new Bundle();
        args.putInt("storeId", storeId);
        fragment.setArguments(args);
        return fragment;
    }
    private String storeId;
    private ListenerRegistration ordersListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_store_orders, container, false);

        firebaseService = new FirebaseService(requireContext());
        
        // Get storeId from SharedPreferences and convert to key format
        storeId = getStoreId();

        initViews(view);
        setupTabs();
        setupFilters();
        setupSwipeRefresh();

        ordersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new StoreOrdersAdapter(filteredOrders, this);
        ordersRecyclerView.setAdapter(adapter);

        if (storeId != null) {
            loadOrders();
        }

        return view;
    }
    
    private void initViews(View view) {
        ordersRecyclerView = view.findViewById(R.id.ordersRecyclerView);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        activeOrdersTab = view.findViewById(R.id.activeOrdersTab);
        cancelledOrdersTab = view.findViewById(R.id.cancelledOrdersTab);
        completedOrdersTab = view.findViewById(R.id.completedOrdersTab);
        filterAll = view.findViewById(R.id.filterAll);
        filterPending = view.findViewById(R.id.filterPending);
        filterPreparing = view.findViewById(R.id.filterPreparing);
        filterReady = view.findViewById(R.id.filterReady);
        filterDelivery = view.findViewById(R.id.filterDelivery);
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout);
        orderCountTextView = view.findViewById(R.id.orderCountTextView);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);
        loadingText = view.findViewById(R.id.loadingText);
    }
    
    private void setupTabs() {
        activeOrdersTab.setOnClickListener(v -> {
            currentTab = "active";
            updateTabUI();
            applyFilters();
        });
        
        cancelledOrdersTab.setOnClickListener(v -> {
            currentTab = "cancelled";
            updateTabUI();
            applyFilters();
        });
        
        completedOrdersTab.setOnClickListener(v -> {
            currentTab = "completed";
            updateTabUI();
            applyFilters();
        });
    }
    
    private void updateTabUI() {
        // Reset all tabs
        activeOrdersTab.setBackground(null);
        activeOrdersTab.setTextColor(0xFF64748B);
        cancelledOrdersTab.setBackground(null);
        cancelledOrdersTab.setTextColor(0xFF64748B);
        completedOrdersTab.setBackground(null);
        completedOrdersTab.setTextColor(0xFF64748B);
        
        // Highlight selected tab
        switch (currentTab) {
            case "active":
                activeOrdersTab.setBackgroundResource(R.drawable.tab_selected_background);
                activeOrdersTab.setTextColor(getResources().getColor(android.R.color.white));
                break;
            case "cancelled":
                cancelledOrdersTab.setBackgroundResource(R.drawable.tab_selected_background);
                cancelledOrdersTab.setTextColor(getResources().getColor(android.R.color.white));
                break;
            case "completed":
                completedOrdersTab.setBackgroundResource(R.drawable.tab_selected_background);
                completedOrdersTab.setTextColor(getResources().getColor(android.R.color.white));
                break;
        }
    }
    
    private void setupFilters() {
        filterAll.setOnClickListener(v -> selectFilter("all", filterAll));
        filterPending.setOnClickListener(v -> selectFilter("pending", filterPending));
        filterPreparing.setOnClickListener(v -> selectFilter("preparing", filterPreparing));
        filterReady.setOnClickListener(v -> selectFilter("ready", filterReady));
        filterDelivery.setOnClickListener(v -> selectFilter("out_for_delivery", filterDelivery));
    }
    
    private void selectFilter(String filter, MaterialCardView selectedCard) {
        currentFilter = filter;
        
        // Reset all filters
        resetFilterUI(filterAll);
        resetFilterUI(filterPending);
        resetFilterUI(filterPreparing);
        resetFilterUI(filterReady);
        resetFilterUI(filterDelivery);
        
        // Highlight selected
        selectedCard.setCardBackgroundColor(0xFF1E40AF);
        TextView tv = (TextView) selectedCard.getChildAt(0);
        if (tv != null) {
            tv.setTextColor(0xFFFFFFFF);
        }
        
        applyFilters();
    }
    
    private void resetFilterUI(MaterialCardView card) {
        card.setCardBackgroundColor(0xFFFFFFFF);
        TextView tv = (TextView) card.getChildAt(0);
        if (tv != null) {
            tv.setTextColor(0xFF64748B);
        }
    }
    
    private void applyFilters() {
        if (!isAdded() || getContext() == null) return;
        
        try {
            List<Order> newFilteredOrders = new ArrayList<>();
            
            for (Order order : allOrders) {
                String status = order.getStatus();
                if (status == null) continue;
                
                // Tab filter
                boolean isActive = !"delivered".equals(status) && !"cancelled".equals(status);
                boolean isCancelled = "cancelled".equals(status);
                boolean isCompleted = "delivered".equals(status);
                
                if ("active".equals(currentTab) && !isActive) continue;
                if ("cancelled".equals(currentTab) && !isCancelled) continue;
                if ("completed".equals(currentTab) && !isCompleted) continue;
                
                // Status filter (only for active tab)
                if ("active".equals(currentTab) && !"all".equals(currentFilter) && !currentFilter.equals(status)) continue;
                
                newFilteredOrders.add(order);
            }
            
            // Update atomically
            filteredOrders.clear();
            filteredOrders.addAll(newFilteredOrders);
            
            if (adapter != null) {
                adapter.notifyDataSetChanged();
            }
            updateUI();
        } catch (Exception e) {
            android.util.Log.e("StoreOrdersFragment", "Error applying filters: " + e.getMessage());
        }
    }
    
    private void updateUI() {
        if (!isAdded() || getContext() == null) return;
        
        try {
            if (filteredOrders.isEmpty()) {
                if (emptyStateLayout != null) emptyStateLayout.setVisibility(View.VISIBLE);
                if (ordersRecyclerView != null) ordersRecyclerView.setVisibility(View.GONE);
            } else {
                if (emptyStateLayout != null) emptyStateLayout.setVisibility(View.GONE);
                if (ordersRecyclerView != null) ordersRecyclerView.setVisibility(View.VISIBLE);
            }
            
            int count = filteredOrders.size();
            String text;
            switch (currentTab) {
                case "cancelled":
                    text = count == 1 ? "1 cancelled order" : count + " cancelled orders";
                    break;
                case "completed":
                    text = count == 1 ? "1 completed order" : count + " completed orders";
                    break;
                default:
                    text = count == 1 ? "1 active order" : count + " active orders";
            }
            if (orderCountTextView != null) {
                orderCountTextView.setText(text);
            }
        } catch (Exception e) {
            android.util.Log.e("StoreOrdersFragment", "Error updating UI: " + e.getMessage());
        }
    }
    
    private void setupSwipeRefresh() {
        swipeRefreshLayout.setColorSchemeColors(0xFF1E40AF, 0xFF3B82F6);
        swipeRefreshLayout.setOnRefreshListener(() -> {
            loadOrders();
        });
    }

    private String getStoreId() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("store_session", requireActivity().MODE_PRIVATE);
        String storeName = prefs.getString("storeName", "");
        // Convert store name to key format (e.g., "Aling Nena Store" -> "aling_nena_store")
        return storeName.toLowerCase().replace("'", "").replace(" ", "_");
    }

    private void loadOrders() {
        if (storeId == null || storeId.isEmpty()) return;
        if (!isAdded() || getContext() == null) return;
        
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setRefreshing(true);
        }
        
        // Remove previous listener
        if (ordersListener != null) {
            ordersListener.remove();
            ordersListener = null;
        }

        ordersListener = firebaseService.listenToStoreOrders(storeId, (snapshot, e) -> {
            // Critical: Check fragment is still attached before updating UI
            if (!isAdded() || getContext() == null || getActivity() == null) {
                return;
            }
            
            if (e != null) {
                android.util.Log.e("StoreOrdersFragment", "Error loading orders: " + e.getMessage());
                // Stop refreshing on error
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (swipeRefreshLayout != null && isAdded()) {
                            swipeRefreshLayout.setRefreshing(false);
                        }
                    });
                }
                return;
            }
            
            try {
                // Create new list first to avoid clearing visible data
                final List<Order> newOrders = new ArrayList<>();
                if (snapshot != null) {
                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                        Order order = parseOrderFromDocument(doc);
                        if (order != null) {
                            newOrders.add(order);
                        }
                    }
                }
                
                // Update EVERYTHING atomically on main thread in single call
                if (getActivity() != null) {
                    // Cancel any pending update
                    if (pendingUpdate != null) {
                        updateHandler.removeCallbacks(pendingUpdate);
                    }
                    
                    // Schedule update with slight delay to debounce rapid updates
                    pendingUpdate = () -> {
                        if (!isAdded() || getContext() == null) return;
                        
                        // Stop refreshing
                        if (swipeRefreshLayout != null) {
                            swipeRefreshLayout.setRefreshing(false);
                        }
                        
                        // Update data
                        allOrders.clear();
                        allOrders.addAll(newOrders);
                        
                        // Apply filters
                        applyFilters();
                        
                        pendingUpdate = null;
                    };
                    
                    updateHandler.postDelayed(pendingUpdate, 100);
                }
            } catch (Exception ex) {
                android.util.Log.e("StoreOrdersFragment", "Error processing orders: " + ex.getMessage());
            }
        });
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
        if (!isAdded() || getContext() == null) return;
        
        // Show loading indicator
        showLoading("Updating order status...");
        
        // First get the order to get student info
        firebaseService.getOrder(orderId, orderTask -> {
            if (!isAdded() || getContext() == null) {
                hideLoading();
                return;
            }
            
            if (orderTask.isSuccessful() && orderTask.getResult() != null) {
                DocumentSnapshot orderDoc = orderTask.getResult();
                String studentId = orderDoc.getString("studentId");
                String storeName = orderDoc.getString("storeName");

                // Update the status
                firebaseService.updateOrderStatus(orderId, newStatus, updateTask -> {
                    hideLoading(); // Hide loading after update completes
                    
                    if (!isAdded() || getContext() == null) return;
                    
                    if (updateTask.isSuccessful()) {
                        Toast.makeText(getContext(), "Order status updated", Toast.LENGTH_SHORT).show();
                        
                        // Send notification to student for status changes
                        if (studentId != null) {
                            sendOrderStatusNotification(studentId, storeName, orderId, newStatus);
                        }
                    } else {
                        Toast.makeText(getContext(), "Failed to update order status", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                hideLoading(); // Hide loading on failure
                Toast.makeText(getContext(), "Failed to get order details", Toast.LENGTH_SHORT).show();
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
    public void onViewDetails(Order order) {
        // Open full-screen order tracking activity
        Intent intent = new Intent(getActivity(), StoreOrderTrackingActivity.class);
        intent.putExtra("orderId", order.getId());
        startActivity(intent);
    }
    
    @Override
    public void onCancelOrder(Order order) {
        // Open OrderManagementActivity for cancel functionality with reason dialog
        Intent intent = new Intent(getActivity(), OrderManagementActivity.class);
        intent.putExtra("storeId", String.valueOf(storeId));
        intent.putExtra("orderId", order.getId());
        intent.putExtra("action", "cancel");
        startActivity(intent);
    }
    
    private void showLoading(String message) {
        if (getActivity() == null || !isAdded()) return;
        getActivity().runOnUiThread(() -> {
            try {
                if (loadingOverlay != null) {
                    loadingOverlay.setVisibility(View.VISIBLE);
                }
                if (loadingText != null && message != null) {
                    loadingText.setText(message);
                }
            } catch (Exception e) {
                android.util.Log.e("StoreOrdersFragment", "Error showing loading: " + e.getMessage());
            }
        });
    }
    
    private void hideLoading() {
        if (getActivity() == null || !isAdded()) return;
        getActivity().runOnUiThread(() -> {
            try {
                if (loadingOverlay != null) {
                    loadingOverlay.setVisibility(View.GONE);
                }
            } catch (Exception e) {
                android.util.Log.e("StoreOrdersFragment", "Error hiding loading: " + e.getMessage());
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        
        // Cancel any pending updates
        if (pendingUpdate != null) {
            updateHandler.removeCallbacks(pendingUpdate);
            pendingUpdate = null;
        }
        
        // Remove listener
        if (ordersListener != null) {
            ordersListener.remove();
        }
    }
}
