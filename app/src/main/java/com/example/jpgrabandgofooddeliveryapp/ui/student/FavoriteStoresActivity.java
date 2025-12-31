package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class FavoriteStoresActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private View emptyStateLayout;
    private FavoriteStoresAdapter adapter;
    private List<FavoriteStore> favoriteStores;
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorite_stores);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Favorite Stores");
        }

        db = FirebaseFirestore.getInstance();
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        recyclerView = findViewById(R.id.favoritesRecyclerView);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        
        // Browse stores button in empty state
        findViewById(R.id.browseStoresButton).setOnClickListener(v -> {
            startActivity(new Intent(this, StoreListActivity.class));
            finish();
        });

        favoriteStores = new ArrayList<>();
        adapter = new FavoriteStoresAdapter(favoriteStores, this::onStoreClick, this::onRemoveFavorite);
        
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadFavoriteStores();
    }

    private void loadFavoriteStores() {
        db.collection("students").document(userId)
            .collection("favorites")
            .get()
            .addOnSuccessListener(querySnapshot -> {
                favoriteStores.clear();
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    String storeId = doc.getId();
                    String storeName = doc.getString("storeName");
                    String storeCategory = doc.getString("storeCategory");
                    String storeRating = doc.getString("storeRating");
                    
                    if (storeName != null) {
                        favoriteStores.add(new FavoriteStore(storeId, storeName, 
                            storeCategory != null ? storeCategory : "Cafeteria Store",
                            storeRating != null ? storeRating : "4.5"));
                    }
                }
                
                adapter.notifyDataSetChanged();
                updateEmptyState();
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Failed to load favorites", Toast.LENGTH_SHORT).show();
                updateEmptyState();
            });
    }

    private void updateEmptyState() {
        if (favoriteStores.isEmpty()) {
            emptyStateLayout.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyStateLayout.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void onStoreClick(FavoriteStore store) {
        Intent intent = new Intent(this, StoreInfoActivity.class);
        intent.putExtra("storeId", store.getId());
        intent.putExtra("storeName", store.getName());
        startActivity(intent);
    }

    private void onRemoveFavorite(FavoriteStore store, int position) {
        db.collection("students").document(userId)
            .collection("favorites").document(store.getId())
            .delete()
            .addOnSuccessListener(aVoid -> {
                favoriteStores.remove(position);
                adapter.notifyItemRemoved(position);
                Toast.makeText(this, store.getName() + " removed from favorites", Toast.LENGTH_SHORT).show();
                updateEmptyState();
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Failed to remove favorite", Toast.LENGTH_SHORT).show();
            });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    // Data class
    public static class FavoriteStore {
        private String id;
        private String name;
        private String category;
        private String rating;

        public FavoriteStore(String id, String name, String category, String rating) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.rating = rating;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getCategory() { return category; }
        public String getRating() { return rating; }
    }

    // Adapter
    public static class FavoriteStoresAdapter extends RecyclerView.Adapter<FavoriteStoresAdapter.ViewHolder> {
        private List<FavoriteStore> stores;
        private OnStoreClickListener clickListener;
        private OnRemoveFavoriteListener removeListener;

        public interface OnStoreClickListener {
            void onStoreClick(FavoriteStore store);
        }

        public interface OnRemoveFavoriteListener {
            void onRemoveFavorite(FavoriteStore store, int position);
        }

        public FavoriteStoresAdapter(List<FavoriteStore> stores, OnStoreClickListener clickListener, OnRemoveFavoriteListener removeListener) {
            this.stores = stores;
            this.clickListener = clickListener;
            this.removeListener = removeListener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_favorite_store, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            FavoriteStore store = stores.get(position);
            holder.nameTextView.setText(store.getName());
            holder.categoryTextView.setText(store.getCategory());
            holder.ratingTextView.setText("⭐ " + store.getRating());
            
            // Load store image from assets
            String storeFolder = getStoreFolderName(store.getName());
            String imagePath = "file:///android_asset/stores/" + storeFolder + "/" + storeFolder + "_image.jpg";
            
            Glide.with(holder.itemView.getContext())
                .load(Uri.parse(imagePath))
                .placeholder(R.drawable.placeholder_food)
                .error(R.drawable.placeholder_food)
                .centerCrop()
                .into(holder.storeImageView);

            holder.itemView.setOnClickListener(v -> clickListener.onStoreClick(store));
            holder.removeButton.setOnClickListener(v -> removeListener.onRemoveFavorite(store, position));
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

        @Override
        public int getItemCount() {
            return stores.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView storeImageView;
            TextView nameTextView;
            TextView categoryTextView;
            TextView ratingTextView;
            ImageView removeButton;

            ViewHolder(View itemView) {
                super(itemView);
                storeImageView = itemView.findViewById(R.id.storeImageView);
                nameTextView = itemView.findViewById(R.id.storeNameTextView);
                categoryTextView = itemView.findViewById(R.id.storeCategoryTextView);
                ratingTextView = itemView.findViewById(R.id.storeRatingTextView);
                removeButton = itemView.findViewById(R.id.removeButton);
            }
        }
    }
}
