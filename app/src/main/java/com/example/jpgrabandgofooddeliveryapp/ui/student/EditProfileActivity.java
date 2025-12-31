package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.jpgrabandgofooddeliveryapp.R;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class EditProfileActivity extends AppCompatActivity {

    private ImageView profileImageView;
    private Button changePhotoButton, cancelButton, saveButton;
    private TextInputEditText fullNameEditText, emailEditText, phoneEditText, studentIdEditText;

    private FirebaseFirestore db;
    private FirebaseUser currentUser;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Initialize Firebase
        db = FirebaseFirestore.getInstance();
        currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            userId = currentUser.getUid();
        }

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Edit Profile");
        }

        initializeViews();
        setupClickListeners();
        loadCurrentUserData();
    }

    private void initializeViews() {
        profileImageView = findViewById(R.id.profileImageView);
        changePhotoButton = findViewById(R.id.changePhotoButton);
        cancelButton = findViewById(R.id.cancelButton);
        saveButton = findViewById(R.id.saveButton);

        fullNameEditText = findViewById(R.id.fullNameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        studentIdEditText = findViewById(R.id.studentIdEditText);
    }

    private void setupClickListeners() {
        changePhotoButton.setOnClickListener(v -> changeProfilePhoto());
        cancelButton.setOnClickListener(v -> finish());
        saveButton.setOnClickListener(v -> saveProfileChanges());
    }

    private void loadCurrentUserData() {
        if (currentUser == null || userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set email (read-only)
        String email = currentUser.getEmail();
        if (email != null) {
            emailEditText.setText(email);
        }

        // Generate and set student ID
        String studentId = "2025" + String.valueOf(Math.abs(userId.hashCode()) % 10000);
        studentIdEditText.setText(studentId);

        // Load user data from Firestore
        db.collection("students").document(userId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    // Load name
                    String name = documentSnapshot.getString("name");
                    if (name != null && !name.isEmpty()) {
                        fullNameEditText.setText(name);
                    } else {
                        // Fallback to display name
                        String displayName = currentUser.getDisplayName();
                        if (displayName != null) {
                            fullNameEditText.setText(displayName);
                        }
                    }

                    // Load phone number
                    String phone = documentSnapshot.getString("phoneNumber");
                    if (phone != null && !phone.isEmpty()) {
                        phoneEditText.setText(phone);
                    }
                } else {
                    // Document doesn't exist, use display name as fallback
                    String displayName = currentUser.getDisplayName();
                    if (displayName != null) {
                        fullNameEditText.setText(displayName);
                    }
                }
            })
            .addOnFailureListener(e -> {
                Toast.makeText(this, "Failed to load profile data", Toast.LENGTH_SHORT).show();
                // Use display name as fallback
                String displayName = currentUser.getDisplayName();
                if (displayName != null) {
                    fullNameEditText.setText(displayName);
                }
            });
    }

    private void changeProfilePhoto() {
        Toast.makeText(this, "Profile photo change - Coming Soon!", Toast.LENGTH_SHORT).show();
        // TODO: Implement photo picker/gallery access
    }

    private void saveProfileChanges() {
        String fullName = fullNameEditText.getText().toString().trim();
        String phoneNumber = phoneEditText.getText().toString().trim();

        if (fullName.isEmpty()) {
            fullNameEditText.setError("Full name is required");
            return;
        }

        // Show loading state
        saveButton.setEnabled(false);
        saveButton.setText("Saving...");

        // Prepare update data
        java.util.Map<String, Object> updates = new java.util.HashMap<>();
        updates.put("name", fullName);
        if (!phoneNumber.isEmpty()) {
            updates.put("phoneNumber", phoneNumber);
        }

        // Update Firestore
        db.collection("students").document(userId)
            .update(updates)
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            })
            .addOnFailureListener(e -> {
                saveButton.setEnabled(true);
                saveButton.setText("Save Changes");
                Toast.makeText(this, "Failed to update profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}