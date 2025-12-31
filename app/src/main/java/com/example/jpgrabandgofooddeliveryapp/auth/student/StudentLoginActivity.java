package com.example.jpgrabandgofooddeliveryapp.auth.student;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.MainActivity;
import com.example.jpgrabandgofooddeliveryapp.common.SuccessDialog;
import com.example.jpgrabandgofooddeliveryapp.common.UnsuccessDialog;
import com.example.jpgrabandgofooddeliveryapp.data.User;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.example.jpgrabandgofooddeliveryapp.ui.student.StudentOnboardingActivity;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.DocumentSnapshot;

public class StudentLoginActivity extends AppCompatActivity {
    private EditText emailEditText, passwordEditText;
    private MaterialButton loginButton;
    private TextView registerButton, forgotPasswordTextView;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private FirebaseService firebaseService;
    private GoogleSignInClient mGoogleSignInClient;
    private ActivityResultLauncher<Intent> googleSignInLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_login);

        mAuth = FirebaseAuth.getInstance();
        firebaseService = new FirebaseService(this);

        // Configure Google Sign-In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);

        // Register for activity result
        googleSignInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        handleGoogleSignInResult(data);
                    }
                });

        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        registerButton = findViewById(R.id.registerButton);
        forgotPasswordTextView = findViewById(R.id.forgotPasswordTextView);
        progressBar = findViewById(R.id.progressBar);

        findViewById(R.id.backButton).setOnClickListener(v -> {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });

        findViewById(R.id.googleSignInButton).setOnClickListener(v -> signInWithGoogle());

        loginButton.setOnClickListener(v -> loginUser());
        registerButton.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentRegisterActivity.class));
        });

        // Handle forgot password click
        forgotPasswordTextView.setOnClickListener(v -> {
            // TODO: Implement forgot password functionality
            UnsuccessDialog.show(this, "Forgot password feature coming soon");
        });
    }

    private void signInWithGoogle() {
        Intent signInIntent = mGoogleSignInClient.getSignInIntent();
        googleSignInLauncher.launch(signInIntent);
    }

    private void handleGoogleSignInResult(Intent data) {
        try {
            GoogleSignInAccount account = GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException.class);
            firebaseAuthWithGoogle(account.getIdToken());
        } catch (ApiException e) {
            UnsuccessDialog.show(this, "Google sign-in failed: " + e.getMessage());
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        progressBar.setVisibility(View.VISIBLE);
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    progressBar.setVisibility(View.GONE);
                    if (task.isSuccessful()) {
                        String userId = mAuth.getCurrentUser().getUid();
                        String email = mAuth.getCurrentUser().getEmail();
                        String name = mAuth.getCurrentUser().getDisplayName();
                        String userType = "student";
                        // Check if user exists in Firestore, if not create
                        firebaseService.getUserFromStudents(userId, getUserTask -> {
                            if (getUserTask.isSuccessful() && getUserTask.getResult() != null) {
                                DocumentSnapshot doc = getUserTask.getResult();
                                if (doc.exists()) {
                                    String existingUserType = doc.getString("userType");
                                    if ("student".equals(existingUserType)) {
                                        saveUserSession(userId, userType);
                                        showLoginSuccess();
                                    } else {
                                        UnsuccessDialog.show(this, "This account is not for students");
                                        mAuth.signOut();
                                    }
                                } else {
                                    // Create user
                                    User user = new User(userId, email, name, userType, "");
                                    firebaseService.saveUser(user, saveTask -> {
                                        if (saveTask.isSuccessful()) {
                                            saveUserSession(userId, userType);
                                            showLoginSuccess();
                                        } else {
                                            UnsuccessDialog.show(this, "Failed to save user data");
                                        }
                                    });
                                }
                            } else {
                                UnsuccessDialog.show(this, "Failed to check user data");
                            }
                        });
                    } else {
                        UnsuccessDialog.show(this, "Authentication failed: " + task.getException().getMessage());
                    }
                });
    }

    private void loginUser() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordEditText.setError("Password is required");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        loginButton.setEnabled(false);

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    progressBar.setVisibility(View.GONE);
                    loginButton.setEnabled(true);
                    if (task.isSuccessful()) {
                        String userId = mAuth.getCurrentUser().getUid();
                        firebaseService.getUserFromStudents(userId, getUserTask -> {
                            if (getUserTask.isSuccessful() && getUserTask.getResult() != null) {
                                DocumentSnapshot doc = getUserTask.getResult();
                                if (doc.exists()) {
                                    String userType = doc.getString("userType");
                                    if ("student".equals(userType)) {
                                        saveUserSession(userId, userType);
                                        showLoginSuccess();
                                    } else {
                                        UnsuccessDialog.show(this, "This account is not for students");
                                        mAuth.signOut();
                                    }
                                } else {
                                    UnsuccessDialog.show(this, "User data not found");
                                }
                            }
                        });
                    } else {
                        UnsuccessDialog.show(this, "Login failed: " + task.getException().getMessage());
                    }
                });
    }

    private void saveUserSession(String userId, String userType) {
        SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("userId", userId);
        editor.putString("userType", userType);
        editor.apply();
    }

    private void redirectToUserHome() {
        Intent intent;
        // Check if onboarding is complete
        if (StudentOnboardingActivity.isOnboardingComplete(this)) {
            intent = new Intent(this, com.example.jpgrabandgofooddeliveryapp.ui.student.StudentMainActivity.class);
        } else {
            intent = new Intent(this, StudentOnboardingActivity.class);
        }
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showLoginSuccess() {
        SuccessDialog.show(this, "Login Successful!", this::redirectToUserHome);
    }
}

