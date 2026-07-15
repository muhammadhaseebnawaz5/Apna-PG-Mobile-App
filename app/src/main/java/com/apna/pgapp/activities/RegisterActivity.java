package com.apna.pgapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.apna.pgapp.R;
import com.apna.pgapp.models.User;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.GoogleAuthProvider;
import android.widget.ProgressBar;
import com.apna.pgapp.activities.owner.OwnerDashboardActivity;
import com.apna.pgapp.activities.tenant.TenantDashboardActivity;
import com.apna.pgapp.activities.AdminDashboardActivity;
import com.apna.pgapp.activities.RoleSelectionActivity;
import com.apna.pgapp.activities.owner.OwnerRegisterActivity;
import com.google.firebase.messaging.FirebaseMessaging;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";
    
    private EditText nameInput, emailInput, phoneInput, passwordInput;
    private RadioGroup roleGroup;
    private Button registerButton;
    private TextView loginLink;
    private ProgressBar progressBar;
    private GoogleSignInClient googleSignInClient;
    private static final int RC_SIGN_IN = 9001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        phoneInput = findViewById(R.id.phoneInput);
        passwordInput = findViewById(R.id.passwordInput);
        roleGroup = findViewById(R.id.roleGroup);
        registerButton = findViewById(R.id.registerButton);
        loginLink = findViewById(R.id.loginLink);

        registerButton.setOnClickListener(v -> registerUser());
        loginLink.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        // Password visibility toggle logic
        findViewById(R.id.passwordToggle).setOnClickListener(v -> {
            boolean isVisible = (passwordInput.getInputType() & android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) == android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD;
            if (isVisible) {
                passwordInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
                ((ImageView)v).setImageResource(R.drawable.ic_visibility_off);
            } else {
                passwordInput.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                ((ImageView)v).setImageResource(R.drawable.ic_visibility);
            }
            passwordInput.setSelection(passwordInput.getText().length());
        });
        
        // Google Sign-In initialization
        progressBar = findViewById(R.id.registerProgressBar);
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        findViewById(R.id.googleSignInButton).setOnClickListener(v -> signInWithGoogle());

// Log removed
    }

    private void signInWithGoogle() {
        Intent signInIntent = googleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_SIGN_IN);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                Toast.makeText(this, "Google sign in failed code: " + e.getStatusCode(), Toast.LENGTH_LONG).show();
// Log removed
            }
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        registerButton.setEnabled(false);
        progressBar.setVisibility(View.VISIBLE);

        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        FirebaseHelper.getAuth().signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        String userId = FirebaseHelper.getCurrentUserId();
                        checkUserRole(userId);
                    } else {
                        progressBar.setVisibility(View.GONE);
                        registerButton.setEnabled(true);
                        Toast.makeText(this, "Authentication Failed.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void checkUserRole(String userId) {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && doc.contains("role")) {
                        String role = doc.getString("role");
                        updateFCMToken();
                        navigateToDashboard(role);
                    } else {
                        // New User or User with no role: Save basic info from Google
                        com.google.firebase.auth.FirebaseUser firebaseUser = FirebaseHelper.getAuth().getCurrentUser();
                        if (firebaseUser != null) {
                            User user = new User(userId, firebaseUser.getDisplayName(), firebaseUser.getEmail(), "", "", "", "", System.currentTimeMillis());
                            FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(userId)
                                    .set(user)
                                    .addOnSuccessListener(aVoid -> {
                                        startActivity(new Intent(this, RoleSelectionActivity.class));
                                        finish();
                                    })
                                    .addOnFailureListener(e -> {
                                        progressBar.setVisibility(View.GONE);
                                        registerButton.setEnabled(true);
                                        Toast.makeText(this, "Failed to save profile.", Toast.LENGTH_SHORT).show();
                                    });
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    registerButton.setEnabled(true);
                    Toast.makeText(this, "Error checking profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateFCMToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        String token = task.getResult();
                        String userId = FirebaseHelper.getCurrentUserId();
                        if (userId != null) {
                            FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS)
                                    .document(userId)
                                    .update("fcmToken", token);
                        }
                    }
                });
    }

    private void navigateToDashboard(String role) {
        Intent intent;
        if (Constants.ROLE_OWNER.equals(role)) {
            intent = new Intent(this, OwnerDashboardActivity.class);
        } else if (Constants.ROLE_ADMIN.equals(role)) {
            intent = new Intent(this, AdminDashboardActivity.class);
        } else {
            intent = new Intent(this, TenantDashboardActivity.class);
        }
        startActivity(intent);
        finish();
    }

    private void registerUser() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedRoleId = roleGroup.getCheckedRadioButtonId();
        if (selectedRoleId == -1) {
            Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton selectedRoleButton = findViewById(selectedRoleId);
        String role = selectedRoleButton.getText().toString().toLowerCase();

        // Loading state
        registerButton.setEnabled(false);
        registerButton.setText("Registering...");
        
// Log removed

        FirebaseHelper.getAuth().createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
// Log removed
                    String userId = authResult.getUser().getUid();

                    User user = new User(userId, name, email, phone, role, "", "", System.currentTimeMillis());

                    FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(userId)
                            .set(user)
                            .addOnSuccessListener(aVoid -> {
// Log removed
                                Toast.makeText(this, "Registered successfully!", Toast.LENGTH_SHORT).show();
                                if (role.equals("owner")) {
                                    navigateToOwnerRegistry(name, email, phone);
                                } else {
                                    navigateToLogin();
                                }
                            })
                            .addOnFailureListener(e -> {
// Log removed
                                Toast.makeText(this, "Registered! Please login.", Toast.LENGTH_SHORT).show();
                                navigateToLogin();
                            });
                })
                .addOnFailureListener(e -> {
// Log removed
                    if (e instanceof com.google.firebase.auth.FirebaseAuthUserCollisionException) {
                        Toast.makeText(this, "Email already registered!", Toast.LENGTH_SHORT).show();
                        navigateToLogin();
                    } else {
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        resetRegisterButton();
                    }
                });
    }

    private void navigateToLogin() {
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
            intent.putExtra("email", emailInput.getText().toString().trim());
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }, 1500);
    }

    private void navigateToOwnerRegistry(String name, String email, String phone) {
        Intent intent = new Intent(RegisterActivity.this, OwnerRegisterActivity.class);
        intent.putExtra("name", name);
        intent.putExtra("email", email);
        intent.putExtra("phone", phone);
        intent.putExtra("from_register", true);
        startActivity(intent);
        finish();
    }

    private void resetRegisterButton() {
        registerButton.setEnabled(true);
        registerButton.setText("Register");
    }

    private void showToastBelowButton(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}