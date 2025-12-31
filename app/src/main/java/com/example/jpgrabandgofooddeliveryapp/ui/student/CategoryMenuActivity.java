package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.app.ActivityOptions;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.CartItem;
import com.example.jpgrabandgofooddeliveryapp.data.MenuItem;
import com.example.jpgrabandgofooddeliveryapp.data.StoreMenuData;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class CategoryMenuActivity extends AppCompatActivity {
    
    public static final String EXTRA_CATEGORY = "category";
    public static final String EXTRA_STORE_ID = "storeId";
    public static final String EXTRA_STORE_NAME = "storeName";
    
    // Category constants
    public static final String CATEGORY_RICE_MEALS = "rice_meals";
    public static final String CATEGORY_VIANDS = "viands";
    public static final String CATEGORY_SNACKS = "snacks";
    public static final String CATEGORY_BEVERAGES = "beverages";
    public static final String CATEGORY_DESSERTS = "desserts";
    public static final String CATEGORY_SOUPS = "soups";
    
    private RecyclerView recyclerView;
    private MenuAdapter adapter;
    private List<MenuItem> categoryItems = new ArrayList<>();
    private List<CartItem> cartItems = new ArrayList<>();
    
    private String category;
    private String storeId;
    private String storeName;
    
    private View viewCartButton;
    private TextView cartBadge;
    private TextView cartTotalText;
    private TextView itemCountText;
    private View emptyStateLayout;
    private LinearLayout headerBackground;
    
    // Background executor for heavy operations
    private final Executor backgroundExecutor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_category_menu);
        
        // Get intent extras
        category = getIntent().getStringExtra(EXTRA_CATEGORY);
        storeId = getIntent().getStringExtra(EXTRA_STORE_ID);
        storeName = getIntent().getStringExtra(EXTRA_STORE_NAME);
        
        if (category == null) category = CATEGORY_RICE_MEALS;
        
        initViews();
        setupHeader();
        setupRecyclerView();
        setupCartButton();
        
        // Load items in background with slight delay for UI to settle
        mainHandler.postDelayed(this::loadCategoryItems, 100);
    }
    
    private void initViews() {
        recyclerView = findViewById(R.id.categoryMenuRecyclerView);
        viewCartButton = findViewById(R.id.viewCartButton);
        cartBadge = findViewById(R.id.cartBadge);
        cartTotalText = findViewById(R.id.cartTotalText);
        itemCountText = findViewById(R.id.itemCountText);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        headerBackground = findViewById(R.id.headerBackground);
        
        findViewById(R.id.backButton).setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });
    }
    
    private void setupHeader() {
        TextView titleText = findViewById(R.id.categoryTitleText);
        TextView descText = findViewById(R.id.categoryDescText);
        TextView iconText = findViewById(R.id.categoryIcon);
        
        switch (category) {
            case CATEGORY_RICE_MEALS:
                titleText.setText("Rice Meals");
                descText.setText("Delicious rice dishes with savory toppings");
                iconText.setText("🍚");
                headerBackground.setBackgroundResource(R.drawable.gradient_primary);
                break;
            case CATEGORY_VIANDS:
                titleText.setText("Viands");
                descText.setText("Tasty ulam to pair with your rice");
                iconText.setText("🍖");
                headerBackground.setBackgroundResource(R.drawable.gradient_yellow);
                break;
            case CATEGORY_SNACKS:
                titleText.setText("Snacks");
                descText.setText("Light bites for any time of day");
                iconText.setText("🍟");
                headerBackground.setBackgroundResource(R.drawable.gradient_green);
                break;
            case CATEGORY_BEVERAGES:
                titleText.setText("Beverages");
                descText.setText("Refreshing drinks to quench your thirst");
                iconText.setText("🥤");
                headerBackground.setBackgroundResource(R.drawable.gradient_blue);
                break;
            case CATEGORY_DESSERTS:
                titleText.setText("Desserts");
                descText.setText("Sweet treats to end your meal");
                iconText.setText("🍨");
                headerBackground.setBackgroundResource(R.drawable.gradient_purple);
                break;
            case CATEGORY_SOUPS:
                titleText.setText("Soups");
                descText.setText("Warm and comforting soup dishes");
                iconText.setText("🍜");
                headerBackground.setBackgroundResource(R.drawable.gradient_red);
                break;
            default:
                titleText.setText("Menu");
                descText.setText("Browse our menu items");
                iconText.setText("🍽️");
                headerBackground.setBackgroundResource(R.drawable.gradient_primary);
        }
    }
    
    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new MenuAdapter(categoryItems, this::onMenuItemClick);
        recyclerView.setAdapter(adapter);
    }
    
    private void loadCategoryItems() {
        // Get all menu items for the store
        List<MenuItem> allItems = StoreMenuData.getMenuForStore(storeId);
        
        // Filter by category
        categoryItems.clear();
        for (MenuItem item : allItems) {
            if (matchesCategory(item, category)) {
                categoryItems.add(item);
            }
        }
        
        // Update UI
        if (categoryItems.isEmpty()) {
            emptyStateLayout.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            itemCountText.setText("0 items");
        } else {
            emptyStateLayout.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            itemCountText.setText(categoryItems.size() + " item" + (categoryItems.size() > 1 ? "s" : ""));
        }
        
        adapter.notifyDataSetChanged();
    }
    
    private boolean matchesCategory(MenuItem item, String category) {
        String itemName = item.getName().toLowerCase();
        String itemDesc = item.getDescription().toLowerCase();
        
        switch (category) {
            case CATEGORY_RICE_MEALS:
                return itemName.contains("rice") || itemName.contains("silog") || 
                       itemName.contains("sinangag") || itemDesc.contains("rice") ||
                       itemName.contains("fried rice") || itemName.contains("adobo rice");
            case CATEGORY_VIANDS:
                return itemName.contains("adobo") || itemName.contains("lechon") ||
                       itemName.contains("kare") || itemName.contains("sisig") ||
                       itemName.contains("bbq") || itemName.contains("pork") ||
                       itemName.contains("chicken") || itemName.contains("beef") ||
                       itemName.contains("grilled") || itemName.contains("inihaw") ||
                       itemDesc.contains("ulam") || itemDesc.contains("viand");
            case CATEGORY_SNACKS:
                return itemName.contains("fries") || itemName.contains("lumpia") ||
                       itemName.contains("empanada") || itemName.contains("turon") ||
                       itemName.contains("banana") || itemName.contains("chips") ||
                       itemName.contains("kwek") || itemName.contains("fishball") ||
                       itemDesc.contains("snack") || itemDesc.contains("merienda");
            case CATEGORY_BEVERAGES:
                return itemName.contains("juice") || itemName.contains("shake") ||
                       itemName.contains("soda") || itemName.contains("water") ||
                       itemName.contains("coffee") || itemName.contains("tea") ||
                       itemName.contains("gulaman") || itemName.contains("sago") ||
                       itemName.contains("drink") || itemName.contains("iced") ||
                       itemDesc.contains("beverage") || itemDesc.contains("drink");
            case CATEGORY_DESSERTS:
                return itemName.contains("halo") || itemName.contains("leche") ||
                       itemName.contains("cake") || itemName.contains("ice cream") ||
                       itemName.contains("mais") || itemName.contains("sweet") ||
                       itemName.contains("buko") || itemName.contains("pandan") ||
                       itemDesc.contains("dessert") || itemDesc.contains("sweet");
            case CATEGORY_SOUPS:
                return itemName.contains("sinigang") || itemName.contains("tinola") ||
                       itemName.contains("bulalo") || itemName.contains("nilaga") ||
                       itemName.contains("soup") || itemName.contains("sabaw") ||
                       itemDesc.contains("soup") || itemDesc.contains("broth");
            default:
                return true;
        }
    }
    
    private void onMenuItemClick(MenuItem item) {
        // Add to cart
        boolean found = false;
        for (CartItem cartItem : cartItems) {
            if (cartItem.getMenuItemId().equals(item.getId())) {
                cartItem.setQuantity(cartItem.getQuantity() + 1);
                found = true;
                break;
            }
        }
        
        if (!found) {
            CartItem newItem = new CartItem(
                item.getId(),
                item.getName(),
                item.getPrice(),
                1,
                item.getImageUrl()
            );
            cartItems.add(newItem);
        }
        
        Toast.makeText(this, item.getName() + " added to cart", Toast.LENGTH_SHORT).show();
        updateCartButton();
    }
    
    private void setupCartButton() {
        viewCartButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, CartActivity.class);
            intent.putExtra("storeId", storeId);
            intent.putExtra("storeName", storeName);
            intent.putExtra("cartItems", (Serializable) new ArrayList<>(cartItems));
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });
    }
    
    private void updateCartButton() {
        int itemCount = cartItems.size();
        double total = 0;
        for (CartItem item : cartItems) {
            total += item.getPrice() * item.getQuantity();
        }
        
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
    
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
