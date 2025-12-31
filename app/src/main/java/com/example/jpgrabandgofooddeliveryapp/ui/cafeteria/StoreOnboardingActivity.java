package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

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

public class StoreOnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private LinearLayout indicatorLayout;
    private MaterialButton nextButton;
    private TextView skipButton;
    private OnboardingAdapter adapter;
    private List<OnboardingItem> onboardingItems;

    private static final String PREFS_NAME = "store_prefs";
    private static final String KEY_ONBOARDING_COMPLETE = "onboarding_complete";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.onboardingViewPager);
        indicatorLayout = findViewById(R.id.indicatorLayout);
        nextButton = findViewById(R.id.nextButton);
        skipButton = findViewById(R.id.skipButton);

        // Change button color to yellow for store owners
        nextButton.setBackgroundTintList(getResources().getColorStateList(R.color.primary_yellow));
        nextButton.setTextColor(getResources().getColor(R.color.text_primary));

        setupOnboardingItems();
        setupViewPager();
        setupIndicators();
        setupButtons();
    }

    private void setupOnboardingItems() {
        onboardingItems = new ArrayList<>();
        
        onboardingItems.add(new OnboardingItem(
            R.raw.onboarding_welcome,
            "Welcome, Store Owner!",
            "Manage your cafeteria store efficiently. Receive orders, track sales, and grow your business with JP Grab & Go."
        ));

        onboardingItems.add(new OnboardingItem(
            R.raw.onboarding_donor1,
            "Manage Your Menu",
            "Easily add, edit, and organize your menu items. Set prices, descriptions, and availability with just a few taps."
        ));

        onboardingItems.add(new OnboardingItem(
            R.raw.onboarding_donor2,
            "Receive & Process Orders",
            "Get instant notifications when new orders arrive. Accept, prepare, and complete orders seamlessly."
        ));

        onboardingItems.add(new OnboardingItem(
            R.raw.onboarding_donor3,
            "Track Your Analytics",
            "View your sales statistics, popular items, and customer feedback. Make data-driven decisions to grow your store."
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
            indicators[0].setImageResource(R.drawable.indicator_active_yellow);
        }
    }

    private void updateIndicators(int position) {
        int childCount = indicatorLayout.getChildCount();
        for (int i = 0; i < childCount; i++) {
            ImageView indicator = (ImageView) indicatorLayout.getChildAt(i);
            if (i == position) {
                indicator.setImageResource(R.drawable.indicator_active_yellow);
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

        // Navigate to store dashboard
        Intent intent = new Intent(this, CafeteriaMainActivity.class);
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
