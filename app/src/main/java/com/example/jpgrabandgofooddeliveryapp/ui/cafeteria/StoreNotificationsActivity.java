package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.data.NotificationItem;
import java.util.ArrayList;
import java.util.List;

public class StoreNotificationsActivity extends AppCompatActivity {
    private RecyclerView notificationsRecyclerView;
    private TextView emptyStateText;
    private List<NotificationItem> notifications = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store_notifications);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Notifications");
        }

        initializeViews();
        loadNotifications();
    }

    private void initializeViews() {
        notificationsRecyclerView = findViewById(R.id.notificationsRecyclerView);
        emptyStateText = findViewById(R.id.emptyStateText);

        notificationsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        // TODO: Create StoreNotificationsAdapter when needed
        // StoreNotificationsAdapter adapter = new StoreNotificationsAdapter(notifications);
        // notificationsRecyclerView.setAdapter(adapter);
    }

    private void loadNotifications() {
        // For now, show empty state
        // TODO: Load notifications from SharedPreferences or database
        showEmptyState();
    }

    private void showEmptyState() {
        notificationsRecyclerView.setVisibility(View.GONE);
        emptyStateText.setVisibility(View.VISIBLE);
        emptyStateText.setText("No notifications yet");
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}