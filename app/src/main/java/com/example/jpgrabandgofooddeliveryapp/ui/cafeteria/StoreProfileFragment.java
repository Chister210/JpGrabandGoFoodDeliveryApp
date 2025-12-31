package com.example.jpgrabandgofooddeliveryapp.ui.cafeteria;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.jpgrabandgofooddeliveryapp.MainActivity;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class StoreProfileFragment extends Fragment {

    private TextView storeNameText;
    private TextView storeIdText;
    private TextView totalOrdersValue;
    private TextView totalEarningsValue;
    private MaterialButton logoutButton;

    // Function cards
    private MaterialCardView editProfileCard;
    private MaterialCardView orderHistoryCard;
    private MaterialCardView menuManagementCard;
    private MaterialCardView settingsCard;
    private MaterialCardView helpCard;
    private MaterialCardView aboutCard;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_store_profile, container, false);

        storeNameText = view.findViewById(R.id.storeNameText);
        storeIdText = view.findViewById(R.id.storeIdText);
        totalOrdersValue = view.findViewById(R.id.totalOrdersValue);
        totalEarningsValue = view.findViewById(R.id.totalEarningsValue);
        logoutButton = view.findViewById(R.id.logoutButton);

        // Initialize function cards
        editProfileCard = view.findViewById(R.id.editProfileCard);
        orderHistoryCard = view.findViewById(R.id.orderHistoryCard);
        menuManagementCard = view.findViewById(R.id.menuManagementCard);
        settingsCard = view.findViewById(R.id.settingsCard);
        helpCard = view.findViewById(R.id.helpCard);
        aboutCard = view.findViewById(R.id.aboutCard);

        loadStoreProfile();
        loadStoreStats();
        setupFunctionListeners();

        logoutButton.setOnClickListener(v -> logout());

        return view;
    }

    private void setupFunctionListeners() {
        editProfileCard.setOnClickListener(v -> openEditProfile());
        orderHistoryCard.setOnClickListener(v -> openOrderHistory());
        menuManagementCard.setOnClickListener(v -> openMenuManagement());
        settingsCard.setOnClickListener(v -> openSettings());
        helpCard.setOnClickListener(v -> openHelp());
        aboutCard.setOnClickListener(v -> openAbout());
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Refresh stats when returning to this fragment
        loadStoreStats();
    }
    
    private void loadStoreStats() {
        // Get storeId from SharedPreferences
        SharedPreferences prefs = requireActivity().getSharedPreferences("store_session", requireActivity().MODE_PRIVATE);
        int storeId = prefs.getInt("storeId", -1);
        
        if (storeId == -1) return;
        
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        
        // Get completed orders count and total earnings using storeId
        db.collection("orders")
            .whereEqualTo("storeId", String.valueOf(storeId))
            .whereEqualTo("status", "delivered")
            .get()
            .addOnSuccessListener(querySnapshot -> {
                int orderCount = querySnapshot.size();
                double totalEarnings = 0;
                
                for (var doc : querySnapshot.getDocuments()) {
                    Double amount = doc.getDouble("totalAmount");
                    if (amount != null) {
                        totalEarnings += amount;
                    }
                }
                
                totalOrdersValue.setText(String.valueOf(orderCount));
                totalEarningsValue.setText(String.format("₱%.2f", totalEarnings));
            })
            .addOnFailureListener(e -> {
                totalOrdersValue.setText("0");
                totalEarningsValue.setText("₱0.00");
            });
    }

    private void openEditProfile() {
        try {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), EditStoreProfileActivity.class);
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open edit store profile", Toast.LENGTH_SHORT).show();
        }
    }

    private void openOrderHistory() {
        try {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), OrderManagementActivity.class);
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open order history", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void openMenuManagement() {
        try {
            if (getActivity() != null) {
                // Navigate to menu tab
                CafeteriaMainActivity activity = (CafeteriaMainActivity) getActivity();
                activity.navigateToMenu();
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open menu management", Toast.LENGTH_SHORT).show();
        }
    }

    private void openSettings() {
        try {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), StoreSettingsActivity.class);
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open settings", Toast.LENGTH_SHORT).show();
        }
    }

    private void openHelp() {
        try {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), StoreHelpActivity.class);
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open help & support", Toast.LENGTH_SHORT).show();
        }
    }

    private void openAbout() {
        try {
            // Create custom dialog
            android.app.Dialog dialog = new android.app.Dialog(requireContext());
            dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
            dialog.setContentView(R.layout.dialog_about);
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );

            // Set feature texts for store owner
            View feature1 = dialog.findViewById(R.id.feature1);
            if (feature1 != null) {
                ((android.widget.TextView) feature1.findViewById(R.id.featureText)).setText("Manage your store menu easily");
            }
            
            View feature2 = dialog.findViewById(R.id.feature2);
            if (feature2 != null) {
                ((android.widget.TextView) feature2.findViewById(R.id.featureText)).setText("Receive and track orders in real-time");
            }
            
            View feature3 = dialog.findViewById(R.id.feature3);
            if (feature3 != null) {
                ((android.widget.TextView) feature3.findViewById(R.id.featureText)).setText("View sales and analytics");
            }
            
            View feature4 = dialog.findViewById(R.id.feature4);
            if (feature4 != null) {
                ((android.widget.TextView) feature4.findViewById(R.id.featureText)).setText("Connect with campus students");
            }

            // Close button
            dialog.findViewById(R.id.closeButton).setOnClickListener(v -> dialog.dismiss());

            dialog.show();
        } catch (Exception e) {
            // Fallback to simple dialog
            androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
            builder.setTitle("JP Grab & Go")
                    .setMessage("Store Owner Dashboard\nVersion 1.0.0\n\nSt. John Paul II College of Davao\n\n© 2025 All Rights Reserved")
                    .setPositiveButton("OK", null);
            builder.create().show();
        }
    }

    private void loadStoreProfile() {
        try {
            // Get store info from SharedPreferences (saved during login)
            SharedPreferences prefs = requireActivity().getSharedPreferences("store_session", requireActivity().MODE_PRIVATE);
            String storeName = prefs.getString("storeName", null);
            int storeId = prefs.getInt("storeId", -1);
            boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);

            if (isLoggedIn && storeName != null) {
                // Display store name from session
                storeNameText.setText(storeName);
                storeIdText.setText("Store ID: " + storeId);
            } else {
                // Fallback to Firebase Auth if available
                FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
                if (firebaseUser != null) {
                    String userId = firebaseUser.getUid();
                    
                    // Set default values first
                    storeNameText.setText("Store Owner");
                    storeIdText.setText("Store ID: Loading...");

                    // Fetch additional store data from Firestore
                    FirebaseFirestore db = FirebaseFirestore.getInstance();
                    db.collection("stores").document(userId)
                        .get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists()) {
                                String name = documentSnapshot.getString("storeName");
                                if (name != null && !name.isEmpty()) {
                                    storeNameText.setText(name);
                                }
                                String id = "2025" + String.valueOf(Math.abs(userId.hashCode()) % 10000);
                                storeIdText.setText("Store ID: " + id);
                            }
                        });
                } else {
                    storeNameText.setText("Store Owner");
                    storeIdText.setText("Store ID: Unknown");
                }
            }
        } catch (Exception e) {
            // Handle any exceptions gracefully
            storeNameText.setText("Store Owner");
            storeIdText.setText("Store ID: Unknown");
        }
    }

    private void logout() {
        if (getContext() == null) return;
        
        new android.app.AlertDialog.Builder(getContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout from your store account?")
            .setPositiveButton("Yes, Logout", (dialog, which) -> {
                try {
                    // Clear store session
                    SharedPreferences prefs = requireActivity().getSharedPreferences("store_session", requireActivity().MODE_PRIVATE);
                    prefs.edit().clear().apply();
                    
                    // Sign out from Firebase if used
                    FirebaseAuth.getInstance().signOut();
                    
                    Intent intent = new Intent(getActivity(), MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    if (getActivity() != null) {
                        getActivity().finish();
                    }
                } catch (Exception e) {
                    // Handle logout failure gracefully
                }
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}