package com.apna.pgapp.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.apna.pgapp.R;
import com.apna.pgapp.activities.owner.OwnerDashboardActivity;
import com.apna.pgapp.activities.tenant.TenantDashboardActivity;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RoleSelectionActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private static final String PREFS_NAME = "ApnaPGPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        progressBar = findViewById(R.id.roleProgressBar);

        findViewById(R.id.cardTenant).setOnClickListener(v -> saveRole(Constants.ROLE_TENANT));
        findViewById(R.id.cardOwner).setOnClickListener(v -> saveRole(Constants.ROLE_OWNER));
    }

    private void saveRole(String role) {
        FirebaseUser user = FirebaseHelper.getAuth().getCurrentUser();
        if (user == null) return;

        progressBar.setVisibility(View.VISIBLE);
        findViewById(R.id.cardTenant).setEnabled(false);
        findViewById(R.id.cardOwner).setEnabled(false);

        Map<String, Object> userData = new HashMap<>();
        userData.put("uid", user.getUid());
        userData.put("email", user.getEmail());
        userData.put("name", user.getDisplayName());
        userData.put("profileImage", user.getPhotoUrl() != null ? user.getPhotoUrl().toString() : "");
        userData.put("role", role);
        userData.put("createdAt", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection(Constants.COLLECTION_USERS).document(user.getUid())
                .set(userData)
                .addOnSuccessListener(aVoid -> {
                    // Save locally
                    SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                    prefs.edit().putString("user_role", role).apply();

                    navigateToDashboard(role);
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    findViewById(R.id.cardTenant).setEnabled(true);
                    findViewById(R.id.cardOwner).setEnabled(true);
                    Toast.makeText(this, "Error saving setup: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void navigateToDashboard(String role) {
        Intent intent;
        if (Constants.ROLE_OWNER.equals(role)) {
            intent = new Intent(this, OwnerDashboardActivity.class);
        } else {
            intent = new Intent(this, TenantDashboardActivity.class);
        }
        startActivity(intent);
        finish();
    }

    @Override
    public void onBackPressed() {
        // Disable back button as per user request
        // Super.onBackPressed() is omitted
        Toast.makeText(this, "Please select a role to continue", Toast.LENGTH_SHORT).show();
    }
}
