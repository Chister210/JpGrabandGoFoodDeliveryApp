package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.net.Uri;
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

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private List<CartItem> cartItems;
    private Runnable onTotalChanged;

    public CartAdapter(List<CartItem> cartItems, Runnable onTotalChanged) {
        this.cartItems = cartItems;
        this.onTotalChanged = onTotalChanged;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartItems.get(position);
        holder.nameTextView.setText(item.getMenuItemName());
        holder.priceTextView.setText(String.format("₱%.2f each", item.getPrice()));
        holder.quantityTextView.setText(String.valueOf(item.getQuantity()));
        holder.totalTextView.setText(String.format("₱%.2f", item.getTotalPrice()));

        // Load image asynchronously using Glide
        String imageUrl = item.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            if (imageUrl.startsWith("stores/")) {
                // Load from assets using Glide's asset URI format
                Uri assetUri = Uri.parse("file:///android_asset/" + imageUrl);
                Glide.with(holder.itemView.getContext())
                        .load(assetUri)
                        .placeholder(R.drawable.placeholder_food)
                        .error(R.drawable.placeholder_food)
                        .into(holder.itemImageView);
            } else {
                // Load from URL using Glide
                Glide.with(holder.itemView.getContext())
                        .load(imageUrl)
                        .placeholder(R.drawable.placeholder_food)
                        .error(R.drawable.placeholder_food)
                        .into(holder.itemImageView);
            }
        } else {
            holder.itemImageView.setImageResource(R.drawable.placeholder_food);
        }

        holder.decreaseButton.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && item.getQuantity() > 1) {
                item.setQuantity(item.getQuantity() - 1);
                notifyItemChanged(pos);
                onTotalChanged.run();
            }
        });

        holder.increaseButton.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                item.setQuantity(item.getQuantity() + 1);
                notifyItemChanged(pos);
                onTotalChanged.run();
            }
        });

        holder.removeButton.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && pos < cartItems.size()) {
                cartItems.remove(pos);
                notifyItemRemoved(pos);
                notifyItemRangeChanged(pos, cartItems.size());
                onTotalChanged.run();
            }
        });
    }

    @Override
    public int getItemCount() {
        return cartItems.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, priceTextView, quantityTextView, totalTextView;
        View decreaseButton, increaseButton, removeButton;
        ImageView itemImageView;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.itemNameTextView);
            priceTextView = itemView.findViewById(R.id.itemPriceTextView);
            quantityTextView = itemView.findViewById(R.id.quantityTextView);
            totalTextView = itemView.findViewById(R.id.totalTextView);
            decreaseButton = itemView.findViewById(R.id.decreaseButton);
            increaseButton = itemView.findViewById(R.id.increaseButton);
            removeButton = itemView.findViewById(R.id.removeButton);
            itemImageView = itemView.findViewById(R.id.itemImageView);
        }
    }
}
