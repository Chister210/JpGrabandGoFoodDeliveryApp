package com.example.jpgrabandgofooddeliveryapp.auth.cafeteria;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.MainActivity;
import com.example.jpgrabandgofooddeliveryapp.common.SuccessDialog;
import com.example.jpgrabandgofooddeliveryapp.common.UnsuccessDialog;
import com.example.jpgrabandgofooddeliveryapp.ui.cafeteria.StoreOnboardingActivity;
import com.google.android.material.button.MaterialButton;

public class CafeteriaLoginActivity extends AppCompatActivity {
    private AutoCompleteTextView storeSpinner;
    private EditText passwordEditText;
    private MaterialButton loginButton;
    private TextView forgotPasswordTextView;
    private ProgressBar progressBar;

    // Store credentials - hardcoded for each store (matching actual stores with images)
    private static final String[][] STORE_CREDENTIALS = {
        {"Aling Nena Store", "nena123"},
        {"Manang's Kitchen", "manang123"},
        {"Lola's Eatery", "lola123"},
        {"Tito's Grill", "tito123"},
        {"Ate Vi's Cafe", "atevi123"},
        {"Tita Mely's Carinderia", "mely123"},
        {"Kusina ni Maria", "maria123"},
        {"Dessert Haven", "dessert123"},
        {"Grill Master", "grill123"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cafeteria_login);

        initializeViews();
        setupStoreSpinner();
        setupClickListeners();
    }

    private void initializeViews() {
        storeSpinner = findViewById(R.id.storeSpinner);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        forgotPasswordTextView = findViewById(R.id.forgotPasswordTextView);
        progressBar = findViewById(R.id.progressBar);

        findViewById(R.id.backButton).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }

    private void setupStoreSpinner() {
        String[] storeNames = new String[STORE_CREDENTIALS.length];
        for (int i = 0; i < STORE_CREDENTIALS.length; i++) {
            storeNames[i] = STORE_CREDENTIALS[i][0];
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
            android.R.layout.simple_dropdown_item_1line, storeNames);
        storeSpinner.setAdapter(adapter);
        storeSpinner.setThreshold(1); // Show dropdown after 1 character
    }

    private void setupClickListeners() {
        loginButton.setOnClickListener(v -> loginStoreOwner());

        // Handle forgot password click
        forgotPasswordTextView.setOnClickListener(v -> {
            UnsuccessDialog.show(this, "Contact administrator for password reset");
        });
    }

    private void loginStoreOwner() {
        String selectedStore = storeSpinner.getText().toString().trim();
        String enteredPassword = passwordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(selectedStore)) {
            storeSpinner.setError("Please select a store");
            return;
        }

        if (TextUtils.isEmpty(enteredPassword)) {
            passwordEditText.setError("Password is required");
            return;
        }

        // Find the store position in the credentials array
        int tempPosition = -1;
        for (int i = 0; i < STORE_CREDENTIALS.length; i++) {
            if (STORE_CREDENTIALS[i][0].equals(selectedStore)) {
                tempPosition = i;
                break;
            }
        }
        final int selectedPosition = tempPosition;

        if (selectedPosition == -1) {
            UnsuccessDialog.show(this, "Invalid store selection");
            return;
        }

        String correctPassword = STORE_CREDENTIALS[selectedPosition][1];

        progressBar.setVisibility(View.VISIBLE);
        loginButton.setEnabled(false);

        // Simulate authentication delay
        loginButton.postDelayed(() -> {
            progressBar.setVisibility(View.GONE);
            loginButton.setEnabled(true);

            if (enteredPassword.equals(correctPassword)) {
                // Successful login
                saveStoreSession(selectedStore, selectedPosition + 1); // Store ID starts from 1
                showLoginSuccess(selectedStore);
            } else {
                UnsuccessDialog.show(this, "Incorrect password for " + selectedStore);
            }
        }, 1000); // 1 second delay for better UX
    }

    private void saveStoreSession(String storeName, int storeId) {
        SharedPreferences prefs = getSharedPreferences("store_session", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("storeName", storeName);
        editor.putInt("storeId", storeId);
        editor.putBoolean("isLoggedIn", true);
        editor.apply();
    }

    private void showLoginSuccess(String storeName) {
        SuccessDialog.show(this, "Welcome to " + storeName + "!", this::redirectToStoreHome);
    }

    private void redirectToStoreHome() {
        Intent intent;
        // Check if onboarding is complete
        if (StoreOnboardingActivity.isOnboardingComplete(this)) {
            intent = new Intent(this, com.example.jpgrabandgofooddeliveryapp.ui.cafeteria.CafeteriaMainActivity.class);
        } else {
            intent = new Intent(this, StoreOnboardingActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
