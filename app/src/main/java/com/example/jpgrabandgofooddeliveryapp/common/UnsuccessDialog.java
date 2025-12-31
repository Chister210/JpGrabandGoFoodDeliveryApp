package com.example.jpgrabandgofooddeliveryapp.common;

import android.app.Dialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import androidx.annotation.NonNull;
import com.airbnb.lottie.LottieAnimationView;
import com.example.jpgrabandgofooddeliveryapp.R;

public class UnsuccessDialog {
    private static final int AUTO_DISMISS_DELAY = 3000; // 3 seconds for error messages

    public static void show(@NonNull Context context, String message) {
        show(context, message, null);
    }

    public static void show(@NonNull Context context, String message, Runnable onDismiss) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_unsuccess, null);
        dialog.setContentView(view);

        // Setup Lottie animation
        LottieAnimationView animationView = view.findViewById(R.id.unsuccessAnimation);
        animationView.setAnimation(R.raw.unsuccess);
        animationView.playAnimation();

        // Setup message
        android.widget.TextView messageTextView = view.findViewById(R.id.unsuccessMessage);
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