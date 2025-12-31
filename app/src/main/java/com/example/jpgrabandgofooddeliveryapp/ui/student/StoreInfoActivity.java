package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.jpgrabandgofooddeliveryapp.R;

public class StoreInfoActivity extends AppCompatActivity {

    private ImageView storeImageView;
    private ImageView backButton;
    private ImageView favoriteIcon;
    private TextView storeNameTextView;
    private TextView storeLocationTextView;
    private TextView ratingTextView;
    private TextView deliveryTimeTextView;
    private TextView categoryTextView;
    private TextView storeDescriptionTextView;
    private TextView storeHoursTextView;
    private TextView storeContactTextView;
    private Button viewMenuButton;
    private CardView storeInfoCard;

    private String storeId;
    private String storeName;
    private String storeLocation;
    private String storeCategory;
    private float storeRating;
    private String storeDeliveryTime;
    private boolean isFavorite;
    private int storeImageResId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store_info);

        // Get store data from intent
        storeId = getIntent().getStringExtra("storeId");
        storeName = getIntent().getStringExtra("storeName");
        storeLocation = getIntent().getStringExtra("storeLocation");
        storeCategory = getIntent().getStringExtra("storeCategory");
        storeRating = getIntent().getFloatExtra("storeRating", 0.0f);
        storeDeliveryTime = getIntent().getStringExtra("storeDeliveryTime");
        isFavorite = getIntent().getBooleanExtra("isFavorite", false);
        storeImageResId = getIntent().getIntExtra("storeImageResId", R.drawable.ic_store);

        initializeViews();
        setupStoreInfo();
        setupClickListeners();
    }

    private void initializeViews() {
        storeImageView = findViewById(R.id.storeImageView);
        backButton = findViewById(R.id.backButton);
        favoriteIcon = findViewById(R.id.favoriteIcon);
        storeNameTextView = findViewById(R.id.storeNameTextView);
        storeLocationTextView = findViewById(R.id.storeLocationTextView);
        ratingTextView = findViewById(R.id.ratingTextView);
        deliveryTimeTextView = findViewById(R.id.deliveryTimeTextView);
        categoryTextView = findViewById(R.id.categoryTextView);
        storeDescriptionTextView = findViewById(R.id.storeDescriptionTextView);
        storeHoursTextView = findViewById(R.id.storeHoursTextView);
        storeContactTextView = findViewById(R.id.storeContactTextView);
        viewMenuButton = findViewById(R.id.viewMenuButton);
        storeInfoCard = findViewById(R.id.storeInfoCard);
    }

    private void setupStoreInfo() {
        // Set basic store info
        storeNameTextView.setText(storeName);
        storeLocationTextView.setText(storeLocation);
        ratingTextView.setText(String.format("%.1f", storeRating));
        deliveryTimeTextView.setText(storeDeliveryTime);
        categoryTextView.setText(storeCategory);
        storeImageView.setImageResource(storeImageResId);

        // Set favorite icon
        updateFavoriteIcon();

        // Set store-specific information based on store name
        setupStoreSpecificInfo();
    }

    private void setupStoreSpecificInfo() {
        switch (storeId) {
            case "1": // Aling Nena Store
                storeDescriptionTextView.setText("Authentic Filipino home-cooked meals made with love. " +
                    "Serving traditional dishes passed down through generations, using fresh local ingredients.");
                storeHoursTextView.setText("Mon-Sat: 7:00 AM - 8:00 PM\nSunday: 8:00 AM - 6:00 PM");
                storeContactTextView.setText("Phone: (02) 123-4567\nEmail: alingnena@email.com");
                break;

            case "2": // Manang's Kitchen
                storeDescriptionTextView.setText("Comfort food at its finest. Homemade dishes that remind you of home, " +
                    "prepared with care and served with a smile.");
                storeHoursTextView.setText("Mon-Fri: 6:00 AM - 9:00 PM\nSat-Sun: 7:00 AM - 7:00 PM");
                storeContactTextView.setText("Phone: (02) 234-5678\nEmail: manangskitchen@email.com");
                break;

            case "3": // Tito's Fast Food
                storeDescriptionTextView.setText("Quick, delicious, and affordable fast food options. " +
                    "Perfect for students on the go with limited time but big appetites.");
                storeHoursTextView.setText("Mon-Sun: 10:00 AM - 10:00 PM");
                storeContactTextView.setText("Phone: (02) 345-6789\nEmail: titosfastfood@email.com");
                break;

            case "4": // Fresh Bites Café
                storeDescriptionTextView.setText("Healthy, nutritious meals for the health-conscious student. " +
                    "Fresh salads, smoothies, and light meals to keep you energized throughout the day.");
                storeHoursTextView.setText("Mon-Fri: 8:00 AM - 6:00 PM\nSat: 9:00 AM - 5:00 PM");
                storeContactTextView.setText("Phone: (02) 456-7890\nEmail: freshbites@email.com");
                break;

            case "5": // Sweet Delights
                storeDescriptionTextView.setText("Indulge your sweet tooth with our delicious pastries, cakes, and desserts. " +
                    "Made fresh daily with the finest ingredients.");
                storeHoursTextView.setText("Mon-Sun: 8:00 AM - 8:00 PM");
                storeContactTextView.setText("Phone: (02) 567-8901\nEmail: sweetdelights@email.com");
                break;

            case "6": // Mama's Kitchen
                storeDescriptionTextView.setText("Traditional home-style cooking that warms the heart. " +
                    "Authentic recipes from different regions, served with love.");
                storeHoursTextView.setText("Mon-Sat: 6:00 AM - 8:00 PM\nSunday: 7:00 AM - 6:00 PM");
                storeContactTextView.setText("Phone: (02) 678-9012\nEmail: mamaskitchen@email.com");
                break;

            case "7": // Uncle Joe's Grill
                storeDescriptionTextView.setText("Grilled to perfection! Juicy burgers, tender steaks, and grilled specialties " +
                    "that will satisfy your cravings.");
                storeHoursTextView.setText("Mon-Sun: 11:00 AM - 9:00 PM");
                storeContactTextView.setText("Phone: (02) 789-0123\nEmail: unclejoesgrill@email.com");
                break;

            case "8": // Auntie Mary's Bakeshop
                storeDescriptionTextView.setText("Freshly baked goods that fill your home with wonderful aromas. " +
                    "Bread, pastries, and cakes baked with traditional methods.");
                storeHoursTextView.setText("Mon-Sun: 6:00 AM - 7:00 PM");
                storeContactTextView.setText("Phone: (02) 890-1234\nEmail: auntmarybakeshop@email.com");
                break;

            default:
                storeDescriptionTextView.setText("A wonderful place to enjoy delicious food and great company.");
                storeHoursTextView.setText("Mon-Sun: 8:00 AM - 8:00 PM");
                storeContactTextView.setText("Contact information not available");
                break;
        }
    }

    private void updateFavoriteIcon() {
        favoriteIcon.setImageResource(isFavorite ?
            R.drawable.ic_favorite_filled : R.drawable.ic_favorite_outline);
        favoriteIcon.setColorFilter(isFavorite ?
            getColor(R.color.colorAccent) : getColor(R.color.text_secondary));
    }

    private void setupClickListeners() {
        backButton.setOnClickListener(v -> finish());

        favoriteIcon.setOnClickListener(v -> {
            isFavorite = !isFavorite;
            updateFavoriteIcon();
            Toast.makeText(this, isFavorite ? "Added to favorites" : "Removed from favorites",
                Toast.LENGTH_SHORT).show();
        });

        viewMenuButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, MenuListActivity.class);
            intent.putExtra("storeId", storeId);
            intent.putExtra("storeName", storeName);
            startActivity(intent);
        });
    }
}