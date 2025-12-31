package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.adapters.OnboardingAdapter;
import com.example.jpgrabandgofooddeliveryapp.data.OnboardingItem;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class StudentOnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private LinearLayout indicatorLayout;
    private MaterialButton nextButton;
    private TextView skipButton;
    private OnboardingAdapter adapter;
    private List<OnboardingItem> onboardingItems;

    private static final String PREFS_NAME = "student_prefs";
    private static final String KEY_ONBOARDING_COMPLETE = "onboarding_complete";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.onboardingViewPager);
        indicatorLayout = findViewById(R.id.indicatorLayout);
        nextButton = findViewById(R.id.nextButton);
        skipButton = findViewById(R.id.skipButton);

        setupOnboardingItems();
        setupViewPager();
        setupIndicators();
        setupButtons();
    }

    private void setupOnboardingItems() {
        onboardingItems = new ArrayList<>();
        
        onboardingItems.add(new OnboardingItem(
            R.raw.onboarding_welcome,
            "Welcome to JP Grab & Go!",
            "Your campus food delivery companion. Order delicious meals from your favorite cafeteria stores with just a few taps."
        ));

        onboardingItems.add(new OnboardingItem(
            R.raw.food_delivery,
            "Browse & Order Easily",
            "Explore a variety of stores and menu items. Add items to your cart and place orders in seconds."
        ));

        onboardingItems.add(new OnboardingItem(
            R.raw.onboarding_receiver2,
            "Track Your Orders",
            "Get real-time updates on your order status. Know exactly when your food is being prepared and ready for pickup."
        ));

        onboardingItems.add(new OnboardingItem(
            R.raw.food_claimed,
            "Quick Delivery to Your Location",
            "Get your food delivered right to your classroom or building. Enjoy your meal without leaving your spot!"
        ));
    }

    private void setupViewPager() {
        adapter = new OnboardingAdapter(onboardingItems);
        viewPager.setAdapter(adapter);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateIndicators(position);
                updateButtons(position);
            }
        });
    }

    private void setupIndicators() {
        indicatorLayout.removeAllViews();
        ImageView[] indicators = new ImageView[onboardingItems.size()];

        for (int i = 0; i < indicators.length; i++) {
            indicators[i] = new ImageView(this);
            indicators[i].setImageResource(R.drawable.indicator_inactive);
            
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 0, 8, 0);
            indicators[i].setLayoutParams(params);
            
            indicatorLayout.addView(indicators[i]);
        }

        // Set first indicator as active
        if (indicators.length > 0) {
            indicators[0].setImageResource(R.drawable.indicator_active);
        }
    }

    private void updateIndicators(int position) {
        int childCount = indicatorLayout.getChildCount();
        for (int i = 0; i < childCount; i++) {
            ImageView indicator = (ImageView) indicatorLayout.getChildAt(i);
            if (i == position) {
                indicator.setImageResource(R.drawable.indicator_active);
            } else {
                indicator.setImageResource(R.drawable.indicator_inactive);
            }
        }
    }

    private void updateButtons(int position) {
        if (position == onboardingItems.size() - 1) {
            nextButton.setText("Get Started");
            skipButton.setVisibility(View.INVISIBLE);
        } else {
            nextButton.setText("Next");
            skipButton.setVisibility(View.VISIBLE);
        }
    }

    private void setupButtons() {
        nextButton.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            if (currentItem < onboardingItems.size() - 1) {
                viewPager.setCurrentItem(currentItem + 1);
            } else {
                completeOnboarding();
            }
        });

        skipButton.setOnClickListener(v -> completeOnboarding());
    }

    private void completeOnboarding() {
        // Mark onboarding as complete
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETE, true).apply();

        // Navigate to student dashboard
        Intent intent = new Intent(this, StudentMainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    public static boolean isOnboardingComplete(android.content.Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false);
    }
}
