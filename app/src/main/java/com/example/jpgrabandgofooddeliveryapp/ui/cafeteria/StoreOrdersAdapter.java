package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.CartItem;
import com.example.jpgrabandgofooddeliveryapp.data.Order;
import com.example.jpgrabandgofooddeliveryapp.ui.student.OrderItemsAdapter;
import com.google.android.material.button.MaterialButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StoreOrdersAdapter extends RecyclerView.Adapter<StoreOrdersAdapter.OrderViewHolder> {
    private List<Order> orders;
    private OnOrderActionListener listener;

    public interface OnOrderActionListener {
        void onUpdateStatus(String orderId, String newStatus);
        void onViewDetails(Order order);
        void onCancelOrder(Order order);
    }

    public StoreOrdersAdapter(List<Order> orders, OnOrderActionListener listener) {
        this.orders = orders != null ? orders : new ArrayList<>();
        this.listener = listener;
    }
    
    public void updateOrders(List<Order> newOrders) {
        try {
            this.orders.clear();
            if (newOrders != null) {
                this.orders.addAll(newOrders);
            }
            notifyDataSetChanged();
        } catch (Exception e) {
            android.util.Log.e("StoreOrdersAdapter", "Error updating orders: " + e.getMessage());
        }
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_store_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        try {
            if (position < 0 || position >= orders.size()) return;
            
            Order order = orders.get(position);
            if (order == null) return;
            
            // Student name without emoji
            holder.studentNameTextView.setText(order.getStudentName() != null ? order.getStudentName() : "Customer");
        
        // Order ID
        if (holder.orderIdTextView != null) {
            String orderId = order.getId();
            if (orderId != null && orderId.length() > 6) {
                orderId = orderId.substring(0, 6).toUpperCase();
            }
            holder.orderIdTextView.setText("Order #" + orderId);
        }
        
        // Format status with badge style
        String status = order.getStatus();
        String formattedStatus = order.getFormattedStatus();
        holder.statusTextView.setText(formattedStatus);
        
        // Set status badge background and color
        int bgColor, textColor;
        switch (status != null ? status : "") {
            case "pending":
                bgColor = Color.parseColor("#FEF3C7");
                textColor = Color.parseColor("#D97706");
                break;
            case "preparing":
                bgColor = Color.parseColor("#DBEAFE");
                textColor = Color.parseColor("#1E40AF");
                break;
            case "ready":
                bgColor = Color.parseColor("#F3E8FF");
                textColor = Color.parseColor("#7C3AED");
                break;
            case "out_for_delivery":
                bgColor = Color.parseColor("#ECFEFF");
                textColor = Color.parseColor("#0891B2");
                break;
            case "delivered":
                bgColor = Color.parseColor("#D1FAE5");
                textColor = Color.parseColor("#059669");
                break;
            case "cancelled":
                bgColor = Color.parseColor("#FEE2E2");
                textColor = Color.parseColor("#DC2626");
                break;
            default:
                bgColor = Color.parseColor("#F1F5F9");
                textColor = Color.parseColor("#64748B");
        }
        
        GradientDrawable statusBg = new GradientDrawable();
        statusBg.setColor(bgColor);
        statusBg.setCornerRadius(20 * holder.itemView.getResources().getDisplayMetrics().density);
        holder.statusTextView.setBackground(statusBg);
        holder.statusTextView.setTextColor(textColor);
        
        // Setup order items RecyclerView
        if (holder.orderItemsRecyclerView != null) {
            // Setup layout manager if not already set
            if (holder.orderItemsRecyclerView.getLayoutManager() == null) {
                LinearLayoutManager layoutManager = new LinearLayoutManager(holder.itemView.getContext());
                holder.orderItemsRecyclerView.setLayoutManager(layoutManager);
            }
            
            // Get items from order and populate
            List<CartItem> items = order.getItems();
            if (items != null && !items.isEmpty()) {
                OrderItemsAdapter itemsAdapter = new OrderItemsAdapter(items);
                holder.orderItemsRecyclerView.setAdapter(itemsAdapter);
                holder.orderItemsRecyclerView.setVisibility(View.VISIBLE);
            } else {
                holder.orderItemsRecyclerView.setVisibility(View.GONE);
            }
        }
        
        holder.totalTextView.setText(String.format("₱%.2f", order.getTotalAmount()));
        holder.locationTextView.setText(order.getDeliveryLocation() != null ? order.getDeliveryLocation() : "No location");
        
        // Show payment method
        if (holder.paymentMethodTextView != null) {
            holder.paymentMethodTextView.setText("Cash on Delivery");
            holder.paymentMethodTextView.setVisibility(View.VISIBLE);
        }
        
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy • h:mm a", Locale.getDefault());
        holder.dateTextView.setText(sdf.format(new Date(order.getTimestamp())));

        // Update status buttons based on current status
        holder.preparingButton.setVisibility(View.GONE);
        holder.readyButton.setVisibility(View.GONE);
        holder.outForDeliveryButton.setVisibility(View.GONE);
        holder.deliveredButton.setVisibility(View.GONE);

        if ("pending".equals(status)) {
            holder.preparingButton.setVisibility(View.VISIBLE);
        } else if ("preparing".equals(status)) {
            holder.readyButton.setVisibility(View.VISIBLE);
        } else if ("ready".equals(status)) {
            holder.outForDeliveryButton.setVisibility(View.VISIBLE);
        } else if ("out_for_delivery".equals(status)) {
            holder.deliveredButton.setVisibility(View.VISIBLE);
        }

        holder.preparingButton.setOnClickListener(v -> listener.onUpdateStatus(order.getId(), "preparing"));
        holder.readyButton.setOnClickListener(v -> listener.onUpdateStatus(order.getId(), "ready"));
        holder.outForDeliveryButton.setOnClickListener(v -> listener.onUpdateStatus(order.getId(), "out_for_delivery"));
        holder.deliveredButton.setOnClickListener(v -> listener.onUpdateStatus(order.getId(), "delivered"));
        
        // Cancel button - show for pending, preparing, ready orders (not delivered or already cancelled)
        if (holder.cancelButton != null) {
            if ("pending".equals(status) || "preparing".equals(status) || "ready".equals(status)) {
                holder.cancelButton.setVisibility(View.VISIBLE);
                holder.cancelButton.setOnClickListener(v -> listener.onCancelOrder(order));
            } else {
                holder.cancelButton.setVisibility(View.GONE);
            }
        }
        
        // View details button - open order details
        if (holder.viewDetailsButton != null) {
            holder.viewDetailsButton.setOnClickListener(v -> listener.onViewDetails(order));
        }
        } catch (Exception e) {
            android.util.Log.e("StoreOrdersAdapter", "Error binding order at position " + position + ": " + e.getMessage());
        }
    }

    @Override
    public int getItemCount() {
        return orders != null ? orders.size() : 0;
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView studentNameTextView, orderIdTextView, statusTextView, totalTextView, 
                 dateTextView, locationTextView, paymentMethodTextView;
        RecyclerView orderItemsRecyclerView;
        MaterialButton preparingButton, readyButton, outForDeliveryButton, deliveredButton, viewDetailsButton, cancelButton;

        OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            studentNameTextView = itemView.findViewById(R.id.studentNameTextView);
            orderIdTextView = itemView.findViewById(R.id.orderIdTextView);
            statusTextView = itemView.findViewById(R.id.statusTextView);
            totalTextView = itemView.findViewById(R.id.totalTextView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
            locationTextView = itemView.findViewById(R.id.locationTextView);
            paymentMethodTextView = itemView.findViewById(R.id.paymentMethodTextView);
            orderItemsRecyclerView = itemView.findViewById(R.id.orderItemsRecyclerView);
            preparingButton = itemView.findViewById(R.id.preparingButton);
            readyButton = itemView.findViewById(R.id.readyButton);
            outForDeliveryButton = itemView.findViewById(R.id.outForDeliveryButton);
            deliveredButton = itemView.findViewById(R.id.deliveredButton);
            viewDetailsButton = itemView.findViewById(R.id.viewDetailsButton);
            cancelButton = itemView.findViewById(R.id.cancelButton);
        }
    }
}


