package com.example.jpgrabandgofooddeliveryapp.ui.student;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.example.jpgrabandgofooddeliveryapp.MainActivity;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ProfileFragment extends Fragment {

    private ImageView profileImageView;
    private FrameLayout profileImageContainer;
    private TextView nameTextView;
    private TextView emailTextView;
    private TextView studentIdTextView;
    private Button logoutButton;

    // Function cards
    private CardView editProfileCard;
    private CardView orderHistoryCard;
    private CardView favoritesCard;
    private CardView settingsCard;
    private CardView helpCard;
    private CardView aboutCard;
    
    // School location
    private CardView schoolLocationCard;
    private ImageView schoolMapImageView;
    
    // St. John Paul II College of Davao coordinates (Ecoland Dr, Davao City)
    private static final double SCHOOL_LATITUDE = 7.0531687;
    private static final double SCHOOL_LONGITUDE = 125.5989566;
    private static final String GEOAPIFY_API_KEY = "1bf2fa4062e94eb4bdb8565fcd77fdd2";

    // Image picker launchers
    private ActivityResultLauncher<Intent> galleryLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;
    private ActivityResultLauncher<String> permissionLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize gallery launcher
        galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        processAndSaveImage(imageUri);
                    }
                }
            }
        );

        // Initialize camera launcher
        cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Bitmap photo = (Bitmap) result.getData().getExtras().get("data");
                    if (photo != null) {
                        saveImageAsBase64(photo);
                    }
                }
            }
        );

        // Initialize permission launcher
        permissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    openCamera();
                } else {
                    Toast.makeText(getContext(), "Camera permission required", Toast.LENGTH_SHORT).show();
                }
            }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        profileImageView = view.findViewById(R.id.profileImageView);
        profileImageContainer = view.findViewById(R.id.profileImageContainer);
        nameTextView = view.findViewById(R.id.nameTextView);
        emailTextView = view.findViewById(R.id.emailTextView);
        studentIdTextView = view.findViewById(R.id.studentIdTextView);
        logoutButton = view.findViewById(R.id.logoutButton);

        // Initialize function cards
        editProfileCard = view.findViewById(R.id.editProfileCard);
        orderHistoryCard = view.findViewById(R.id.orderHistoryCard);
        favoritesCard = view.findViewById(R.id.favoritesCard);
        settingsCard = view.findViewById(R.id.settingsCard);
        helpCard = view.findViewById(R.id.helpCard);
        aboutCard = view.findViewById(R.id.aboutCard);
        
        // Initialize school location views
        schoolLocationCard = view.findViewById(R.id.schoolLocationCard);
        schoolMapImageView = view.findViewById(R.id.schoolMapImageView);

        loadUserProfile();
        setupFunctionListeners();
        setupProfileImageClick();
        setupSchoolLocation();

        logoutButton.setOnClickListener(v -> logout());

        return view;
    }

    private void setupProfileImageClick() {
        profileImageContainer.setOnClickListener(v -> showImagePickerDialog());
    }

    private void showImagePickerDialog() {
        String[] options = {"Take Photo", "Choose from Gallery", "Cancel"};
        
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Change Profile Picture");
        builder.setItems(options, (dialog, which) -> {
            switch (which) {
                case 0: // Take Photo
                    checkCameraPermissionAndOpen();
                    break;
                case 1: // Choose from Gallery
                    openGallery();
                    break;
                case 2: // Cancel
                    dialog.dismiss();
                    break;
            }
        });
        builder.show();
    }

    private void checkCameraPermissionAndOpen() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA) 
                == PackageManager.PERMISSION_GRANTED) {
            openCamera();
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(cameraIntent);
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryIntent.setType("image/*");
        galleryLauncher.launch(galleryIntent);
    }

    private void processAndSaveImage(Uri imageUri) {
        try {
            InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (bitmap != null) {
                saveImageAsBase64(bitmap);
            }
            if (inputStream != null) {
                inputStream.close();
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Failed to process image", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveImageAsBase64(Bitmap bitmap) {
        try {
            // Resize image to reduce storage size (max 200x200 for profile)
            Bitmap resizedBitmap = resizeBitmap(bitmap, 200, 200);
            
            // Convert to Base64
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream);
            byte[] byteArray = byteArrayOutputStream.toByteArray();
            String base64Image = Base64.encodeToString(byteArray, Base64.DEFAULT);

            // Save to Firestore
            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
            if (user != null) {
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                db.collection("students").document(user.getUid())
                    .update("profileImage", base64Image)
                    .addOnSuccessListener(aVoid -> {
                        // Update UI
                        profileImageView.setImageBitmap(resizedBitmap);
                        Toast.makeText(getContext(), "Profile picture updated!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        // If document doesn't exist, create it with the image
                        db.collection("students").document(user.getUid())
                            .set(java.util.Collections.singletonMap("profileImage", base64Image), 
                                 com.google.firebase.firestore.SetOptions.merge())
                            .addOnSuccessListener(aVoid -> {
                                profileImageView.setImageBitmap(resizedBitmap);
                                Toast.makeText(getContext(), "Profile picture updated!", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e2 -> {
                                Toast.makeText(getContext(), "Failed to save image", Toast.LENGTH_SHORT).show();
                            });
                    });
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Failed to save image", Toast.LENGTH_SHORT).show();
        }
    }

    private Bitmap resizeBitmap(Bitmap bitmap, int maxWidth, int maxHeight) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        
        float ratio = Math.min((float) maxWidth / width, (float) maxHeight / height);
        
        int newWidth = Math.round(width * ratio);
        int newHeight = Math.round(height * ratio);
        
        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true);
    }

    private void loadProfileImage(String base64Image) {
        try {
            byte[] decodedBytes = Base64.decode(base64Image, Base64.DEFAULT);
            Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
            if (bitmap != null) {
                profileImageView.setImageBitmap(bitmap);
            }
        } catch (Exception e) {
            // Keep default image on error
        }
    }

    private void setupFunctionListeners() {
        editProfileCard.setOnClickListener(v -> openEditProfile());
        orderHistoryCard.setOnClickListener(v -> openOrderHistory());
        favoritesCard.setOnClickListener(v -> openFavorites());
        settingsCard.setOnClickListener(v -> openSettings());
        helpCard.setOnClickListener(v -> openHelp());
        aboutCard.setOnClickListener(v -> openAbout());
    }

    private void openEditProfile() {
        try {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), EditProfileActivity.class);
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open edit profile", Toast.LENGTH_SHORT).show();
        }
    }

    private void openOrderHistory() {
        try {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), MyOrdersActivity.class);
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open order history", Toast.LENGTH_SHORT).show();
        }
    }

    private void openFavorites() {
        try {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), FavoriteStoresActivity.class);
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open favorites", Toast.LENGTH_SHORT).show();
        }
    }

    private void openSettings() {
        try {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), SettingsActivity.class);
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open settings", Toast.LENGTH_SHORT).show();
        }
    }

    private void openHelp() {
        try {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), HelpActivity.class);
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

            // Set feature texts
            View dialogView = dialog.findViewById(android.R.id.content);
            
            // Feature 1
            View feature1 = dialog.findViewById(R.id.feature1);
            if (feature1 != null) {
                ((TextView) feature1.findViewById(R.id.featureText)).setText("Browse cafeteria stores easily");
            }
            
            // Feature 2
            View feature2 = dialog.findViewById(R.id.feature2);
            if (feature2 != null) {
                ((TextView) feature2.findViewById(R.id.featureText)).setText("Order food delivered to your classroom");
            }
            
            // Feature 3
            View feature3 = dialog.findViewById(R.id.feature3);
            if (feature3 != null) {
                ((TextView) feature3.findViewById(R.id.featureText)).setText("Track your orders in real-time");
            }
            
            // Feature 4
            View feature4 = dialog.findViewById(R.id.feature4);
            if (feature4 != null) {
                ((TextView) feature4.findViewById(R.id.featureText)).setText("Cash on delivery payment");
            }

            // Close button
            dialog.findViewById(R.id.closeButton).setOnClickListener(v -> dialog.dismiss());

            dialog.show();
        } catch (Exception e) {
            // Fallback to simple dialog
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("JP Grab & Go")
                    .setMessage("Food Delivery App\nVersion 1.0.0\n\nSt. John Paul II College of Davao\n\n© 2025 All Rights Reserved")
                    .setPositiveButton("OK", null);
            builder.create().show();
        }
    }

    private void loadUserProfile() {
        try {
            FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
            if (firebaseUser != null) {
                String userId = firebaseUser.getUid();
                String email = firebaseUser.getEmail();
                String displayName = firebaseUser.getDisplayName();

                // Set email
                if (email != null && !email.isEmpty()) {
                    emailTextView.setText(email);
                } else {
                    emailTextView.setText("No email available");
                }

                // Fetch additional user data from Firestore
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                db.collection("students").document(userId)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            // Get name from Firestore, fallback to Firebase Auth display name
                            String name = documentSnapshot.getString("name");
                            if (name == null || name.isEmpty()) {
                                name = displayName != null ? displayName : "Student";
                            }
                            nameTextView.setText(name);

                            // Generate readable student ID (Year + User ID hash for uniqueness)
                            String studentId = "2025" + String.valueOf(Math.abs(userId.hashCode()) % 10000);
                            studentIdTextView.setText("Student ID: " + studentId);

                            // Load profile image if exists
                            String profileImage = documentSnapshot.getString("profileImage");
                            if (profileImage != null && !profileImage.isEmpty()) {
                                loadProfileImage(profileImage);
                            }
                        } else {
                            // Fallback if document doesn't exist
                            String name = displayName != null ? displayName : "Student";
                            nameTextView.setText(name);
                            String studentId = "2025" + String.valueOf(Math.abs(userId.hashCode()) % 10000);
                            studentIdTextView.setText("Student ID: " + studentId);
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Handle Firestore error
                        String name = displayName != null ? displayName : "Student";
                        nameTextView.setText(name);
                        String studentId = "2025" + String.valueOf(Math.abs(userId.hashCode()) % 10000);
                        studentIdTextView.setText("Student ID: " + studentId);
                    });
            } else {
                emailTextView.setText("Not logged in");
                nameTextView.setText("Unknown User");
                studentIdTextView.setText("Student ID: Unknown");
            }
        } catch (Exception e) {
            // Handle any exceptions gracefully
            emailTextView.setText("Error loading profile");
            nameTextView.setText("Unknown User");
            studentIdTextView.setText("Student ID: Unknown");
        }
    }

    private void logout() {
        if (getContext() == null) return;
        
        new android.app.AlertDialog.Builder(getContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes, Logout", (dialog, which) -> {
                try {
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
    
    private void setupSchoolLocation() {
        // Load map image using Geoapify Static Maps API
        loadSchoolMapImage();
        
        // Make the card clickable to open interactive map activity
        if (schoolLocationCard != null) {
            schoolLocationCard.setOnClickListener(v -> openSchoolMapActivity());
        }
    }
    
    private void openSchoolMapActivity() {
        try {
            if (getActivity() != null) {
                Intent intent = new Intent(getActivity(), SchoolMapActivity.class);
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(getContext(), "Unable to open map", Toast.LENGTH_SHORT).show();
        }
    }
    
    private void loadSchoolMapImage() {
        if (schoolMapImageView == null || getContext() == null) return;
        
        // Geoapify Static Maps API URL
        // Creates a 600x400 map centered on St. John Paul II College of Davao with a marker
        String mapUrl = String.format(
            "https://maps.geoapify.com/v1/staticmap?style=osm-bright&width=600&height=400" +
            "&center=lonlat:%f,%f&zoom=16" +
            "&marker=lonlat:%f,%f;color:%%23ff0000;size:large" +
            "&apiKey=%s",
            SCHOOL_LONGITUDE, SCHOOL_LATITUDE,
            SCHOOL_LONGITUDE, SCHOOL_LATITUDE,
            GEOAPIFY_API_KEY
        );
        
        // Load map image with Glide
        Glide.with(this)
            .load(mapUrl)
            .placeholder(android.R.color.darker_gray)
            .error(android.R.color.darker_gray)
            .centerCrop()
            .into(schoolMapImageView);
    }
}