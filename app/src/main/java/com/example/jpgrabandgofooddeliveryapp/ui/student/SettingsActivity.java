package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.jpgrabandgofooddeliveryapp.R;
import com.google.firebase.auth.FirebaseAuth;

public class SettingsActivity extends AppCompatActivity {

    private LinearLayout changePasswordLayout, updateProfileLayout, notificationsLayout,
                        languageLayout, themeLayout, helpCenterLayout, contactUsLayout,
                        reportIssueLayout, appVersionLayout, termsLayout, privacyLayout;
    private Switch notificationsSwitch;
    private TextView languageText, themeText, versionText;

    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "AppSettings";
    private static final String NOTIFICATIONS_KEY = "notifications_enabled";
    private static final String LANGUAGE_KEY = "language";
    private static final String THEME_KEY = "theme";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Initialize SharedPreferences
        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Settings");
        }

        initializeViews();
        setupClickListeners();
        loadSettings();
    }

    private void initializeViews() {
        // Account settings
        changePasswordLayout = findViewById(R.id.changePasswordLayout);
        updateProfileLayout = findViewById(R.id.updateProfileLayout);

        // App settings
        notificationsLayout = findViewById(R.id.notificationsLayout);
        notificationsSwitch = findViewById(R.id.notificationsSwitch);
        languageLayout = findViewById(R.id.languageLayout);
        languageText = findViewById(R.id.languageText);
        themeLayout = findViewById(R.id.themeLayout);
        themeText = findViewById(R.id.themeText);

        // Support
        helpCenterLayout = findViewById(R.id.helpCenterLayout);
        contactUsLayout = findViewById(R.id.contactUsLayout);
        reportIssueLayout = findViewById(R.id.reportIssueLayout);

        // About
        appVersionLayout = findViewById(R.id.appVersionLayout);
        versionText = findViewById(R.id.versionText);
        termsLayout = findViewById(R.id.termsLayout);
        privacyLayout = findViewById(R.id.privacyLayout);
    }

    private void setupClickListeners() {
        // Account settings
        changePasswordLayout.setOnClickListener(v -> changePassword());
        updateProfileLayout.setOnClickListener(v -> updateProfile());

        // App settings
        notificationsSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> saveNotificationSetting(isChecked));
        languageLayout.setOnClickListener(v -> showLanguageDialog());
        themeLayout.setOnClickListener(v -> showThemeDialog());

        // Support
        helpCenterLayout.setOnClickListener(v -> openHelpCenter());
        contactUsLayout.setOnClickListener(v -> contactUs());
        reportIssueLayout.setOnClickListener(v -> reportIssue());

        // About
        appVersionLayout.setOnClickListener(v -> showAppVersion());
        termsLayout.setOnClickListener(v -> openTermsOfService());
        privacyLayout.setOnClickListener(v -> openPrivacyPolicy());
    }

    private void loadSettings() {
        // Load notification setting
        boolean notificationsEnabled = sharedPreferences.getBoolean(NOTIFICATIONS_KEY, true);
        notificationsSwitch.setChecked(notificationsEnabled);

        // Load language setting
        String language = sharedPreferences.getString(LANGUAGE_KEY, "English");
        languageText.setText(language);

        // Load theme setting
        String theme = sharedPreferences.getString(THEME_KEY, "Light");
        themeText.setText(theme);

        // Set app version
        try {
            String versionName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            versionText.setText(versionName);
        } catch (Exception e) {
            versionText.setText("1.0.0");
        }
    }

    // Account Settings Functions
    private void changePassword() {
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() != null) {
            auth.sendPasswordResetEmail(auth.getCurrentUser().getEmail())
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Password reset email sent!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(this, "Failed to send reset email", Toast.LENGTH_SHORT).show();
                    }
                });
        } else {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateProfile() {
        Toast.makeText(this, "Update Profile - Opening profile editor...", Toast.LENGTH_SHORT).show();
        // TODO: Navigate to profile update activity/fragment
        // Intent intent = new Intent(this, EditProfileActivity.class);
        // startActivity(intent);
    }

    // App Settings Functions
    private void saveNotificationSetting(boolean enabled) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean(NOTIFICATIONS_KEY, enabled);
        editor.apply();

        String message = enabled ? "Notifications enabled" : "Notifications disabled";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showLanguageDialog() {
        String[] languages = {"English", "Filipino", "Spanish"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Language")
                .setItems(languages, (dialog, which) -> {
                    String selectedLanguage = languages[which];
                    languageText.setText(selectedLanguage);

                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString(LANGUAGE_KEY, selectedLanguage);
                    editor.apply();

                    Toast.makeText(this, "Language changed to " + selectedLanguage, Toast.LENGTH_SHORT).show();
                    // TODO: Implement actual language change
                });
        builder.create().show();
    }

    private void showThemeDialog() {
        String[] themes = {"Light", "Dark", "System Default"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Theme")
                .setItems(themes, (dialog, which) -> {
                    String selectedTheme = themes[which];
                    themeText.setText(selectedTheme);

                    SharedPreferences.Editor editor = sharedPreferences.edit();
                    editor.putString(THEME_KEY, selectedTheme);
                    editor.apply();

                    Toast.makeText(this, "Theme changed to " + selectedTheme, Toast.LENGTH_SHORT).show();
                    // TODO: Implement actual theme change
                });
        builder.create().show();
    }

    // Support Functions
    private void openHelpCenter() {
        Toast.makeText(this, "Opening Help Center...", Toast.LENGTH_SHORT).show();
        // TODO: Open help center web page or activity
        // Intent intent = new Intent(this, HelpCenterActivity.class);
        // startActivity(intent);
    }

    private void contactUs() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:support@jpgrabandgo.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "Support Request - JP Grab & Go");
        intent.putExtra(Intent.EXTRA_TEXT, "Please describe your issue or question:");

        try {
            startActivity(Intent.createChooser(intent, "Send email"));
        } catch (Exception e) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }

    private void reportIssue() {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:issues@jpgrabandgo.com"));
        intent.putExtra(Intent.EXTRA_SUBJECT, "Bug Report - JP Grab & Go");
        intent.putExtra(Intent.EXTRA_TEXT, "Please describe the issue:\n\nDevice: " +
                android.os.Build.MODEL + "\nAndroid Version: " + android.os.Build.VERSION.RELEASE);

        try {
            startActivity(Intent.createChooser(intent, "Report issue"));
        } catch (Exception e) {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show();
        }
    }

    // About Functions
    private void showAppVersion() {
        try {
            String versionName = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            int versionCode = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("App Version")
                    .setMessage("JP Grab & Go v" + versionName + " (Build " + versionCode + ")")
                    .setPositiveButton("OK", null);
            builder.create().show();
        } catch (Exception e) {
            Toast.makeText(this, "Unable to get version info", Toast.LENGTH_SHORT).show();
        }
    }

    private void openTermsOfService() {
        Toast.makeText(this, "Opening Terms of Service...", Toast.LENGTH_SHORT).show();
        // TODO: Open terms of service web page
        // Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://jpgrabandgo.com/terms"));
        // startActivity(intent);
    }

    private void openPrivacyPolicy() {
        Toast.makeText(this, "Opening Privacy Policy...", Toast.LENGTH_SHORT).show();
        // TODO: Open privacy policy web page
        // Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://jpgrabandgo.com/privacy"));
        // startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}