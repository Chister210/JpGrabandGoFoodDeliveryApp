package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import java.io.IOException;
import java.io.InputStream;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends Fragment {
    private TextView welcomeTextView;
    private CardView todaysSpecialsCard, promosCard, quickOrderCard, favoritesCard;
    private FirebaseService firebaseService;

    // Popular Foods carousel
    private ViewPager2 popularFoodsViewPager;
    private LinearLayout foodsIndicatorContainer;
    private PopularFoodsAdapter popularFoodsAdapter;
    private Handler foodsAutoSwipeHandler;
    private Runnable foodsAutoSwipeRunnable;
    private int currentFoodPage = 0;

    // Popular Stores carousel
    private ViewPager2 popularViewPager;
    private LinearLayout indicatorContainer;
    private PopularStoresAdapter popularStoresAdapter;
    private Handler storesAutoSwipeHandler;
    private Runnable storesAutoSwipeRunnable;
    private int currentStorePage = 0;
    
    private final int AUTO_SWIPE_DELAY = 5000; // 5 seconds for slower transition

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_student_home, container, false);

        firebaseService = new FirebaseService(requireContext());

        welcomeTextView = view.findViewById(R.id.welcomeTextView);
        todaysSpecialsCard = view.findViewById(R.id.todaysSpecialsCard);
        promosCard = view.findViewById(R.id.promosCard);
        quickOrderCard = view.findViewById(R.id.quickOrderCard);
        favoritesCard = view.findViewById(R.id.favoritesCard);

        // Initialize Popular Foods carousel
        popularFoodsViewPager = view.findViewById(R.id.popularFoodsViewPager);
        foodsIndicatorContainer = view.findViewById(R.id.foodsIndicatorContainer);

        // Initialize Popular Stores carousel
        popularViewPager = view.findViewById(R.id.popularViewPager);
        indicatorContainer = view.findViewById(R.id.indicatorContainer);

        // Set default welcome message immediately
        welcomeTextView.setText("Welcome back!");
        
        // Setup click listeners first (fast)
        setupClickListeners();

        // Load data asynchronously after view is ready
        view.post(() -> {
            loadUserData();
            setupPopularFoodsCarousel();
            setupPopularStoresCarousel();
        });

        return view;
    }

    private void setupClickListeners() {
        todaysSpecialsCard.setOnClickListener(v -> {
            showTodaysSpecialsDialog();
        });

        promosCard.setOnClickListener(v -> {
            showPromosDialog();
        });

        quickOrderCard.setOnClickListener(v -> {
            showQuickOrderDialog();
        });

        favoritesCard.setOnClickListener(v -> {
            showFavoriteFoodsDialog();
        });
    }

    private void showQuickOrderDialog() {
        try {
            Dialog dialog = new Dialog(requireContext());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_quick_order);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            
            // Find views
            ImageView closeButton = dialog.findViewById(R.id.closeButton);
            LinearLayout reorderRecentLayout = dialog.findViewById(R.id.reorderRecentLayout);
            LinearLayout browsePopularLayout = dialog.findViewById(R.id.browsePopularLayout);
            LinearLayout orderAgainLayout = dialog.findViewById(R.id.orderAgainLayout);
            
            closeButton.setOnClickListener(v -> dialog.dismiss());
            
            reorderRecentLayout.setOnClickListener(v -> {
                dialog.dismiss();
                startActivity(new Intent(getActivity(), MyOrdersActivity.class));
            });
            
            browsePopularLayout.setOnClickListener(v -> {
                dialog.dismiss();
                // Navigate to first store's menu as a quick order option
                Intent intent = new Intent(getActivity(), MenuListActivity.class);
                intent.putExtra("storeId", "aling_nena_store");
                intent.putExtra("storeName", "Aling Nena Store");
                startActivity(intent);
            });
            
            orderAgainLayout.setOnClickListener(v -> {
                dialog.dismiss();
                startActivity(new Intent(getActivity(), MyOrdersActivity.class));
            });
            
            dialog.show();
        } catch (Exception e) {
            // Fallback to store list
            startActivity(new Intent(getActivity(), StoreListActivity.class));
        }
    }

    private void showTodaysSpecialsDialog() {
        try {
            Dialog dialog = new Dialog(requireContext());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_todays_specials);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            
            ImageView closeButton = dialog.findViewById(R.id.closeButton);
            closeButton.setOnClickListener(v -> dialog.dismiss());
            
            // Load food images from assets
            ImageView special1Image = dialog.findViewById(R.id.special1Image);
            ImageView special2Image = dialog.findViewById(R.id.special2Image);
            ImageView special3Image = dialog.findViewById(R.id.special3Image);
            
            // Load images using Glide from assets
            com.bumptech.glide.Glide.with(requireContext())
                .load(android.net.Uri.parse("file:///android_asset/stores/aling_nena/foods/chicken_adobo.jpg"))
                .placeholder(R.drawable.placeholder_food)
                .error(R.drawable.placeholder_food)
                .into(special1Image);
            
            com.bumptech.glide.Glide.with(requireContext())
                .load(android.net.Uri.parse("file:///android_asset/stores/manangs_kitchen/foods/kare_kare.jpg"))
                .placeholder(R.drawable.placeholder_food)
                .error(R.drawable.placeholder_food)
                .into(special2Image);
            
            com.bumptech.glide.Glide.with(requireContext())
                .load(android.net.Uri.parse("file:///android_asset/stores/grill_master/foods/inasal_meal.jpg"))
                .placeholder(R.drawable.placeholder_food)
                .error(R.drawable.placeholder_food)
                .into(special3Image);
            
            // Setup special item clicks
            LinearLayout special1 = dialog.findViewById(R.id.special1Layout);
            LinearLayout special2 = dialog.findViewById(R.id.special2Layout);
            LinearLayout special3 = dialog.findViewById(R.id.special3Layout);
            
            special1.setOnClickListener(v -> {
                dialog.dismiss();
                navigateToStore("Aling Nena Store");
            });
            
            special2.setOnClickListener(v -> {
                dialog.dismiss();
                navigateToStore("Manang's Kitchen");
            });
            
            special3.setOnClickListener(v -> {
                dialog.dismiss();
                navigateToStore("Grill Master");
            });
            
            dialog.show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to load today's specials", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPromosDialog() {
        try {
            Dialog dialog = new Dialog(requireContext());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_promos);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            
            ImageView closeButton = dialog.findViewById(R.id.closeButton);
            closeButton.setOnClickListener(v -> dialog.dismiss());
            
            // Promo code input
            android.widget.EditText promoCodeInput = dialog.findViewById(R.id.promoCodeInput);
            Button applyCodeButton = dialog.findViewById(R.id.applyCodeButton);
            
            applyCodeButton.setOnClickListener(v -> {
                String code = promoCodeInput.getText().toString().trim().toUpperCase();
                if (code.isEmpty()) {
                    Toast.makeText(getContext(), "Please enter a promo code", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                // Validate promo codes
                switch (code) {
                    case "JPIICD10":
                        dialog.dismiss();
                        showPromoSuccessDialog("10% Student Discount", "You got 10% off on your next order!", code);
                        break;
                    case "FREEDEL":
                        dialog.dismiss();
                        showPromoSuccessDialog("Free Delivery", "Free delivery on orders ₱100+!", code);
                        break;
                    case "COMBO2025":
                        dialog.dismiss();
                        showPromoSuccessDialog("Combo Deal", "Buy 2 items, get 1 FREE drink!", code);
                        break;
                    case "WELCOME":
                        dialog.dismiss();
                        showPromoSuccessDialog("Welcome Bonus", "₱20 off your first order!", code);
                        break;
                    default:
                        Toast.makeText(getContext(), "Invalid promo code. Try again!", Toast.LENGTH_SHORT).show();
                        promoCodeInput.setText("");
                        break;
                }
            });
            
            // Setup promo clicks to auto-fill code
            LinearLayout promo1 = dialog.findViewById(R.id.promo1Layout);
            LinearLayout promo2 = dialog.findViewById(R.id.promo2Layout);
            LinearLayout promo3 = dialog.findViewById(R.id.promo3Layout);
            
            promo1.setOnClickListener(v -> {
                promoCodeInput.setText("JPIICD10");
                Toast.makeText(getContext(), "Code copied! Tap Apply to use.", Toast.LENGTH_SHORT).show();
            });
            
            promo2.setOnClickListener(v -> {
                promoCodeInput.setText("FREEDEL");
                Toast.makeText(getContext(), "Code copied! Tap Apply to use.", Toast.LENGTH_SHORT).show();
            });
            
            promo3.setOnClickListener(v -> {
                promoCodeInput.setText("COMBO2025");
                Toast.makeText(getContext(), "Code copied! Tap Apply to use.", Toast.LENGTH_SHORT).show();
            });
            
            dialog.show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to load promos", Toast.LENGTH_SHORT).show();
        }
    }

    private void showPromoSuccessDialog(String title, String message, String code) {
        new android.app.AlertDialog.Builder(requireContext())
            .setTitle("🎉 " + title)
            .setMessage(message + "\n\nCode: " + code + "\n\nApply at checkout!")
            .setPositiveButton("Got it!", (d, w) -> d.dismiss())
            .setNegativeButton("Order Now", (d, w) -> {
                d.dismiss();
                startActivity(new Intent(getActivity(), StoreListActivity.class));
            })
            .show();
    }

    private void showFavoriteFoodsDialog() {
        try {
            Dialog dialog = new Dialog(requireContext());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_favorite_foods);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
            
            ImageView closeButton = dialog.findViewById(R.id.closeButton);
            closeButton.setOnClickListener(v -> dialog.dismiss());
            
            // Setup favorite food items click listeners
            LinearLayout food1 = dialog.findViewById(R.id.food1Layout);
            LinearLayout food2 = dialog.findViewById(R.id.food2Layout);
            LinearLayout food3 = dialog.findViewById(R.id.food3Layout);
            LinearLayout food4 = dialog.findViewById(R.id.food4Layout);
            
            // Load food images from assets
            ImageView food1Image = dialog.findViewById(R.id.food1Image);
            ImageView food2Image = dialog.findViewById(R.id.food2Image);
            ImageView food3Image = dialog.findViewById(R.id.food3Image);
            ImageView food4Image = dialog.findViewById(R.id.food4Image);
            
            // Chicken Adobo Rice - Kusina ni Maria
            loadFoodImage(food1Image, "stores/kusina_ni_maria/foods/chicken_adobo_rice.jpg");
            // Pork Sinigang Rice - Kusina ni Maria
            loadFoodImage(food2Image, "stores/kusina_ni_maria/foods/pork_sinigang_rice.jpg");
            // Halo-Halo - Tita Mely's Carinderia
            loadFoodImage(food3Image, "stores/tita_melys_carinderia/foods/halo_halo.jpg");
            // Sisig Rice - Grill Master
            loadFoodImage(food4Image, "stores/grill_master/foods/sisig_rice.jpg");
            
            food1.setOnClickListener(v -> {
                dialog.dismiss();
                Toast.makeText(getContext(), "Opening Kusina ni Maria...", Toast.LENGTH_SHORT).show();
                navigateToStore("Kusina ni Maria");
            });
            
            food2.setOnClickListener(v -> {
                dialog.dismiss();
                Toast.makeText(getContext(), "Opening Kusina ni Maria...", Toast.LENGTH_SHORT).show();
                navigateToStore("Kusina ni Maria");
            });
            
            food3.setOnClickListener(v -> {
                dialog.dismiss();
                Toast.makeText(getContext(), "Opening Tita Mely's Carinderia...", Toast.LENGTH_SHORT).show();
                navigateToStore("Tita Mely's Carinderia");
            });
            
            food4.setOnClickListener(v -> {
                dialog.dismiss();
                Toast.makeText(getContext(), "Opening Grill Master...", Toast.LENGTH_SHORT).show();
                navigateToStore("Grill Master");
            });
            
            dialog.show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to load favorites", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void loadFoodImage(ImageView imageView, String assetPath) {
        try {
            InputStream inputStream = requireContext().getAssets().open(assetPath);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            imageView.setImageBitmap(bitmap);
            inputStream.close();
        } catch (IOException e) {
            imageView.setImageResource(R.drawable.placeholder_food);
        }
    }

    private void navigateToStore(String storeName) {
        try {
            Intent intent = new Intent(getActivity(), MenuListActivity.class);
            // Convert to key format: remove apostrophes, replace spaces with underscores, lowercase
            intent.putExtra("storeId", storeName.toLowerCase().replace("'", "").replace(" ", "_"));
            intent.putExtra("storeName", storeName);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open store", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUserData() {
        try {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            if (userId != null && firebaseService != null) {
                firebaseService.getUserFromStudents(userId, task -> {
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        DocumentSnapshot doc = task.getResult();
                        String name = doc.getString("name");
                        if (name != null && !name.isEmpty()) {
                            welcomeTextView.setText("Welcome back, " + name + "!");
                        } else {
                            welcomeTextView.setText("Welcome back!");
                        }
                    } else {
                        welcomeTextView.setText("Welcome back!");
                    }
                });
            } else {
                welcomeTextView.setText("Welcome back!");
            }
        } catch (Exception e) {
            welcomeTextView.setText("Welcome back!");
        }
    }

    private void setupPopularFoodsCarousel() {
        // Create sample popular foods data with asset image paths
        List<PopularFood> popularFoods = new ArrayList<>();
        popularFoods.add(new PopularFood("Chicken Adobo", "Aling Nena Store", "₱65", "4.9", "150+", "stores/aling_nena/foods/chicken_adobo.jpg"));
        popularFoods.add(new PopularFood("Pork Sinigang", "Aling Nena Store", "₱75", "4.8", "120+", "stores/aling_nena/foods/pork_sinigang.jpg"));
        popularFoods.add(new PopularFood("Lechon Kawali", "Aling Nena Store", "₱85", "4.7", "200+", "stores/aling_nena/foods/lechon_kawali.jpg"));
        popularFoods.add(new PopularFood("Beef Caldereta", "Aling Nena Store", "₱95", "4.8", "95+", "stores/aling_nena/foods/beef_caldereta.jpg"));
        popularFoods.add(new PopularFood("Halo-Halo", "Aling Nena Store", "₱55", "4.9", "180+", "stores/aling_nena/foods/halo_halo.jpg"));
        popularFoods.add(new PopularFood("Pastil", "Aling Nena Store", "₱35", "4.9", "250+", "stores/aling_nena/foods/pastil.jpg"));

        // Set up adapter
        popularFoodsAdapter = new PopularFoodsAdapter(popularFoods, food -> {
            // Navigate to the store that has this food
            navigateToStore(food.getStoreName());
        });
        popularFoodsViewPager.setAdapter(popularFoodsAdapter);

        // Set up page indicators
        setupFoodsPageIndicators(popularFoods.size());

        // Set up auto swipe for foods
        setupFoodsAutoSwipe();

        // Handle manual swipe
        popularFoodsViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentFoodPage = position;
                updateFoodsPageIndicators(position);
                resetFoodsAutoSwipeTimer();
            }
        });
    }

    private void setupPopularStoresCarousel() {
        // Create sample popular stores data with asset image paths
        List<PopularStore> popularStores = new ArrayList<>();
        popularStores.add(new PopularStore("Aling Nena Store", "Filipino Home Cooking", "drawable:aling_nena_store", "4.9", "15+", "300+"));
        popularStores.add(new PopularStore("Manang's Kitchen", "Traditional Filipino Dishes", "stores/manangs_kitchen/manangs_kitchen_image.jpg", "4.7", "12+", "250+"));
        popularStores.add(new PopularStore("Lola's Eatery", "Homestyle Meals", "stores/lolas_eatery/lolas_eatery_image.jpg", "4.8", "18+", "180+"));
        popularStores.add(new PopularStore("Tito's Grill", "Filipino BBQ & Seafood", "stores/titos_grill/titos_grill_image.jpg", "4.6", "20+", "220+"));
        popularStores.add(new PopularStore("Ate Vi's Cafe", "Healthy Options", "stores/ate_vis_cafe/ate_vis_cafe_image.jpg", "4.5", "10+", "150+"));

        // Set up adapter
        popularStoresAdapter = new PopularStoresAdapter(popularStores, store -> {
            showStoreDetailsPopup(store);
        });
        popularViewPager.setAdapter(popularStoresAdapter);

        // Set up page indicators
        setupStoresPageIndicators(popularStores.size());

        // Set up auto swipe for stores
        setupStoresAutoSwipe();

        // Handle manual swipe
        popularViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentStorePage = position;
                updateStoresPageIndicators(position);
                resetStoresAutoSwipeTimer();
            }
        });
    }

    // Foods indicators
    private void setupFoodsPageIndicators(int count) {
        foodsIndicatorContainer.removeAllViews();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(6, 0, 6, 0);

        for (int i = 0; i < count; i++) {
            ImageView indicator = new ImageView(getContext());
            indicator.setImageResource(i == 0 ? R.drawable.page_indicator_active : R.drawable.page_indicator_inactive);
            indicator.setLayoutParams(params);
            foodsIndicatorContainer.addView(indicator);
        }
    }

    private void updateFoodsPageIndicators(int position) {
        for (int i = 0; i < foodsIndicatorContainer.getChildCount(); i++) {
            ImageView indicator = (ImageView) foodsIndicatorContainer.getChildAt(i);
            indicator.setImageResource(i == position ? R.drawable.page_indicator_active : R.drawable.page_indicator_inactive);
        }
    }

    private void setupFoodsAutoSwipe() {
        foodsAutoSwipeHandler = new Handler(Looper.getMainLooper());
        foodsAutoSwipeRunnable = new Runnable() {
            @Override
            public void run() {
                if (popularFoodsAdapter != null && popularFoodsAdapter.getItemCount() > 0) {
                    currentFoodPage = (currentFoodPage + 1) % popularFoodsAdapter.getItemCount();
                    popularFoodsViewPager.setCurrentItem(currentFoodPage, true);
                }
                foodsAutoSwipeHandler.postDelayed(this, AUTO_SWIPE_DELAY);
            }
        };
        foodsAutoSwipeHandler.postDelayed(foodsAutoSwipeRunnable, AUTO_SWIPE_DELAY);
    }

    private void resetFoodsAutoSwipeTimer() {
        if (foodsAutoSwipeHandler != null && foodsAutoSwipeRunnable != null) {
            foodsAutoSwipeHandler.removeCallbacks(foodsAutoSwipeRunnable);
            foodsAutoSwipeHandler.postDelayed(foodsAutoSwipeRunnable, AUTO_SWIPE_DELAY);
        }
    }

    // Stores indicators
    private void setupStoresPageIndicators(int count) {
        indicatorContainer.removeAllViews();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(6, 0, 6, 0);

        for (int i = 0; i < count; i++) {
            ImageView indicator = new ImageView(getContext());
            indicator.setImageResource(i == 0 ? R.drawable.page_indicator_active : R.drawable.page_indicator_inactive);
            indicator.setLayoutParams(params);
            indicatorContainer.addView(indicator);
        }
    }

    private void updateStoresPageIndicators(int position) {
        for (int i = 0; i < indicatorContainer.getChildCount(); i++) {
            ImageView indicator = (ImageView) indicatorContainer.getChildAt(i);
            indicator.setImageResource(i == position ? R.drawable.page_indicator_active : R.drawable.page_indicator_inactive);
        }
    }

    private void setupStoresAutoSwipe() {
        storesAutoSwipeHandler = new Handler(Looper.getMainLooper());
        storesAutoSwipeRunnable = new Runnable() {
            @Override
            public void run() {
                if (popularStoresAdapter != null && popularStoresAdapter.getItemCount() > 0) {
                    currentStorePage = (currentStorePage + 1) % popularStoresAdapter.getItemCount();
                    popularViewPager.setCurrentItem(currentStorePage, true);
                }
                storesAutoSwipeHandler.postDelayed(this, AUTO_SWIPE_DELAY + 1000); // Offset timing for stores
            }
        };
        storesAutoSwipeHandler.postDelayed(storesAutoSwipeRunnable, AUTO_SWIPE_DELAY + 1500);
    }

    private void resetStoresAutoSwipeTimer() {
        if (storesAutoSwipeHandler != null && storesAutoSwipeRunnable != null) {
            storesAutoSwipeHandler.removeCallbacks(storesAutoSwipeRunnable);
            storesAutoSwipeHandler.postDelayed(storesAutoSwipeRunnable, AUTO_SWIPE_DELAY);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (foodsAutoSwipeHandler != null && foodsAutoSwipeRunnable != null) {
            foodsAutoSwipeHandler.removeCallbacks(foodsAutoSwipeRunnable);
        }
        if (storesAutoSwipeHandler != null && storesAutoSwipeRunnable != null) {
            storesAutoSwipeHandler.removeCallbacks(storesAutoSwipeRunnable);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (foodsAutoSwipeHandler != null && foodsAutoSwipeRunnable != null) {
            foodsAutoSwipeHandler.postDelayed(foodsAutoSwipeRunnable, AUTO_SWIPE_DELAY);
        }
        if (storesAutoSwipeHandler != null && storesAutoSwipeRunnable != null) {
            storesAutoSwipeHandler.postDelayed(storesAutoSwipeRunnable, AUTO_SWIPE_DELAY + 1500);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (foodsAutoSwipeHandler != null && foodsAutoSwipeRunnable != null) {
            foodsAutoSwipeHandler.removeCallbacks(foodsAutoSwipeRunnable);
        }
        if (storesAutoSwipeHandler != null && storesAutoSwipeRunnable != null) {
            storesAutoSwipeHandler.removeCallbacks(storesAutoSwipeRunnable);
        }
    }

    private void showStoreDetailsPopup(PopularStore store) {
        try {
            // Create custom dialog
            Dialog dialog = new Dialog(requireContext());
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_store_details);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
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
            Button viewMenuButton = dialog.findViewById(R.id.viewMenuButton);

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
            ratingTextView.setText(store.getRating());
            locationTextView.setText("SJPIICD Ground Floor");
            deliveryTimeTextView.setText("15-20 min");
            
            // Set status
            statusTextView.setText("Open Now");
            statusTextView.setTextColor(getResources().getColor(android.R.color.holo_green_dark));

            // Track favorite state locally
            final boolean[] isFavorite = {false};
            
            // Check if already favorite
            checkIfFavorite(store, favoriteButton, isFavorite);

            // Close button click
            closeButton.setOnClickListener(v -> dialog.dismiss());

            // Favorite button click
            favoriteButton.setOnClickListener(v -> {
                isFavorite[0] = !isFavorite[0];
                updateFavoriteButton(favoriteButton, isFavorite[0]);
                saveFavoriteToFirestore(store, isFavorite[0]);
                
                String message = isFavorite[0] ? 
                    store.getName() + " added to favorites" : 
                    store.getName() + " removed from favorites";
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            });

            // View Menu button click
            viewMenuButton.setOnClickListener(v -> {
                dialog.dismiss();
                Intent intent = new Intent(getActivity(), MenuListActivity.class);
                // Convert to key format: remove apostrophes, replace spaces with underscores, lowercase
                intent.putExtra("storeId", store.getName().toLowerCase().replace("'", "").replace(" ", "_"));
                intent.putExtra("storeName", store.getName());
                startActivity(intent);
            });

            dialog.show();
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to show store details", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkIfFavorite(PopularStore store, ImageView favoriteButton, boolean[] isFavorite) {
        try {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            // Convert to key format: remove apostrophes, replace spaces with underscores, lowercase
            String storeId = store.getName().toLowerCase().replace("'", "").replace(" ", "_");
            
            FirebaseFirestore.getInstance()
                .collection("students").document(userId)
                .collection("favorites").document(storeId)
                .get()
                .addOnSuccessListener(document -> {
                    if (document.exists()) {
                        isFavorite[0] = true;
                        updateFavoriteButton(favoriteButton, true);
                    }
                });
        } catch (Exception e) {
            // Ignore errors
        }
    }

    private void updateFavoriteButton(ImageView favoriteButton, boolean isFavorite) {
        if (isFavorite) {
            favoriteButton.setImageResource(R.drawable.ic_favorite_filled);
        } else {
            favoriteButton.setImageResource(R.drawable.ic_favorite_outline);
        }
    }

    private void saveFavoriteToFirestore(PopularStore store, boolean isFavorite) {
        try {
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            // Convert to key format: remove apostrophes, replace spaces with underscores, lowercase
            String storeId = store.getName().toLowerCase().replace("'", "").replace(" ", "_");
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            
            if (isFavorite) {
                // Add to favorites
                Map<String, Object> favoriteData = new HashMap<>();
                favoriteData.put("storeName", store.getName());
                favoriteData.put("storeCategory", store.getCategory());
                favoriteData.put("storeRating", store.getRating());
                favoriteData.put("addedAt", FieldValue.serverTimestamp());
                
                db.collection("students").document(userId)
                    .collection("favorites").document(storeId)
                    .set(favoriteData);
            } else {
                // Remove from favorites
                db.collection("students").document(userId)
                    .collection("favorites").document(storeId)
                    .delete();
            }
        } catch (Exception e) {
            // Handle error silently
        }
    }

    // Popular Food data class
    private static class PopularFood {
        private final String name;
        private final String storeName;
        private final String price;
        private final String rating;
        private final String orders;
        private final String imagePath;

        public PopularFood(String name, String storeName, String price, String rating, String orders, String imagePath) {
            this.name = name;
            this.storeName = storeName;
            this.price = price;
            this.rating = rating;
            this.orders = orders;
            this.imagePath = imagePath;
        }

        public String getName() { return name; }
        public String getStoreName() { return storeName; }
        public String getPrice() { return price; }
        public String getRating() { return rating; }
        public String getOrders() { return orders; }
        public String getImagePath() { return imagePath; }
    }

    // Popular Foods Adapter
    private static class PopularFoodsAdapter extends RecyclerView.Adapter<PopularFoodsAdapter.ViewHolder> {
        private final List<PopularFood> foods;
        private final OnFoodClickListener clickListener;

        public interface OnFoodClickListener {
            void onFoodClick(PopularFood food);
        }

        public PopularFoodsAdapter(List<PopularFood> foods, OnFoodClickListener clickListener) {
            this.foods = foods;
            this.clickListener = clickListener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_popular_food, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            PopularFood food = foods.get(position);
            holder.nameTextView.setText(food.getName());
            holder.storeNameTextView.setText(food.getStoreName());
            holder.priceTextView.setText(food.getPrice());
            holder.ratingTextView.setText(food.getRating());
            holder.ordersTextView.setText(" • " + food.getOrders() + " orders");
            
            // Load image from assets or drawable
            String imagePath = food.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                if (imagePath.startsWith("drawable:")) {
                    // Load from drawable resource
                    String drawableName = imagePath.substring(9);
                    int resId = holder.itemView.getContext().getResources().getIdentifier(
                        drawableName, "drawable", holder.itemView.getContext().getPackageName());
                    if (resId != 0) {
                        holder.imageView.setImageResource(resId);
                    } else {
                        holder.imageView.setImageResource(R.drawable.ic_store);
                    }
                } else {
                    // Load from assets
                    try {
                        InputStream inputStream = holder.itemView.getContext().getAssets().open(imagePath);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        holder.imageView.setImageBitmap(bitmap);
                        inputStream.close();
                    } catch (IOException e) {
                        holder.imageView.setImageResource(R.drawable.ic_store);
                    }
                }
            } else {
                holder.imageView.setImageResource(R.drawable.ic_store);
            }

            holder.itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onFoodClick(food);
                }
            });
        }

        @Override
        public int getItemCount() {
            return foods.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;
            TextView nameTextView;
            TextView storeNameTextView;
            TextView priceTextView;
            TextView ratingTextView;
            TextView ordersTextView;

            ViewHolder(View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.foodImageView);
                nameTextView = itemView.findViewById(R.id.foodNameTextView);
                storeNameTextView = itemView.findViewById(R.id.storeNameTextView);
                priceTextView = itemView.findViewById(R.id.foodPriceTextView);
                ratingTextView = itemView.findViewById(R.id.foodRatingTextView);
                ordersTextView = itemView.findViewById(R.id.ordersCountTextView);
            }
        }
    }

    // Popular Store data class
    private static class PopularStore {
        private final String name;
        private final String category;
        private final String imagePath;
        private final String rating;
        private final String itemsCount;
        private final String ordersCount;

        public PopularStore(String name, String category, String imagePath, String rating, String itemsCount, String ordersCount) {
            this.name = name;
            this.category = category;
            this.imagePath = imagePath;
            this.rating = rating;
            this.itemsCount = itemsCount;
            this.ordersCount = ordersCount;
        }

        public String getName() { return name; }
        public String getCategory() { return category; }
        public String getImagePath() { return imagePath; }
        public String getRating() { return rating; }
        public String getItemsCount() { return itemsCount; }
        public String getOrdersCount() { return ordersCount; }
    }

    // Popular Stores Adapter
    private static class PopularStoresAdapter extends RecyclerView.Adapter<PopularStoresAdapter.ViewHolder> {
        private final List<PopularStore> stores;
        private final OnStoreClickListener clickListener;

        public interface OnStoreClickListener {
            void onStoreClick(PopularStore store);
        }

        public PopularStoresAdapter(List<PopularStore> stores, OnStoreClickListener clickListener) {
            this.stores = stores;
            this.clickListener = clickListener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_popular_store, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            PopularStore store = stores.get(position);
            holder.nameTextView.setText(store.getName());
            holder.categoryTextView.setText(store.getCategory());
            holder.ratingBadge.setText("⭐ " + store.getRating());
            
            // Load image from assets or drawable
            String imagePath = store.getImagePath();
            if (imagePath != null && !imagePath.isEmpty()) {
                if (imagePath.startsWith("drawable:")) {
                    // Load from drawable resource
                    String drawableName = imagePath.substring(9);
                    int resId = holder.itemView.getContext().getResources().getIdentifier(
                        drawableName, "drawable", holder.itemView.getContext().getPackageName());
                    if (resId != 0) {
                        holder.imageView.setImageResource(resId);
                    } else {
                        holder.imageView.setImageResource(R.drawable.ic_store);
                    }
                } else {
                    // Load from assets
                    try {
                        InputStream inputStream = holder.itemView.getContext().getAssets().open(imagePath);
                        Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                        holder.imageView.setImageBitmap(bitmap);
                        inputStream.close();
                    } catch (IOException e) {
                        holder.imageView.setImageResource(R.drawable.ic_store);
                    }
                }
            } else {
                holder.imageView.setImageResource(R.drawable.ic_store);
            }
            
            holder.itemsTextView.setText(store.getItemsCount() + " items");
            holder.ordersTextView.setText(" • " + store.getOrdersCount() + " orders");

            holder.itemView.setOnClickListener(v -> {
                if (clickListener != null) {
                    clickListener.onStoreClick(store);
                }
            });
        }

        @Override
        public int getItemCount() {
            return stores.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;
            TextView nameTextView;
            TextView categoryTextView;
            TextView ratingBadge;
            TextView itemsTextView;
            TextView ordersTextView;

            ViewHolder(View itemView) {
                super(itemView);
                imageView = itemView.findViewById(R.id.storeImageView);
                nameTextView = itemView.findViewById(R.id.storeNameTextView);
                categoryTextView = itemView.findViewById(R.id.storeCategoryTextView);
                ratingBadge = itemView.findViewById(R.id.storeRatingBadge);
                itemsTextView = itemView.findViewById(R.id.storeItemsTextView);
                ordersTextView = itemView.findViewById(R.id.storeOrdersTextView);
            }
        }
    }
}
