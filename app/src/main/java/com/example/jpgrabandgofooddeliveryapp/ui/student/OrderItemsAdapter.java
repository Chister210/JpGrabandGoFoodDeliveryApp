package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.CartItem;
import java.util.List;

public class OrderItemsAdapter extends RecyclerView.Adapter<OrderItemsAdapter.OrderItemViewHolder> {
    private List<CartItem> items;

    public OrderItemsAdapter(List<CartItem> items) {
        this.items = items;
    }

    public void updateItems(List<CartItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order_item, parent, false);
        return new OrderItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderItemViewHolder holder, int position) {
        CartItem item = items.get(position);
        holder.nameTextView.setText(item.getMenuItemName());
        holder.quantityTextView.setText("Qty: " + item.getQuantity());
        holder.priceTextView.setText(String.format("₱%.2f", item.getTotalPrice()));
        
        // Load image with Glide - try both URL and asset path
        String imageUrl = item.getImageUrl();
        android.util.Log.d("OrderItemsAdapter", "Loading image for " + item.getMenuItemName() + ", imageUrl: " + imageUrl);
        
        if (imageUrl != null && !imageUrl.isEmpty()) {
            // If it's an asset path, load from assets
            if (imageUrl.startsWith("food_images/") || imageUrl.startsWith("stores/")) {
                android.net.Uri assetUri = android.net.Uri.parse("file:///android_asset/" + imageUrl);
                Glide.with(holder.itemView.getContext())
                    .load(assetUri)
                    .placeholder(R.drawable.placeholder_food)
                    .error(R.drawable.placeholder_food)
                    .centerCrop()
                    .into(holder.imageView);
            } else {
                // Otherwise load from URL
                Glide.with(holder.itemView.getContext())
                    .load(imageUrl)
                    .placeholder(R.drawable.placeholder_food)
                    .error(R.drawable.placeholder_food)
                    .centerCrop()
                    .into(holder.imageView);
            }
        } else {
            android.util.Log.w("OrderItemsAdapter", "No image URL for " + item.getMenuItemName());
            holder.imageView.setImageResource(R.drawable.placeholder_food);
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class OrderItemViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView nameTextView, quantityTextView, priceTextView;

        OrderItemViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.itemImageView);
            nameTextView = itemView.findViewById(R.id.itemNameTextView);
            quantityTextView = itemView.findViewById(R.id.quantityTextView);
            priceTextView = itemView.findViewById(R.id.priceTextView);
        }
    }
}

