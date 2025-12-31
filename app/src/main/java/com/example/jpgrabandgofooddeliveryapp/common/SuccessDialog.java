package com.example.jpgrabandgofooddeliveryapp.common;

import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import androidx.annotation.NonNull;
import com.airbnb.lottie.LottieAnimationView;
import com.example.jpgrabandgofooddeliveryapp.R;

public class SuccessDialog {
    private static final int AUTO_DISMISS_DELAY = 2000; // 2 seconds

    public static void show(@NonNull Context context, String message) {
        show(context, message, null);
    }

    public static void show(@NonNull Context context, String message, Runnable onDismiss) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_success, null);
        dialog.setContentView(view);

        // Setup Lottie animation
        LottieAnimationView animationView = view.findViewById(R.id.successAnimation);
        animationView.setAnimation(R.raw.success);
        animationView.playAnimation();

        // Setup message
        TextView messageTextView = view.findViewById(R.id.successMessage);
        messageTextView.setText(message);

        // Make dialog non-cancelable by touch outside
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        dialog.show();

        // Auto dismiss after delay
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (dialog.isShowing()) {
                dialog.dismiss();
                if (onDismiss != null) {
                    onDismiss.run();
                }
            }
        }, AUTO_DISMISS_DELAY);
    }
}