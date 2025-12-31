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
import java.util.List;

public class CategoryCardAdapter extends RecyclerView.Adapter<CategoryCardAdapter.CategoryViewHolder> {
    
    private List<CategoryItem> categories;
    private OnCategoryClickListener listener;
    private Context context;
    
    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryItem category);
    }
    
    public CategoryCardAdapter(List<CategoryItem> categories, OnCategoryClickListener listener) {
        this.categories = categories;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.item_category_card, parent, false);
        return new CategoryViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        CategoryItem item = categories.get(position);
        
        holder.categoryIcon.setText(item.icon);
        holder.categoryName.setText(item.name);
        holder.categoryItemCount.setText(item.itemCount + " items");
        
        // Load category image from assets
        if (item.imagePath != null && !item.imagePath.isEmpty()) {
            loadImageFromAssets(holder.categoryImage, item.imagePath);
        }
        
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCategoryClick(item);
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
        return categories.size();
    }
    
    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        ImageView categoryImage;
        TextView categoryIcon;
        TextView categoryName;
        TextView categoryItemCount;
        
        CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryImage = itemView.findViewById(R.id.categoryImage);
            categoryIcon = itemView.findViewById(R.id.categoryIcon);
            categoryName = itemView.findViewById(R.id.categoryName);
            categoryItemCount = itemView.findViewById(R.id.categoryItemCount);
        }
    }
    
    // Category data class
    public static class CategoryItem {
        public String id;
        public String name;
        public String icon;
        public String imagePath;
        public int itemCount;
        
        public CategoryItem(String id, String name, String icon, String imagePath, int itemCount) {
            this.id = id;
            this.name = name;
            this.icon = icon;
            this.imagePath = imagePath;
            this.itemCount = itemCount;
        }
    }
}
