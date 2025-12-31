package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.jpgrabandgofooddeliveryapp.R;

public class StudentDashboardActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.student_activity_dashboard);

        Button browseStoresBtn = findViewById(R.id.browseStoresBtn);
        browseStoresBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(StudentDashboardActivity.this, StoreListActivity.class));
            }
        });
    }
}
