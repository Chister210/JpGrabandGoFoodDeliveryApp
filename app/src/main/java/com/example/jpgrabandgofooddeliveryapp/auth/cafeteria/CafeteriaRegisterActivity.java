package com.example.jpgrabandgofooddeliveryapp.auth.cafeteria;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.MainActivity;
import com.example.jpgrabandgofooddeliveryapp.auth.cafeteria.CafeteriaLoginActivity;
import com.example.jpgrabandgofooddeliveryapp.common.SuccessDialog;
import com.example.jpgrabandgofooddeliveryapp.common.UnsuccessDialog;
import com.example.jpgrabandgofooddeliveryapp.data.User;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.google.firebase.auth.FirebaseAuth;

public class CafeteriaRegisterActivity extends AppCompatActivity {
    private EditText nameEditText, emailEditText, passwordEditText, phoneEditText, storeNameEditText, confirmPasswordEditText;
    private Button registerButton;
    private ProgressBar progressBar;
    private TextView passwordStrengthTextView;
    private FirebaseAuth mAuth;
    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cafeteria_register);

        mAuth = FirebaseAuth.getInstance();
        firebaseService = new FirebaseService(this);

        // Scroll to bottom to show the form
        ScrollView scrollView = findViewById(R.id.scrollView);
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));

        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        storeNameEditText = findViewById(R.id.storeNameEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        registerButton = findViewById(R.id.registerButton);
        progressBar = findViewById(R.id.progressBar);
        passwordStrengthTextView = findViewById(R.id.passwordStrengthTextView);

        findViewById(R.id.backButton).setOnClickListener(v -> {
            startActivity(new Intent(this, CafeteriaLoginActivity.class));
            finish();
        });

        passwordEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePasswordStrength(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        registerButton.setOnClickListener(v -> registerUser());
    }

    private void updatePasswordStrength(String password) {
        if (password.isEmpty()) {
            passwordStrengthTextView.setVisibility(View.GONE);
            return;
        }
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) score++;

        String strength;
        int color;
        if (score == 4) {
            strength = "Strong";
            color = getResources().getColor(R.color.accent_green);
        } else if (score >= 2) {
            strength = "Moderate";
            color = getResources().getColor(R.color.primary_yellow);
        } else {
            strength = "Weak";
            color = getResources().getColor(R.color.accent_orange);
        }
        passwordStrengthTextView.setText("Password Strength: " + strength);
        passwordStrengthTextView.setTextColor(color);
        passwordStrengthTextView.setVisibility(View.VISIBLE);
    }

    private void registerUser() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String storeName = storeNameEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();
        String userType = "store";

        if (TextUtils.isEmpty(name)) {
            nameEditText.setError("Name is required");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(storeName)) {
            storeNameEditText.setError("Store name is required");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            phoneEditText.setError("Phone number is required");
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 8) {
            passwordEditText.setError("Password must be at least 8 characters");
            return;
        }
        if (!password.matches(".*[A-Z].*")) {
            passwordEditText.setError("Password must contain at least one uppercase letter");
            return;
        }
        if (!password.matches(".*[0-9].*")) {
            passwordEditText.setError("Password must contain at least one number");
            return;
        }
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            passwordEditText.setError("Password must contain at least one special character");
            return;
        }
        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Passwords do not match");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        registerButton.setEnabled(false);

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String userId = mAuth.getCurrentUser().getUid();
                        User user = new User(userId, email, name, userType, phone);
                        user.setStoreId(storeName);
                        firebaseService.saveUser(user, saveTask -> {
                            progressBar.setVisibility(View.GONE);
                            registerButton.setEnabled(true);
                            if (saveTask.isSuccessful()) {
                                showRegistrationSuccess();
                            } else {
                                UnsuccessDialog.show(this, "Failed to save user data");
                            }
                        });
                    } else {
                        progressBar.setVisibility(View.GONE);
                        registerButton.setEnabled(true);
                        UnsuccessDialog.show(this, "Registration failed: " + task.getException().getMessage());
                    }
                });
    }

    private void saveUserSession(String userId, String userType) {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("userId", userId);
        editor.putString("userType", userType);
        editor.apply();
    }

    private void redirectToLogin() {
        Intent intent = new Intent(this, CafeteriaLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showRegistrationSuccess() {
        SuccessDialog.show(this, "Registration Successful! Please login with your credentials.", this::redirectToLogin);
    }
}
