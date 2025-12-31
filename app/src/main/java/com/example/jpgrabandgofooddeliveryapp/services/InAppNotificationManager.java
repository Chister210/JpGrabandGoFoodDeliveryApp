package com.example.jpgrabandgofooddeliveryapp.services;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.DrawableRes;

import com.example.jpgrabandgofooddeliveryapp.R;
import com.google.android.material.card.MaterialCardView;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Manages in-app notification banners that slide down from the top of the screen.
 * This provides immediate visual feedback to users without relying on system notifications.
 */
public class InAppNotificationManager {

    private static final int DEFAULT_DURATION = 5000; // 5 seconds
    private static final int ANIMATION_DURATION = 300;

    private Activity activity;
    private View notificationBanner;
    private Handler handler;
    private Runnable dismissRunnable;
    private ValueAnimator progressAnimator;
    private boolean isShowing = false;
    private Queue<NotificationData> notificationQueue = new LinkedList<>();

    // Notification types
    public static final int TYPE_ORDER_UPDATE = 1;
    public static final int TYPE_NEW_ORDER = 2;
    public static final int TYPE_ORDER_READY = 3;
    public static final int TYPE_ORDER_CANCELLED = 4;
    public static final int TYPE_INFO = 5;
    public static final int TYPE_SUCCESS = 6;
    public static final int TYPE_ERROR = 7;

    private OnNotificationClickListener clickListener;

    public interface OnNotificationClickListener {
        void onNotificationClicked(String type, String data);
    }

    public InAppNotificationManager(Activity activity) {
        this.activity = activity;
        this.handler = new Handler(Looper.getMainLooper());
    }

    public void setOnNotificationClickListener(OnNotificationClickListener listener) {
        this.clickListener = listener;
    }

    /**
     * Show a notification banner with custom icon
     */
    public void show(String title, String message, int notificationType) {
        show(title, message, notificationType, null, null);
    }

    /**
     * Show a notification banner with click data
     */
    public void show(String title, String message, int notificationType, String clickType, String clickData) {
        NotificationData data = new NotificationData(title, message, notificationType, clickType, clickData);
        
        if (isShowing) {
            // Queue the notification if one is already showing
            notificationQueue.offer(data);
        } else {
            showNotification(data);
        }
    }

    private void showNotification(NotificationData data) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        activity.runOnUiThread(() -> {
            // Double check activity state on UI thread
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
            
            isShowing = true;

            // Create or get the notification banner
            createNotificationBanner();

            if (notificationBanner == null) return;

            // Set content
            TextView titleView = notificationBanner.findViewById(R.id.notificationBannerTitle);
            TextView messageView = notificationBanner.findViewById(R.id.notificationBannerMessage);
            ImageView iconView = notificationBanner.findViewById(R.id.notificationBannerIcon);
            ImageView closeButton = notificationBanner.findViewById(R.id.notificationBannerClose);
            ProgressBar progressBar = notificationBanner.findViewById(R.id.notificationBannerProgress);
            MaterialCardView card = notificationBanner.findViewById(R.id.notificationBannerCard);

            titleView.setText(data.title);
            messageView.setText(data.message);
            iconView.setImageResource(getIconForType(data.notificationType));

            // Set card border color based on type
            int accentColor = getColorForType(data.notificationType);
            if (card != null) {
                card.setStrokeColor(accentColor);
                card.setStrokeWidth(2);
            }

            // Setup click listener
            notificationBanner.setOnClickListener(v -> {
                if (clickListener != null && data.clickType != null) {
                    clickListener.onNotificationClicked(data.clickType, data.clickData);
                }
                dismissBanner();
            });

            // Setup close button
            closeButton.setOnClickListener(v -> dismissBanner());

            // Animate in
            notificationBanner.setVisibility(View.VISIBLE);
            notificationBanner.setTranslationY(-200);
            notificationBanner.animate()
                    .translationY(0)
                    .setDuration(ANIMATION_DURATION)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();

            // Start progress animation
            progressBar.setProgress(100);
            progressAnimator = ValueAnimator.ofInt(100, 0);
            progressAnimator.setDuration(DEFAULT_DURATION);
            progressAnimator.addUpdateListener(animation -> {
                progressBar.setProgress((int) animation.getAnimatedValue());
            });
            progressAnimator.start();

            // Auto dismiss after duration
            dismissRunnable = this::dismissBanner;
            handler.postDelayed(dismissRunnable, DEFAULT_DURATION);
        });
    }

    private void createNotificationBanner() {
        // Verify activity is valid before accessing its views
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        
        // Find the root view
        ViewGroup rootView = activity.findViewById(android.R.id.content);
        if (rootView == null) return;

        // Check if banner already exists
        notificationBanner = rootView.findViewById(R.id.notificationBannerCard);
        if (notificationBanner != null) {
            // Banner already exists, use the parent
            notificationBanner = (View) notificationBanner.getParent();
            return;
        }

        // Inflate the banner layout
        LayoutInflater inflater = LayoutInflater.from(activity);
        View bannerContainer = inflater.inflate(R.layout.in_app_notification_banner, null);

        // Create layout params for the banner - position at top
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        
        // Add top margin to account for status bar and toolbar
        int statusBarHeight = getStatusBarHeight();
        int toolbarHeight = getToolbarHeight();
        params.topMargin = statusBarHeight + toolbarHeight;

        // Add to root view
        rootView.addView(bannerContainer, params);
        notificationBanner = bannerContainer;
    }

    private int getStatusBarHeight() {
        int result = 0;
        int resourceId = activity.getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (resourceId > 0) {
            result = activity.getResources().getDimensionPixelSize(resourceId);
        }
        return result;
    }

    private int getToolbarHeight() {
        // Get ActionBar height
        android.util.TypedValue tv = new android.util.TypedValue();
        if (activity.getTheme().resolveAttribute(android.R.attr.actionBarSize, tv, true)) {
            return android.util.TypedValue.complexToDimensionPixelSize(tv.data, activity.getResources().getDisplayMetrics());
        }
        return (int) (56 * activity.getResources().getDisplayMetrics().density); // Default 56dp
    }

    private void dismissBanner() {
        if (notificationBanner == null || !isShowing) return;
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            isShowing = false;
            return;
        }

        // Cancel auto-dismiss
        if (dismissRunnable != null) {
            handler.removeCallbacks(dismissRunnable);
        }
        if (progressAnimator != null) {
            progressAnimator.cancel();
        }

        // Animate out
        notificationBanner.animate()
                .translationY(-200)
                .setDuration(ANIMATION_DURATION)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (notificationBanner != null) {
                            notificationBanner.setVisibility(View.GONE);
                        }
                        isShowing = false;

                        // Show next notification in queue if activity is still valid
                        if (!notificationQueue.isEmpty() && activity != null && 
                            !activity.isFinishing() && !activity.isDestroyed()) {
                            NotificationData next = notificationQueue.poll();
                            handler.postDelayed(() -> showNotification(next), 200);
                        }
                    }
                })
                .start();
    }

    @DrawableRes
    private int getIconForType(int type) {
        switch (type) {
            case TYPE_NEW_ORDER:
                return R.drawable.ic_shopping_bag;
            case TYPE_ORDER_READY:
                return R.drawable.ic_check_circle;
            case TYPE_ORDER_CANCELLED:
                return R.drawable.ic_close;
            case TYPE_SUCCESS:
                return R.drawable.ic_check_circle;
            case TYPE_ERROR:
                return R.drawable.ic_close;
            case TYPE_ORDER_UPDATE:
            case TYPE_INFO:
            default:
                return R.drawable.ic_notification;
        }
    }

    private int getColorForType(int type) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return 0xFF1E40AF; // Default blue color
        }
        switch (type) {
            case TYPE_NEW_ORDER:
                return activity.getResources().getColor(R.color.primary_blue);
            case TYPE_ORDER_READY:
            case TYPE_SUCCESS:
                return activity.getResources().getColor(R.color.success_green);
            case TYPE_ORDER_CANCELLED:
            case TYPE_ERROR:
                return activity.getResources().getColor(R.color.error_red);
            case TYPE_ORDER_UPDATE:
            case TYPE_INFO:
            default:
                return activity.getResources().getColor(R.color.primary_blue);
        }
    }

    /**
     * Clean up resources
     */
    public void cleanup() {
        if (dismissRunnable != null) {
            handler.removeCallbacks(dismissRunnable);
        }
        if (progressAnimator != null) {
            progressAnimator.cancel();
        }
        notificationQueue.clear();
    }

    // Helper class for notification data
    private static class NotificationData {
        String title;
        String message;
        int notificationType;
        String clickType;
        String clickData;

        NotificationData(String title, String message, int notificationType, String clickType, String clickData) {
            this.title = title;
            this.message = message;
            this.notificationType = notificationType;
            this.clickType = clickType;
            this.clickData = clickData;
        }
    }
}
