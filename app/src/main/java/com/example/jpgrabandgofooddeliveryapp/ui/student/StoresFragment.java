package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.google.android.material.textfield.TextInputEditText;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class StoresFragment extends Fragment {

    private RecyclerView storesRecyclerView;
    private StoreAdapter storeAdapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextInputEditText searchEditText;
    private List<Store> allStores;
    private List<Store> filteredStores;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stores, container, false);

        try {
            initializeViews(view);
            setupRecyclerView();
            setupSearchFunctionality();
            setupSwipeRefresh();
            loadStores();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error loading stores", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void initializeViews(View view) {
        storesRecyclerView = view.findViewById(R.id.storesRecyclerView);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        searchEditText = view.findViewById(R.id.searchEditText);
    }

    private void setupRecyclerView() {
        storesRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        allStores = new ArrayList<>();
        filteredStores = new ArrayList<>();
        storeAdapter = new StoreAdapter(filteredStores, this::onStoreClick);
        storesRecyclerView.setAdapter(storeAdapter);
    }

    private void setupSearchFunctionality() {
        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            filterStores();
            return true;
        });

        searchEditText.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterStores();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(this::refreshStores);
        swipeRefreshLayout.setColorSchemeResources(R.color.colorPrimary);
    }

    private void loadStores() {
        // TODO: Replace with Firebase data loading
        allStores = getDummyStores();
        filteredStores.clear();
        filteredStores.addAll(allStores);
        storeAdapter.notifyDataSetChanged();
    }

    private void refreshStores() {
        // Simulate network delay
        storesRecyclerView.postDelayed(() -> {
            loadStores();
            swipeRefreshLayout.setRefreshing(false);
            Toast.makeText(getContext(), "Stores refreshed", Toast.LENGTH_SHORT).show();
        }, 1000);
    }

    private void filterStores() {
        String searchText = searchEditText.getText().toString().toLowerCase().trim();

        filteredStores.clear();

        for (Store store : allStores) {
            // Search only store name - NOT food items
            boolean matchesSearch = searchText.isEmpty() ||
                store.getName().toLowerCase().contains(searchText);

            if (matchesSearch) {
                filteredStores.add(store);
            }
        }

        storeAdapter.notifyDataSetChanged();

        if (filteredStores.isEmpty() && !searchText.isEmpty()) {
            Toast.makeText(getContext(), "No stores found for \"" + searchText + "\"", Toast.LENGTH_SHORT).show();
        }
    }

    private void onStoreClick(Store store) {
        showStoreDetailsPopup(store);
    }

    private void showStoreDetailsPopup(Store store) {
        try {
            // Create custom dialog
            android.app.Dialog dialog = new android.app.Dialog(requireContext());
            dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_store_details);
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );

            // Find views
            ImageView storeImageView = dialog.findViewById(R.id.storeImageView);
            ImageView closeButton = dialog.findViewById(R.id.closeButton);
            ImageView favoriteButton = dialog.findViewById(R.id.favoriteButton);
            TextView storeNameTextView = dialog.findViewById(R.id.storeNameTextView);
            TextView categoryTextView = dialog.findViewById(R.id.categoryTextView);
            TextView ratingTextView = dialog.findViewById(R.id.ratingTextView);
            TextView locationTextView = dialog.findViewById(R.id.locationTextView);
            TextView deliveryTimeTextView = dialog.findViewById(R.id.deliveryTimeTextView);
            TextView statusTextView = dialog.findViewById(R.id.statusTextView);
            android.widget.Button viewMenuButton = dialog.findViewById(R.id.viewMenuButton);

            // Populate data - load image from assets or drawable
            String imagePath = store.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                if (imagePath.startsWith("drawable:")) {
                    // Load from drawable resource
                    String drawableName = imagePath.substring(9);
                    int resId = getResources().getIdentifier(
                        drawableName, "drawable", requireContext().getPackageName());
                    if (resId != 0) {
                        storeImageView.setImageResource(resId);
                    } else {
                        storeImageView.setImageResource(R.drawable.ic_store);
                    }
                } else {
                    // Load from assets
                    try {
                        InputStream inputStream = requireContext().getAssets().open(imagePath);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        storeImageView.setImageBitmap(bitmap);
                        inputStream.close();
                    } catch (IOException e) {
                        storeImageView.setImageResource(R.drawable.ic_store);
                    }
                }
            } else {
                storeImageView.setImageResource(R.drawable.ic_store);
            }
            storeNameTextView.setText(store.getName());
            categoryTextView.setText(store.getCategory());
            ratingTextView.setText(String.format("%.1f", store.getRating()));
            locationTextView.setText(store.getLocation());
            deliveryTimeTextView.setText(store.getDeliveryTime());
            
            // Set status (could be dynamic based on time)
            statusTextView.setText("Open Now");
            statusTextView.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

            // Update favorite button
            updateFavoriteButton(favoriteButton, store.isFavorite());

            // Close button click
            closeButton.setOnClickListener(v -> dialog.dismiss());

            // Favorite button click
            favoriteButton.setOnClickListener(v -> {
                store.setFavorite(!store.isFavorite());
                updateFavoriteButton(favoriteButton, store.isFavorite());
                
                // Save to Firestore
                saveFavoriteToFirestore(store);
                
                String message = store.isFavorite() ? 
                    store.getName() + " added to favorites" : 
                    store.getName() + " removed from favorites";
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            });

            // View Menu button click
            viewMenuButton.setOnClickListener(v -> {
                dialog.dismiss();
                Intent intent = new Intent(getActivity(), MenuListActivity.class);
                intent.putExtra("storeId", store.getId());
                intent.putExtra("storeName", store.getName());
                startActivity(intent);
            });

            dialog.show();
        } catch (Exception e) {
            // Fallback to original behavior
            Intent intent = new Intent(getActivity(), StoreInfoActivity.class);
            intent.putExtra("storeId", store.getId());
            intent.putExtra("storeName", store.getName());
            startActivity(intent);
        }
    }

    private void updateFavoriteButton(ImageView favoriteButton, boolean isFavorite) {
        if (isFavorite) {
            favoriteButton.setImageResource(R.drawable.ic_favorite_filled);
        } else {
            favoriteButton.setImageResource(R.drawable.ic_favorite_outline);
        }
    }

    private void saveFavoriteToFirestore(Store store) {
        try {
            String userId = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
            com.google.firebase.firestore.FirebaseFirestore db = com.google.firebase.firestore.FirebaseFirestore.getInstance();
            
            if (store.isFavorite()) {
                // Add to favorites
                java.util.Map<String, Object> favoriteData = new java.util.HashMap<>();
                favoriteData.put("storeName", store.getName());
                favoriteData.put("storeCategory", store.getCategory());
                favoriteData.put("storeRating", String.valueOf(store.getRating()));
                favoriteData.put("addedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
                
                db.collection("students").document(userId)
                    .collection("favorites").document(store.getId())
                    .set(favoriteData);
            } else {
                // Remove from favorites
                db.collection("students").document(userId)
                    .collection("favorites").document(store.getId())
                    .delete();
            }
        } catch (Exception e) {
            // Handle error silently
        }
    }

    private List<Store> getDummyStores() {
        List<Store> stores = new ArrayList<>();
        // Use key format for store IDs (e.g., "aling_nena_store") to match order storeId format
        stores.add(new Store("aling_nena_store", "Aling Nena Store", "SJPIICD Ground Floor", "Filipino Cuisine", 4.8f, "15-20 min", true, "drawable:aling_nena_store"));
        stores.add(new Store("manangs_kitchen", "Manang's Kitchen", "SJPIICD Ground Floor", "Home-style Cooking", 4.6f, "10-15 min", false, "stores/manangs_kitchen/manangs_kitchen_image.jpg"));
        stores.add(new Store("titos_grill", "Tito's Grill", "SJPIICD Ground Floor", "Grilled Specialties", 4.3f, "12-18 min", true, "stores/titos_grill/titos_grill_image.jpg"));
        stores.add(new Store("ate_vis_cafe", "Ate Vi's Cafe", "SJPIICD Ground Floor", "Healthy Options", 4.7f, "20-25 min", false, "stores/ate_vis_cafe/ate_vis_cafe_image.jpg"));
        stores.add(new Store("dessert_haven", "Dessert Haven", "SJPIICD Ground Floor", "Desserts & Pastries", 4.5f, "8-12 min", true, "stores/dessert_haven/dessert_haven_image.jpg"));
        stores.add(new Store("kusina_ni_maria", "Kusina ni Maria", "SJPIICD Ground Floor", "Traditional Meals", 4.4f, "18-22 min", false, "stores/kusina_ni_maria/kusina_ni_maria_image.jpg"));
        stores.add(new Store("grill_master", "Grill Master", "SJPIICD Ground Floor", "Grilled Specialties", 4.2f, "15-20 min", true, "stores/grill_master/grill_master_image.jpg"));
        stores.add(new Store("lolas_eatery", "Lola's Eatery", "SJPIICD Ground Floor", "Home Cooking", 4.6f, "10-15 min", false, "stores/lolas_eatery/lolas_eatery_image.jpg"));
        stores.add(new Store("tita_melys_carinderia", "Tita Mely's Carinderia", "SJPIICD Ground Floor", "Filipino Meals", 4.5f, "15-18 min", true, "stores/tita_melys_carinderia/tita_melys_carinderia_image.jpg"));
        return stores;
    }

    // Enhanced Store model
    public static class Store {
        private String id;
        private String name;
        private String location;
        private String category;
        private float rating;
        private String deliveryTime;
        private boolean isFavorite;
        private String imagePath;

        public Store(String id, String name, String location, String category, float rating, String deliveryTime, boolean isFavorite, String imagePath) {
            this.id = id;
            this.name = name;
            this.location = location;
            this.category = category;
            this.rating = rating;
            this.deliveryTime = deliveryTime;
            this.isFavorite = isFavorite;
            this.imagePath = imagePath;
        }

        // Getters
        public String getId() { return id; }
        public String getName() { return name; }
        public String getLocation() { return location; }
        public String getCategory() { return category; }
        public float getRating() { return rating; }
        public String getDeliveryTime() { return deliveryTime; }
        public boolean isFavorite() { return isFavorite; }
        public String getImagePath() { return imagePath; }

        public void setFavorite(boolean favorite) { isFavorite = favorite; }
    }

    // Enhanced StoreAdapter
    public static class StoreAdapter extends RecyclerView.Adapter<StoreViewHolder> {
        private List<Store> stores;
        private OnStoreClickListener listener;

        public interface OnStoreClickListener {
            void onStoreClick(Store store);
        }

        public StoreAdapter(List<Store> stores, OnStoreClickListener listener) {
            this.stores = stores;
            this.listener = listener;
        }

        @NonNull
        @Override
        public StoreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_store_enhanced, parent, false);
            return new StoreViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull StoreViewHolder holder, int position) {
            Store store = stores.get(position);
            holder.bind(store, listener);
        }

        @Override
        public int getItemCount() {
            return stores.size();
        }
    }

    // Enhanced StoreViewHolder
    public static class StoreViewHolder extends RecyclerView.ViewHolder {
        private ImageView storeImageView;
        private ImageView favoriteIcon;
        private TextView storeNameTextView;
        private TextView storeLocationTextView;
        private TextView ratingTextView;
        private TextView deliveryTimeTextView;
        private TextView categoryTextView;

        public StoreViewHolder(@NonNull View itemView) {
            super(itemView);
            storeImageView = itemView.findViewById(R.id.storeImageView);
            favoriteIcon = itemView.findViewById(R.id.favoriteIcon);
            storeNameTextView = itemView.findViewById(R.id.storeNameTextView);
            storeLocationTextView = itemView.findViewById(R.id.storeLocationTextView);
            ratingTextView = itemView.findViewById(R.id.ratingTextView);
            deliveryTimeTextView = itemView.findViewById(R.id.deliveryTimeTextView);
            categoryTextView = itemView.findViewById(R.id.categoryTextView);
        }

        public void bind(Store store, StoreAdapter.OnStoreClickListener listener) {
            storeNameTextView.setText(store.getName());
            storeLocationTextView.setText(store.getLocation());
            ratingTextView.setText("⭐ " + String.format("%.1f", store.getRating()));
            deliveryTimeTextView.setText(store.getDeliveryTime());
            categoryTextView.setText(store.getCategory());
            
            // Load image from assets or drawable
            if (store.getImagePath() != null && !store.getImagePath().isEmpty()) {
                if (store.getImagePath().startsWith("drawable:")) {
                    // Load from drawable resource
                    String drawableName = store.getImagePath().substring(9); // Remove "drawable:" prefix
                    int resId = itemView.getContext().getResources().getIdentifier(
                        drawableName, "drawable", itemView.getContext().getPackageName());
                    if (resId != 0) {
                        storeImageView.setImageResource(resId);
                    } else {
                        storeImageView.setImageResource(R.drawable.ic_store);
                    }
                } else {
                    // Load from assets
                    try {
                        InputStream inputStream = itemView.getContext().getAssets().open(store.getImagePath());
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        storeImageView.setImageBitmap(bitmap);
                        inputStream.close();
                    } catch (IOException e) {
                        // Fallback to default store icon if image not found
                        storeImageView.setImageResource(R.drawable.ic_store);
                    }
                }
            } else {
                // No image path, use default store icon
                storeImageView.setImageResource(R.drawable.ic_store);
            }

            favoriteIcon.setImageResource(store.isFavorite() ?
                R.drawable.ic_favorite_filled : R.drawable.ic_favorite_outline);

            favoriteIcon.setOnClickListener(v -> {
                store.setFavorite(!store.isFavorite());
                favoriteIcon.setImageResource(store.isFavorite() ?
                    R.drawable.ic_favorite_filled : R.drawable.ic_favorite_outline);
            });

            itemView.setOnClickListener(v -> listener.onStoreClick(store));
        }
    }
}