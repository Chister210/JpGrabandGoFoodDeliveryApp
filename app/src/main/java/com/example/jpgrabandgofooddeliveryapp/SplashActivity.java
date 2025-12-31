package com.example.jpgrabandgofooddeliveryapp;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.jpgrabandgofooddeliveryapp.common.PermissionHelper;
import com.example.jpgrabandgofooddeliveryapp.ui.cafeteria.CafeteriaMainActivity;
import com.example.jpgrabandgofooddeliveryapp.ui.cafeteria.StoreOnboardingActivity;
import com.example.jpgrabandgofooddeliveryapp.ui.student.StudentMainActivity;
import com.example.jpgrabandgofooddeliveryapp.ui.student.StudentOnboardingActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class SplashActivity extends AppCompatActivity {

    private ImageView splashLogo;
    private TextView appNameText;
    private TextView taglineText;
    private ProgressBar loadingIndicator;
    private TextView versionText;

    private static final int SPLASH_DURATION = 2500; // 2.5 seconds
    private boolean permissionsRequested = false;
    private ActivityResultLauncher<String[]> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Setup permission launcher
        setupPermissionLauncher();

        // Initialize views
        splashLogo = findViewById(R.id.splashLogo);
        appNameText = findViewById(R.id.appNameText);
        taglineText = findViewById(R.id.taglineText);
        loadingIndicator = findViewById(R.id.loadingIndicator);
        versionText = findViewById(R.id.versionText);

        // Set initial states (invisible for animation)
        splashLogo.setAlpha(0f);
        splashLogo.setScaleX(0.3f);
        splashLogo.setScaleY(0.3f);
        appNameText.setAlpha(0f);
        appNameText.setTranslationY(50f);
        taglineText.setAlpha(0f);
        taglineText.setTranslationY(30f);
        loadingIndicator.setAlpha(0f);
        versionText.setAlpha(0f);

        // Start animations
        startAnimations();

        // Navigate after delay
        new Handler(Looper.getMainLooper()).postDelayed(this::checkPermissionsAndNavigate, SPLASH_DURATION);
    }

    private void setupPermissionLauncher() {
        permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            result -> {
                // Permissions handled, navigate regardless of result
                navigateToNextScreen();
            }
        );
    }

    private void checkPermissionsAndNavigate() {
        // Request permissions directly if not all granted
        String[] missingPermissions = PermissionHelper.getMissingPermissions(this);
        if (missingPermissions.length > 0 && !permissionsRequested) {
            permissionsRequested = true;
            permissionLauncher.launch(missingPermissions);
        } else {
            navigateToNextScreen();
        }
    }

    private void startAnimations() {
        // Logo animation - scale up with bounce and fade in
        ObjectAnimator logoFadeIn = ObjectAnimator.ofFloat(splashLogo, "alpha", 0f, 1f);
        logoFadeIn.setDuration(600);

        ObjectAnimator logoScaleX = ObjectAnimator.ofFloat(splashLogo, "scaleX", 0.3f, 1f);
        logoScaleX.setDuration(800);
        logoScaleX.setInterpolator(new OvershootInterpolator(1.5f));

        ObjectAnimator logoScaleY = ObjectAnimator.ofFloat(splashLogo, "scaleY", 0.3f, 1f);
        logoScaleY.setDuration(800);
        logoScaleY.setInterpolator(new OvershootInterpolator(1.5f));

        // Logo rotation for extra flair
        ObjectAnimator logoRotation = ObjectAnimator.ofFloat(splashLogo, "rotation", -10f, 0f);
        logoRotation.setDuration(800);
        logoRotation.setInterpolator(new BounceInterpolator());

        AnimatorSet logoAnimSet = new AnimatorSet();
        logoAnimSet.playTogether(logoFadeIn, logoScaleX, logoScaleY, logoRotation);

        // App name animation
        ObjectAnimator nameFadeIn = ObjectAnimator.ofFloat(appNameText, "alpha", 0f, 1f);
        nameFadeIn.setDuration(500);
        nameFadeIn.setStartDelay(400);

        ObjectAnimator nameSlideUp = ObjectAnimator.ofFloat(appNameText, "translationY", 50f, 0f);
        nameSlideUp.setDuration(500);
        nameSlideUp.setStartDelay(400);
        nameSlideUp.setInterpolator(new AccelerateDecelerateInterpolator());

        AnimatorSet nameAnimSet = new AnimatorSet();
        nameAnimSet.playTogether(nameFadeIn, nameSlideUp);

        // Tagline animation
        ObjectAnimator taglineFadeIn = ObjectAnimator.ofFloat(taglineText, "alpha", 0f, 1f);
        taglineFadeIn.setDuration(500);
        taglineFadeIn.setStartDelay(600);

        ObjectAnimator taglineSlideUp = ObjectAnimator.ofFloat(taglineText, "translationY", 30f, 0f);
        taglineSlideUp.setDuration(500);
        taglineSlideUp.setStartDelay(600);
        taglineSlideUp.setInterpolator(new AccelerateDecelerateInterpolator());

        AnimatorSet taglineAnimSet = new AnimatorSet();
        taglineAnimSet.playTogether(taglineFadeIn, taglineSlideUp);

        // Loading indicator animation
        ObjectAnimator loaderFadeIn = ObjectAnimator.ofFloat(loadingIndicator, "alpha", 0f, 1f);
        loaderFadeIn.setDuration(400);
        loaderFadeIn.setStartDelay(900);

        // Version text animation
        ObjectAnimator versionFadeIn = ObjectAnimator.ofFloat(versionText, "alpha", 0f, 1f);
        versionFadeIn.setDuration(400);
        versionFadeIn.setStartDelay(1000);

        // Play all animations
        logoAnimSet.start();
        nameAnimSet.start();
        taglineAnimSet.start();
        loaderFadeIn.start();
        versionFadeIn.start();

        // Add continuous pulse animation to logo after initial animation
        logoAnimSet.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                startLogoPulse();
            }
        });
    }

    private void startLogoPulse() {
        ObjectAnimator pulseX = ObjectAnimator.ofFloat(splashLogo, "scaleX", 1f, 1.05f, 1f);
        pulseX.setDuration(1000);
        pulseX.setRepeatCount(ObjectAnimator.INFINITE);

        ObjectAnimator pulseY = ObjectAnimator.ofFloat(splashLogo, "scaleY", 1f, 1.05f, 1f);
        pulseY.setDuration(1000);
        pulseY.setRepeatCount(ObjectAnimator.INFINITE);

        AnimatorSet pulseSet = new AnimatorSet();
        pulseSet.playTogether(pulseX, pulseY);
        pulseSet.start();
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
        
        // Apply fade transition
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }
}
