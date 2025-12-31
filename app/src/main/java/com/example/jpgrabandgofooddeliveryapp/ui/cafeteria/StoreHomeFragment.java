package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.Order;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Collections;

public class StoreHomeFragment extends Fragment {
    private static final String TAG = "StoreHomeFragment";
    
    private String storeName;
    private String storeIdKey; // Store ID in key format (e.g., "aling_nena_store")
    private FirebaseFirestore db;
    
    // Views
    private TextView welcomeText;
    private TextView greetingText;
    private TextView todayEarningsValue;
    private TextView earningsChange;
    private TextView activeOrdersValue;
    private TextView weeklyTotalText;
    private LinearLayout chartContainer;
    private LinearLayout dayLabelsContainer;
    private LinearLayout topSellingContainer;
    private LinearLayout recentOrdersContainer;
    
    // Filter chips
    private MaterialCardView filterAll, filterPending, filterPreparing, filterReady, filterDelivered;
    private String currentFilter = "all";
    
    // Data
    private List<Order> allOrders = new ArrayList<>();
    private List<Order> filteredOrders = new ArrayList<>();
    private Map<String, Integer> itemSalesCount = new HashMap<>();
    private double[] weeklySales = new double[7];
    private double todayEarnings = 0;
    private double yesterdayEarnings = 0;
    private int activeOrderCount = 0;
    
    // Real-time listener
    private ListenerRegistration ordersListener;
    
    private NumberFormat currencyFormat;

    public static StoreHomeFragment newInstance(int storeId) {
        StoreHomeFragment fragment = new StoreHomeFragment();
        Bundle args = new Bundle();
        args.putInt("storeId", storeId);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = FirebaseFirestore.getInstance();
        currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_store_home, container, false);

        loadStoreData();
        initViews(view);
        setupClickListeners(view);
        setupFilterChips();
        updateGreeting();
        loadDashboardData();

        return view;
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Start real-time listener when returning to this fragment
        startOrdersListener();
    }
    
    @Override
    public void onPause() {
        super.onPause();
        // Stop listener when fragment is not visible
        stopOrdersListener();
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopOrdersListener();
    }
    
    private void startOrdersListener() {
        // Stop existing listener if any
        stopOrdersListener();
        
        // Start real-time listener for orders
        ordersListener = db.collection("orders")
            .whereEqualTo("storeId", storeIdKey)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener((snapshots, error) -> {
                // Critical: Check fragment is still attached before updating UI
                if (!isAdded() || getContext() == null || getActivity() == null) return;
                if (getActivity().isFinishing() || getActivity().isDestroyed()) return;
                
                if (error != null) {
                    Log.e(TAG, "Error listening to orders", error);
                    return;
                }
                
                try {
                    if (snapshots != null) {
                        processDashboardData(snapshots.getDocuments());
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Error processing dashboard data", e);
                }
            });
    }
    
    private void stopOrdersListener() {
        if (ordersListener != null) {
            ordersListener.remove();
            ordersListener = null;
        }
    }
    
    private void processDashboardData(List<DocumentSnapshot> documents) {
        // Get current week's date range
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        
        // Get start of week (Sunday)
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        Date weekStart = calendar.getTime();
        
        // Today's start
        Calendar todayCalendar = Calendar.getInstance();
        todayCalendar.set(Calendar.HOUR_OF_DAY, 0);
        todayCalendar.set(Calendar.MINUTE, 0);
        todayCalendar.set(Calendar.SECOND, 0);
        Date todayStart = todayCalendar.getTime();
        
        // Yesterday's start
        todayCalendar.add(Calendar.DAY_OF_MONTH, -1);
        Date yesterdayStart = todayCalendar.getTime();
        
        // Reset data
        allOrders.clear();
        itemSalesCount.clear();
        weeklySales = new double[7];
        todayEarnings = 0;
        yesterdayEarnings = 0;
        activeOrderCount = 0;
        
        for (DocumentSnapshot doc : documents) {
            Order order = doc.toObject(Order.class);
            if (order != null) {
                order.setId(doc.getId());
                allOrders.add(order);
                
                // Calculate earnings
                processOrderForStats(order, todayStart, yesterdayStart, weekStart);
            }
        }
        
        // Update UI
        updateDashboardUI();
        filterOrders();
        displayRecentOrders();
        displayWeeklyChart();
        displayTopSellingItems();
    }

    private void loadDashboardData() {
        // Get current week's date range
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        
        // Get start of week (Sunday)
        calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY);
        Date weekStart = calendar.getTime();
        
        // Get end of week (Saturday)
        calendar.add(Calendar.DAY_OF_WEEK, 7);
        Date weekEnd = calendar.getTime();
        
        // Today's start
        Calendar todayCalendar = Calendar.getInstance();
        todayCalendar.set(Calendar.HOUR_OF_DAY, 0);
        todayCalendar.set(Calendar.MINUTE, 0);
        todayCalendar.set(Calendar.SECOND, 0);
        Date todayStart = todayCalendar.getTime();
        
        // Yesterday's start
        todayCalendar.add(Calendar.DAY_OF_MONTH, -1);
        Date yesterdayStart = todayCalendar.getTime();
        
        // Reset data
        allOrders.clear();
        itemSalesCount.clear();
        weeklySales = new double[7];
        todayEarnings = 0;
        yesterdayEarnings = 0;
        activeOrderCount = 0;
        
        // Query orders for this store
        db.collection("orders")
            .whereEqualTo("storeId", storeIdKey)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                    Order order = doc.toObject(Order.class);
                    if (order != null) {
                        order.setId(doc.getId());
                        allOrders.add(order);
                        
                        // Calculate earnings
                        processOrderForStats(order, todayStart, yesterdayStart, weekStart);
                    }
                }
                
                // Update UI
                updateDashboardUI();
                filterOrders();
                displayRecentOrders();
                displayWeeklyChart();
                displayTopSellingItems();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error loading orders", e);
            });
    }

    private void initViews(View view) {
        welcomeText = view.findViewById(R.id.welcomeText);
        greetingText = view.findViewById(R.id.greetingText);
        todayEarningsValue = view.findViewById(R.id.todayEarningsValue);
        earningsChange = view.findViewById(R.id.earningsChange);
        activeOrdersValue = view.findViewById(R.id.activeOrdersValue);
        weeklyTotalText = view.findViewById(R.id.weeklyTotalText);
        chartContainer = view.findViewById(R.id.chartContainer);
        dayLabelsContainer = view.findViewById(R.id.dayLabelsContainer);
        topSellingContainer = view.findViewById(R.id.topSellingContainer);
        recentOrdersContainer = view.findViewById(R.id.recentOrdersContainer);
        
        // Filter chips
        filterAll = view.findViewById(R.id.filterAll);
        filterPending = view.findViewById(R.id.filterPending);
        filterPreparing = view.findViewById(R.id.filterPreparing);
        filterReady = view.findViewById(R.id.filterReady);
        filterDelivered = view.findViewById(R.id.filterDelivered);
        
        welcomeText.setText(storeName);
    }
    
    private void setupClickListeners(View view) {
        // Quick action cards
        MaterialCardView menuCard = view.findViewById(R.id.menuCard);
        MaterialCardView ordersCard = view.findViewById(R.id.ordersCard);
        MaterialCardView analyticsCard = view.findViewById(R.id.analyticsCard);
        TextView viewAllMenuText = view.findViewById(R.id.viewAllMenuText);
        TextView viewAllOrdersText = view.findViewById(R.id.viewAllOrdersText);
        MaterialCardView activeOrdersCard = view.findViewById(R.id.activeOrdersCard);

        menuCard.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MenuManagementActivity.class);
            intent.putExtra("storeId", storeIdKey);
            startActivity(intent);
        });

        ordersCard.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), OrderManagementActivity.class);
            intent.putExtra("storeId", storeIdKey);
            startActivity(intent);
        });
        
        analyticsCard.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AnalyticsActivity.class);
            startActivity(intent);
        });
        
        viewAllMenuText.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), MenuManagementActivity.class);
            intent.putExtra("storeId", storeIdKey);
            startActivity(intent);
        });
        
        viewAllOrdersText.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), OrderManagementActivity.class);
            intent.putExtra("storeId", storeIdKey);
            startActivity(intent);
        });
        
        activeOrdersCard.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), OrderManagementActivity.class);
            intent.putExtra("storeId", storeIdKey);
            intent.putExtra("filter", "active");
            startActivity(intent);
        });
    }
    
    private void setupFilterChips() {
        View.OnClickListener filterClickListener = v -> {
            // Reset all chips
            setChipSelected(filterAll, false);
            setChipSelected(filterPending, false);
            setChipSelected(filterPreparing, false);
            setChipSelected(filterReady, false);
            setChipSelected(filterDelivered, false);
            
            // Set selected chip
            setChipSelected((MaterialCardView) v, true);
            
            // Update filter
            if (v == filterAll) currentFilter = "all";
            else if (v == filterPending) currentFilter = "pending";
            else if (v == filterPreparing) currentFilter = "preparing";
            else if (v == filterReady) currentFilter = "ready";
            else if (v == filterDelivered) currentFilter = "delivered";
            
            filterOrders();
            displayRecentOrders();
        };
        
        filterAll.setOnClickListener(filterClickListener);
        filterPending.setOnClickListener(filterClickListener);
        filterPreparing.setOnClickListener(filterClickListener);
        filterReady.setOnClickListener(filterClickListener);
        filterDelivered.setOnClickListener(filterClickListener);
    }
    
    private void setChipSelected(MaterialCardView chip, boolean selected) {
        if (selected) {
            chip.setCardBackgroundColor(Color.parseColor("#1E40AF"));
            ((TextView) chip.getChildAt(0)).setTextColor(Color.WHITE);
        } else {
            chip.setCardBackgroundColor(Color.parseColor("#F1F5F9"));
            ((TextView) chip.getChildAt(0)).setTextColor(Color.parseColor("#64748B"));
        }
    }
    
    private void updateGreeting() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        
        String greeting;
        if (hour < 12) {
            greeting = "Good morning 👋";
        } else if (hour < 17) {
            greeting = "Good afternoon 👋";
        } else {
            greeting = "Good evening 👋";
        }
        
        if (greetingText != null) {
            greetingText.setText(greeting);
        }
    }
    
    private void processOrderForStats(Order order, Date todayStart, Date yesterdayStart, Date weekStart) {
        long orderTimestamp = order.getTimestamp();
        if (orderTimestamp == 0) return;
        
        Date orderDate = new Date(orderTimestamp);
        String status = order.getStatus();
        boolean isCompleted = "delivered".equals(status);
        
        // Count active orders
        if ("pending".equals(status) || "preparing".equals(status) || 
            "ready".equals(status) || "out_for_delivery".equals(status)) {
            activeOrderCount++;
        }
        
        // Calculate earnings (only count delivered orders)
        if (isCompleted) {
            double amount = order.getTotalAmount();
            
            // Today's earnings
            if (orderDate.after(todayStart) || orderDate.equals(todayStart)) {
                todayEarnings += amount;
            }
            
            // Yesterday's earnings
            if (orderDate.after(yesterdayStart) && orderDate.before(todayStart)) {
                yesterdayEarnings += amount;
            }
            
            // Weekly earnings by day
            if (orderDate.after(weekStart) || orderDate.equals(weekStart)) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(orderDate);
                int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK) - 1; // 0 = Sunday
                weeklySales[dayOfWeek] += amount;
            }
            
            // Track item sales
            if (order.getItems() != null) {
                for (com.example.jpgrabandgofooddeliveryapp.data.CartItem item : order.getItems()) {
                    String itemName = item.getMenuItemName();
                    int quantity = item.getQuantity();
                    itemSalesCount.put(itemName, itemSalesCount.getOrDefault(itemName, 0) + quantity);
                }
            }
        }
    }
    
    private void updateDashboardUI() {
        // Today's earnings
        todayEarningsValue.setText(formatCurrency(todayEarnings));
        
        // Earnings change percentage
        if (yesterdayEarnings > 0) {
            double changePercent = ((todayEarnings - yesterdayEarnings) / yesterdayEarnings) * 100;
            if (changePercent >= 0) {
                earningsChange.setText("↑ " + String.format("%.0f", changePercent) + "% vs yesterday");
                earningsChange.setTextColor(Color.parseColor("#22C55E"));
            } else {
                earningsChange.setText("↓ " + String.format("%.0f", Math.abs(changePercent)) + "% vs yesterday");
                earningsChange.setTextColor(Color.parseColor("#EF4444"));
            }
        } else if (todayEarnings > 0) {
            earningsChange.setText("↑ New sales today!");
            earningsChange.setTextColor(Color.parseColor("#22C55E"));
        } else {
            earningsChange.setText("No sales yet today");
            earningsChange.setTextColor(Color.parseColor("#64748B"));
        }
        
        // Active orders
        activeOrdersValue.setText(String.valueOf(activeOrderCount));
        
        // Weekly total
        double weeklyTotal = 0;
        for (double sale : weeklySales) {
            weeklyTotal += sale;
        }
        weeklyTotalText.setText(formatCurrency(weeklyTotal));
    }
    
    private void filterOrders() {
        filteredOrders.clear();
        
        for (Order order : allOrders) {
            if ("all".equals(currentFilter) || currentFilter.equals(order.getStatus())) {
                filteredOrders.add(order);
            }
        }
    }
    
    private void displayWeeklyChart() {
        chartContainer.removeAllViews();
        dayLabelsContainer.removeAllViews();
        
        String[] dayLabels = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        
        // Find max value for scaling
        double maxSale = 1;
        for (double sale : weeklySales) {
            if (sale > maxSale) maxSale = sale;
        }
        
        int todayDayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1;
        
        for (int i = 0; i < 7; i++) {
            // Create bar container
            LinearLayout barColumn = new LinearLayout(requireContext());
            barColumn.setOrientation(LinearLayout.VERTICAL);
            barColumn.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams columnParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            columnParams.setMargins(4, 0, 4, 0);
            barColumn.setLayoutParams(columnParams);
            
            // Value label above bar
            TextView valueLabel = new TextView(requireContext());
            String valueText;
            if (weeklySales[i] >= 1000) {
                valueText = String.format(java.util.Locale.getDefault(), "%.1fK", weeklySales[i] / 1000);
            } else if (weeklySales[i] > 0) {
                valueText = String.format(java.util.Locale.getDefault(), "%.0f", weeklySales[i]);
            } else {
                valueText = "";
            }
            valueLabel.setText(valueText);
            valueLabel.setTextSize(8);
            valueLabel.setTextColor(Color.parseColor("#64748B"));
            valueLabel.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams valueLabelParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            valueLabelParams.bottomMargin = (int) (2 * getResources().getDisplayMetrics().density);
            valueLabel.setLayoutParams(valueLabelParams);
            
            // Calculate bar height (80dp max)
            int maxHeight = (int) (90 * getResources().getDisplayMetrics().density);
            int barHeight = weeklySales[i] > 0 ? 
                (int) ((weeklySales[i] / maxSale) * maxHeight) : 
                (int) (8 * getResources().getDisplayMetrics().density);
            
            // Create bar
            View bar = new View(requireContext());
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                (int) (28 * getResources().getDisplayMetrics().density), barHeight);
            bar.setLayoutParams(barParams);
            
            // Bar color with gradient effect
            GradientDrawable drawable = new GradientDrawable();
            drawable.setCornerRadius(10 * getResources().getDisplayMetrics().density);
            if (i == todayDayOfWeek) {
                // Today - solid blue with gradient
                drawable.setOrientation(GradientDrawable.Orientation.BOTTOM_TOP);
                drawable.setColors(new int[]{Color.parseColor("#1E40AF"), Color.parseColor("#3B82F6")});
            } else if (weeklySales[i] > 0) {
                // Has sales - light blue gradient
                drawable.setOrientation(GradientDrawable.Orientation.BOTTOM_TOP);
                drawable.setColors(new int[]{Color.parseColor("#93C5FD"), Color.parseColor("#BFDBFE")});
            } else {
                drawable.setColor(Color.parseColor("#E2E8F0"));
            }
            bar.setBackground(drawable);
            
            barColumn.addView(valueLabel);
            barColumn.addView(bar);
            chartContainer.addView(barColumn);
            
            // Create day label
            TextView label = new TextView(requireContext());
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            label.setLayoutParams(labelParams);
            label.setText(dayLabels[i]);
            label.setGravity(Gravity.CENTER);
            label.setTextSize(11);
            label.setTextColor(i == todayDayOfWeek ? 
                Color.parseColor("#1E40AF") : Color.parseColor("#64748B"));
            if (i == todayDayOfWeek) {
                label.setTypeface(null, android.graphics.Typeface.BOLD);
            }
            dayLabelsContainer.addView(label);
        }
    }
    
    private void displayTopSellingItems() {
        topSellingContainer.removeAllViews();
        
        if (itemSalesCount.isEmpty()) {
            // Show empty state
            TextView emptyText = new TextView(requireContext());
            emptyText.setText("No sales data yet");
            emptyText.setTextColor(Color.parseColor("#64748B"));
            emptyText.setTextSize(14);
            emptyText.setPadding(0, 16, 0, 16);
            topSellingContainer.addView(emptyText);
            return;
        }
        
        // Sort items by sales count
        List<Map.Entry<String, Integer>> sortedItems = new ArrayList<>(itemSalesCount.entrySet());
        Collections.sort(sortedItems, (a, b) -> b.getValue().compareTo(a.getValue()));
        
        // Display top 5 items
        int rank = 1;
        for (Map.Entry<String, Integer> entry : sortedItems) {
            if (rank > 5) break;
            
            MaterialCardView itemCard = createTopSellingItemCard(rank, entry.getKey(), entry.getValue());
            topSellingContainer.addView(itemCard);
            rank++;
        }
    }
    
    private MaterialCardView createTopSellingItemCard(int rank, String itemName, int quantity) {
        MaterialCardView card = new MaterialCardView(requireContext());
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, (int) (8 * getResources().getDisplayMetrics().density));
        card.setLayoutParams(cardParams);
        card.setRadius(12 * getResources().getDisplayMetrics().density);
        card.setCardElevation(2 * getResources().getDisplayMetrics().density);
        card.setCardBackgroundColor(Color.WHITE);
        
        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setGravity(Gravity.CENTER_VERTICAL);
        int padding = (int) (14 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding, padding, padding);
        
        // Rank badge
        TextView rankBadge = new TextView(requireContext());
        LinearLayout.LayoutParams rankParams = new LinearLayout.LayoutParams(
            (int) (28 * getResources().getDisplayMetrics().density),
            (int) (28 * getResources().getDisplayMetrics().density));
        rankBadge.setLayoutParams(rankParams);
        rankBadge.setText(String.valueOf(rank));
        rankBadge.setGravity(Gravity.CENTER);
        rankBadge.setTextColor(Color.WHITE);
        rankBadge.setTextSize(12);
        rankBadge.setTypeface(null, android.graphics.Typeface.BOLD);
        
        GradientDrawable rankDrawable = new GradientDrawable();
        rankDrawable.setShape(GradientDrawable.OVAL);
        if (rank == 1) {
            rankDrawable.setColor(Color.parseColor("#F59E0B")); // Gold
        } else if (rank == 2) {
            rankDrawable.setColor(Color.parseColor("#9CA3AF")); // Silver
        } else if (rank == 3) {
            rankDrawable.setColor(Color.parseColor("#CD7F32")); // Bronze
        } else {
            rankDrawable.setColor(Color.parseColor("#1E40AF"));
        }
        rankBadge.setBackground(rankDrawable);
        content.addView(rankBadge);
        
        // Item name
        TextView nameText = new TextView(requireContext());
        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        nameParams.setMargins((int) (12 * getResources().getDisplayMetrics().density), 0, 0, 0);
        nameText.setLayoutParams(nameParams);
        nameText.setText(itemName);
        nameText.setTextColor(Color.parseColor("#1E293B"));
        nameText.setTextSize(14);
        nameText.setMaxLines(1);
        content.addView(nameText);
        
        // Quantity
        TextView quantityText = new TextView(requireContext());
        quantityText.setText(quantity + " sold");
        quantityText.setTextColor(Color.parseColor("#64748B"));
        quantityText.setTextSize(13);
        content.addView(quantityText);
        
        card.addView(content);
        return card;
    }
    
    private void displayRecentOrders() {
        recentOrdersContainer.removeAllViews();
        
        if (filteredOrders.isEmpty()) {
            // Show empty state
            TextView emptyText = new TextView(requireContext());
            if ("all".equals(currentFilter)) {
                emptyText.setText("No orders yet");
            } else {
                emptyText.setText("No " + currentFilter + " orders");
            }
            emptyText.setTextColor(Color.parseColor("#64748B"));
            emptyText.setTextSize(14);
            emptyText.setPadding(0, 24, 0, 24);
            recentOrdersContainer.addView(emptyText);
            return;
        }
        
        // Display up to 5 recent orders
        int count = 0;
        for (Order order : filteredOrders) {
            if (count >= 5) break;
            
            MaterialCardView orderCard = createOrderCard(order);
            recentOrdersContainer.addView(orderCard);
            count++;
        }
    }
    
    private MaterialCardView createOrderCard(Order order) {
        MaterialCardView card = new MaterialCardView(requireContext());
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, (int) (10 * getResources().getDisplayMetrics().density));
        card.setLayoutParams(cardParams);
        card.setRadius(14 * getResources().getDisplayMetrics().density);
        card.setCardElevation(3 * getResources().getDisplayMetrics().density);
        card.setCardBackgroundColor(Color.WHITE);
        card.setClickable(true);
        card.setFocusable(true);
        
        card.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), OrderManagementActivity.class);
            intent.putExtra("storeId", storeIdKey);
            intent.putExtra("orderId", order.getId());
            startActivity(intent);
        });
        
        LinearLayout content = new LinearLayout(requireContext());
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (14 * getResources().getDisplayMetrics().density);
        content.setPadding(padding, padding, padding, padding);
        
        // Top row: Order ID and Status
        LinearLayout topRow = new LinearLayout(requireContext());
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        
        TextView orderIdText = new TextView(requireContext());
        LinearLayout.LayoutParams idParams = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        orderIdText.setLayoutParams(idParams);
        String orderId = order.getId();
        if (orderId != null && orderId.length() > 8) {
            orderId = "#" + orderId.substring(0, 8).toUpperCase();
        } else {
            orderId = "#" + (orderId != null ? orderId.toUpperCase() : "N/A");
        }
        orderIdText.setText(orderId);
        orderIdText.setTextColor(Color.parseColor("#1E293B"));
        orderIdText.setTextSize(14);
        orderIdText.setTypeface(null, android.graphics.Typeface.BOLD);
        topRow.addView(orderIdText);
        
        // Status badge
        TextView statusBadge = new TextView(requireContext());
        statusBadge.setText(getStatusLabel(order.getStatus()));
        statusBadge.setTextSize(11);
        statusBadge.setTypeface(null, android.graphics.Typeface.BOLD);
        int badgePadding = (int) (8 * getResources().getDisplayMetrics().density);
        statusBadge.setPadding(badgePadding, 4, badgePadding, 4);
        
        GradientDrawable statusDrawable = new GradientDrawable();
        statusDrawable.setCornerRadius(12 * getResources().getDisplayMetrics().density);
        int[] statusColors = getStatusColors(order.getStatus());
        statusDrawable.setColor(statusColors[0]);
        statusBadge.setTextColor(statusColors[1]);
        statusBadge.setBackground(statusDrawable);
        topRow.addView(statusBadge);
        
        content.addView(topRow);
        
        // Customer name
        TextView customerText = new TextView(requireContext());
        customerText.setText(order.getStudentName() != null ? order.getStudentName() : "Customer");
        customerText.setTextColor(Color.parseColor("#64748B"));
        customerText.setTextSize(13);
        LinearLayout.LayoutParams customerParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        customerParams.setMargins(0, (int) (6 * getResources().getDisplayMetrics().density), 0, 0);
        customerText.setLayoutParams(customerParams);
        content.addView(customerText);
        
        // Bottom row: Items count and Total
        LinearLayout bottomRow = new LinearLayout(requireContext());
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams bottomParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bottomParams.setMargins(0, (int) (8 * getResources().getDisplayMetrics().density), 0, 0);
        bottomRow.setLayoutParams(bottomParams);
        
        int itemCount = order.getItems() != null ? order.getItems().size() : 0;
        TextView itemsText = new TextView(requireContext());
        LinearLayout.LayoutParams itemsParams = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        itemsText.setLayoutParams(itemsParams);
        itemsText.setText("📦 " + itemCount + (itemCount == 1 ? " item" : " items"));
        itemsText.setTextColor(Color.parseColor("#64748B"));
        itemsText.setTextSize(12);
        bottomRow.addView(itemsText);
        
        TextView totalText = new TextView(requireContext());
        totalText.setText(formatCurrency(order.getTotalAmount()));
        totalText.setTextColor(Color.parseColor("#1E293B"));
        totalText.setTextSize(15);
        totalText.setTypeface(null, android.graphics.Typeface.BOLD);
        bottomRow.addView(totalText);
        
        content.addView(bottomRow);
        
        card.addView(content);
        return card;
    }
    
    private String getStatusLabel(String status) {
        if (status == null) return "Unknown";
        switch (status) {
            case "pending": return "Pending";
            case "preparing": return "Preparing";
            case "ready": return "Ready";
            case "out_for_delivery": return "Delivering";
            case "delivered": return "Delivered";
            case "cancelled": return "Cancelled";
            default: return status;
        }
    }
    
    private int[] getStatusColors(String status) {
        // Returns [backgroundColor, textColor]
        if (status == null) return new int[]{Color.parseColor("#F1F5F9"), Color.parseColor("#64748B")};
        
        switch (status) {
            case "pending":
                return new int[]{Color.parseColor("#FEF3C7"), Color.parseColor("#D97706")};
            case "preparing":
                return new int[]{Color.parseColor("#DBEAFE"), Color.parseColor("#1D4ED8")};
            case "ready":
                return new int[]{Color.parseColor("#D1FAE5"), Color.parseColor("#059669")};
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
    
    private String formatCurrency(double amount) {
        return String.format("₱%.2f", amount);
    }

    private void loadStoreData() {
        SharedPreferences prefs = requireActivity().getSharedPreferences("store_session", requireActivity().MODE_PRIVATE);
        storeName = prefs.getString("storeName", "Store");
        // Convert store name to key format (e.g., "Aling Nena Store" -> "aling_nena_store")
        storeIdKey = storeName.toLowerCase().replace("'", "").replace(" ", "_");
    }
}