package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.bumptech.glide.Glide;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.MenuItem;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputEditText;

public class AddEditMenuItemActivity extends AppCompatActivity {
    
    private MaterialToolbar toolbar;
    private MaterialCardView imageUploadCard;
    private ImageView foodImagePreview;
    private LinearLayout uploadPlaceholder;
    private FloatingActionButton editImageFab;
    private TextInputEditText nameEditText, descriptionEditText, imageUrlEditText;
    private EditText priceEditText;
    private AutoCompleteTextView categoryDropdown;
    private SwitchMaterial availabilitySwitch;
    private MaterialButton saveButton, cancelButton;
    
    private FirebaseService firebaseService;
    private String storeId;
    private String menuItemId;
    private boolean isEditMode = false;
    private Uri selectedImageUri = null;
    
    private final String[] categories = {
        "Rice Meals", "Viands", "Snacks", "Beverages", "Desserts", "Soups", "Combo Meals"
    };
    
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private ActivityResultLauncher<String> requestPermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_menu_item);

        firebaseService = new FirebaseService(this);
        storeId = getIntent().getStringExtra("storeId");
        
        // Fallback: get store name and convert to key format
        if (storeId == null || storeId.isEmpty()) {
            android.content.SharedPreferences prefs = getSharedPreferences("store_session", MODE_PRIVATE);
            String storeName = prefs.getString("storeName", "Store");
            storeId = storeName.toLowerCase().replace("'", "").replace(" ", "_");
        }
        
        menuItemId = getIntent().getStringExtra("menuItemId");
        
        setupActivityResultLaunchers();
        initViews();
        setupCategoryDropdown();
        setupListeners();
        
        // Check if editing existing item
        MenuItem existingItem = null;
        if (getIntent().hasExtra("menuItem")) {
            existingItem = (MenuItem) getIntent().getSerializableExtra("menuItem");
        }
        
        if (existingItem != null) {
            isEditMode = true;
            populateExistingData(existingItem);
        }
    }
    
    private void setupActivityResultLaunchers() {
        imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        showImagePreview(selectedImageUri);
                    }
                }
            }
        );
        
        requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    openImagePicker();
                } else {
                    Toast.makeText(this, "Permission required to select images", Toast.LENGTH_SHORT).show();
                }
            }
        );
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        imageUploadCard = findViewById(R.id.imageUploadCard);
        foodImagePreview = findViewById(R.id.foodImagePreview);
        uploadPlaceholder = findViewById(R.id.uploadPlaceholder);
        editImageFab = findViewById(R.id.editImageFab);
        nameEditText = findViewById(R.id.nameEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        priceEditText = findViewById(R.id.priceEditText);
        categoryDropdown = findViewById(R.id.categoryDropdown);
        imageUrlEditText = findViewById(R.id.imageUrlEditText);
        availabilitySwitch = findViewById(R.id.availabilitySwitch);
        saveButton = findViewById(R.id.saveButton);
        cancelButton = findViewById(R.id.cancelButton);
        
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void setupCategoryDropdown() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this, 
            android.R.layout.simple_dropdown_item_1line, 
            categories
        );
        categoryDropdown.setAdapter(adapter);
        categoryDropdown.setText(categories[0], false); // Default to first category
    }
    
    private void setupListeners() {
        // Image upload card click
        imageUploadCard.setOnClickListener(v -> showImageOptionsDialog());
        editImageFab.setOnClickListener(v -> showImageOptionsDialog());
        
        // Image URL text watcher - preview image when URL is entered
        imageUrlEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String url = s.toString().trim();
                if (!url.isEmpty() && (url.startsWith("http://") || url.startsWith("https://"))) {
                    loadImageFromUrl(url);
                }
            }
        });
        
        // Save button
        saveButton.setOnClickListener(v -> saveMenuItem());
        
        // Cancel button
        cancelButton.setOnClickListener(v -> finish());
    }
    
    private void showImageOptionsDialog() {
        String[] options = {"Choose from Gallery", "Enter Image URL", "Cancel"};
        
        new AlertDialog.Builder(this)
            .setTitle("Add Food Image")
            .setItems(options, (dialog, which) -> {
                switch (which) {
                    case 0:
                        checkPermissionAndOpenPicker();
                        break;
                    case 1:
                        imageUrlEditText.requestFocus();
                        break;
                    case 2:
                        dialog.dismiss();
                        break;
                }
            })
            .show();
    }
    
    private void checkPermissionAndOpenPicker() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) 
                    == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES);
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) 
                    == PackageManager.PERMISSION_GRANTED) {
                openImagePicker();
            } else {
                requestPermissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        }
    }
    
    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }
    
    private void showImagePreview(Uri uri) {
        foodImagePreview.setVisibility(View.VISIBLE);
        uploadPlaceholder.setVisibility(View.GONE);
        editImageFab.setVisibility(View.VISIBLE);
        
        Glide.with(this)
            .load(uri)
            .centerCrop()
            .into(foodImagePreview);
    }
    
    private void loadImageFromUrl(String url) {
        foodImagePreview.setVisibility(View.VISIBLE);
        uploadPlaceholder.setVisibility(View.GONE);
        editImageFab.setVisibility(View.VISIBLE);
        
        Glide.with(this)
            .load(url)
            .centerCrop()
            .placeholder(R.drawable.placeholder_food)
            .error(R.drawable.placeholder_food)
            .into(foodImagePreview);
    }
    
    private void populateExistingData(MenuItem item) {
        toolbar.setTitle("Edit Item");
        saveButton.setText("Update Item");
        
        nameEditText.setText(item.getName());
        descriptionEditText.setText(item.getDescription());
        priceEditText.setText(String.valueOf(item.getPrice()));
        
        if (item.getCategory() != null && !item.getCategory().isEmpty()) {
            categoryDropdown.setText(item.getCategory(), false);
        }
        
        if (item.getImageUrl() != null && !item.getImageUrl().isEmpty()) {
            imageUrlEditText.setText(item.getImageUrl());
            
            // Load image preview
            String imageUrl = item.getImageUrl();
            if (imageUrl.startsWith("stores/") || imageUrl.startsWith("assets/")) {
                String path = imageUrl.startsWith("assets/") ? imageUrl.substring(7) : imageUrl;
                Uri assetUri = Uri.parse("file:///android_asset/" + path);
                showImagePreview(assetUri);
            } else if (imageUrl.startsWith("http://") || imageUrl.startsWith("https://")) {
                loadImageFromUrl(imageUrl);
            }
        }
        
        availabilitySwitch.setChecked(item.isAvailable());
    }

    private void saveMenuItem() {
        String name = nameEditText.getText().toString().trim();
        String description = descriptionEditText.getText().toString().trim();
        String priceStr = priceEditText.getText().toString().trim();
        String category = categoryDropdown.getText().toString().trim();
        String imageUrl = imageUrlEditText.getText().toString().trim();
        boolean isAvailable = availabilitySwitch.isChecked();

        // Validation
        if (TextUtils.isEmpty(name)) {
            nameEditText.setError("Item name is required");
            nameEditText.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(description)) {
            descriptionEditText.setError("Description is required");
            descriptionEditText.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(priceStr)) {
            priceEditText.setError("Price is required");
            priceEditText.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(category)) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) {
                priceEditText.setError("Price must be greater than 0");
                priceEditText.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            priceEditText.setError("Invalid price format");
            priceEditText.requestFocus();
            return;
        }

        // Create menu item
        MenuItem item = new MenuItem();
        item.setStoreId(storeId);
        item.setName(name);
        item.setDescription(description);
        item.setPrice(price);
        item.setCategory(category);
        item.setImageUrl(imageUrl);
        item.setAvailable(isAvailable);

        // Disable button to prevent double-clicks
        saveButton.setEnabled(false);
        saveButton.setText(isEditMode ? "Updating..." : "Adding...");

        if (isEditMode && menuItemId != null) {
            item.setId(menuItemId);
            firebaseService.updateMenuItem(menuItemId, item, task -> {
                saveButton.setEnabled(true);
                saveButton.setText("Update Item");
                
                if (task.isSuccessful()) {
                    Toast.makeText(this, "✓ Menu item updated successfully", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Failed to update menu item", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            firebaseService.addMenuItem(item, docRef -> {
                Toast.makeText(this, "✓ Menu item added successfully", Toast.LENGTH_SHORT).show();
                finish();
            });
        }
    }
}


