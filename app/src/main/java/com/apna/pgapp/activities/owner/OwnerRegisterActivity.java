package com.apna.pgapp.activities.owner;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.apna.pgapp.R;
import com.apna.pgapp.activities.LoginActivity; // Assuming LoginActivity exists
import com.apna.pgapp.models.User;
import com.apna.pgapp.services.MLCnicVerifier;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.github.dhaval2404.imagepicker.ImagePicker;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.textfield.TextInputEditText;

public class OwnerRegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etEmail, etPhone, etPassword;
    private MaterialCardView cardCnicUpload;
    private ImageView ivCnicPreview;
    private LinearLayout layoutUploadPrompt;
    private Chip chipVerificationStatus;
    private Button btnRegister;
    private TextView tvLoginLink;

    private Uri cnicImageUri;
    private MLCnicVerifier cnicVerifier;
    private boolean isCnicVerified = false;
    private String extractedCnicNumber = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_register);

        initViews();
        setupListeners();
        
        cnicVerifier = new MLCnicVerifier();
        checkIntentExtras();
    }

    private void checkIntentExtras() {
        if (getIntent().hasExtra("name")) {
            etName.setText(getIntent().getStringExtra("name"));
        }
        if (getIntent().hasExtra("email")) {
            etEmail.setText(getIntent().getStringExtra("email"));
            etEmail.setEnabled(false); // Email shouldn't be changed if coming from Register
        }
        if (getIntent().hasExtra("phone")) {
            etPhone.setText(getIntent().getStringExtra("phone"));
        }
        if (getIntent().getBooleanExtra("from_register", false)) {
            // If coming from RegisterActivity, password is already set
            findViewById(R.id.tilPassword).setVisibility(View.GONE); // Hide password field
        }
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        cardCnicUpload = findViewById(R.id.cardCnicUpload);
        ivCnicPreview = findViewById(R.id.ivCnicPreview);
        layoutUploadPrompt = findViewById(R.id.layoutUploadPrompt);
        chipVerificationStatus = findViewById(R.id.chipVerificationStatus);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);
    }

    private void setupListeners() {
        cardCnicUpload.setOnClickListener(v -> {
            ImagePicker.with(this)
                    .crop(16f, 9f)	    			//Crop image(Optional), Ratio 16:9 for Card
                    .compress(1024)			//Final image size will be less than 1 MB(Optional)
                    .maxResultSize(1080, 1080)	//Final image resolution will be less than 1080 x 1080(Optional)
                    .start();
        });

        btnRegister.setOnClickListener(v -> registerOwner());
        
        tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            cnicImageUri = data.getData();
            ivCnicPreview.setImageURI(cnicImageUri);
            layoutUploadPrompt.setVisibility(View.GONE);
            verifyCnic();
        } else if (resultCode == ImagePicker.RESULT_ERROR) {
            Toast.makeText(this, ImagePicker.getError(data), Toast.LENGTH_SHORT).show();
        }
    }

    private void verifyCnic() {
        if (cnicImageUri == null) return;
        
        // In real implementations, you'd convert Uri to File path
        String path = cnicImageUri.getPath(); 
        MLCnicVerifier.CnicVerificationResult result = cnicVerifier.verifyCnic(path);
        
        chipVerificationStatus.setVisibility(View.VISIBLE);
        if (result.isValid) {
            isCnicVerified = true;
            extractedCnicNumber = result.extractedCnic;
            chipVerificationStatus.setText("Verified ✓");
            chipVerificationStatus.setChipBackgroundColorResource(android.R.color.holo_green_dark); // Or custom color
            Toast.makeText(this, "CNIC Detected: " + result.extractedCnic, Toast.LENGTH_SHORT).show();
        } else {
            isCnicVerified = false;
            chipVerificationStatus.setText("Failed ✕");
            chipVerificationStatus.setChipBackgroundColorResource(android.R.color.holo_red_dark);
            Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
        }
    }

    private void registerOwner() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isCnicVerified) {
             Toast.makeText(this, "Please upload a valid CNIC image for verification.", Toast.LENGTH_SHORT).show();
             return;
        }

        btnRegister.setEnabled(false);
        btnRegister.setText("Creating Account...");

        if (FirebaseHelper.getAuth().getCurrentUser() != null && getIntent().getBooleanExtra("from_register", false)) {
            // User already registered in Auth, just update Firestore
            updateExistingOwnerProfile(FirebaseHelper.getCurrentUserId(), name, email, phone);
            return;
        }

        FirebaseHelper.getAuth().createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String userId = authResult.getUser().getUid();
                    updateExistingOwnerProfile(userId, name, email, phone);
                })
                .addOnFailureListener(e -> {
                    btnRegister.setEnabled(true);
                    btnRegister.setText("Register");
                    Toast.makeText(this, "Registration Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void updateExistingOwnerProfile(String userId, String name, String email, String phone) {
        // Create User Object or Update Map
        java.util.Map<String, Object> updates = new java.util.HashMap<>();
        updates.put("name", name);
        updates.put("email", email);
        updates.put("phone", phone);
        updates.put("role", Constants.ROLE_OWNER);
        if (extractedCnicNumber != null) {
            updates.put("cnicNumber", extractedCnicNumber);
        }
        updates.put("isVerified", true);
        updates.put("updatedAt", System.currentTimeMillis());

        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(userId)
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show();
                    navigateToDashboard();
                })
                .addOnFailureListener(e -> {
                    // If update fails (doc might not exist yet if Auth succeeded but first set failed), try set
                    User user = new User(userId, name, email, phone, Constants.ROLE_OWNER, "", "", System.currentTimeMillis());
                    FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(userId)
                            .set(user)
                            .addOnSuccessListener(aVoid -> navigateToDashboard())
                            .addOnFailureListener(e2 -> {
                                btnRegister.setEnabled(true);
                                btnRegister.setText("Register");
                                Toast.makeText(this, "Failed to save profile: " + e2.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                });
    }

    private void navigateToDashboard() {
        Intent intent = new Intent(this, OwnerDashboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
