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
import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.MenuViewHolder> {
    private List<MenuItem> menuList;
    private OnMenuClickListener listener;

    public interface OnMenuClickListener {
        void onMenuClick(MenuItem item);
    }

    public MenuAdapter(List<MenuItem> menuList, OnMenuClickListener listener) {
        this.menuList = menuList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MenuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.student_item_menu, parent, false);
        return new MenuViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MenuViewHolder holder, int position) {
        MenuItem item = menuList.get(position);
        holder.name.setText(item.getName());
        holder.description.setText(item.getDescription());
        holder.price.setText("₱" + String.format("%.2f", item.getPrice()));
        
        // Load image - check if it's an asset path or URL
        String imageUrl = item.getImageUrl();
        Context context = holder.itemView.getContext();
        
        if (imageUrl != null && !imageUrl.isEmpty()) {
            if (imageUrl.startsWith("stores/") || imageUrl.startsWith("assets/")) {
                // Load from assets folder
                loadImageFromAssets(context, imageUrl, holder.image);
            } else if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
                // Load from URL using Glide
                Glide.with(context)
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_store)
                    .error(R.drawable.ic_store)
                    .into(holder.image);
            } else {
                // Try as drawable resource name
                int resId = context.getResources().getIdentifier(
                    imageUrl.replace(".jpg", "").replace(".png", ""),
                    "drawable",
                    context.getPackageName()
                );
                if (resId != 0) {
                    holder.image.setImageResource(resId);
                } else {
                    holder.image.setImageResource(R.drawable.ic_store);
                }
            }
        } else {
            // Default placeholder
            holder.image.setImageResource(R.drawable.ic_store);
        }
        
        holder.itemView.setOnClickListener(v -> listener.onMenuClick(item));
        
        // Add button also triggers the same action
        if (holder.addButton != null) {
            holder.addButton.setOnClickListener(v -> listener.onMenuClick(item));
        }
    }

    private void loadImageFromAssets(Context context, String assetPath, ImageView imageView) {
        // Remove "assets/" prefix if present
        String path = assetPath.startsWith("assets/") ? assetPath.substring(7) : assetPath;
        Uri assetUri = Uri.parse("file:///android_asset/" + path);
        Glide.with(context)
            .load(assetUri)
            .placeholder(R.drawable.ic_store)
            .error(R.drawable.ic_store)
            .into(imageView);
    }

    @Override
    public int getItemCount() {
        return menuList.size();
    }

    static class MenuViewHolder extends RecyclerView.ViewHolder {
        TextView name, description, price;
        ImageView image;
        View addButton;
        MenuViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.menuName);
            description = itemView.findViewById(R.id.menuDescription);
            price = itemView.findViewById(R.id.menuPrice);
            image = itemView.findViewById(R.id.menuImage);
            addButton = itemView.findViewById(R.id.addButton);
        }
    }
}
