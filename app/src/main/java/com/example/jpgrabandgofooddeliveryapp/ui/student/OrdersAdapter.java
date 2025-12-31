package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.Order;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class OrdersAdapter extends RecyclerView.Adapter<OrdersAdapter.OrderViewHolder> {
    private List<Order> orders;
    private OnOrderClickListener listener;
    private boolean showActiveOrders = true;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
        void onEditOrder(Order order);
        void onCancelOrder(Order order);
    }

    public OrdersAdapter(List<Order> orders, OnOrderClickListener listener) {
        this.orders = orders != null ? orders : new ArrayList<>();
        this.listener = listener;
    }

    public void setShowActiveOrders(boolean showActive) {
        this.showActiveOrders = showActive;
        try {
            notifyDataSetChanged();
        } catch (Exception e) {
            android.util.Log.e("OrdersAdapter", "Error in setShowActiveOrders: " + e.getMessage());
        }
    }
    
    public void updateOrders(List<Order> newOrders) {
        try {
            this.orders.clear();
            if (newOrders != null) {
                this.orders.addAll(newOrders);
            }
            notifyDataSetChanged();
        } catch (Exception e) {
            android.util.Log.e("OrdersAdapter", "Error updating orders: " + e.getMessage());
        }
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        try {
            if (position < 0 || position >= orders.size()) return;
            
            Order order = orders.get(position);
            if (order == null) return;
            
            // Store name
            String storeName = order.getStoreName() != null ? order.getStoreName() : "Unknown Store";
            holder.storeNameTextView.setText(storeName);
        
        // Load store image from assets
        String storeFolder = getStoreFolderName(storeName);
        String imagePath = "file:///android_asset/stores/" + storeFolder + "/" + storeFolder + "_image.jpg";
        
        Glide.with(holder.itemView.getContext())
            .load(Uri.parse(imagePath))
            .placeholder(R.drawable.placeholder_food)
            .error(R.drawable.placeholder_food)
            .centerCrop()
            .into(holder.storeImageView);
        
        // Order ID
        String shortId = order.getId() != null && order.getId().length() > 8 
            ? order.getId().substring(0, 8).toUpperCase() 
            : order.getId();
        holder.orderIdTextView.setText("Order #" + shortId);
        
        // Total
        holder.totalTextView.setText(String.format("₱%.2f", order.getTotalAmount()));
        
        // Date
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault());
        holder.dateTextView.setText(sdf.format(new Date(order.getTimestamp())));
        
        // Location
        if (order.getDeliveryLocation() != null && !order.getDeliveryLocation().isEmpty()) {
            holder.locationLayout.setVisibility(View.VISIBLE);
            holder.locationTextView.setText(order.getDeliveryLocation());
        } else {
            holder.locationLayout.setVisibility(View.GONE);
        }
        
        // Status styling
        String status = order.getStatus() != null ? order.getStatus() : "pending";
        setupStatusBadge(holder, status);
        
        // Show progress for active orders
        boolean isActiveOrder = !status.equals("delivered") && !status.equals("cancelled");
        boolean isPending = status.equalsIgnoreCase("pending");
        
        if (isActiveOrder && showActiveOrders) {
            holder.progressLayout.setVisibility(View.VISIBLE);
            holder.trackOrderButton.setVisibility(View.VISIBLE);
            updateProgressIndicator(holder, status);
        } else {
            holder.progressLayout.setVisibility(View.GONE);
            holder.trackOrderButton.setVisibility(View.GONE);
        }
        
        // Show edit/cancel buttons only for pending orders
        if (isPending && showActiveOrders) {
            holder.actionButtonsLayout.setVisibility(View.VISIBLE);
            holder.editOrderButton.setOnClickListener(v -> listener.onEditOrder(order));
            holder.cancelOrderButton.setOnClickListener(v -> listener.onCancelOrder(order));
        } else {
            holder.actionButtonsLayout.setVisibility(View.GONE);
        }
        
        // Click listeners
        holder.itemView.setOnClickListener(v -> listener.onOrderClick(order));
        holder.trackOrderButton.setOnClickListener(v -> listener.onOrderClick(order));
        } catch (Exception e) {
            android.util.Log.e("OrdersAdapter", "Error binding order at position " + position + ": " + e.getMessage());
        }
    }

    private void setupStatusBadge(OrderViewHolder holder, String status) {
        int backgroundColor;
        int textColor;
        String statusText;
        
        switch (status.toLowerCase()) {
            case "pending":
                backgroundColor = R.drawable.status_badge_pending;
                textColor = Color.parseColor("#FF9800");
                statusText = "PENDING";
                break;
            case "preparing":
                backgroundColor = R.drawable.status_badge_preparing;
                textColor = Color.parseColor("#2196F3");
                statusText = "PREPARING";
                break;
            case "ready":
                backgroundColor = R.drawable.status_badge_ready;
                textColor = Color.parseColor("#9C27B0");
                statusText = "READY";
                break;
            case "out_for_delivery":
                backgroundColor = R.drawable.status_badge_delivering;
                textColor = Color.parseColor("#00BCD4");
                statusText = "ON THE WAY";
                break;
            case "delivered":
                backgroundColor = R.drawable.status_badge_delivered;
                textColor = Color.parseColor("#4CAF50");
                statusText = "DELIVERED";
                break;
            case "cancelled":
                backgroundColor = R.drawable.status_badge_cancelled;
                textColor = Color.parseColor("#F44336");
                statusText = "CANCELLED";
                break;
            default:
                backgroundColor = R.drawable.status_badge_pending;
                textColor = Color.parseColor("#757575");
                statusText = status.toUpperCase();
        }
        
        holder.statusTextView.setBackgroundResource(backgroundColor);
        holder.statusTextView.setTextColor(textColor);
        holder.statusTextView.setText(statusText);
    }

    private void updateProgressIndicator(OrderViewHolder holder, String status) {
        // Reset all to inactive
        holder.step1Dot.setBackgroundResource(R.drawable.progress_dot_inactive);
        holder.step2Dot.setBackgroundResource(R.drawable.progress_dot_inactive);
        holder.step3Dot.setBackgroundResource(R.drawable.progress_dot_inactive);
        holder.step4Dot.setBackgroundResource(R.drawable.progress_dot_inactive);
        holder.line1.setBackgroundResource(R.drawable.progress_line_inactive);
        holder.line2.setBackgroundResource(R.drawable.progress_line_inactive);
        holder.line3.setBackgroundResource(R.drawable.progress_line_inactive);
        
        // Activate based on status - using blue theme
        switch (status.toLowerCase()) {
            case "delivered":
                holder.step4Dot.setBackgroundResource(R.drawable.progress_dot_blue_active);
                holder.line3.setBackgroundResource(R.drawable.progress_line_blue_active);
                // Fall through
            case "out_for_delivery":
            case "ready":
                holder.step3Dot.setBackgroundResource(R.drawable.progress_dot_blue_active);
                holder.line2.setBackgroundResource(R.drawable.progress_line_blue_active);
                // Fall through
            case "preparing":
                holder.step2Dot.setBackgroundResource(R.drawable.progress_dot_blue_active);
                holder.line1.setBackgroundResource(R.drawable.progress_line_blue_active);
                // Fall through
            case "pending":
            default:
                holder.step1Dot.setBackgroundResource(R.drawable.progress_dot_blue_active);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }
    
    private String getStoreFolderName(String storeName) {
        if (storeName == null) return "aling_nena";
        
        String lower = storeName.toLowerCase().trim();
        
        if (lower.contains("aling nena")) return "aling_nena";
        if (lower.contains("manang")) return "manangs_kitchen";
        if (lower.contains("lola")) return "lolas_eatery";
        if (lower.contains("tito") && lower.contains("grill")) return "titos_grill";
        if (lower.contains("ate vi")) return "ate_vis_cafe";
        if (lower.contains("tita mely")) return "tita_melys_carinderia";
        if (lower.contains("kusina") || lower.contains("maria")) return "kusina_ni_maria";
        if (lower.contains("dessert")) return "dessert_haven";
        if (lower.contains("grill master")) return "grill_master";
        
        return "aling_nena"; // default fallback
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        ImageView storeImageView;
        TextView storeNameTextView, orderIdTextView, statusTextView, totalTextView, dateTextView, locationTextView;
        LinearLayout locationLayout, progressLayout, actionButtonsLayout;
        View step1Dot, step2Dot, step3Dot, step4Dot;
        View line1, line2, line3;
        MaterialButton trackOrderButton, editOrderButton, cancelOrderButton;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            storeImageView = itemView.findViewById(R.id.storeImageView);
            storeNameTextView = itemView.findViewById(R.id.storeNameTextView);
            orderIdTextView = itemView.findViewById(R.id.orderIdTextView);
            statusTextView = itemView.findViewById(R.id.statusTextView);
            totalTextView = itemView.findViewById(R.id.totalTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
            locationTextView = itemView.findViewById(R.id.locationTextView);
            locationLayout = itemView.findViewById(R.id.locationLayout);
            progressLayout = itemView.findViewById(R.id.progressLayout);
            step1Dot = itemView.findViewById(R.id.step1Dot);
            step2Dot = itemView.findViewById(R.id.step2Dot);
            step3Dot = itemView.findViewById(R.id.step3Dot);
            step4Dot = itemView.findViewById(R.id.step4Dot);
            line1 = itemView.findViewById(R.id.line1);
            line2 = itemView.findViewById(R.id.line2);
            line3 = itemView.findViewById(R.id.line3);
            trackOrderButton = itemView.findViewById(R.id.trackOrderButton);
            actionButtonsLayout = itemView.findViewById(R.id.actionButtonsLayout);
            editOrderButton = itemView.findViewById(R.id.editOrderButton);
            cancelOrderButton = itemView.findViewById(R.id.cancelOrderButton);
        }
    }
}
