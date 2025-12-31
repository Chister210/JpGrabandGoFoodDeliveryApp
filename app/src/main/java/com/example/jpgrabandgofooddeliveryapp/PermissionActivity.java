package com.example.jpgrabandgofooddeliveryapp;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.jpgrabandgofooddeliveryapp.common.PermissionHelper;
import com.example.jpgrabandgofooddeliveryapp.ui.cafeteria.CafeteriaMainActivity;
import com.example.jpgrabandgofooddeliveryapp.ui.cafeteria.StoreOnboardingActivity;
import com.example.jpgrabandgofooddeliveryapp.ui.student.StudentMainActivity;
import com.example.jpgrabandgofooddeliveryapp.ui.student.StudentOnboardingActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PermissionActivity extends AppCompatActivity {

    private MaterialButton allowButton;
    private MaterialButton skipButton;
    private LinearLayout permissionItemsContainer;
    
    // Permission item views
    private MaterialCardView cameraCard, storageCard, notificationCard;
    private ImageView cameraCheck, storageCheck, notificationCheck;

    private ActivityResultLauncher<String[]> multiplePermissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Check if permissions are already granted
        if (PermissionHelper.hasAllPermissions(this)) {
            navigateToNextScreen();
            return;
        }
        
        setContentView(R.layout.activity_permission);
        
        initViews();
        setupPermissionLauncher();
        updatePermissionStatus();
        setupClickListeners();
    }

    private void initViews() {
        allowButton = findViewById(R.id.allowButton);
        skipButton = findViewById(R.id.skipButton);
        permissionItemsContainer = findViewById(R.id.permissionItemsContainer);
        
        cameraCard = findViewById(R.id.cameraPermissionCard);
        storageCard = findViewById(R.id.storagePermissionCard);
        notificationCard = findViewById(R.id.notificationPermissionCard);
        
        cameraCheck = findViewById(R.id.cameraCheckIcon);
        storageCheck = findViewById(R.id.storageCheckIcon);
        notificationCheck = findViewById(R.id.notificationCheckIcon);
        
        // Hide notification card for older Android versions
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            notificationCard.setVisibility(View.GONE);
        }
    }

    private void setupPermissionLauncher() {
        multiplePermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                updatePermissionStatus();
                
                // Check if all permissions are granted
                boolean allGranted = true;
                for (Map.Entry<String, Boolean> entry : result.entrySet()) {
                    if (!entry.getValue()) {
                        allGranted = false;
                        break;
                    }
                }
                
                if (allGranted || PermissionHelper.hasAllPermissions(this)) {
                    Toast.makeText(this, "All permissions granted!", Toast.LENGTH_SHORT).show();
                    navigateToNextScreen();
                } else {
                    // Check if any permission was permanently denied
                    boolean anyPermanentlyDenied = false;
                    for (String permission : PermissionHelper.getMissingPermissions(this)) {
                        if (!PermissionHelper.shouldShowRationale(this, permission)) {
                            anyPermanentlyDenied = true;
                            break;
                        }
                    }
                    
                    if (anyPermanentlyDenied) {
                        showSettingsDialog();
                    }
                }
            }
        );
    }

    private void updatePermissionStatus() {
        // Update camera status
        if (PermissionHelper.hasCameraPermission(this)) {
            cameraCheck.setImageResource(R.drawable.ic_check_circle);
            cameraCheck.setColorFilter(ContextCompat.getColor(this, R.color.success_green));
        } else {
            cameraCheck.setImageResource(R.drawable.ic_circle_outline);
            cameraCheck.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
        }
        
        // Update storage status
        if (PermissionHelper.hasStoragePermission(this)) {
            storageCheck.setImageResource(R.drawable.ic_check_circle);
            storageCheck.setColorFilter(ContextCompat.getColor(this, R.color.success_green));
        } else {
            storageCheck.setImageResource(R.drawable.ic_circle_outline);
            storageCheck.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
        }
        
        // Update notification status (Android 13+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (PermissionHelper.hasNotificationPermission(this)) {
                notificationCheck.setImageResource(R.drawable.ic_check_circle);
                notificationCheck.setColorFilter(ContextCompat.getColor(this, R.color.success_green));
            } else {
                notificationCheck.setImageResource(R.drawable.ic_circle_outline);
                notificationCheck.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary));
            }
        }
        
        // Update button text based on status
        if (PermissionHelper.hasAllPermissions(this)) {
            allowButton.setText("Continue");
        } else {
            allowButton.setText("Allow Permissions");
        }
    }

    private void setupClickListeners() {
        allowButton.setOnClickListener(v -> {
            if (PermissionHelper.hasAllPermissions(this)) {
                navigateToNextScreen();
            } else {
                requestMissingPermissions();
            }
        });
        
        skipButton.setOnClickListener(v -> {
            showSkipConfirmationDialog();
        });
    }

    private void requestMissingPermissions() {
        String[] missingPermissions = PermissionHelper.getMissingPermissions(this);
        if (missingPermissions.length > 0) {
            multiplePermissionLauncher.launch(missingPermissions);
        }
    }

    private void showSettingsDialog() {
        new AlertDialog.Builder(this, R.style.RoundedAlertDialog)
            .setTitle("Permissions Required")
            .setMessage("Some permissions were denied. Please enable them in Settings to use all features of the app.")
            .setPositiveButton("Open Settings", (dialog, which) -> {
                PermissionHelper.openAppSettings(this);
            })
            .setNegativeButton("Skip", (dialog, which) -> {
                navigateToNextScreen();
            })
            .setCancelable(false)
            .show();
    }

    private void showSkipConfirmationDialog() {
        new AlertDialog.Builder(this, R.style.RoundedAlertDialog)
            .setTitle("Skip Permissions?")
            .setMessage("Some features like camera and notifications won't work properly without permissions. You can enable them later in Settings.")
            .setPositiveButton("Skip Anyway", (dialog, which) -> {
                navigateToNextScreen();
            })
            .setNegativeButton("Go Back", null)
            .show();
    }

    private void navigateToNextScreen() {
        // Check if user is already logged in
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        
        // Check store owner session
        SharedPreferences storePrefs = getSharedPreferences("store_session", MODE_PRIVATE);
        boolean isStoreLoggedIn = storePrefs.getBoolean("isLoggedIn", false);
        
        Intent intent;
        
        if (isStoreLoggedIn) {
            // Store owner is logged in - check onboarding
            if (StoreOnboardingActivity.isOnboardingComplete(this)) {
                intent = new Intent(this, CafeteriaMainActivity.class);
            } else {
                intent = new Intent(this, StoreOnboardingActivity.class);
            }
        } else if (currentUser != null) {
            // Student is logged in - check onboarding
            if (StudentOnboardingActivity.isOnboardingComplete(this)) {
                intent = new Intent(this, StudentMainActivity.class);
            } else {
                intent = new Intent(this, StudentOnboardingActivity.class);
            }
        } else {
            // No one is logged in, go to role selection
            intent = new Intent(this, MainActivity.class);
        }
        
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Update status when returning from settings
        updatePermissionStatus();
        
        // Auto-navigate if all permissions granted
        if (PermissionHelper.hasAllPermissions(this)) {
            navigateToNextScreen();
        }
    }
}
