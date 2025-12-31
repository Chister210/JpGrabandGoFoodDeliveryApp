package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.content.Context;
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
import com.example.jpgrabandgofooddeliveryapp.data.MenuItem;
import com.google.android.material.card.MaterialCardView;
import java.util.List;

public class FoodItemCarouselAdapter extends RecyclerView.Adapter<FoodItemCarouselAdapter.FoodViewHolder> {
    
    private List<MenuItem> foodItems;
    private OnFoodItemClickListener listener;
    private Context context;
    private String storeFolder;
    
    public interface OnFoodItemClickListener {
        void onFoodItemClick(MenuItem item);
        void onAddToCartClick(MenuItem item);
    }
    
    public FoodItemCarouselAdapter(List<MenuItem> foodItems, String storeFolder, OnFoodItemClickListener listener) {
        this.foodItems = foodItems;
        this.storeFolder = storeFolder;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_food_carousel, parent, false);
        return new FoodViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        MenuItem item = foodItems.get(position);
        
        holder.foodName.setText(item.getName());
        holder.foodPrice.setText(String.format("₱%.0f", item.getPrice()));
        
        if (item.getDescription() != null && !item.getDescription().isEmpty()) {
            holder.foodDescription.setText(item.getDescription());
            holder.foodDescription.setVisibility(View.VISIBLE);
        } else {
            holder.foodDescription.setVisibility(View.GONE);
        }
        
        // Load food image from assets - use the imageUrl from MenuItem
        String imagePath = item.getImageUrl();
        if (imagePath != null && !imagePath.isEmpty()) {
            loadImageFromAssets(holder.foodImage, imagePath);
        } else {
            holder.foodImage.setImageResource(R.drawable.placeholder_food);
        }
        
        // Set click listeners
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onFoodItemClick(item);
            }
        });
        
        holder.addButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAddToCartClick(item);
            }
        });
    }
    
    private void loadImageFromAssets(ImageView imageView, String assetPath) {
        Uri assetUri = Uri.parse("file:///android_asset/" + assetPath);
        Glide.with(context)
            .load(assetUri)
            .placeholder(R.drawable.placeholder_food)
            .error(R.drawable.placeholder_food)
            .into(imageView);
    }
    
    @Override
    public int getItemCount() {
        return foodItems.size();
    }
    
    static class FoodViewHolder extends RecyclerView.ViewHolder {
        ImageView foodImage;
        TextView foodName;
        TextView foodDescription;
        TextView foodPrice;
        MaterialCardView addButton;
        
        FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            foodImage = itemView.findViewById(R.id.foodImage);
            foodName = itemView.findViewById(R.id.foodName);
            foodDescription = itemView.findViewById(R.id.foodDescription);
            foodPrice = itemView.findViewById(R.id.foodPrice);
            addButton = itemView.findViewById(R.id.addButton);
        }
    }
}
