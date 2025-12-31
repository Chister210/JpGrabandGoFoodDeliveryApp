package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.jpgrabandgofooddeliveryapp.R;

public class StoreHelpActivity extends AppCompatActivity {

    private LinearLayout faq1, faq2, faq3, emailSupport, callSupport;
    private ImageView faq1Icon, faq2Icon, faq3Icon;
    private TextView faq1Answer, faq2Answer, faq3Answer;
    private Button reportIssueButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_store_help);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Store Help & Support");
        }

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        // FAQ sections
        faq1 = findViewById(R.id.faq1);
        faq2 = findViewById(R.id.faq2);
        faq3 = findViewById(R.id.faq3);

        faq1Icon = findViewById(R.id.faq1Icon);
        faq2Icon = findViewById(R.id.faq2Icon);
        faq3Icon = findViewById(R.id.faq3Icon);

        faq1Answer = findViewById(R.id.faq1Answer);
        faq2Answer = findViewById(R.id.faq2Answer);
        faq3Answer = findViewById(R.id.faq3Answer);

        // Contact support
        emailSupport = findViewById(R.id.emailSupport);
        callSupport = findViewById(R.id.callSupport);

        // Report issue button
        reportIssueButton = findViewById(R.id.reportIssueButton);
    }

    private void setupClickListeners() {
        // FAQ click listeners
        faq1.setOnClickListener(v -> toggleFAQ(faq1Answer, faq1Icon));
        faq2.setOnClickListener(v -> toggleFAQ(faq2Answer, faq2Icon));
        faq3.setOnClickListener(v -> toggleFAQ(faq3Answer, faq3Icon));

        // Contact support listeners
        emailSupport.setOnClickListener(v -> sendSupportEmail());
        callSupport.setOnClickListener(v -> callSupport());

        // Report issue
        reportIssueButton.setOnClickListener(v -> reportIssue());
    }

    private void toggleFAQ(TextView answer, ImageView icon) {
        if (answer.getVisibility() == View.GONE) {
            // Expand
            answer.setVisibility(View.VISIBLE);
            icon.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
        } else {
            // Collapse
            answer.setVisibility(View.GONE);
            icon.setImageResource(android.R.drawable.ic_menu_add);
        }
    }

    private void sendSupportEmail() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:store-support@jpgrabandgo.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "Store Support Request - JP Grab & Go");
        intent.putExtra(Intent.EXTRA_TEXT, "Please describe your issue or question:");

        try {
            startActivity(Intent.createChooser(intent, "Send email"));
        } catch (Exception e) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void callSupport() {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:+639876543210"));

        try {
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this, "Unable to make call", Toast.LENGTH_SHORT).show();
        }
    }

    private void reportIssue() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:store-issues@jpgrabandgo.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "Store Bug Report - JP Grab & Go");
        intent.putExtra(Intent.EXTRA_TEXT, "Please describe the issue:\n\nDevice: " +
                android.os.Build.MODEL + "\nAndroid Version: " + android.os.Build.VERSION.RELEASE);

        try {
            startActivity(Intent.createChooser(intent, "Report issue"));
        } catch (Exception e) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}