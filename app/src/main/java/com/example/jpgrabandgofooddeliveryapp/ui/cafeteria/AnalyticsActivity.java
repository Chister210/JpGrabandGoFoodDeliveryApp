package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.jpgrabandgofooddeliveryapp.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AnalyticsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private int storeId;
    private String storeName;

    // UI Elements
    private TextView totalRevenueText, revenueChangeText;
    private TextView totalOrdersText, ordersChangeText;
    private TextView avgOrderText, completionRateText;
    private LinearLayout salesChartContainer, salesChartLabels;
    private LinearLayout statusDistributionContainer;
    private LinearLayout topSellingContainer;
    private LinearLayout peakHoursContainer, peakHoursLabels;
    private LinearLayout periodChipsContainer;

    // Data
    private String selectedPeriod = "7d"; // Default: 7 days
    private List<DocumentSnapshot> allOrders = new ArrayList<>();

    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "PH"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        db = FirebaseFirestore.getInstance();

        // Get store ID and name
        SharedPreferences prefs = getSharedPreferences("store_session", MODE_PRIVATE);
        storeId = prefs.getInt("storeId", -1);
        storeName = prefs.getString("storeName", "");

        if (storeId == -1 || storeName.isEmpty()) {
            Toast.makeText(this, "Store not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupToolbar();
        initViews();
        setupPeriodChips();
        loadAnalyticsData();
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void initViews() {
        totalRevenueText = findViewById(R.id.totalRevenueText);
        revenueChangeText = findViewById(R.id.revenueChangeText);
        totalOrdersText = findViewById(R.id.totalOrdersText);
        ordersChangeText = findViewById(R.id.ordersChangeText);
        avgOrderText = findViewById(R.id.avgOrderText);
        completionRateText = findViewById(R.id.completionRateText);
        salesChartContainer = findViewById(R.id.salesChartContainer);
        salesChartLabels = findViewById(R.id.salesChartLabels);
        statusDistributionContainer = findViewById(R.id.statusDistributionContainer);
        topSellingContainer = findViewById(R.id.topSellingContainer);
        peakHoursContainer = findViewById(R.id.peakHoursContainer);
        peakHoursLabels = findViewById(R.id.peakHoursLabels);
        periodChipsContainer = findViewById(R.id.periodChipsContainer);
    }

    private void setupPeriodChips() {
        String[] periods = {"Today", "7 Days", "30 Days", "90 Days"};
        String[] periodCodes = {"1d", "7d", "30d", "90d"};

        periodChipsContainer.removeAllViews();

        for (int i = 0; i < periods.length; i++) {
            final String periodCode = periodCodes[i];
            TextView chip = createPeriodChip(periods[i], periodCode.equals(selectedPeriod));

            chip.setOnClickListener(v -> {
                selectedPeriod = periodCode;
                setupPeriodChips();
                loadAnalyticsData();
            });

            periodChipsContainer.addView(chip);
        }
    }

    private TextView createPeriodChip(String text, boolean isSelected) {
        TextView chip = new TextView(this);
        chip.setText(text);
        chip.setTextSize(13);
        chip.setPadding(32, 16, 32, 16);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 12, 0);
        chip.setLayoutParams(params);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(50);

        if (isSelected) {
            bg.setColor(Color.parseColor("#1E40AF"));
            chip.setTextColor(Color.WHITE);
        } else {
            bg.setColor(Color.parseColor("#E2E8F0"));
            chip.setTextColor(Color.parseColor("#64748B"));
        }

        chip.setBackground(bg);
        return chip;
    }

    private void loadAnalyticsData() {
        // Calculate date range
        Calendar cal = Calendar.getInstance();

        int days = 7;
        switch (selectedPeriod) {
            case "1d": days = 1; break;
            case "7d": days = 7; break;
            case "30d": days = 30; break;
            case "90d": days = 90; break;
        }
        
        final int finalDays = days;

        cal.add(Calendar.DAY_OF_YEAR, -days);
        final long startTimestamp = cal.getTimeInMillis();

        // Convert store name to store ID format used in orders (e.g., "Aling Nena Store" -> "aling_nena_store")
        String storeIdKey = storeName.toLowerCase()
                .replace("'", "")
                .replace(" ", "_");
        
        // Also try numeric storeId as fallback
        String numericStoreId = String.valueOf(storeId);
        
        Log.d("Analytics", "Loading analytics - storeName: " + storeName + ", storeIdKey: " + storeIdKey + ", numericStoreId: " + numericStoreId);

        // Query ALL orders first to see what storeIds exist, then filter
        db.collection("orders")
                .addSnapshotListener((querySnapshot, error) -> {
                    if (error != null) {
                        Log.e("Analytics", "Query error: " + error.getMessage());
                        Toast.makeText(this, "Failed to load analytics: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }
                    
                    if (querySnapshot != null) {
                        Log.d("Analytics", "Total orders in database: " + querySnapshot.size());
                        
                        // Filter by storeId and timestamp in memory
                        allOrders = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            String orderStoreId = doc.getString("storeId");
                            String orderStoreName = doc.getString("storeName");
                            Long timestamp = doc.getLong("timestamp");
                            
                            Log.d("Analytics", "Order: " + doc.getId() + ", storeId: " + orderStoreId + ", storeName: " + orderStoreName);
                            
                            // Match by storeId key format OR numeric storeId OR storeName
                            boolean storeMatches = (orderStoreId != null && 
                                (orderStoreId.equals(storeIdKey) || 
                                 orderStoreId.equals(numericStoreId) ||
                                 orderStoreId.equalsIgnoreCase(storeName)));
                            
                            // Also try matching by storeName field
                            if (!storeMatches && orderStoreName != null) {
                                storeMatches = orderStoreName.equalsIgnoreCase(storeName);
                            }
                            
                            if (storeMatches && timestamp != null && timestamp >= startTimestamp) {
                                allOrders.add(doc);
                                Log.d("Analytics", "Added order: " + doc.getId());
                            }
                        }
                        Log.d("Analytics", "Orders matching store and date: " + allOrders.size());
                        processAnalyticsData(finalDays);
                    }
                });
    }

    private void processAnalyticsData(int days) {
        double totalRevenue = 0;
        int totalOrders = allOrders.size();
        int completedOrders = 0;
        int cancelledOrders = 0;
        int pendingOrders = 0;
        int preparingOrders = 0;

        // Item sales tracking
        Map<String, Integer> itemSales = new HashMap<>();
        Map<String, Double> itemRevenue = new HashMap<>();

        // Hourly distribution (0-23)
        int[] hourlyOrders = new int[24];

        // Daily sales for chart
        Map<String, Double> dailySales = new HashMap<>();

        SimpleDateFormat dayFormat = new SimpleDateFormat("MM/dd", Locale.getDefault());

        for (DocumentSnapshot doc : allOrders) {
            // Revenue
            Double total = doc.getDouble("totalAmount");
            if (total == null) total = 0.0;

            String status = doc.getString("status");
            if (status == null) status = "pending";

            // Count by status
            switch (status.toLowerCase()) {
                case "delivered":
                case "completed":
                    completedOrders++;
                    totalRevenue += total;
                    break;
                case "cancelled":
                    cancelledOrders++;
                    break;
                case "pending":
                    pendingOrders++;
                    break;
                case "preparing":
                case "ready":
                    preparingOrders++;
                    break;
            }

            // Track hourly distribution - timestamp is stored as long (milliseconds)
            Long orderTimestamp = doc.getLong("timestamp");
            if (orderTimestamp != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTimeInMillis(orderTimestamp);
                int hour = cal.get(Calendar.HOUR_OF_DAY);
                hourlyOrders[hour]++;

                // Daily tracking
                Date orderDate = new Date(orderTimestamp);
                String dayKey = dayFormat.format(orderDate);
                dailySales.put(dayKey, dailySales.getOrDefault(dayKey, 0.0) + total);
            }

            // Track item sales
            List<Map<String, Object>> items = (List<Map<String, Object>>) doc.get("items");
            if (items != null) {
                for (Map<String, Object> item : items) {
                    String itemName = (String) item.get("name");
                    if (itemName == null) itemName = (String) item.get("menuItemName");
                    if (itemName == null) continue;

                    int qty = 1;
                    if (item.get("quantity") != null) {
                        if (item.get("quantity") instanceof Long) {
                            qty = ((Long) item.get("quantity")).intValue();
                        } else if (item.get("quantity") instanceof Integer) {
                            qty = (Integer) item.get("quantity");
                        }
                    }

                    itemSales.put(itemName, itemSales.getOrDefault(itemName, 0) + qty);

                    double price = 0;
                    if (item.get("price") != null) {
                        if (item.get("price") instanceof Double) {
                            price = (Double) item.get("price");
                        } else if (item.get("price") instanceof Long) {
                            price = ((Long) item.get("price")).doubleValue();
                        }
                    }
                    itemRevenue.put(itemName, itemRevenue.getOrDefault(itemName, 0.0) + (price * qty));
                }
            }
        }

        // Update UI
        updateSummaryStats(totalRevenue, totalOrders, completedOrders);
        updateStatusDistribution(pendingOrders, preparingOrders, completedOrders, cancelledOrders);
        updateSalesChart(dailySales, days);
        updateTopSellingItems(itemSales, itemRevenue);
        updatePeakHours(hourlyOrders);
    }

    private void updateSummaryStats(double totalRevenue, int totalOrders, int completedOrders) {
        totalRevenueText.setText(currencyFormat.format(totalRevenue));
        totalOrdersText.setText(String.valueOf(totalOrders));

        double avgOrder = totalOrders > 0 ? totalRevenue / totalOrders : 0;
        avgOrderText.setText(currencyFormat.format(avgOrder));

        double completionRate = totalOrders > 0 ? (completedOrders * 100.0 / totalOrders) : 0;
        completionRateText.setText(String.format(Locale.getDefault(), "%.0f%%", completionRate));

        // Change indicators (simplified - just show direction)
        if (totalOrders > 0) {
            revenueChangeText.setText("↑ Active period");
            revenueChangeText.setTextColor(Color.parseColor("#22C55E"));
            ordersChangeText.setText("↑ Active period");
            ordersChangeText.setTextColor(Color.parseColor("#1E40AF"));
        } else {
            revenueChangeText.setText("No data");
            revenueChangeText.setTextColor(Color.parseColor("#94A3B8"));
            ordersChangeText.setText("No data");
            ordersChangeText.setTextColor(Color.parseColor("#94A3B8"));
        }
    }

    private void updateStatusDistribution(int pending, int preparing, int completed, int cancelled) {
        statusDistributionContainer.removeAllViews();

        int total = pending + preparing + completed + cancelled;
        if (total == 0) total = 1; // Prevent division by zero

        addStatusBar("Pending", pending, total, "#FCD34D");
        addStatusBar("Preparing/Ready", preparing, total, "#60A5FA");
        addStatusBar("Completed", completed, total, "#22C55E");
        addStatusBar("Cancelled", cancelled, total, "#EF4444");
    }

    private void addStatusBar(String label, int count, int total, String color) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(0, 8, 0, 8);

        // Label row
        LinearLayout labelRow = new LinearLayout(this);
        labelRow.setOrientation(LinearLayout.HORIZONTAL);
        labelRow.setGravity(Gravity.CENTER_VERTICAL);

        // Color indicator
        View colorDot = new View(this);
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(12, 12);
        dotParams.setMargins(0, 0, 8, 0);
        colorDot.setLayoutParams(dotParams);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dotBg.setColor(Color.parseColor(color));
        colorDot.setBackground(dotBg);

        TextView labelText = new TextView(this);
        labelText.setText(label);
        labelText.setTextSize(13);
        labelText.setTextColor(Color.parseColor("#475569"));
        labelText.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView countText = new TextView(this);
        countText.setText(String.valueOf(count));
        countText.setTextSize(13);
        countText.setTextColor(Color.parseColor("#1E293B"));
        countText.setTypeface(null, android.graphics.Typeface.BOLD);

        labelRow.addView(colorDot);
        labelRow.addView(labelText);
        labelRow.addView(countText);

        // Progress bar
        LinearLayout progressBg = new LinearLayout(this);
        LinearLayout.LayoutParams progressBgParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 8);
        progressBgParams.topMargin = 6;
        progressBg.setLayoutParams(progressBgParams);

        GradientDrawable bgDrawable = new GradientDrawable();
        bgDrawable.setCornerRadius(4);
        bgDrawable.setColor(Color.parseColor("#E2E8F0"));
        progressBg.setBackground(bgDrawable);

        View progressFill = new View(this);
        int percentage = (int) ((count * 100.0) / total);
        LinearLayout.LayoutParams fillParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT);
        fillParams.weight = percentage;
        progressFill.setLayoutParams(fillParams);

        GradientDrawable fillDrawable = new GradientDrawable();
        fillDrawable.setCornerRadius(4);
        fillDrawable.setColor(Color.parseColor(color));
        progressFill.setBackground(fillDrawable);

        View spacer = new View(this);
        LinearLayout.LayoutParams spacerParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT);
        spacerParams.weight = 100 - percentage;
        spacer.setLayoutParams(spacerParams);

        progressBg.addView(progressFill);
        progressBg.addView(spacer);

        row.addView(labelRow);
        row.addView(progressBg);

        statusDistributionContainer.addView(row);
    }

    private void updateSalesChart(Map<String, Double> dailySales, int days) {
        salesChartContainer.removeAllViews();
        salesChartLabels.removeAllViews();

        // Prepare data for last N days
        List<String> labels = new ArrayList<>();
        List<Double> values = new ArrayList<>();

        SimpleDateFormat dayFormat = new SimpleDateFormat("MM/dd", Locale.getDefault());
        SimpleDateFormat shortFormat = new SimpleDateFormat("dd", Locale.getDefault());

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -Math.min(days, 7) + 1); // Show max 7 bars

        int barsToShow = Math.min(days, 7);
        for (int i = 0; i < barsToShow; i++) {
            String key = dayFormat.format(cal.getTime());
            labels.add(shortFormat.format(cal.getTime()));
            values.add(dailySales.getOrDefault(key, 0.0));
            cal.add(Calendar.DAY_OF_YEAR, 1);
        }

        // Find max value for scaling
        double maxValue = 1;
        for (Double val : values) {
            if (val > maxValue) maxValue = val;
        }

        // Create bars
        for (int i = 0; i < values.size(); i++) {
            LinearLayout barContainer = new LinearLayout(this);
            barContainer.setOrientation(LinearLayout.VERTICAL);
            barContainer.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
            containerParams.setMargins(4, 0, 4, 0);
            barContainer.setLayoutParams(containerParams);

            // Value label above bar
            TextView valueLabel = new TextView(this);
            double val = values.get(i);
            if (val >= 1000) {
                valueLabel.setText(String.format(Locale.getDefault(), "%.1fK", val / 1000));
            } else {
                valueLabel.setText(String.format(Locale.getDefault(), "%.0f", val));
            }
            valueLabel.setTextSize(9);
            valueLabel.setTextColor(Color.parseColor("#64748B"));
            valueLabel.setGravity(Gravity.CENTER);

            // Bar
            View bar = new View(this);
            int height = (int) ((values.get(i) / maxValue) * 120);
            if (height < 8) height = 8;

            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, height);
            barParams.topMargin = 4;
            bar.setLayoutParams(barParams);

            GradientDrawable barBg = new GradientDrawable();
            barBg.setCornerRadius(8);

            // Gradient effect
            if (values.get(i) > 0) {
                barBg.setColor(Color.parseColor("#3B82F6"));
            } else {
                barBg.setColor(Color.parseColor("#CBD5E1"));
            }
            bar.setBackground(barBg);

            barContainer.addView(valueLabel);
            barContainer.addView(bar);
            salesChartContainer.addView(barContainer);

            // Day label
            TextView dayLabel = new TextView(this);
            dayLabel.setText(labels.get(i));
            dayLabel.setTextSize(10);
            dayLabel.setTextColor(Color.parseColor("#94A3B8"));
            dayLabel.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            dayLabel.setLayoutParams(labelParams);
            salesChartLabels.addView(dayLabel);
        }
    }

    private void updateTopSellingItems(Map<String, Integer> itemSales, Map<String, Double> itemRevenue) {
        topSellingContainer.removeAllViews();

        // Sort by quantity sold
        List<Map.Entry<String, Integer>> sortedItems = new ArrayList<>(itemSales.entrySet());
        sortedItems.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        // Show top 5
        int count = 0;
        for (Map.Entry<String, Integer> entry : sortedItems) {
            if (count >= 5) break;

            String itemName = entry.getKey();
            int qty = entry.getValue();
            double revenue = itemRevenue.getOrDefault(itemName, 0.0);

            addTopSellingItem(count + 1, itemName, qty, revenue);
            count++;
        }

        if (count == 0) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No sales data available");
            emptyText.setTextColor(Color.parseColor("#94A3B8"));
            emptyText.setTextSize(14);
            emptyText.setGravity(Gravity.CENTER);
            emptyText.setPadding(0, 24, 0, 24);
            topSellingContainer.addView(emptyText);
        }
    }

    private void addTopSellingItem(int rank, String name, int qty, double revenue) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, 12, 0, 12);

        // Rank badge
        TextView rankBadge = new TextView(this);
        rankBadge.setText(String.valueOf(rank));
        rankBadge.setTextSize(12);
        rankBadge.setTextColor(Color.WHITE);
        rankBadge.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(28, 28);
        badgeParams.setMargins(0, 0, 12, 0);
        rankBadge.setLayoutParams(badgeParams);

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setShape(GradientDrawable.OVAL);

        switch (rank) {
            case 1:
                badgeBg.setColor(Color.parseColor("#F59E0B")); // Gold
                break;
            case 2:
                badgeBg.setColor(Color.parseColor("#9CA3AF")); // Silver
                break;
            case 3:
                badgeBg.setColor(Color.parseColor("#CD7F32")); // Bronze
                break;
            default:
                badgeBg.setColor(Color.parseColor("#CBD5E1"));
        }
        rankBadge.setBackground(badgeBg);

        // Item info
        LinearLayout infoLayout = new LinearLayout(this);
        infoLayout.setOrientation(LinearLayout.VERTICAL);
        infoLayout.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView nameText = new TextView(this);
        nameText.setText(name);
        nameText.setTextSize(14);
        nameText.setTextColor(Color.parseColor("#1E293B"));
        nameText.setMaxLines(1);

        TextView qtyText = new TextView(this);
        qtyText.setText(qty + " sold");
        qtyText.setTextSize(12);
        qtyText.setTextColor(Color.parseColor("#64748B"));

        infoLayout.addView(nameText);
        infoLayout.addView(qtyText);

        // Revenue
        TextView revenueText = new TextView(this);
        revenueText.setText(currencyFormat.format(revenue));
        revenueText.setTextSize(14);
        revenueText.setTextColor(Color.parseColor("#22C55E"));
        revenueText.setTypeface(null, android.graphics.Typeface.BOLD);

        row.addView(rankBadge);
        row.addView(infoLayout);
        row.addView(revenueText);

        topSellingContainer.addView(row);

        // Divider (except for last item)
        if (rank < 5) {
            View divider = new View(this);
            LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, 1);
            dividerParams.setMargins(40, 0, 0, 0);
            divider.setLayoutParams(dividerParams);
            divider.setBackgroundColor(Color.parseColor("#E2E8F0"));
            topSellingContainer.addView(divider);
        }
    }

    private void updatePeakHours(int[] hourlyOrders) {
        peakHoursContainer.removeAllViews();
        peakHoursLabels.removeAllViews();

        // Group into time slots (6 slots of 4 hours each)
        String[] timeSlots = {"12-4am", "4-8am", "8am-12", "12-4pm", "4-8pm", "8pm-12"};
        int[] slotTotals = new int[6];

        for (int i = 0; i < 24; i++) {
            slotTotals[i / 4] += hourlyOrders[i];
        }

        // Find max
        int maxVal = 1;
        for (int val : slotTotals) {
            if (val > maxVal) maxVal = val;
        }

        // Create bars
        for (int i = 0; i < 6; i++) {
            LinearLayout barContainer = new LinearLayout(this);
            barContainer.setOrientation(LinearLayout.VERTICAL);
            barContainer.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1);
            containerParams.setMargins(4, 0, 4, 0);
            barContainer.setLayoutParams(containerParams);

            // Bar
            View bar = new View(this);
            int height = slotTotals[i] > 0 ? (int) ((slotTotals[i] * 60.0) / maxVal) : 8;
            if (height < 8) height = 8;

            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, height);
            bar.setLayoutParams(barParams);

            GradientDrawable barBg = new GradientDrawable();
            barBg.setCornerRadius(6);

            // Highlight peak hours (lunch and dinner)
            if (i == 2 || i == 4) { // 8am-12pm or 4-8pm
                barBg.setColor(Color.parseColor("#F59E0B"));
            } else {
                barBg.setColor(Color.parseColor("#94A3B8"));
            }
            bar.setBackground(barBg);

            barContainer.addView(bar);
            peakHoursContainer.addView(barContainer);

            // Time label
            TextView timeLabel = new TextView(this);
            timeLabel.setText(timeSlots[i]);
            timeLabel.setTextSize(9);
            timeLabel.setTextColor(Color.parseColor("#64748B"));
            timeLabel.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            timeLabel.setLayoutParams(labelParams);
            peakHoursLabels.addView(timeLabel);
        }
    }
}
