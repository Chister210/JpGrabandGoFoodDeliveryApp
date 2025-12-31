package com.example.jpgrabandgofooddeliveryapp.auth.student;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.jpgrabandgofooddeliveryapp.R;
import com.example.jpgrabandgofooddeliveryapp.MainActivity;
import com.example.jpgrabandgofooddeliveryapp.auth.student.StudentLoginActivity;
import com.example.jpgrabandgofooddeliveryapp.common.SuccessDialog;
import com.example.jpgrabandgofooddeliveryapp.common.UnsuccessDialog;
import com.example.jpgrabandgofooddeliveryapp.data.User;
import com.example.jpgrabandgofooddeliveryapp.services.FirebaseService;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class StudentRegisterActivity extends AppCompatActivity {
    private EditText nameEditText, emailEditText, passwordEditText, phoneEditText, studentIdEditText, confirmPasswordEditText;
    private Button registerButton;
    private ProgressBar progressBar;
    private TextView passwordStrengthTextView;
    private LinearLayout passwordStrengthContainer;
    private View strengthBar1, strengthBar2, strengthBar3, strengthBar4;
    private TextView req8Chars, reqUppercase, reqNumber, reqSpecial;
    private FirebaseAuth mAuth;
    private FirebaseService firebaseService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_register);

        mAuth = FirebaseAuth.getInstance();
        firebaseService = new FirebaseService(this);

        nameEditText = findViewById(R.id.nameEditText);
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        phoneEditText = findViewById(R.id.phoneEditText);
        studentIdEditText = findViewById(R.id.studentIdEditText);
        confirmPasswordEditText = findViewById(R.id.confirmPasswordEditText);
        registerButton = findViewById(R.id.registerButton);
        progressBar = findViewById(R.id.progressBar);
        
        // Password strength views
        passwordStrengthTextView = findViewById(R.id.passwordStrengthTextView);
        passwordStrengthContainer = findViewById(R.id.passwordStrengthContainer);
        strengthBar1 = findViewById(R.id.strengthBar1);
        strengthBar2 = findViewById(R.id.strengthBar2);
        strengthBar3 = findViewById(R.id.strengthBar3);
        strengthBar4 = findViewById(R.id.strengthBar4);
        
        // Password requirement indicators
        req8Chars = findViewById(R.id.req8Chars);
        reqUppercase = findViewById(R.id.reqUppercase);
        reqNumber = findViewById(R.id.reqNumber);
        reqSpecial = findViewById(R.id.reqSpecial);

        findViewById(R.id.backButton).setOnClickListener(v -> {
            startActivity(new Intent(this, StudentLoginActivity.class));
            finish();
        });
        
        // Login link
        TextView loginLink = findViewById(R.id.loginLink);
        if (loginLink != null) {
            loginLink.setOnClickListener(v -> {
                startActivity(new Intent(this, StudentLoginActivity.class));
                finish();
            });
        }

        passwordEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePasswordStrength(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        registerButton.setOnClickListener(v -> registerUser());
    }

    private void updatePasswordStrength(String password) {
        if (password.isEmpty()) {
            passwordStrengthContainer.setVisibility(View.GONE);
            resetRequirements();
            return;
        }
        
        passwordStrengthContainer.setVisibility(View.VISIBLE);
        
        // Check each requirement
        boolean has8Chars = password.length() >= 8;
        boolean hasUppercase = password.matches(".*[A-Z].*");
        boolean hasNumber = password.matches(".*[0-9].*");
        boolean hasSpecial = password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*");
        
        // Update requirement indicators
        updateRequirement(req8Chars, has8Chars);
        updateRequirement(reqUppercase, hasUppercase);
        updateRequirement(reqNumber, hasNumber);
        updateRequirement(reqSpecial, hasSpecial);
        
        // Calculate score
        int score = 0;
        if (has8Chars) score++;
        if (hasUppercase) score++;
        if (hasNumber) score++;
        if (hasSpecial) score++;
        
        // Update strength bars and label
        updateStrengthBars(score);
    }
    
    private void updateRequirement(TextView textView, boolean met) {
        if (met) {
            textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_requirement_checked, 0, 0, 0);
            textView.setTextColor(Color.parseColor("#22C55E"));
        } else {
            textView.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_requirement_unchecked, 0, 0, 0);
            textView.setTextColor(Color.parseColor("#94A3B8"));
        }
    }
    
    private void resetRequirements() {
        updateRequirement(req8Chars, false);
        updateRequirement(reqUppercase, false);
        updateRequirement(reqNumber, false);
        updateRequirement(reqSpecial, false);
    }
    
    private void updateStrengthBars(int score) {
        // Reset all bars
        strengthBar1.setBackgroundResource(R.drawable.strength_bar_inactive);
        strengthBar2.setBackgroundResource(R.drawable.strength_bar_inactive);
        strengthBar3.setBackgroundResource(R.drawable.strength_bar_inactive);
        strengthBar4.setBackgroundResource(R.drawable.strength_bar_inactive);
        
        String strengthText;
        int strengthColor;
        int barDrawable;
        
        if (score == 4) {
            strengthText = "Strong";
            strengthColor = Color.parseColor("#22C55E");
            barDrawable = R.drawable.strength_bar_strong;
            strengthBar1.setBackgroundResource(barDrawable);
            strengthBar2.setBackgroundResource(barDrawable);
            strengthBar3.setBackgroundResource(barDrawable);
            strengthBar4.setBackgroundResource(barDrawable);
        } else if (score == 3) {
            strengthText = "Good";
            strengthColor = Color.parseColor("#84CC16");
            barDrawable = R.drawable.strength_bar_strong;
            strengthBar1.setBackgroundResource(barDrawable);
            strengthBar2.setBackgroundResource(barDrawable);
            strengthBar3.setBackgroundResource(barDrawable);
        } else if (score == 2) {
            strengthText = "Fair";
            strengthColor = Color.parseColor("#F59E0B");
            barDrawable = R.drawable.strength_bar_fair;
            strengthBar1.setBackgroundResource(barDrawable);
            strengthBar2.setBackgroundResource(barDrawable);
        } else {
            strengthText = "Weak";
            strengthColor = Color.parseColor("#EF4444");
            barDrawable = R.drawable.strength_bar_weak;
            strengthBar1.setBackgroundResource(barDrawable);
        }
        
        passwordStrengthTextView.setText(strengthText);
        passwordStrengthTextView.setTextColor(strengthColor);
    }

    private void registerUser() {
        String name = nameEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String studentId = studentIdEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();
        String userType = "student";

        if (TextUtils.isEmpty(name)) {
            nameEditText.setError("Name is required");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            emailEditText.setError("Email is required");
            return;
        }
        if (TextUtils.isEmpty(studentId)) {
            studentIdEditText.setError("Student ID is required");
            return;
        }
        if (TextUtils.isEmpty(phone)) {
            phoneEditText.setError("Phone number is required");
            return;
        }
        if (TextUtils.isEmpty(password) || password.length() < 8) {
            passwordEditText.setError("Password must be at least 8 characters");
            return;
        }
        if (!password.matches(".*[A-Z].*")) {
            passwordEditText.setError("Password must contain at least one uppercase letter");
            return;
        }
        if (!password.matches(".*[0-9].*")) {
            passwordEditText.setError("Password must contain at least one number");
            return;
        }
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            passwordEditText.setError("Password must contain at least one special character");
            return;
        }
        if (!password.equals(confirmPassword)) {
            confirmPasswordEditText.setError("Passwords do not match");
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        registerButton.setEnabled(false);

        // Store user data temporarily for after verification
        final String finalName = name;
        final String finalEmail = email;
        final String finalStudentId = studentId;
        final String finalUserType = userType;

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser != null) {
                            // Send email verification
                            firebaseUser.sendEmailVerification()
                                    .addOnCompleteListener(verifyTask -> {
                                        progressBar.setVisibility(View.GONE);
                                        registerButton.setEnabled(true);
                                        
                                        if (verifyTask.isSuccessful()) {
                                            // Show verification dialog
                                            showEmailVerificationDialog(firebaseUser, finalName, finalEmail, finalStudentId, finalUserType);
                                        } else {
                                            UnsuccessDialog.show(this, "Failed to send verification email: " + verifyTask.getException().getMessage());
                                        }
                                    });
                        }
                    } else {
                        progressBar.setVisibility(View.GONE);
                        registerButton.setEnabled(true);
                        UnsuccessDialog.show(this, "Registration failed: " + task.getException().getMessage());
                    }
                });
    }
    
    private void showEmailVerificationDialog(FirebaseUser firebaseUser, String name, String email, String studentId, String userType) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.RoundedAlertDialog);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_email_verification, null);
        builder.setView(dialogView);
        builder.setCancelable(false);
        
        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        
        TextView emailText = dialogView.findViewById(R.id.emailText);
        TextView timerText = dialogView.findViewById(R.id.timerText);
        Button verifyButton = dialogView.findViewById(R.id.verifyButton);
        Button resendButton = dialogView.findViewById(R.id.resendButton);
        Button cancelButton = dialogView.findViewById(R.id.cancelButton);
        ProgressBar verifyProgress = dialogView.findViewById(R.id.verifyProgress);
        
        emailText.setText(email);
        
        // Countdown timer for resend button
        final long[] resendCooldown = {60000}; // 60 seconds
        CountDownTimer resendTimer = new CountDownTimer(resendCooldown[0], 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                resendButton.setEnabled(false);
                resendButton.setText("Resend (" + (millisUntilFinished / 1000) + "s)");
            }
            
            @Override
            public void onFinish() {
                resendButton.setEnabled(true);
                resendButton.setText("Resend Email");
            }
        };
        resendTimer.start();
        
        // Verify button - check if email is verified
        verifyButton.setOnClickListener(v -> {
            verifyProgress.setVisibility(View.VISIBLE);
            verifyButton.setEnabled(false);
            
            // Reload user to check verification status
            firebaseUser.reload().addOnCompleteListener(reloadTask -> {
                verifyProgress.setVisibility(View.GONE);
                verifyButton.setEnabled(true);
                
                if (reloadTask.isSuccessful()) {
                    if (firebaseUser.isEmailVerified()) {
                        // Email verified! Save user data
                        resendTimer.cancel();
                        dialog.dismiss();
                        saveUserDataAfterVerification(firebaseUser.getUid(), name, email, studentId, userType);
                    } else {
                        Toast.makeText(this, "Email not verified yet. Please check your inbox and click the verification link.", Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(this, "Failed to check verification status. Please try again.", Toast.LENGTH_SHORT).show();
                }
            });
        });
        
        // Resend button
        resendButton.setOnClickListener(v -> {
            resendButton.setEnabled(false);
            firebaseUser.sendEmailVerification()
                    .addOnCompleteListener(resendTask -> {
                        if (resendTask.isSuccessful()) {
                            Toast.makeText(this, "Verification email sent!", Toast.LENGTH_SHORT).show();
                            // Restart timer
                            new CountDownTimer(60000, 1000) {
                                @Override
                                public void onTick(long millisUntilFinished) {
                                    resendButton.setText("Resend (" + (millisUntilFinished / 1000) + "s)");
                                }
                                
                                @Override
                                public void onFinish() {
                                    resendButton.setEnabled(true);
                                    resendButton.setText("Resend Email");
                                }
                            }.start();
                        } else {
                            resendButton.setEnabled(true);
                            Toast.makeText(this, "Failed to resend email", Toast.LENGTH_SHORT).show();
                        }
                    });
        });
        
        // Cancel button - delete unverified account
        cancelButton.setOnClickListener(v -> {
            resendTimer.cancel();
            // Delete the unverified user
            firebaseUser.delete().addOnCompleteListener(deleteTask -> {
                dialog.dismiss();
                Toast.makeText(this, "Registration cancelled", Toast.LENGTH_SHORT).show();
            });
        });
        
        dialog.show();
    }
    
    private void saveUserDataAfterVerification(String userId, String name, String email, String studentId, String userType) {
        progressBar.setVisibility(View.VISIBLE);
        
        User user = new User(userId, email, name, userType, studentId);
        firebaseService.saveUser(user, saveTask -> {
            progressBar.setVisibility(View.GONE);
            if (saveTask.isSuccessful()) {
                // Sign out so user has to login with verified account
                mAuth.signOut();
                showRegistrationSuccess();
            } else {
                UnsuccessDialog.show(this, "Failed to save user data");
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

    private void redirectToLogin() {
        Intent intent = new Intent(this, StudentLoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showRegistrationSuccess() {
        SuccessDialog.show(this, "Email Verified! Your account has been created successfully. Please login with your credentials.", this::redirectToLogin);
    }
}

