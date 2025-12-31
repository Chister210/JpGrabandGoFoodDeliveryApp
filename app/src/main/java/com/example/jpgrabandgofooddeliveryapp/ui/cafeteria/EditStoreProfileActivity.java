package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.jpgrabandgofooddeliveryapp.R;
import com.google.android.material.textfield.TextInputEditText;

public class EditStoreProfileActivity extends AppCompatActivity {

    private ImageView storeImageView;
    private Button changePhotoButton, cancelButton, saveButton;
    private TextInputEditText storeNameEditText, storeDescriptionEditText, contactNumberEditText, storeIdEditText;

    private String storeId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_store_profile);

        // Get store data from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("store_session", MODE_PRIVATE);
        storeId = String.valueOf(prefs.getInt("storeId", 1));

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Edit Store Profile");
        }

        initializeViews();
        setupClickListeners();
        loadCurrentStoreData();
    }

    private void initializeViews() {
        storeImageView = findViewById(R.id.storeImageView);
        changePhotoButton = findViewById(R.id.changePhotoButton);
        cancelButton = findViewById(R.id.cancelButton);
        saveButton = findViewById(R.id.saveButton);

        storeNameEditText = findViewById(R.id.storeNameEditText);
        storeDescriptionEditText = findViewById(R.id.storeDescriptionEditText);
        contactNumberEditText = findViewById(R.id.contactNumberEditText);
        storeIdEditText = findViewById(R.id.storeIdEditText);
    }

    private void setupClickListeners() {
        changePhotoButton.setOnClickListener(v -> changeStorePhoto());
        cancelButton.setOnClickListener(v -> finish());
        saveButton.setOnClickListener(v -> saveStoreChanges());
    }

    private void loadCurrentStoreData() {
        SharedPreferences prefs = getSharedPreferences("store_session", MODE_PRIVATE);

        // Load store data
        String storeName = prefs.getString("storeName", "Store");
        String storeDescription = prefs.getString("storeDescription", "");
        String contactNumber = prefs.getString("contactNumber", "");

        storeNameEditText.setText(storeName);
        storeDescriptionEditText.setText(storeDescription);
        contactNumberEditText.setText(contactNumber);
        storeIdEditText.setText("Store ID: " + storeId);

        // Store ID is read-only
        storeIdEditText.setEnabled(false);
    }

    private void changeStorePhoto() {
        Toast.makeText(this, "Store photo change - Coming Soon!", Toast.LENGTH_SHORT).show();
        // TODO: Implement photo picker/gallery access
    }

    private void saveStoreChanges() {
        String storeName = storeNameEditText.getText().toString().trim();
        String storeDescription = storeDescriptionEditText.getText().toString().trim();
        String contactNumber = contactNumberEditText.getText().toString().trim();

        if (storeName.isEmpty()) {
            storeNameEditText.setError("Store name is required");
            return;
        }

        // Show loading state
        saveButton.setEnabled(false);
        saveButton.setText("Saving...");

        // Save to SharedPreferences (in a real app, this would be saved to a database)
        SharedPreferences prefs = getSharedPreferences("store_session", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("storeName", storeName);
        editor.putString("storeDescription", storeDescription);
        editor.putString("contactNumber", contactNumber);
        editor.apply();

        Toast.makeText(this, "Store profile updated successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}