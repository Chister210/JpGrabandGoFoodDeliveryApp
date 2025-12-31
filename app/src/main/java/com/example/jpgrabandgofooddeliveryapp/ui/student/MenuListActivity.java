package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.CartItem;
import com.example.jpgrabandgofooddeliveryapp.data.CartManager;
import com.example.jpgrabandgofooddeliveryapp.data.MenuItem;
import com.example.jpgrabandgofooddeliveryapp.data.StoreMenuData;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MenuListActivity extends AppCompatActivity implements FoodItemCarouselAdapter.OnFoodItemClickListener {
    
    private List<MenuItem> menuList = new ArrayList<>();
    private CartManager cartManager;
    private FirebaseService firebaseService;
    private String storeId;
    private String storeName;
    private String storeFolder;
    private MaterialCardView viewCartButton;
    private TextView cartBadge;
    private TextView cartTotalText;
    private ImageView storeHeaderImage;
    
    // Category sections
    private LinearLayout riceMealsSection, viandsSection, snacksSection;
    private LinearLayout beveragesSection, dessertsSection, soupsSection;
    private RecyclerView riceMealsRecyclerView, viandsRecyclerView, snacksRecyclerView;
    private RecyclerView beveragesRecyclerView, dessertsRecyclerView, soupsRecyclerView;
    private TextView riceMealsCount, viandsCount, snacksCount;
    private TextView beveragesCount, dessertsCount, soupsCount;
    
    // Search components
    private EditText searchEditText;
    private ImageView clearSearchButton;
    private LinearLayout searchResultsSection;
    private RecyclerView searchResultsRecyclerView;
    private TextView searchResultsCount;
    private LinearLayout noResultsLayout;
    private TextView noResultsText;
    private FoodItemCarouselAdapter searchAdapter;
    private List<MenuItem> searchResults = new ArrayList<>();
    private boolean isSearching = false;
    
    // Background executor for heavy operations
    private final Executor backgroundExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.student_activity_menu_list);
        
        firebaseService = new FirebaseService(this);
        cartManager = CartManager.getInstance(this);
        storeId = getIntent().getStringExtra("storeId");
        storeName = getIntent().getStringExtra("storeName");
        storeFolder = getStoreFolderName(storeId);
        
        // Check if there's an existing cart from a different store
        handleStoreChange();
        
        initViews();
        setupStoreHeader();
        setupCategoryRecyclerViews();
        setupSearch();
        
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        viewCartButton.setOnClickListener(v -> openCart());
        
        updateCartButton();
        
        // Load menu with slight delay to let UI settle
        mainHandler.postDelayed(this::loadMenu, 100);
    }
    
    private void handleStoreChange() {
        // Don't show dialog or clear cart when browsing different stores
        // Cart will persist with items from whichever store they're adding from
        // Only update store context when actually adding items to cart
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Refresh cart display when returning to this screen
        updateCartButton();
    }
    
    private void initViews() {
        viewCartButton = findViewById(R.id.viewCartButton);
        cartBadge = findViewById(R.id.cartBadge);
        cartTotalText = findViewById(R.id.cartTotalText);
        storeHeaderImage = findViewById(R.id.storeHeaderImage);
        
        // Category sections
        riceMealsSection = findViewById(R.id.riceMealsSection);
        viandsSection = findViewById(R.id.viandsSection);
        snacksSection = findViewById(R.id.snacksSection);
        beveragesSection = findViewById(R.id.beveragesSection);
        dessertsSection = findViewById(R.id.dessertsSection);
        soupsSection = findViewById(R.id.soupsSection);
        
        // RecyclerViews
        riceMealsRecyclerView = findViewById(R.id.riceMealsRecyclerView);
        viandsRecyclerView = findViewById(R.id.viandsRecyclerView);
        snacksRecyclerView = findViewById(R.id.snacksRecyclerView);
        beveragesRecyclerView = findViewById(R.id.beveragesRecyclerView);
        dessertsRecyclerView = findViewById(R.id.dessertsRecyclerView);
        soupsRecyclerView = findViewById(R.id.soupsRecyclerView);
        
        // Count TextViews
        riceMealsCount = findViewById(R.id.riceMealsCount);
        viandsCount = findViewById(R.id.viandsCount);
        snacksCount = findViewById(R.id.snacksCount);
        beveragesCount = findViewById(R.id.beveragesCount);
        dessertsCount = findViewById(R.id.dessertsCount);
        soupsCount = findViewById(R.id.soupsCount);
        
        // Search components
        searchEditText = findViewById(R.id.searchEditText);
        clearSearchButton = findViewById(R.id.clearSearchButton);
        searchResultsSection = findViewById(R.id.searchResultsSection);
        searchResultsRecyclerView = findViewById(R.id.searchResultsRecyclerView);
        searchResultsCount = findViewById(R.id.searchResultsCount);
        noResultsLayout = findViewById(R.id.noResultsLayout);
        noResultsText = findViewById(R.id.noResultsText);
        
        // Update title with store name if available
        TextView titleTextView = findViewById(R.id.titleTextView);
        if (titleTextView != null && storeName != null && !storeName.isEmpty()) {
            titleTextView.setText(storeName);
        }
    }
    
    private void setupStoreHeader() {
        // Load store image from assets based on store ID
        // aling_nena uses drawable, others use asset images
        if (storeFolder.equals("aling_nena")) {
            // Aling Nena doesn't have a store image in assets, use drawable
            storeHeaderImage.setImageResource(R.drawable.aling_nena_store);
        } else {
            String storeImagePath = getStoreImagePath(storeId);
            if (storeImagePath != null) {
                loadImageFromAssets(storeHeaderImage, storeImagePath);
            }
        }
    }
    
    private String getStoreFolderName(String storeId) {
        if (storeId == null && storeName == null) return "aling_nena";
        
        // First, handle numeric IDs from StoresFragment
        if (storeId != null) {
            switch (storeId) {
                case "1": return "aling_nena";
                case "2": return "manangs_kitchen";
                case "3": return "titos_grill";
                case "4": return "ate_vis_cafe";
                case "5": return "dessert_haven";
                case "6": return "kusina_ni_maria";
                case "7": return "grill_master";
                case "8": return "lolas_eatery";
                case "9": return "tita_melys_carinderia";
            }
        }
        
        // Then try matching by name patterns (for HomeFragment navigation)
        String searchString = (storeId != null ? storeId : "") + " " + (storeName != null ? storeName : "");
        String normalizedId = searchString.toLowerCase().replace(" ", "_").replace("'", "");
        
        if (normalizedId.contains("aling_nena") || normalizedId.contains("alingnena")) {
            return "aling_nena";
        } else if (normalizedId.contains("manang") || normalizedId.contains("kitchen")) {
            return "manangs_kitchen";
        } else if (normalizedId.contains("lola") || normalizedId.contains("eatery")) {
            return "lolas_eatery";
        } else if (normalizedId.contains("tito") && !normalizedId.contains("grill_master")) {
            return "titos_grill";
        } else if (normalizedId.contains("ate_vi") || normalizedId.contains("cafe") || normalizedId.contains("café")) {
            return "ate_vis_cafe";
        } else if (normalizedId.contains("tita_mely") || normalizedId.contains("carinderia")) {
            return "tita_melys_carinderia";
        } else if (normalizedId.contains("kusina") || normalizedId.contains("maria")) {
            return "kusina_ni_maria";
        } else if (normalizedId.contains("dessert") || normalizedId.contains("haven")) {
            return "dessert_haven";
        } else if (normalizedId.contains("grill_master")) {
            return "grill_master";
        }
        return "aling_nena";
    }
    
    private String getStoreImagePath(String storeId) {
        // Store images are named: {store_folder}_image.jpg
        return "stores/" + storeFolder + "/" + storeFolder + "_image.jpg";
    }
    
    private void loadImageFromAssets(ImageView imageView, String assetPath) {
        Uri assetUri = Uri.parse("file:///android_asset/" + assetPath);
        Glide.with(this)
            .load(assetUri)
            .placeholder(R.drawable.placeholder_food)
            .error(R.drawable.placeholder_food)
            .into(imageView);
    }
    
    private void setupCategoryRecyclerViews() {
        // Setup horizontal layout managers
        riceMealsRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        viandsRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        snacksRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        beveragesRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        dessertsRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        soupsRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
    }
    
    private void setupSearch() {
        // Setup search results RecyclerView with grid layout for better display
        searchResultsRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        searchAdapter = new FoodItemCarouselAdapter(searchResults, storeFolder, this);
        searchResultsRecyclerView.setAdapter(searchAdapter);
        
        // Clear button click
        clearSearchButton.setOnClickListener(v -> {
            searchEditText.setText("");
            clearSearch();
        });
        
        // Search text watcher
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.length() > 0) {
                    clearSearchButton.setVisibility(View.VISIBLE);
                    performSearch(query);
                } else {
                    clearSearchButton.setVisibility(View.GONE);
                    clearSearch();
                }
            }
            
            @Override
            public void afterTextChanged(Editable s) {}
        });
        
        // Handle keyboard search action
        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                String query = searchEditText.getText().toString().trim();
                if (!query.isEmpty()) {
                    performSearch(query);
                }
                return true;
            }
            return false;
        });
    }
    
    private void performSearch(String query) {
        isSearching = true;
        searchResults.clear();
        
        String lowerQuery = query.toLowerCase();
        
        for (MenuItem item : menuList) {
            String name = item.getName() != null ? item.getName().toLowerCase() : "";
            String description = item.getDescription() != null ? item.getDescription().toLowerCase() : "";
            
            if (name.contains(lowerQuery) || description.contains(lowerQuery)) {
                searchResults.add(item);
            }
        }
        
        // Update UI
        if (searchResults.isEmpty()) {
            searchResultsSection.setVisibility(View.VISIBLE);
            searchResultsRecyclerView.setVisibility(View.GONE);
            noResultsLayout.setVisibility(View.VISIBLE);
            noResultsText.setText("No items found for \"" + query + "\"");
        } else {
            searchResultsSection.setVisibility(View.VISIBLE);
            searchResultsRecyclerView.setVisibility(View.VISIBLE);
            noResultsLayout.setVisibility(View.GONE);
            searchResultsCount.setText(searchResults.size() + " item" + (searchResults.size() != 1 ? "s" : "") + " found");
        }
        
        searchAdapter.notifyDataSetChanged();
        
        // Hide category sections while searching
        hideCategorySections();
    }
    
    private void clearSearch() {
        isSearching = false;
        searchResults.clear();
        searchAdapter.notifyDataSetChanged();
        searchResultsSection.setVisibility(View.GONE);
        noResultsLayout.setVisibility(View.GONE);
        
        // Show category sections again
        showCategorySections();
    }
    
    private void hideCategorySections() {
        riceMealsSection.setVisibility(View.GONE);
        viandsSection.setVisibility(View.GONE);
        snacksSection.setVisibility(View.GONE);
        beveragesSection.setVisibility(View.GONE);
        dessertsSection.setVisibility(View.GONE);
        soupsSection.setVisibility(View.GONE);
    }
    
    private void showCategorySections() {
        // Re-populate the category sections based on current menu
        setupCategoryAdapters();
    }
    
    private void loadMenu() {
        // First try to load from Firebase
        firebaseService.getMenuItems(storeId, task -> {
            if (task.isSuccessful()) {
                menuList.clear();
                QuerySnapshot snapshot = task.getResult();
                for (DocumentSnapshot doc : snapshot) {
                    MenuItem item = doc.toObject(MenuItem.class);
                    if (item != null) {
                        item.setId(doc.getId());
                        menuList.add(item);
                    }
                }
                
                // If no items from Firebase, load sample data
                if (menuList.isEmpty()) {
                    loadSampleMenuData();
                }
                
                setupCategoryAdapters();
            } else {
                // Firebase failed, try sample data
                loadSampleMenuData();
                setupCategoryAdapters();
            }
        });
    }

    private void loadSampleMenuData() {
        // Get menu from local sample data
        List<MenuItem> sampleMenu = StoreMenuData.getMenuForStore(storeId);
        if (!sampleMenu.isEmpty()) {
            menuList.addAll(sampleMenu);
        } else {
            // Try with store name if storeId didn't match
            sampleMenu = StoreMenuData.getMenuForStore(storeName);
            if (!sampleMenu.isEmpty()) {
                menuList.addAll(sampleMenu);
            } else {
                Toast.makeText(this, "No menu items available for this store", Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    private void setupCategoryAdapters() {
        // Filter items by category
        List<MenuItem> riceMeals = filterByCategory(CategoryMenuActivity.CATEGORY_RICE_MEALS);
        List<MenuItem> viands = filterByCategory(CategoryMenuActivity.CATEGORY_VIANDS);
        List<MenuItem> snacks = filterByCategory(CategoryMenuActivity.CATEGORY_SNACKS);
        List<MenuItem> beverages = filterByCategory(CategoryMenuActivity.CATEGORY_BEVERAGES);
        List<MenuItem> desserts = filterByCategory(CategoryMenuActivity.CATEGORY_DESSERTS);
        List<MenuItem> soups = filterByCategory(CategoryMenuActivity.CATEGORY_SOUPS);
        
        // Setup adapters for each category
        setupCategorySection(riceMealsSection, riceMealsRecyclerView, riceMealsCount, riceMeals);
        setupCategorySection(viandsSection, viandsRecyclerView, viandsCount, viands);
        setupCategorySection(snacksSection, snacksRecyclerView, snacksCount, snacks);
        setupCategorySection(beveragesSection, beveragesRecyclerView, beveragesCount, beverages);
        setupCategorySection(dessertsSection, dessertsRecyclerView, dessertsCount, desserts);
        setupCategorySection(soupsSection, soupsRecyclerView, soupsCount, soups);
    }
    
    private void setupCategorySection(LinearLayout section, RecyclerView recyclerView, TextView countText, List<MenuItem> items) {
        if (items.isEmpty()) {
            section.setVisibility(View.GONE);
        } else {
            section.setVisibility(View.VISIBLE);
            countText.setText(items.size() + " item" + (items.size() > 1 ? "s" : ""));
            FoodItemCarouselAdapter adapter = new FoodItemCarouselAdapter(items, storeFolder, this);
            recyclerView.setAdapter(adapter);
        }
    }
    
    private List<MenuItem> filterByCategory(String category) {
        List<MenuItem> filtered = new ArrayList<>();
        for (MenuItem item : menuList) {
            if (matchesCategory(item, category)) {
                filtered.add(item);
            }
        }
        return filtered;
    }
    
    private boolean matchesCategory(MenuItem item, String category) {
        String itemName = item.getName().toLowerCase();
        String itemDesc = item.getDescription() != null ? item.getDescription().toLowerCase() : "";
        
        switch (category) {
            case CategoryMenuActivity.CATEGORY_RICE_MEALS:
                return itemName.contains("rice") || itemName.contains("silog") || 
                       itemName.contains("sinangag") || itemDesc.contains("rice");
            case CategoryMenuActivity.CATEGORY_VIANDS:
                return itemName.contains("adobo") || itemName.contains("lechon") ||
                       itemName.contains("kare") || itemName.contains("sisig") ||
                       itemName.contains("bbq") || itemName.contains("pork") ||
                       itemName.contains("chicken") || itemName.contains("beef") ||
                       itemName.contains("grilled") || itemName.contains("inihaw");
            case CategoryMenuActivity.CATEGORY_SNACKS:
                return itemName.contains("fries") || itemName.contains("lumpia") ||
                       itemName.contains("empanada") || itemName.contains("turon") ||
                       itemName.contains("banana") || itemName.contains("chips");
            case CategoryMenuActivity.CATEGORY_BEVERAGES:
                return itemName.contains("juice") || itemName.contains("shake") ||
                       itemName.contains("soda") || itemName.contains("water") ||
                       itemName.contains("coffee") || itemName.contains("tea") ||
                       itemName.contains("drink") || itemName.contains("iced");
            case CategoryMenuActivity.CATEGORY_DESSERTS:
                return itemName.contains("halo") || itemName.contains("leche") ||
                       itemName.contains("cake") || itemName.contains("ice cream") ||
                       itemName.contains("mais") || itemName.contains("sweet");
            case CategoryMenuActivity.CATEGORY_SOUPS:
                return itemName.contains("sinigang") || itemName.contains("tinola") ||
                       itemName.contains("bulalo") || itemName.contains("nilaga") ||
                       itemName.contains("soup") || itemName.contains("sabaw");
            default:
                return false;
        }
    }

    @Override
    public void onFoodItemClick(MenuItem item) {
        showAddToCartDialog(item);
    }
    
    @Override
    public void onAddToCartClick(MenuItem item) {
        showAddToCartDialog(item);
    }

    private void showAddToCartDialog(MenuItem item) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_add_to_cart);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        
        // Set dialog width
        WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
        params.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.9);
        dialog.getWindow().setAttributes(params);
        
        // Get views
        ImageView foodImage = dialog.findViewById(R.id.foodImageView);
        TextView foodName = dialog.findViewById(R.id.foodNameText);
        TextView foodPrice = dialog.findViewById(R.id.foodPriceText);
        TextView foodDescription = dialog.findViewById(R.id.foodDescriptionText);
        TextView quantityText = dialog.findViewById(R.id.quantityTextView);
        TextView totalPriceText = dialog.findViewById(R.id.totalPriceText);
        View decreaseButton = dialog.findViewById(R.id.decreaseButton);
        View increaseButton = dialog.findViewById(R.id.increaseButton);
        View addButton = dialog.findViewById(R.id.addButton);
        View closeButton = dialog.findViewById(R.id.closeButton);
        
        // Get custom request field
        TextInputEditText customRequestEditText = dialog.findViewById(R.id.customRequestEditText);
        
        // Set food data
        foodName.setText(item.getName());
        foodPrice.setText(String.format("₱%.0f", item.getPrice()));
        foodDescription.setText(item.getDescription() != null ? item.getDescription() : "Delicious food item");
        
        // Load image
        String imagePath = getFoodImagePath(item);
        loadDialogImage(foodImage, imagePath);
        
        // Quantity handling
        final int[] quantity = {1};
        
        // Helper to update total price
        Runnable updateTotal = () -> {
            double total = item.getPrice() * quantity[0];
            totalPriceText.setText(String.format("₱%.0f", total));
        };
        
        quantityText.setText(String.valueOf(quantity[0]));
        updateTotal.run();
        
        decreaseButton.setOnClickListener(v -> {
            if (quantity[0] > 1) {
                quantity[0]--;
                quantityText.setText(String.valueOf(quantity[0]));
                updateTotal.run();
            }
        });
        
        increaseButton.setOnClickListener(v -> {
            quantity[0]++;
            quantityText.setText(String.valueOf(quantity[0]));
            updateTotal.run();
        });
        
        closeButton.setOnClickListener(v -> dialog.dismiss());
        
        addButton.setOnClickListener(v -> {
            // Get custom request
            String customRequest = customRequestEditText.getText() != null ? 
                customRequestEditText.getText().toString().trim() : "";
            
            // Check if cart has items from a different store
            if (cartManager.isFromDifferentStore(storeId)) {
                // Show confirmation dialog
                new android.app.AlertDialog.Builder(this)
                    .setTitle("Replace Cart?")
                    .setMessage("Your cart has items from " + cartManager.getCurrentStoreName() + ". Adding this item will replace your current cart.")
                    .setPositiveButton("Replace", (d, which) -> {
                        cartManager.clearCart();
                        addItemToCart(item, quantity[0], customRequest);
                        dialog.dismiss();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
            } else {
                addItemToCart(item, quantity[0], customRequest);
                dialog.dismiss();
            }
        });
        
        dialog.show();
    }
    
    private void addItemToCart(MenuItem item, int quantity, String customRequest) {
        cartManager.setCurrentStore(storeId, storeName);
        CartItem cartItem = new CartItem(item.getId(), item.getName(), item.getPrice(), quantity, item.getImageUrl(), null, customRequest);
        cartManager.addItem(cartItem);
        updateCartButton();
        Toast.makeText(this, item.getName() + " added to cart", Toast.LENGTH_SHORT).show();
    }
    
    private String getFoodImagePath(MenuItem item) {
        String itemName = item.getName().toLowerCase()
            .replace(" ", "_")
            .replace("'", "")
            .replace("-", "_");
        return "stores/" + storeFolder + "/foods/" + itemName + ".jpg";
    }
    
    private void loadDialogImage(ImageView imageView, String assetPath) {
        Uri assetUri = Uri.parse("file:///android_asset/" + assetPath);
        Glide.with(this)
            .load(assetUri)
            .placeholder(R.drawable.placeholder_food)
            .error(R.drawable.placeholder_food)
            .into(imageView);
    }

    private void updateCartButton() {
        int itemCount = cartManager.getItemCount();
        double total = cartManager.getTotal();
        
        if (itemCount > 0) {
            viewCartButton.setVisibility(View.VISIBLE);
            if (cartBadge != null) {
                cartBadge.setText(String.valueOf(itemCount));
            }
            if (cartTotalText != null) {
                cartTotalText.setText(String.format("₱%.2f", total));
            }
        } else {
            viewCartButton.setVisibility(View.GONE);
        }
    }

    private void openCart() {
        Intent intent = new Intent(this, CartActivity.class);
        intent.putExtra("storeId", storeId);
        intent.putExtra("storeName", storeName);
        startActivity(intent);
    }
}
