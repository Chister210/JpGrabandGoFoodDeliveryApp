package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.MenuItem;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MenuManagementActivity extends AppCompatActivity {
    private LinearLayout menuItemsContainer;
    private LinearLayout categoryChipsContainer;
    private TextView totalItemsText, availableItemsText, categoriesCountText;
    private EditText searchEditText;
    private ExtendedFloatingActionButton addMenuItemFab;
    
    private List<MenuItem> allMenuItems = new ArrayList<>();
    private List<MenuItem> filteredMenuItems = new ArrayList<>();
    private Set<String> categories = new HashSet<>();
    private String currentCategory = "All";
    private String searchQuery = "";
    
    private FirebaseService firebaseService;
    private String storeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_management);

        firebaseService = new FirebaseService(this);
        storeId = getIntent().getStringExtra("storeId");
        if (storeId == null || storeId.isEmpty()) {
            // Get store name from SharedPreferences and convert to key format
            SharedPreferences prefs = getSharedPreferences("store_session", MODE_PRIVATE);
            String storeName = prefs.getString("storeName", "Store");
            // Convert store name to key format (e.g., "Aling Nena Store" -> "aling_nena_store")
            storeId = storeName.toLowerCase().replace("'", "").replace(" ", "_");
        }

        initViews();
        setupListeners();
        loadMenuItems();
    }

    private void initViews() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        
        menuItemsContainer = findViewById(R.id.menuItemsContainer);
        categoryChipsContainer = findViewById(R.id.categoryChipsContainer);
        totalItemsText = findViewById(R.id.totalItemsText);
        availableItemsText = findViewById(R.id.availableItemsText);
        categoriesCountText = findViewById(R.id.categoriesCountText);
        searchEditText = findViewById(R.id.searchEditText);
        addMenuItemFab = findViewById(R.id.addMenuItemFab);
    }

    private void setupListeners() {
        addMenuItemFab.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditMenuItemActivity.class);
            intent.putExtra("storeId", storeId);
            startActivity(intent);
        });

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().toLowerCase().trim();
                filterAndDisplayItems();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMenuItems();
    }

    private void loadMenuItems() {
        if (storeId == null) return;

        firebaseService.getMenuItems(storeId, task -> {
            if (task.isSuccessful()) {
                allMenuItems.clear();
                categories.clear();
                categories.add("All");
                
                QuerySnapshot snapshot = task.getResult();
                for (DocumentSnapshot doc : snapshot) {
                    MenuItem item = doc.toObject(MenuItem.class);
                    if (item != null) {
                        item.setId(doc.getId());
                        allMenuItems.add(item);
                        categories.add(item.getCategory());
                    }
                }
                
                // If no items from Firebase, load sample data
                if (allMenuItems.isEmpty()) {
                    loadSampleMenuData();
                }
                
                updateStats();
                displayCategoryChips();
                filterAndDisplayItems();
            } else {
                // Firebase failed, try sample data
                loadSampleMenuData();
                updateStats();
                displayCategoryChips();
                filterAndDisplayItems();
            }
        });
    }
    
    private void loadSampleMenuData() {
        // Get store name from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("store_session", MODE_PRIVATE);
        String storeName = prefs.getString("storeName", "");
        
        // Get menu from local sample data
        List<com.example.jpgrabandgofooddeliveryapp.data.MenuItem> sampleMenu = 
            com.example.jpgrabandgofooddeliveryapp.data.StoreMenuData.getMenuForStore(storeName);
        
        if (sampleMenu.isEmpty()) {
            // Try with storeId
            sampleMenu = com.example.jpgrabandgofooddeliveryapp.data.StoreMenuData.getMenuForStore(storeId);
        }
        
        for (com.example.jpgrabandgofooddeliveryapp.data.MenuItem sampleItem : sampleMenu) {
            // Convert sample MenuItem to our MenuItem format
            MenuItem item = new MenuItem();
            item.setId(sampleItem.getId());
            item.setName(sampleItem.getName());
            item.setDescription(sampleItem.getDescription());
            item.setPrice(sampleItem.getPrice());
            item.setImageUrl(sampleItem.getImageUrl());
            item.setCategory(getCategoryFromSampleItem(sampleItem));
            item.setAvailable(true);
            item.setStoreId(storeId);
            
            allMenuItems.add(item);
            categories.add(item.getCategory());
        }
    }
    
    private String getCategoryFromSampleItem(com.example.jpgrabandgofooddeliveryapp.data.MenuItem item) {
        String name = item.getName().toLowerCase();
        String desc = item.getDescription().toLowerCase();
        
        // Rice meals
        if (name.contains("rice") || name.contains("silog") || name.contains("sinangag") || 
            name.contains("pastil") || desc.contains("with rice") || desc.contains("garlic rice")) {
            return "Rice Meals";
        }
        // Snacks
        if (name.contains("fries") || name.contains("stick") || name.contains("nugget") || 
            name.contains("lumpia") || name.contains("shanghai") || name.contains("siomai") ||
            name.contains("empanada") || name.contains("kwek") || name.contains("fish ball") ||
            name.contains("isaw") || name.contains("betamax") || name.contains("adidas") ||
            name.contains("tokwa") || name.contains("chicharon") || name.contains("kikiam") ||
            name.contains("corn")) {
            return "Snacks";
        }
        // Beverages
        if (name.contains("juice") || name.contains("shake") || name.contains("coffee") ||
            name.contains("tea") || name.contains("water") || name.contains("milo") ||
            name.contains("drink") || name.contains("sago") || name.contains("gulaman") ||
            name.contains("buko") || name.contains("beer") || name.contains("softdrink") ||
            name.contains("coke") || name.contains("chocolate") && !name.contains("cake")) {
            return "Beverages";
        }
        // Desserts
        if (name.contains("flan") || name.contains("halo") || name.contains("ice") ||
            name.contains("cake") || name.contains("turon") || name.contains("biko") ||
            name.contains("pandan") || name.contains("yelo") || name.contains("halaya") ||
            name.contains("sapin") || name.contains("maja") || name.contains("kutsinta") ||
            name.contains("bibingka") || name.contains("puto") || name.contains("kalamay") ||
            name.contains("palitaw") || name.contains("sundae") || name.contains("pie") ||
            name.contains("brownie") || name.contains("float") || name.contains("fruit salad") ||
            name.contains("pudding") || name.contains("parfait") || name.contains("candy")) {
            return "Desserts";
        }
        // Soups
        if (name.contains("sinigang") || name.contains("bulalo") || name.contains("tinola") ||
            name.contains("nilaga") || name.contains("soup") || name.contains("mami") ||
            name.contains("lomi") || name.contains("molo") || name.contains("sotanghon") ||
            name.contains("arroz caldo") || name.contains("lugaw") || name.contains("goto") ||
            name.contains("sopas") || name.contains("batchoy")) {
            return "Soups";
        }
        // Default to Viands for main dishes
        return "Viands";
    }

    private void updateStats() {
        totalItemsText.setText(String.valueOf(allMenuItems.size()));
        
        long availableCount = allMenuItems.stream().filter(MenuItem::isAvailable).count();
        availableItemsText.setText(String.valueOf(availableCount));
        
        categoriesCountText.setText(String.valueOf(categories.size() - 1)); // Exclude "All"
    }

    private void displayCategoryChips() {
        categoryChipsContainer.removeAllViews();
        
        List<String> sortedCategories = new ArrayList<>(categories);
        sortedCategories.remove("All");
        sortedCategories.sort(String::compareTo);
        sortedCategories.add(0, "All");
        
        for (String category : sortedCategories) {
            MaterialCardView chip = createCategoryChip(category);
            categoryChipsContainer.addView(chip);
        }
    }

    private MaterialCardView createCategoryChip(String category) {
        MaterialCardView chip = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, dp(8), 0);
        chip.setLayoutParams(params);
        chip.setRadius(dp(20));
        chip.setCardElevation(0);
        
        boolean isSelected = category.equals(currentCategory);
        chip.setCardBackgroundColor(isSelected ? Color.parseColor("#1E40AF") : Color.parseColor("#F1F5F9"));
        
        TextView text = new TextView(this);
        text.setText(getCategoryIcon(category) + " " + category);
        text.setTextSize(13);
        text.setTextColor(isSelected ? Color.WHITE : Color.parseColor("#64748B"));
        text.setPadding(dp(14), dp(8), dp(14), dp(8));
        
        chip.addView(text);
        
        chip.setOnClickListener(v -> {
            currentCategory = category;
            displayCategoryChips();
            filterAndDisplayItems();
        });
        
        return chip;
    }

    private String getCategoryIcon(String category) {
        switch (category.toLowerCase()) {
            case "all": return "📋";
            case "rice meals": return "🍚";
            case "noodles": return "🍜";
            case "snacks": return "🍟";
            case "drinks": return "🥤";
            case "desserts": return "🍰";
            case "breakfast": return "🍳";
            case "combo": return "🍱";
            default: return "🍽️";
        }
    }

    private void filterAndDisplayItems() {
        filteredMenuItems.clear();
        
        for (MenuItem item : allMenuItems) {
            boolean matchesCategory = currentCategory.equals("All") || 
                item.getCategory().equalsIgnoreCase(currentCategory);
            boolean matchesSearch = searchQuery.isEmpty() || 
                item.getName().toLowerCase().contains(searchQuery) ||
                (item.getDescription() != null && item.getDescription().toLowerCase().contains(searchQuery));
            
            if (matchesCategory && matchesSearch) {
                filteredMenuItems.add(item);
            }
        }
        
        displayMenuItems();
    }

    private void displayMenuItems() {
        menuItemsContainer.removeAllViews();
        
        if (filteredMenuItems.isEmpty()) {
            showEmptyState();
            return;
        }
        
        // Group items by category
        Map<String, List<MenuItem>> groupedItems = new HashMap<>();
        for (MenuItem item : filteredMenuItems) {
            String cat = item.getCategory();
            if (!groupedItems.containsKey(cat)) {
                groupedItems.put(cat, new ArrayList<>());
            }
            groupedItems.get(cat).add(item);
        }
        
        // Display items by category
        for (Map.Entry<String, List<MenuItem>> entry : groupedItems.entrySet()) {
            if (!currentCategory.equals("All")) {
                // Show items directly without category header
                for (MenuItem item : entry.getValue()) {
                    menuItemsContainer.addView(createMenuItemCard(item));
                }
            } else {
                // Show category header
                addCategoryHeader(entry.getKey(), entry.getValue().size());
                for (MenuItem item : entry.getValue()) {
                    menuItemsContainer.addView(createMenuItemCard(item));
                }
            }
        }
    }

    private void showEmptyState() {
        LinearLayout emptyLayout = new LinearLayout(this);
        emptyLayout.setOrientation(LinearLayout.VERTICAL);
        emptyLayout.setGravity(Gravity.CENTER);
        emptyLayout.setPadding(dp(24), dp(48), dp(24), dp(48));
        
        TextView emptyIcon = new TextView(this);
        emptyIcon.setText("📋");
        emptyIcon.setTextSize(48);
        emptyIcon.setGravity(Gravity.CENTER);
        emptyLayout.addView(emptyIcon);
        
        TextView emptyText = new TextView(this);
        emptyText.setText(searchQuery.isEmpty() ? "No menu items yet" : "No items found");
        emptyText.setTextSize(16);
        emptyText.setTextColor(Color.parseColor("#64748B"));
        emptyText.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        textParams.setMargins(0, dp(16), 0, 0);
        emptyText.setLayoutParams(textParams);
        emptyLayout.addView(emptyText);
        
        menuItemsContainer.addView(emptyLayout);
    }

    private void addCategoryHeader(String category, int count) {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        headerParams.setMargins(0, dp(16), 0, dp(8));
        header.setLayoutParams(headerParams);
        
        TextView categoryText = new TextView(this);
        categoryText.setText(getCategoryIcon(category) + " " + category);
        categoryText.setTextSize(16);
        categoryText.setTextColor(Color.parseColor("#1E293B"));
        categoryText.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams catParams = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        categoryText.setLayoutParams(catParams);
        header.addView(categoryText);
        
        TextView countText = new TextView(this);
        countText.setText(count + " items");
        countText.setTextSize(13);
        countText.setTextColor(Color.parseColor("#64748B"));
        header.addView(countText);
        
        menuItemsContainer.addView(header);
    }

    private MaterialCardView createMenuItemCard(MenuItem item) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cardParams.setMargins(0, 0, 0, dp(12));
        card.setLayoutParams(cardParams);
        card.setRadius(dp(14));
        card.setCardElevation(dp(2));
        card.setCardBackgroundColor(Color.WHITE);
        
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.HORIZONTAL);
        content.setPadding(dp(12), dp(12), dp(12), dp(12));
        content.setGravity(Gravity.CENTER_VERTICAL);
        
        // Image
        ShapeableImageView imageView = new ShapeableImageView(this);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(dp(70), dp(70));
        imageView.setLayoutParams(imageParams);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setShapeAppearanceModel(imageView.getShapeAppearanceModel()
            .toBuilder().setAllCornerSizes(dp(10)).build());
        
        String imageUrl = item.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            if (imageUrl.startsWith("stores/") || imageUrl.startsWith("assets/")) {
                // Load from assets folder
                String path = imageUrl.startsWith("assets/") ? imageUrl.substring(7) : imageUrl;
                android.net.Uri assetUri = android.net.Uri.parse("file:///android_asset/" + path);
                Glide.with(this).load(assetUri).placeholder(R.drawable.placeholder_food).error(R.drawable.placeholder_food).into(imageView);
            } else if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
                Glide.with(this).load(imageUrl).placeholder(R.drawable.placeholder_food).error(R.drawable.placeholder_food).into(imageView);
            } else {
                imageView.setImageResource(R.drawable.placeholder_food);
            }
        } else {
            imageView.setImageResource(R.drawable.placeholder_food);
        }
        content.addView(imageView);
        
        // Details
        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        detailsParams.setMargins(dp(12), 0, dp(8), 0);
        details.setLayoutParams(detailsParams);
        
        // Name
        TextView nameText = new TextView(this);
        nameText.setText(item.getName());
        nameText.setTextSize(15);
        nameText.setTextColor(Color.parseColor("#1E293B"));
        nameText.setTypeface(null, android.graphics.Typeface.BOLD);
        nameText.setMaxLines(1);
        details.addView(nameText);
        
        // Category badge
        TextView categoryBadge = new TextView(this);
        categoryBadge.setText(item.getCategory());
        categoryBadge.setTextSize(10);
        categoryBadge.setTextColor(Color.parseColor("#1E40AF"));
        categoryBadge.setPadding(dp(6), dp(2), dp(6), dp(2));
        GradientDrawable badgeDrawable = new GradientDrawable();
        badgeDrawable.setColor(Color.parseColor("#DBEAFE"));
        badgeDrawable.setCornerRadius(dp(4));
        categoryBadge.setBackground(badgeDrawable);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        badgeParams.setMargins(0, dp(4), 0, 0);
        categoryBadge.setLayoutParams(badgeParams);
        details.addView(categoryBadge);
        
        // Price
        TextView priceText = new TextView(this);
        priceText.setText(String.format("₱%.2f", item.getPrice()));
        priceText.setTextSize(16);
        priceText.setTextColor(Color.parseColor("#22C55E"));
        priceText.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams priceParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        priceParams.setMargins(0, dp(4), 0, 0);
        priceText.setLayoutParams(priceParams);
        details.addView(priceText);
        
        content.addView(details);
        
        // Actions
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.VERTICAL);
        actions.setGravity(Gravity.CENTER);
        
        // Availability toggle
        SwitchMaterial availableSwitch = new SwitchMaterial(this);
        availableSwitch.setChecked(item.isAvailable());
        availableSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateItemAvailability(item.getId(), isChecked);
        });
        actions.addView(availableSwitch);
        
        TextView availableText = new TextView(this);
        availableText.setText(item.isAvailable() ? "Available" : "Sold Out");
        availableText.setTextSize(10);
        availableText.setTextColor(item.isAvailable() ? Color.parseColor("#22C55E") : Color.parseColor("#EF4444"));
        actions.addView(availableText);
        
        // Edit/Delete buttons
        LinearLayout buttonRow = new LinearLayout(this);
        buttonRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams buttonRowParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        buttonRowParams.setMargins(0, dp(8), 0, 0);
        buttonRow.setLayoutParams(buttonRowParams);
        
        ImageView editBtn = new ImageView(this);
        editBtn.setImageResource(R.drawable.ic_edit);
        editBtn.setColorFilter(Color.parseColor("#1E40AF"));
        editBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
        editBtn.setOnClickListener(v -> editMenuItem(item));
        buttonRow.addView(editBtn);
        
        ImageView deleteBtn = new ImageView(this);
        deleteBtn.setImageResource(R.drawable.ic_delete);
        deleteBtn.setColorFilter(Color.parseColor("#EF4444"));
        deleteBtn.setPadding(dp(8), dp(8), dp(8), dp(8));
        deleteBtn.setOnClickListener(v -> confirmDeleteItem(item));
        buttonRow.addView(deleteBtn);
        
        actions.addView(buttonRow);
        content.addView(actions);
        
        card.addView(content);
        return card;
    }

    private void editMenuItem(MenuItem item) {
        Intent intent = new Intent(this, AddEditMenuItemActivity.class);
        intent.putExtra("storeId", storeId);
        intent.putExtra("menuItemId", item.getId());
        intent.putExtra("menuItem", item);
        startActivity(intent);
    }

    private void confirmDeleteItem(MenuItem item) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Menu Item")
            .setMessage("Are you sure you want to delete \"" + item.getName() + "\"?")
            .setPositiveButton("Delete", (dialog, which) -> deleteMenuItem(item.getId()))
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void deleteMenuItem(String itemId) {
        firebaseService.deleteMenuItem(itemId, task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show();
                loadMenuItems();
            } else {
                Toast.makeText(this, "Failed to delete item", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateItemAvailability(String itemId, boolean available) {
        firebaseService.updateMenuItemAvailability(itemId, available, task -> {
            if (task.isSuccessful()) {
                loadMenuItems();
            } else {
                Toast.makeText(this, "Failed to update availability", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}



