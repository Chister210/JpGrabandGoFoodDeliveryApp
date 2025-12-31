package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.jpgrabandgofooddeliveryapp.R;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * Interactive Map Activity for St. John Paul II College of Davao
 * Features:
 * - Pan/Navigate with finger gestures
 * - Pinch to zoom in/out
 * - Marker on SJPIICD location
 * - Open in Google Maps option
 */
public class SchoolMapActivity extends AppCompatActivity {

    // St. John Paul II College of Davao coordinates
    // Located at Ecoland Dr, Davao City
    private static final double SCHOOL_LATITUDE = 7.0531687;
    private static final double SCHOOL_LONGITUDE = 125.5989566;
    private static final String SCHOOL_NAME = "St. John Paul II College of Davao";
    private static final String SCHOOL_ADDRESS = "Ecoland Dr, Davao City, Philippines";

    private WebView mapWebView;
    private ProgressBar loadingProgress;
    private FloatingActionButton zoomInFab;
    private FloatingActionButton zoomOutFab;
    private FloatingActionButton myLocationFab;
    private MaterialButton openGoogleMapsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_school_map);

        initViews();
        setupToolbar();
        setupWebView();
        setupButtons();
        loadMap();
    }

    private void initViews() {
        mapWebView = findViewById(R.id.mapWebView);
        loadingProgress = findViewById(R.id.loadingProgress);
        zoomInFab = findViewById(R.id.zoomInFab);
        zoomOutFab = findViewById(R.id.zoomOutFab);
        myLocationFab = findViewById(R.id.myLocationFab);
        openGoogleMapsButton = findViewById(R.id.openGoogleMapsButton);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        WebSettings webSettings = mapWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setBuiltInZoomControls(false);
        webSettings.setDisplayZoomControls(false);
        webSettings.setSupportZoom(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);

        mapWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                loadingProgress.setVisibility(View.GONE);
            }
        });

        mapWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    loadingProgress.setVisibility(View.VISIBLE);
                } else {
                    loadingProgress.setVisibility(View.GONE);
                }
            }
        });
    }

    private void setupButtons() {
        // Zoom In
        zoomInFab.setOnClickListener(v -> {
            mapWebView.evaluateJavascript("map.zoomIn();", null);
        });

        // Zoom Out
        zoomOutFab.setOnClickListener(v -> {
            mapWebView.evaluateJavascript("map.zoomOut();", null);
        });

        // Center on school location
        myLocationFab.setOnClickListener(v -> {
            String js = String.format("map.setView([%f, %f], 18);", SCHOOL_LATITUDE, SCHOOL_LONGITUDE);
            mapWebView.evaluateJavascript(js, null);
            Toast.makeText(this, "Centered on " + SCHOOL_NAME, Toast.LENGTH_SHORT).show();
        });

        // Open in Google Maps
        openGoogleMapsButton.setOnClickListener(v -> openInGoogleMaps());
    }

    private void loadMap() {
        // Create HTML with Leaflet.js for interactive map
        String html = generateMapHtml();
        mapWebView.loadDataWithBaseURL("https://unpkg.com/", html, "text/html", "UTF-8", null);
    }

    private String generateMapHtml() {
        return "<!DOCTYPE html>\n" +
                "<html>\n" +
                "<head>\n" +
                "    <meta charset='utf-8' />\n" +
                "    <meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no' />\n" +
                "    <title>School Map</title>\n" +
                "    <link rel='stylesheet' href='https://unpkg.com/leaflet@1.9.4/dist/leaflet.css' />\n" +
                "    <script src='https://unpkg.com/leaflet@1.9.4/dist/leaflet.js'></script>\n" +
                "    <style>\n" +
                "        * { margin: 0; padding: 0; box-sizing: border-box; }\n" +
                "        html, body { height: 100%; width: 100%; }\n" +
                "        #map { height: 100%; width: 100%; }\n" +
                "        .custom-popup .leaflet-popup-content-wrapper {\n" +
                "            background: #1E40AF;\n" +
                "            color: #fff;\n" +
                "            border-radius: 12px;\n" +
                "            padding: 0;\n" +
                "        }\n" +
                "        .custom-popup .leaflet-popup-content {\n" +
                "            margin: 12px 16px;\n" +
                "            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;\n" +
                "        }\n" +
                "        .custom-popup .leaflet-popup-tip {\n" +
                "            background: #1E40AF;\n" +
                "        }\n" +
                "        .popup-title {\n" +
                "            font-weight: bold;\n" +
                "            font-size: 14px;\n" +
                "            margin-bottom: 4px;\n" +
                "        }\n" +
                "        .popup-address {\n" +
                "            font-size: 12px;\n" +
                "            opacity: 0.9;\n" +
                "        }\n" +
                "        .school-icon {\n" +
                "            background: #1E40AF;\n" +
                "            border: 3px solid #fff;\n" +
                "            border-radius: 50%;\n" +
                "            box-shadow: 0 2px 8px rgba(0,0,0,0.3);\n" +
                "        }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div id='map'></div>\n" +
                "    <script>\n" +
                "        // Initialize map centered on St. John Paul II College of Davao\n" +
                "        var map = L.map('map', {\n" +
                "            center: [" + SCHOOL_LATITUDE + ", " + SCHOOL_LONGITUDE + "],\n" +
                "            zoom: 17,\n" +
                "            zoomControl: false,\n" +
                "            attributionControl: true\n" +
                "        });\n" +
                "\n" +
                "        // Add OpenStreetMap tiles\n" +
                "        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {\n" +
                "            maxZoom: 19,\n" +
                "            attribution: '© OpenStreetMap'\n" +
                "        }).addTo(map);\n" +
                "\n" +
                "        // Custom school icon\n" +
                "        var schoolIcon = L.divIcon({\n" +
                "            className: 'custom-marker',\n" +
                "            html: '<div style=\"background: #1E40AF; width: 40px; height: 40px; border-radius: 50%; border: 4px solid #fff; box-shadow: 0 3px 10px rgba(0,0,0,0.4); display: flex; align-items: center; justify-content: center;\">' +\n" +
                "                  '<span style=\"font-size: 20px;\">🎓</span></div>',\n" +
                "            iconSize: [40, 40],\n" +
                "            iconAnchor: [20, 20],\n" +
                "            popupAnchor: [0, -25]\n" +
                "        });\n" +
                "\n" +
                "        // Add marker for St. John Paul II College of Davao\n" +
                "        var marker = L.marker([" + SCHOOL_LATITUDE + ", " + SCHOOL_LONGITUDE + "], {\n" +
                "            icon: schoolIcon\n" +
                "        }).addTo(map);\n" +
                "\n" +
                "        // Bind popup to marker\n" +
                "        marker.bindPopup(\n" +
                "            '<div class=\"popup-title\">🏫 " + SCHOOL_NAME + "</div>' +\n" +
                "            '<div class=\"popup-address\">📍 " + SCHOOL_ADDRESS + "</div>',\n" +
                "            { className: 'custom-popup', maxWidth: 280 }\n" +
                "        ).openPopup();\n" +
                "\n" +
                "        // Add pulsing effect to marker location\n" +
                "        var pulsingIcon = L.divIcon({\n" +
                "            className: 'pulsing-marker',\n" +
                "            html: '<div style=\"width: 60px; height: 60px; position: relative;\">' +\n" +
                "                  '<div style=\"position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%); width: 60px; height: 60px; background: rgba(30, 64, 175, 0.3); border-radius: 50%; animation: pulse 2s infinite;\"></div>' +\n" +
                "                  '</div>' +\n" +
                "                  '<style>@keyframes pulse { 0% { transform: translate(-50%, -50%) scale(0.5); opacity: 1; } 100% { transform: translate(-50%, -50%) scale(1.5); opacity: 0; } }</style>',\n" +
                "            iconSize: [60, 60],\n" +
                "            iconAnchor: [30, 30]\n" +
                "        });\n" +
                "        L.marker([" + SCHOOL_LATITUDE + ", " + SCHOOL_LONGITUDE + "], { icon: pulsingIcon, interactive: false }).addTo(map);\n" +
                "\n" +
                "        // Scale control\n" +
                "        L.control.scale({ position: 'bottomleft' }).addTo(map);\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";
    }

    private void openInGoogleMaps() {
        try {
            // Try to open in Google Maps app
            Uri gmmIntentUri = Uri.parse(String.format(
                    "geo:%f,%f?q=%f,%f(%s)",
                    SCHOOL_LATITUDE, SCHOOL_LONGITUDE,
                    SCHOOL_LATITUDE, SCHOOL_LONGITUDE,
                    Uri.encode(SCHOOL_NAME)
            ));
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");

            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                startActivity(mapIntent);
            } else {
                // Fallback to browser
                String url = String.format(
                        "https://www.google.com/maps/search/?api=1&query=%f,%f",
                        SCHOOL_LATITUDE, SCHOOL_LONGITUDE
                );
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(browserIntent);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Unable to open maps", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (mapWebView.canGoBack()) {
            mapWebView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (mapWebView != null) {
            mapWebView.destroy();
        }
        super.onDestroy();
    }
}
