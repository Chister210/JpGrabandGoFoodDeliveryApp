package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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
import com.example.jpgrabandgofooddeliveryapp.data.CartManager;
import com.example.jpgrabandgofooddeliveryapp.data.Order;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class OrdersFragment extends Fragment implements OrdersAdapter.OnOrderClickListener {

    private RecyclerView ordersRecyclerView;
    private OrdersAdapter adapter;
    private List<Order> allOrders = new ArrayList<>();
    private List<Order> filteredOrders = new ArrayList<>();
    private FirebaseService firebaseService;
    private ListenerRegistration ordersListener;
    private ListenerRegistration ordersListenerAlt; // Fallback listener for userId field
    
    // For merging results from both listeners
    private Map<String, Order> ordersFromStudentId = new HashMap<>();
    private Map<String, Order> ordersFromUserId = new HashMap<>();
    
    // UI Elements
    private SwipeRefreshLayout swipeRefreshLayout;
    private LinearLayout emptyStateLayout;
    private TextView activeOrdersTab, pastOrdersTab;
    private TextView orderCountTextView, emptyTitleText, emptySubtitleText;
    private MaterialButton browseStoresButton;
    
    // Loading overlay
    private FrameLayout loadingOverlay;
    private TextView loadingText;
    private boolean isFirstLoad = true;
    
    private boolean showingActiveOrders = true;
    private boolean isFragmentActive = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_orders, container, false);

        firebaseService = new FirebaseService(requireContext());
        initializeViews(view);
        setupClickListeners();
        setupRecyclerView();
        setupSwipeRefresh();

        return view;
    }
    
    @Override
    public void onStart() {
        super.onStart();
        isFragmentActive = true;
    }
    
    @Override
    public void onStop() {
        super.onStop();
        isFragmentActive = false;
        // Remove listeners when fragment is not visible
        if (ordersListener != null) {
            ordersListener.remove();
            ordersListener = null;
        }
        if (ordersListenerAlt != null) {
            ordersListenerAlt.remove();
            ordersListenerAlt = null;
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        isFragmentActive = true;
        loadOrders();
    }
    
    @Override
    public void onEditOrder(Order order) {
        // Navigate to cart with order items for editing
        showEditOrderDialog(order);
    }
    
    @Override
    public void onCancelOrder(Order order) {
        showCancelOrderDialog(order);
    }
    
    private void showEditOrderDialog(Order order) {
        // Create a custom dialog for editing options
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        
        // Create dialog content programmatically
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 32, 48, 32);
        layout.setBackgroundColor(Color.WHITE);
        
        // Title
        TextView title = new TextView(requireContext());
        title.setText("Edit Order");
        title.setTextSize(20);
        title.setTextColor(Color.parseColor("#1E293B"));
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        layout.addView(title);
        
        // Spacer
        View spacer1 = new View(requireContext());
        spacer1.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 24));
        layout.addView(spacer1);
        
        // Message
        TextView message = new TextView(requireContext());
        message.setText("What would you like to do with this order?");
        message.setTextSize(14);
        message.setTextColor(Color.parseColor("#64748B"));
        layout.addView(message);
        
        // Spacer
        View spacer2 = new View(requireContext());
        spacer2.setLayoutParams(new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 32));
        layout.addView(spacer2);
        
        // Button: Add to Cart (keep original order)
        MaterialButton addToCartBtn = new MaterialButton(requireContext());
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
        MaterialButton cancelReorderBtn = new MaterialButton(requireContext());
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
        MaterialButton dismissBtn = new MaterialButton(requireContext());
        dismissBtn.setText("Never Mind");
        dismissBtn.setTextColor(Color.parseColor("#64748B"));
        dismissBtn.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#F1F5F9")));
        dismissBtn.setCornerRadius(24);
        layout.addView(dismissBtn);
        
        dialog.setContentView(layout);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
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
    
    private void showCancelOrderDialog(Order order) {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_cancel_order);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.getWindow().setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        
        // Get views
        RadioGroup reasonRadioGroup = dialog.findViewById(R.id.reasonRadioGroup);
        RadioButton reasonOther = dialog.findViewById(R.id.reasonOther);
        TextInputLayout otherReasonLayout = dialog.findViewById(R.id.otherReasonLayout);
        TextInputEditText otherReasonEditText = dialog.findViewById(R.id.otherReasonEditText);
        MaterialButton keepOrderButton = dialog.findViewById(R.id.keepOrderButton);
        MaterialButton confirmCancelButton = dialog.findViewById(R.id.confirmCancelButton);
        
        // Show/hide other reason input based on selection
        reasonRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.reasonOther) {
                otherReasonLayout.setVisibility(View.VISIBLE);
            } else {
                otherReasonLayout.setVisibility(View.GONE);
            }
        });
        
        keepOrderButton.setOnClickListener(v -> dialog.dismiss());
        
        confirmCancelButton.setOnClickListener(v -> {
            // Get selected reason (optional)
            String cancelReason = "";
            int selectedId = reasonRadioGroup.getCheckedRadioButtonId();
            if (selectedId != -1) {
                RadioButton selectedButton = dialog.findViewById(selectedId);
                if (selectedId == R.id.reasonOther) {
                    String otherText = otherReasonEditText.getText() != null ? 
                        otherReasonEditText.getText().toString().trim() : "";
                    cancelReason = otherText.isEmpty() ? "Other reason" : otherText;
                } else {
                    cancelReason = selectedButton.getText().toString();
                }
            }
            
            dialog.dismiss();
            cancelOrder(order, cancelReason);
        });
        
        dialog.show();
    }
    
    private void addOrderItemsToCart(Order order, boolean cancelOriginal) {
        // First, get the order items from Firestore
        firebaseService.getOrderItems(order.getId(), (items, error) -> {
            if (error != null || items == null || items.isEmpty()) {
                if (getContext() != null) {
                    Toast.makeText(getContext(), "Could not load order items", Toast.LENGTH_SHORT).show();
                }
                return;
            }
            
            // Add items to cart
            CartManager cartManager = CartManager.getInstance(requireContext());
            
            // Clear cart and add order items
            cartManager.clearCart();
            cartManager.setCurrentStore(order.getStoreId(), order.getStoreName());
            for (CartItem item : items) {
                cartManager.addItem(item);
            }
            
            if (cancelOriginal) {
                // Cancel the original order
                firebaseService.cancelOrder(order.getId(), success -> {
                    if (getContext() != null && isAdded()) {
                        if (success) {
                            Toast.makeText(getContext(), "Order cancelled. Items added to cart.", Toast.LENGTH_LONG).show();
                            navigateToCart(order);
                        } else {
                            Toast.makeText(getContext(), "Failed to cancel order", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            } else {
                // Just add to cart without cancelling
                if (getContext() != null && isAdded()) {
                    Toast.makeText(getContext(), "Items added to cart. Original order remains active.", Toast.LENGTH_LONG).show();
                    navigateToCart(order);
                }
            }
        });
    }
    
    private void navigateToCart(Order order) {
        Intent intent = new Intent(getActivity(), CartActivity.class);
        intent.putExtra("storeId", order.getStoreId());
        intent.putExtra("storeName", order.getStoreName());
        startActivity(intent);
    }
    
    // Keep for backward compatibility
    private void editOrder(Order order) {
        addOrderItemsToCart(order, true);
    }
    
    private void cancelOrder(Order order, String cancelReason) {
        firebaseService.cancelOrderWithReason(order.getId(), cancelReason, success -> {
            if (getContext() != null && isAdded()) {
                if (success) {
                    Toast.makeText(getContext(), "Order cancelled successfully", Toast.LENGTH_SHORT).show();
                    // Notify store owner about cancellation
                    notifyStoreOwnerCancellation(order, cancelReason);
                } else {
                    Toast.makeText(getContext(), "Failed to cancel order", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    
    private void notifyStoreOwnerCancellation(Order order, String cancelReason) {
        // Get store FCM token and send notification
        firebaseService.getStoreFCMToken(order.getStoreId(), task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                DocumentSnapshot doc = task.getResult();
                String fcmToken = doc.getString("fcmToken");
                if (fcmToken != null && !fcmToken.isEmpty()) {
                    String studentName = order.getStudentName() != null ? order.getStudentName() : "A student";
                    String title = "Order Cancelled ❌";
                    String body = studentName + " cancelled their order";
                    if (cancelReason != null && !cancelReason.isEmpty()) {
                        body += "\nReason: " + cancelReason;
                    }
                    
                    Map<String, String> data = new HashMap<>();
                    data.put("type", "order_cancelled");
                    data.put("orderId", order.getId());
                    data.put("cancelReason", cancelReason != null ? cancelReason : "");
                    
                    firebaseService.sendFCMNotification(fcmToken, title, body, data);
                }
            }
        });
    }

    private void initializeViews(View view) {
        ordersRecyclerView = view.findViewById(R.id.ordersRecyclerView);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        emptyStateLayout = view.findViewById(R.id.emptyStateLayout);
        activeOrdersTab = view.findViewById(R.id.activeOrdersTab);
        pastOrdersTab = view.findViewById(R.id.pastOrdersTab);
        orderCountTextView = view.findViewById(R.id.orderCountTextView);
        emptyTitleText = view.findViewById(R.id.emptyTitleText);
        emptySubtitleText = view.findViewById(R.id.emptySubtitleText);
        browseStoresButton = view.findViewById(R.id.browseStoresButton);
        loadingOverlay = view.findViewById(R.id.loadingOverlay);
        loadingText = view.findViewById(R.id.loadingText);
    }
    
    private void showLoading(String message) {
        if (getActivity() == null || !isAdded()) return;
        getActivity().runOnUiThread(() -> {
            try {
                if (loadingOverlay != null) {
                    if (loadingText != null && message != null) {
                        loadingText.setText(message);
                    }
                    loadingOverlay.setVisibility(View.VISIBLE);
                }
            } catch (Exception e) {
                android.util.Log.e("OrdersFragment", "Error showing loading: " + e.getMessage());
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
                android.util.Log.e("OrdersFragment", "Error hiding loading: " + e.getMessage());
            }
        });
    }

    private void setupClickListeners() {
        if (browseStoresButton != null) {
            browseStoresButton.setOnClickListener(v -> {
                // Navigate to Stores tab in bottom navigation
                if (getActivity() instanceof StudentMainActivity) {
                    ((StudentMainActivity) getActivity()).navigateToStores();
                }
            });
        }
        
        if (activeOrdersTab != null) {
            activeOrdersTab.setOnClickListener(v -> {
                if (!showingActiveOrders) {
                    showingActiveOrders = true;
                    updateTabSelection();
                    safelyFilterOrders();
                }
            });
        }
        
        if (pastOrdersTab != null) {
            pastOrdersTab.setOnClickListener(v -> {
                if (showingActiveOrders) {
                    showingActiveOrders = false;
                    updateTabSelection();
                    safelyFilterOrders();
                }
            });
        }
    }

    private void updateTabSelection() {
        if (getContext() == null) return;
        
        if (showingActiveOrders) {
            if (activeOrdersTab != null) {
                activeOrdersTab.setBackgroundResource(R.drawable.tab_selected_background);
                activeOrdersTab.setTextColor(getResources().getColor(android.R.color.white));
            }
            if (pastOrdersTab != null) {
                pastOrdersTab.setBackgroundResource(android.R.color.transparent);
                pastOrdersTab.setTextColor(getResources().getColor(android.R.color.darker_gray));
            }
        } else {
            if (pastOrdersTab != null) {
                pastOrdersTab.setBackgroundResource(R.drawable.tab_selected_background);
                pastOrdersTab.setTextColor(getResources().getColor(android.R.color.white));
            }
            if (activeOrdersTab != null) {
                activeOrdersTab.setBackgroundResource(android.R.color.transparent);
                activeOrdersTab.setTextColor(getResources().getColor(android.R.color.darker_gray));
            }
        }
    }

    private void setupRecyclerView() {
        if (ordersRecyclerView != null) {
            ordersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new OrdersAdapter(filteredOrders, this);
            ordersRecyclerView.setAdapter(adapter);
        }
    }

    private void setupSwipeRefresh() {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);
            swipeRefreshLayout.setOnRefreshListener(this::loadOrders);
        }
    }

    private void loadOrders() {
        if (!isFragmentActive) return;
        if (FirebaseAuth.getInstance().getCurrentUser() == null) return;
        
        String studentId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        // Show loading on first load
        if (isFirstLoad) {
            showLoading("Loading your orders...");
        }
        
        // Remove previous listeners if exist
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
        
        android.util.Log.d("OrdersFragment", "Loading orders for studentId: " + studentId);
        
        // Listen with studentId field (primary) - wrap everything in try-catch
        try {
            ordersListener = FirebaseFirestore.getInstance().collection("orders")
                .whereEqualTo("studentId", studentId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, e) -> {
                    // Triple-check fragment state
                    if (!isFragmentActive) {
                        android.util.Log.d("OrdersFragment", "Fragment not active, ignoring studentId snapshot");
                        return;
                    }
                    if (getContext() == null || !isAdded()) {
                        android.util.Log.d("OrdersFragment", "Fragment context null or not added, ignoring studentId snapshot");
                        return;
                    }
                    if (getActivity() == null || getActivity().isFinishing() || getActivity().isDestroyed()) {
                        android.util.Log.d("OrdersFragment", "Activity invalid, ignoring studentId snapshot");
                        return;
                    }
                    
                    // Ensure we're on the main thread
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            try {
                                if (swipeRefreshLayout != null) {
                                    swipeRefreshLayout.setRefreshing(false);
                                }
                                
                                if (e != null) {
                                    android.util.Log.w("OrdersFragment", "Error loading orders (studentId): " + e.getMessage());
                                    return;
                                }
                                
                                if (snapshot != null && isAdded() && getContext() != null) {
                                    ordersFromStudentId.clear();
                                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                                        Order order = parseOrderFromDocument(doc);
                                        if (order != null) {
                                            ordersFromStudentId.put(order.getId(), order);
                                        }
                                    }
                                    android.util.Log.d("OrdersFragment", "Loaded " + ordersFromStudentId.size() + " orders from studentId query");
                                    safelyMergeAndDisplayOrders();
                                }
                            } catch (Exception ex) {
                                android.util.Log.e("OrdersFragment", "Error in studentId listener: " + ex.getMessage());
                                ex.printStackTrace();
                            }
                        });
                    }
                });
        } catch (Exception ex) {
            android.util.Log.e("OrdersFragment", "Error setting up studentId listener: " + ex.getMessage());
        }
        
        // Also listen with userId field as fallback
        try {
            ordersListenerAlt = FirebaseFirestore.getInstance().collection("orders")
                .whereEqualTo("userId", studentId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, e) -> {
                    // Triple-check fragment state
                    if (!isFragmentActive) return;
                    if (getContext() == null || !isAdded()) return;
                    if (getActivity() == null || getActivity().isFinishing() || getActivity().isDestroyed()) return;
                    
                    // Ensure we're on the main thread
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            try {
                                if (swipeRefreshLayout != null) {
                                    swipeRefreshLayout.setRefreshing(false);
                                }
                                
                                if (e != null) {
                                    android.util.Log.w("OrdersFragment", "Error loading orders (userId): " + e.getMessage());
                                    return;
                                }
                                
                                if (snapshot != null && isAdded() && getContext() != null) {
                                    ordersFromUserId.clear();
                                    for (DocumentSnapshot doc : snapshot.getDocuments()) {
                                        Order order = parseOrderFromDocument(doc);
                                        if (order != null) {
                                            ordersFromUserId.put(order.getId(), order);
                                        }
                                    }
                                    android.util.Log.d("OrdersFragment", "Loaded " + ordersFromUserId.size() + " orders from userId query");
                                    safelyMergeAndDisplayOrders();
                                }
                            } catch (Exception ex) {
                                android.util.Log.e("OrdersFragment", "Error in userId listener: " + ex.getMessage());
                                ex.printStackTrace();
                            }
                        });
                    }
                });
        } catch (Exception ex) {
            android.util.Log.e("OrdersFragment", "Error setting up userId listener: " + ex.getMessage());
        }
    }
    
    private void safelyMergeAndDisplayOrders() {
        if (!isFragmentActive || getContext() == null || !isAdded()) return;
        if (getActivity() == null || getActivity().isFinishing() || getActivity().isDestroyed()) return;
        
        try {
            // Hide loading overlay when data arrives
            hideLoading();
            
            // Merge orders from both sources, avoiding duplicates
            Map<String, Order> mergedOrders = new HashMap<>();
            mergedOrders.putAll(ordersFromStudentId);
            mergedOrders.putAll(ordersFromUserId);
            
            // Create new list
            List<Order> newOrders = new ArrayList<>(mergedOrders.values());
            
            // Sort by timestamp (newest first)
            newOrders.sort((o1, o2) -> Long.compare(o2.getTimestamp(), o1.getTimestamp()));
            
            // Update the main list atomically
            allOrders.clear();
            allOrders.addAll(newOrders);
            
            android.util.Log.d("OrdersFragment", "Merged " + allOrders.size() + " total orders");
            
            safelyFilterOrders();
            safelyUpdateOrderCount();
        } catch (Exception e) {
            android.util.Log.e("OrdersFragment", "Error merging orders: " + e.getMessage());
            e.printStackTrace();
            hideLoading(); // Also hide on error
        }
    }
    
    private void safelyFilterOrders() {
        if (!isFragmentActive || getContext() == null || !isAdded()) return;
        if (getActivity() == null || getActivity().isFinishing() || getActivity().isDestroyed()) return;
        
        try {
            List<Order> newFilteredOrders = new ArrayList<>();
            
            for (Order order : allOrders) {
                String status = order.getStatus() != null ? order.getStatus().toLowerCase() : "";
                boolean isActive = !status.equals("delivered") && !status.equals("cancelled");
                
                if (showingActiveOrders && isActive) {
                    newFilteredOrders.add(order);
                } else if (!showingActiveOrders && !isActive) {
                    newFilteredOrders.add(order);
                }
            }
            
            // Update the list atomically
            filteredOrders.clear();
            filteredOrders.addAll(newFilteredOrders);
            
            android.util.Log.d("OrdersFragment", "Filtered to " + filteredOrders.size() + " orders (showingActive=" + showingActiveOrders + ")");
            
            // Update adapter on main thread
            if (adapter != null) {
                adapter.setShowActiveOrders(showingActiveOrders);
                adapter.notifyDataSetChanged();
            }
            
            safelyUpdateEmptyState();
        } catch (Exception e) {
            android.util.Log.e("OrdersFragment", "Error filtering orders: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void safelyUpdateEmptyState() {
        if (!isFragmentActive || getContext() == null || !isAdded()) return;
        
        try {
            if (filteredOrders.isEmpty()) {
                if (emptyStateLayout != null) emptyStateLayout.setVisibility(View.VISIBLE);
                if (ordersRecyclerView != null) ordersRecyclerView.setVisibility(View.GONE);
                
                if (showingActiveOrders) {
                    if (emptyTitleText != null) emptyTitleText.setText("No Active Orders");
                    if (emptySubtitleText != null) emptySubtitleText.setText("Your active orders will appear here");
                    if (browseStoresButton != null) browseStoresButton.setVisibility(View.VISIBLE);
                } else {
                    if (emptyTitleText != null) emptyTitleText.setText("No Order History");
                    if (emptySubtitleText != null) emptySubtitleText.setText("Your completed orders will appear here");
                    if (browseStoresButton != null) browseStoresButton.setVisibility(View.GONE);
                }
            } else {
                if (emptyStateLayout != null) emptyStateLayout.setVisibility(View.GONE);
                if (ordersRecyclerView != null) ordersRecyclerView.setVisibility(View.VISIBLE);
            }
        } catch (Exception e) {
            android.util.Log.e("OrdersFragment", "Error updating empty state: " + e.getMessage());
        }
    }
    
    private void safelyUpdateOrderCount() {
        if (!isFragmentActive || getContext() == null || !isAdded()) return;
        
        try {
            int activeCount = 0;
            for (Order order : allOrders) {
                String status = order.getStatus() != null ? order.getStatus().toLowerCase() : "";
                if (!status.equals("delivered") && !status.equals("cancelled")) {
                    activeCount++;
                }
            }
            
            if (orderCountTextView != null) {
                if (activeCount > 0) {
                    orderCountTextView.setText(activeCount + " active order" + (activeCount > 1 ? "s" : ""));
                } else {
                    orderCountTextView.setText("Track your food orders");
                }
            }
        } catch (Exception e) {
            android.util.Log.e("OrdersFragment", "Error updating order count: " + e.getMessage());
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
        Intent intent = new Intent(getActivity(), OrderTrackingActivity.class);
        intent.putExtra("orderId", order.getId());
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (ordersListener != null) {
            ordersListener.remove();
            ordersListener = null;
        }
        if (ordersListenerAlt != null) {
            ordersListenerAlt.remove();
            ordersListenerAlt = null;
        }
    }
}