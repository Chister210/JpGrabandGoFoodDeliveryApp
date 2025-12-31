package com.example.jpgrabandgofooddeliveryapp.common;

import android.app.Application;
import android.util.Log;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

public class JpGrabAndGoApp extends Application {
    private static final String TAG = "JpGrabAndGoApp";

    @Override
    public void onCreate() {
        super.onCreate();

        // Set up global exception handler to prevent crashes
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            Log.e(TAG, "Uncaught exception in thread " + thread.getName(), throwable);
            // Let the default handler handle it after logging
            System.exit(1);
        });

        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this);
                Log.d(TAG, "Firebase initialized successfully");
            } else {
                Log.d(TAG, "Firebase already initialized");
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize Firebase", e);
        }
    }
}
