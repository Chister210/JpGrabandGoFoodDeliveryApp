package com.example.jpgrabandgofooddeliveryapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.jpgrabandgofooddeliveryapp.ui.cafeteria.CafeteriaMainActivity;
import com.example.jpgrabandgofooddeliveryapp.ui.student.StudentMainActivity;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {
    private Button studentButton, storeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Check if user is already logged in
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        String userId = prefs.getString("userId", null);
        String userType = prefs.getString("userType", null);

        if (userId != null && FirebaseAuth.getInstance().getCurrentUser() != null) {
            // User is logged in, redirect to appropriate home
            if ("store".equals(userType)) {
                startActivity(new Intent(this, CafeteriaMainActivity.class));
            } else {
                startActivity(new Intent(this, StudentMainActivity.class));
            }
            finish();
            return;
        }

        studentButton = findViewById(R.id.studentButton);
        storeButton = findViewById(R.id.storeButton);

        studentButton.setOnClickListener(v -> {
            startActivity(new Intent(this, com.example.jpgrabandgofooddeliveryapp.auth.student.StudentLoginActivity.class));
        });

        storeButton.setOnClickListener(v -> {
            startActivity(new Intent(this, com.example.jpgrabandgofooddeliveryapp.auth.cafeteria.CafeteriaLoginActivity.class));
        });
    }
}