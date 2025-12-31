package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.CartItem;
import com.example.jpgrabandgofooddeliveryapp.data.CartManager;
import com.example.jpgrabandgofooddeliveryapp.data.MenuItem;
import com.example.jpgrabandgofooddeliveryapp.data.Order;
import com.example.jpgrabandgofooddeliveryapp.data.StoreMenuData;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.example.jpgrabandgofooddeliveryapp.services.InAppNotificationManager;
import com.example.jpgrabandgofooddeliveryapp.services.NotificationService;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CartActivity extends AppCompatActivity {
    private RecyclerView cartRecyclerView;
    private CartAdapter cartAdapter;
    private TextView totalAmountTextView;
    private TextView subtotalText;
    private TextView itemCountText;
    private TextView deliveryFeeText;
    private TextView promoDiscountText;
    private TextView deliveryLocationText;
    private TextView deliverySpeedText;
    private View promoDiscountLayout;
    private View emptyStateLayout;
    private MaterialCardView addOnsCard;
    private LinearLayout addOnsContainer;
    private Button checkoutButton;
    private List<CartItem> cartItems = new ArrayList<>();
    private CartManager cartManager;
    private String storeId;
    private String storeName;
    private String studentId;
    private String studentName;
    private FirebaseService firebaseService;
    private InAppNotificationManager inAppNotificationManager;
    
    // Promo code variables
    private String appliedPromoCode = null;
    private double promoDiscount = 0.0;
    private int selectedFloor = 0; // 0 means not selected yet
    private double deliveryFee = 0.0;
    
    // Add-ons suggestions - persisted for the session
    private List<MenuItem> suggestedAddOnsList = new ArrayList<>();
    private boolean addOnsInitialized = false;
    
    // Valid promo codes with discount percentages
    private static final Map<String, Double> PROMO_CODES = new HashMap<String, Double>() {{
        put("WELCOME10", 0.10);   // 10% discount
        put("SAVE20", 0.20);      // 20% discount
        put("JPGRAB15", 0.15);    // 15% discount
        put("STUDENT5", 0.05);    // 5% discount
        put("FREESHIP", 0.0);     // Free shipping (special handling)
    }};
    
    // Delivery fee per floor (₱5 base + ₱3 per floor)
    private static final double BASE_DELIVERY_FEE = 5.0;
    private static final double PER_FLOOR_FEE = 3.0;

    // Building and floor options for St. John Paul II College of Davao
    // 4 buildings (A, B, C, D), 7 floors each, 5 rooms per floor
    private static final String[] BUILDINGS = {
        "Select Building",
        "Building A",
        "Building B",
        "Building C",
        "Building D"
    };

    private static final String[] FLOORS = {
        "Select Floor",
        "1st Floor",
        "2nd Floor",
        "3rd Floor",
        "4th Floor",
        "5th Floor",
        "6th Floor",
        "7th Floor"
    };
    
    // Floor index mapping for room generation (1-7)
    private static final int[] FLOOR_NUMBERS = {0, 1, 2, 3, 4, 5, 6, 7};

    // Generate room options based on building letter and floor number
    // Format: A21, A22, A23, A24, A25 for Building A, 2nd Floor
    private String[] getRoomOptions(int buildingIndex, int floorIndex) {
        if (buildingIndex <= 0 || floorIndex <= 0) {
            return new String[]{"Select Room"};
        }
        
        // Get building letter (A, B, C, D)
        char buildingLetter = (char) ('A' + (buildingIndex - 1));
        
        // Get floor number (1-7)
        int floorNum = floorIndex;
        
        // Generate 5 rooms per floor: A21, A22, A23, A24, A25
        String[] rooms = new String[6]; // Including "Select Room"
        rooms[0] = "Select Room";
        for (int i = 1; i <= 5; i++) {
            rooms[i] = String.format("%c%d%d", buildingLetter, floorNum, i);
        }
        return rooms;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        firebaseService = new FirebaseService(this);
        cartManager = CartManager.getInstance(this);
        studentId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        // Initialize in-app notification manager
        inAppNotificationManager = new InAppNotificationManager(this);

        cartRecyclerView = findViewById(R.id.cartRecyclerView);
        totalAmountTextView = findViewById(R.id.totalAmountTextView);
        subtotalText = findViewById(R.id.subtotalText);
        itemCountText = findViewById(R.id.itemCountText);
        deliveryFeeText = findViewById(R.id.deliveryFeeText);
        promoDiscountText = findViewById(R.id.promoDiscountText);
        promoDiscountLayout = findViewById(R.id.promoDiscountLayout);
        emptyStateLayout = findViewById(R.id.emptyStateLayout);
        checkoutButton = findViewById(R.id.checkoutButton);
        deliveryLocationText = findViewById(R.id.deliveryLocationText);
        deliverySpeedText = findViewById(R.id.deliverySpeedText);
        addOnsCard = findViewById(R.id.addOnsCard);
        addOnsContainer = findViewById(R.id.addOnsContainer);
        
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
        
        // Clear all button
        TextView clearAllButton = findViewById(R.id.clearAllButton);
        if (clearAllButton != null) {
            clearAllButton.setOnClickListener(v -> {
                cartManager.clearCart();
                cartItems.clear();
                cartAdapter.notifyDataSetChanged();
                // Reset promo code when cart is cleared
                appliedPromoCode = null;
                promoDiscount = 0.0;
                updateTotal();
            });
        }
        
        // Promo code card click
        View promoCard = findViewById(R.id.promoCard);
        if (promoCard != null) {
            promoCard.setOnClickListener(v -> showPromoCodeDialog());
        }

        storeId = getIntent().getStringExtra("storeId");
        storeName = getIntent().getStringExtra("storeName");
        
        // Load cart items from CartManager
        cartItems = new ArrayList<>(cartManager.getCartItems());

        cartRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        cartAdapter = new CartAdapter(cartItems, this::onCartItemChanged);
        cartRecyclerView.setAdapter(cartAdapter);

        loadStudentName();
        updateTotal();
        setupCheckoutButton();
    }
    
    private void showPromoCodeDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_promo_code, null);
        builder.setView(dialogView);
        
        android.widget.EditText promoEditText = dialogView.findViewById(R.id.promoCodeEditText);
        Button applyButton = dialogView.findViewById(R.id.applyPromoButton);
        Button removeButton = dialogView.findViewById(R.id.removePromoButton);
        TextView statusText = dialogView.findViewById(R.id.promoStatusText);
        
        // Show current promo if applied
        if (appliedPromoCode != null) {
            promoEditText.setText(appliedPromoCode);
            statusText.setText("✓ Promo code \"" + appliedPromoCode + "\" applied!");
            statusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            statusText.setVisibility(View.VISIBLE);
            removeButton.setVisibility(View.VISIBLE);
        } else {
            removeButton.setVisibility(View.GONE);
            statusText.setVisibility(View.GONE);
        }
        
        android.app.AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.rounded_background);
        }
        
        applyButton.setOnClickListener(v -> {
            String code = promoEditText.getText().toString().trim().toUpperCase();
            
            if (code.isEmpty()) {
                statusText.setText("Please enter a promo code");
                statusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                statusText.setVisibility(View.VISIBLE);
                return;
            }
            
            if (PROMO_CODES.containsKey(code)) {
                appliedPromoCode = code;
                double discountPercent = PROMO_CODES.get(code);
                
                if (code.equals("FREESHIP")) {
                    statusText.setText("✓ Free shipping applied!");
                } else {
                    statusText.setText("✓ " + (int)(discountPercent * 100) + "% discount applied!");
                }
                statusText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                statusText.setVisibility(View.VISIBLE);
                removeButton.setVisibility(View.VISIBLE);
                
                updateTotal();
                Toast.makeText(this, "Promo code applied!", Toast.LENGTH_SHORT).show();
            } else {
                statusText.setText("Invalid promo code");
                statusText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                statusText.setVisibility(View.VISIBLE);
            }
        });
        
        removeButton.setOnClickListener(v -> {
            appliedPromoCode = null;
            promoDiscount = 0.0;
            promoEditText.setText("");
            statusText.setVisibility(View.GONE);
            removeButton.setVisibility(View.GONE);
            updateTotal();
            Toast.makeText(this, "Promo code removed", Toast.LENGTH_SHORT).show();
        });
        
        dialog.show();
    }
    
    private double calculateDeliveryFee(int floor) {
        if (floor <= 0) return 0.0;
        // ₱5 base + ₱3 per floor (1st floor = ₱8, 2nd = ₱11, etc.)
        return BASE_DELIVERY_FEE + (floor * PER_FLOOR_FEE);
    }
    
    private void onCartItemChanged() {
        // Sync local list with CartManager
        cartManager.clearCart();
        for (CartItem item : cartItems) {
            cartManager.addItem(item);
        }
        updateTotal();
    }

    private void loadStudentName() {
        firebaseService.getUserFromStudents(studentId, task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                DocumentSnapshot doc = task.getResult();
                if (doc.exists()) {
                    studentName = doc.getString("name");
                }
            }
        });
    }

    private void updateTotal() {
        double subtotal = 0;
        for (CartItem item : cartItems) {
            subtotal += item.getTotalPrice();
        }
        
        // Update subtotal
        if (subtotalText != null) {
            subtotalText.setText(String.format("₱%.2f", subtotal));
        }
        
        // Update delivery fee display
        if (deliveryFeeText != null) {
            if (selectedFloor > 0) {
                deliveryFee = calculateDeliveryFee(selectedFloor);
                // Check for free shipping promo
                if (appliedPromoCode != null && appliedPromoCode.equals("FREESHIP")) {
                    deliveryFeeText.setText("FREE");
                    deliveryFeeText.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                    deliveryFee = 0;
                } else {
                    deliveryFeeText.setText(String.format("₱%.2f", deliveryFee));
                    deliveryFeeText.setTextColor(getResources().getColor(android.R.color.black));
                }
            } else {
                deliveryFeeText.setText("Select floor at checkout");
                deliveryFeeText.setTextColor(getResources().getColor(android.R.color.darker_gray));
                deliveryFee = 0;
            }
        }
        
        // Calculate promo discount
        promoDiscount = 0.0;
        if (appliedPromoCode != null && PROMO_CODES.containsKey(appliedPromoCode)) {
            double discountPercent = PROMO_CODES.get(appliedPromoCode);
            if (!appliedPromoCode.equals("FREESHIP")) {
                promoDiscount = subtotal * discountPercent;
            }
        }
        
        // Update promo discount display
        if (promoDiscountLayout != null && promoDiscountText != null) {
            if (promoDiscount > 0) {
                promoDiscountLayout.setVisibility(View.VISIBLE);
                promoDiscountText.setText(String.format("-₱%.2f", promoDiscount));
            } else {
                promoDiscountLayout.setVisibility(View.GONE);
            }
        }
        
        // Calculate total: subtotal + delivery fee - promo discount
        double total = subtotal + deliveryFee - promoDiscount;
        totalAmountTextView.setText(String.format("₱%.2f", total));
        
        // Update item count
        int itemCount = 0;
        for (CartItem item : cartItems) {
            itemCount += item.getQuantity();
        }
        if (itemCountText != null) {
            itemCountText.setText(itemCount + " item" + (itemCount != 1 ? "s" : ""));
        }
        
        // Update delivery time estimation based on item count
        updateDeliveryTimeEstimation(itemCount);
        
        // Setup smart add-ons suggestions
        setupSmartAddOns();
        
        // Show/hide empty state
        if (emptyStateLayout != null) {
            if (cartItems.isEmpty()) {
                emptyStateLayout.setVisibility(View.VISIBLE);
                cartRecyclerView.setVisibility(View.GONE);
            } else {
                emptyStateLayout.setVisibility(View.GONE);
                cartRecyclerView.setVisibility(View.VISIBLE);
            }
        }
        
        checkoutButton.setEnabled(!cartItems.isEmpty());
    }

    private void setupCheckoutButton() {
        checkoutButton.setOnClickListener(v -> {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }
            showCheckoutDialog();
        });
    }
    
    private void updateDeliveryTimeEstimation(int itemCount) {
        if (deliveryLocationText == null || deliverySpeedText == null) return;
        
        int minTime, maxTime;
        String speed;
        int speedColor;
        
        if (itemCount <= 2) {
            minTime = 10;
            maxTime = 15;
            speed = "Fast";
            speedColor = Color.parseColor("#22C55E"); // Green
        } else if (itemCount <= 5) {
            minTime = 15;
            maxTime = 20;
            speed = "Normal";
            speedColor = Color.parseColor("#F59E0B"); // Orange
        } else if (itemCount <= 8) {
            minTime = 20;
            maxTime = 30;
            speed = "Moderate";
            speedColor = Color.parseColor("#F59E0B"); // Orange
        } else {
            minTime = 30;
            maxTime = 45;
            speed = "Extended";
            speedColor = Color.parseColor("#EF4444"); // Red
        }
        
        deliveryLocationText.setText("Estimated: " + minTime + "-" + maxTime + " minutes");
        deliverySpeedText.setText(speed);
        deliverySpeedText.setTextColor(speedColor);
    }
    
    private void updateCheckoutDeliveryTimeEstimation(int itemCount, TextView timeText, TextView speedText) {
        if (timeText == null || speedText == null) return;
        
        int minTime, maxTime;
        String speed;
        int speedColor;
        
        if (itemCount <= 2) {
            minTime = 10;
            maxTime = 15;
            speed = "Fast";
            speedColor = Color.parseColor("#22C55E"); // Green
        } else if (itemCount <= 5) {
            minTime = 15;
            maxTime = 20;
            speed = "Normal";
            speedColor = Color.parseColor("#F59E0B"); // Orange
        } else if (itemCount <= 8) {
            minTime = 20;
            maxTime = 30;
            speed = "Moderate";
            speedColor = Color.parseColor("#F59E0B"); // Orange
        } else {
            minTime = 30;
            maxTime = 45;
            speed = "Extended";
            speedColor = Color.parseColor("#EF4444"); // Red
        }
        
        timeText.setText(minTime + "-" + maxTime + " minutes");
        timeText.setTextColor(Color.parseColor("#1E40AF")); // Blue
        speedText.setText(speed);
        speedText.setTextColor(speedColor);
    }
    
    private void setupSmartAddOns() {
        if (addOnsCard == null || addOnsContainer == null) return;
        
        // Hide if cart is empty
        if (cartItems.isEmpty()) {
            addOnsCard.setVisibility(View.GONE);
            addOnsInitialized = false; // Reset so new suggestions are generated next time
            suggestedAddOnsList.clear();
            return;
        }
        
        // Get store menu items to suggest add-ons
        String currentStoreId = cartManager.getCurrentStoreId();
        if (currentStoreId == null || currentStoreId.isEmpty()) {
            addOnsCard.setVisibility(View.GONE);
            return;
        }
        
        List<MenuItem> storeMenu = StoreMenuData.getMenuForStore(currentStoreId);
        if (storeMenu == null || storeMenu.isEmpty()) {
            addOnsCard.setVisibility(View.GONE);
            return;
        }
        
        // Only generate suggestions once per session, then keep them persistent
        if (!addOnsInitialized) {
            suggestedAddOnsList = getSuggestedAddOns(storeMenu);
            addOnsInitialized = true;
        }
        
        if (suggestedAddOnsList.isEmpty()) {
            addOnsCard.setVisibility(View.GONE);
            return;
        }
        
        addOnsCard.setVisibility(View.VISIBLE);
        addOnsContainer.removeAllViews();
        
        // Add up to 3 suggestions - they stay persistent
        int count = 0;
        for (MenuItem addOn : suggestedAddOnsList) {
            if (count >= 3) break;
            addAddOnItem(addOn);
            count++;
        }
    }
    
    private List<MenuItem> getSuggestedAddOns(List<MenuItem> storeMenu) {
        List<MenuItem> suggestions = new ArrayList<>();
        
        // Check what types of items are in cart
        boolean hasMainDish = false;
        boolean hasRice = false;
        boolean hasDrink = false;
        boolean hasDessert = false;
        
        for (CartItem item : cartItems) {
            String name = item.getMenuItemName().toLowerCase();
            if (name.contains("rice") || name.contains("sinangag")) {
                hasRice = true;
            } else if (name.contains("juice") || name.contains("tea") || name.contains("water") || 
                       name.contains("shake") || name.contains("drink") || name.contains("soda") ||
                       name.contains("gulaman") || name.contains("buko")) {
                hasDrink = true;
            } else if (name.contains("flan") || name.contains("turon") || name.contains("biko") ||
                       name.contains("halo") || name.contains("cake") || name.contains("dessert")) {
                hasDessert = true;
            } else {
                // Assume it's a main dish
                hasMainDish = true;
            }
        }
        
        // Suggest based on what's missing - don't filter by cart items
        for (MenuItem item : storeMenu) {
            String name = item.getName().toLowerCase();
            
            // Suggest rice if they have main dish but no rice
            if (hasMainDish && !hasRice && (name.contains("rice") || name.contains("sinangag"))) {
                suggestions.add(item);
                hasRice = true; // Mark as suggested to avoid duplicates
                continue;
            }
            
            // Suggest drinks if they don't have any
            if (!hasDrink && (name.contains("juice") || name.contains("tea") || name.contains("water") || 
                             name.contains("shake") || name.contains("gulaman") || name.contains("buko"))) {
                suggestions.add(item);
                hasDrink = true; // Mark as suggested
                continue;
            }
            
            // Suggest desserts if they don't have any
            if (!hasDessert && (name.contains("flan") || name.contains("turon") || name.contains("biko") ||
                               name.contains("halo"))) {
                suggestions.add(item);
                hasDessert = true; // Mark as suggested
                continue;
            }
            
            // Stop if we have enough suggestions
            if (suggestions.size() >= 3) break;
        }
        
        return suggestions;
    }
    
    private void addAddOnItem(MenuItem item) {
        View addOnView = LayoutInflater.from(this).inflate(R.layout.item_addon_suggestion, addOnsContainer, false);
        
        TextView nameText = addOnView.findViewById(R.id.addOnName);
        TextView priceText = addOnView.findViewById(R.id.addOnPrice);
        com.google.android.material.button.MaterialButton addButton = addOnView.findViewById(R.id.addOnAddButton);
        
        nameText.setText(item.getName());
        priceText.setText(String.format("+₱%.0f", item.getPrice()));
        
        // Check if item is already in cart
        boolean isInCart = isItemInCart(item.getId());
        updateAddOnButtonState(addButton, priceText, isInCart);
        
        addButton.setOnClickListener(v -> {
            boolean currentlyInCart = isItemInCart(item.getId());
            
            if (currentlyInCart) {
                // Remove from cart
                removeItemFromCartById(item.getId());
                Toast.makeText(this, item.getName() + " removed", Toast.LENGTH_SHORT).show();
            } else {
                // Add to cart
                CartItem cartItem = new CartItem(item.getId(), item.getName(), item.getPrice(), 1, item.getImageUrl(), null, null);
                cartItems.add(cartItem);
                cartManager.addItem(cartItem);
                Toast.makeText(this, item.getName() + " added!", Toast.LENGTH_SHORT).show();
            }
            
            cartAdapter.notifyDataSetChanged();
            updateTotal();
        });
        
        addOnsContainer.addView(addOnView);
    }
    
    private boolean isItemInCart(String itemId) {
        for (CartItem item : cartItems) {
            if (item.getMenuItemId().equals(itemId)) {
                return true;
            }
        }
        return false;
    }
    
    private void removeItemFromCartById(String itemId) {
        for (int i = cartItems.size() - 1; i >= 0; i--) {
            if (cartItems.get(i).getMenuItemId().equals(itemId)) {
                cartItems.remove(i);
                break;
            }
        }
        cartManager.removeItemById(itemId);
    }
    
    private void updateAddOnButtonState(com.google.android.material.button.MaterialButton button, TextView priceText, boolean isInCart) {
        if (isInCart) {
            // Show checkmark and "Added" state
            button.setIconResource(R.drawable.ic_check);
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#22C55E"))); // Green
            priceText.setText("Added");
            priceText.setTextColor(Color.parseColor("#22C55E"));
        } else {
            // Show add icon and price
            button.setIconResource(R.drawable.ic_add);
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#1E40AF"))); // Blue
        }
    }

    private void showCheckoutDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_checkout, null);
        builder.setView(dialogView);

        // Get views
        Spinner buildingSpinner = dialogView.findViewById(R.id.buildingSpinner);
        Spinner floorSpinner = dialogView.findViewById(R.id.floorSpinner);
        Spinner roomSpinner = dialogView.findViewById(R.id.roomSpinner);
        TextView deliveryPreviewText = dialogView.findViewById(R.id.deliveryPreviewText);
        TextView checkoutDeliveryFeeText = dialogView.findViewById(R.id.checkoutDeliveryFeeText);
        TextView checkoutDeliveryTimeText = dialogView.findViewById(R.id.checkoutDeliveryTimeText);
        TextView checkoutDeliverySpeedText = dialogView.findViewById(R.id.checkoutDeliverySpeedText);
        com.google.android.material.textfield.TextInputEditText notesEditText = dialogView.findViewById(R.id.notesEditText);
        Button confirmButton = dialogView.findViewById(R.id.confirmButton);
        
        // Calculate and display delivery time estimation based on cart items
        int itemCount = 0;
        for (CartItem item : cartItems) {
            itemCount += item.getQuantity();
        }
        updateCheckoutDeliveryTimeEstimation(itemCount, checkoutDeliveryTimeText, checkoutDeliverySpeedText);

        // Setup building spinner
        ArrayAdapter<String> buildingAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, BUILDINGS);
        buildingAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        buildingSpinner.setAdapter(buildingAdapter);

        // Setup floor spinner
        ArrayAdapter<String> floorAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, FLOORS);
        floorAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        floorSpinner.setAdapter(floorAdapter);

        // Setup room spinner with initial empty state
        ArrayAdapter<String> roomAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, new String[]{"Select Room"});
        roomAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        roomSpinner.setAdapter(roomAdapter);

        // Method to update room options based on building and floor selection
        Runnable updateRoomOptions = () -> {
            int buildingIndex = buildingSpinner.getSelectedItemPosition();
            int floorIndex = floorSpinner.getSelectedItemPosition();
            String[] rooms = getRoomOptions(buildingIndex, floorIndex);
            ArrayAdapter<String> newRoomAdapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item, rooms);
            newRoomAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            roomSpinner.setAdapter(newRoomAdapter);
        };

        // Update delivery preview on changes
        Runnable updatePreview = () -> {
            String building = buildingSpinner.getSelectedItemPosition() > 0 ?
                    BUILDINGS[buildingSpinner.getSelectedItemPosition()] : "";
            String floor = floorSpinner.getSelectedItemPosition() > 0 ?
                    FLOORS[floorSpinner.getSelectedItemPosition()] : "";
            String room = roomSpinner.getSelectedItemPosition() > 0 ?
                    (String) roomSpinner.getSelectedItem() : "";

            StringBuilder preview = new StringBuilder();
            if (!building.isEmpty()) {
                preview.append(building);
            }
            if (!floor.isEmpty()) {
                if (preview.length() > 0) preview.append(", ");
                preview.append(floor);
            }
            if (!room.isEmpty()) {
                if (preview.length() > 0) preview.append(", ");
                preview.append("Room ").append(room);
            }

            if (preview.length() > 0) {
                deliveryPreviewText.setText(preview.toString());
            } else {
                deliveryPreviewText.setText("Select building, floor and room");
            }
        };

        buildingSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateRoomOptions.run();
                updatePreview.run();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        floorSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFloor = position; // 0 = not selected, 1-7 = floor number
                updateRoomOptions.run();
                updatePreview.run();
                
                // Update delivery fee display in checkout dialog
                if (checkoutDeliveryFeeText != null) {
                    if (position > 0) {
                        double fee = calculateDeliveryFee(position);
                        checkoutDeliveryFeeText.setText(String.format("₱%.2f", fee));
                        checkoutDeliveryFeeText.setTextColor(Color.parseColor("#D97706")); // Orange
                    } else {
                        checkoutDeliveryFeeText.setText("Select floor to see fee");
                        checkoutDeliveryFeeText.setTextColor(Color.parseColor("#94A3B8")); // Gray
                    }
                }
                
                updateTotal(); // Update delivery fee based on floor
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        roomSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updatePreview.run();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        android.app.AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.rounded_background);
        }

        confirmButton.setOnClickListener(v -> {
            // Validate selections
            if (buildingSpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Please select a building", Toast.LENGTH_SHORT).show();
                return;
            }
            if (floorSpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Please select a floor", Toast.LENGTH_SHORT).show();
                return;
            }
            if (roomSpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Please select a room", Toast.LENGTH_SHORT).show();
                return;
            }

            String room = (String) roomSpinner.getSelectedItem();

            // Build delivery location string
            String deliveryLocation = BUILDINGS[buildingSpinner.getSelectedItemPosition()] + ", " +
                    FLOORS[floorSpinner.getSelectedItemPosition()] + ", Room " + room;
            String notes = notesEditText.getText().toString().trim();

            placeOrder(deliveryLocation, notes);
            dialog.dismiss();
        });

        dialog.show();
    }

    private void placeOrder(String deliveryLocation, String notes) {
        double subtotal = 0;
        for (CartItem item : cartItems) {
            subtotal += item.getTotalPrice();
        }
        
        // Calculate final total with delivery fee and promo discount
        double finalDeliveryFee = deliveryFee;
        if (appliedPromoCode != null && appliedPromoCode.equals("FREESHIP")) {
            finalDeliveryFee = 0;
        }
        
        double finalDiscount = promoDiscount;
        double totalAmount = subtotal + finalDeliveryFee - finalDiscount;

        String orderId = UUID.randomUUID().toString();
        Order order = new Order(orderId, studentId, studentName, storeId, storeName,
                new ArrayList<>(cartItems), totalAmount, "pending",
                System.currentTimeMillis(), deliveryLocation, notes);

        firebaseService.createOrder(order, docRef -> {
            // Clear cart after successful order
            cartManager.clearCart();
            
            // Reset promo code
            appliedPromoCode = null;
            promoDiscount = 0.0;
            selectedFloor = 0;
            
            // Show in-app notification for order confirmation
            if (inAppNotificationManager != null) {
                inAppNotificationManager.show(
                    "✅ Order Placed Successfully!",
                    "Your order from " + storeName + " has been sent. Track your order status.",
                    InAppNotificationManager.TYPE_SUCCESS
                );
            }
            
            Toast.makeText(this, "Order placed successfully!", Toast.LENGTH_SHORT).show();
            
            // Send FCM notification to store owner
            sendOrderNotificationToStore(orderId);
            
            Intent intent = new Intent(this, OrderTrackingActivity.class);
            intent.putExtra("orderId", orderId);
            startActivity(intent);
            finish();
        });
    }

    private void sendOrderNotificationToStore(String orderId) {
        firebaseService.getStoreFCMToken(storeId, task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                DocumentSnapshot doc = task.getResult();
                String token = doc.getString("fcmToken");
                if (token != null && !token.isEmpty()) {
                    // Calculate total for notification
                    double subtotal = 0;
                    int itemCount = 0;
                    for (CartItem item : cartItems) {
                        subtotal += item.getTotalPrice();
                        itemCount += item.getQuantity();
                    }
                    
                    String title = "🍽️ New Order Received!";
                    String body = studentName + " ordered " + itemCount + " item" + (itemCount > 1 ? "s" : "") + 
                        " (₱" + String.format("%.2f", subtotal) + ")";
                    
                    Map<String, String> data = new HashMap<>();
                    data.put("type", "new_order");
                    data.put("storeName", storeName);
                    data.put("customerName", studentName);
                    data.put("orderId", orderId);
                    data.put("totalAmount", String.format("%.2f", subtotal));
                    
                    firebaseService.sendFCMNotification(token, title, body, data);
                }
            }
        });
    }

    public void removeItem(int position) {
        if (position >= 0 && position < cartItems.size()) {
            CartItem removedItem = cartItems.get(position);
            cartItems.remove(position);
            cartManager.removeItemById(removedItem.getMenuItemId());
            cartAdapter.notifyDataSetChanged();
            updateTotal();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (inAppNotificationManager != null) {
            inAppNotificationManager.cleanup();
        }
    }
}
