package com.apna.pgapp.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.apna.pgapp.R;
import com.apna.pgapp.activities.owner.OwnerDashboardActivity;
import com.apna.pgapp.activities.tenant.TenantDashboardActivity;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;

public class SplashActivity extends AppCompatActivity {
    
    private static final String PREFS_NAME = "ApnaPGPrefs";
    private static final String KEY_REMEMBER = "remember_me";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Ensure proper fullscreen
        try {
            getSupportActionBar().hide();
        } catch (Exception ignored) {}

        setContentView(R.layout.activity_splash);

        View cardLogo = findViewById(R.id.cardLogo);
        TextView tvAppName = findViewById(R.id.tvAppName);
        TextView tvTagline = findViewById(R.id.tvTagline);
        TextView tvVersion = findViewById(R.id.tvVersion);

        // Load Animations
        Animation fadeInScale = AnimationUtils.loadAnimation(this, R.anim.fade_in_scale);
        
        // Apply Animations
        cardLogo.startAnimation(fadeInScale);
        tvAppName.startAnimation(fadeInScale);

        // Tagline Fade-in with simplified logic
        tvTagline.animate()
                .alpha(1.0f)
                .setDuration(1000)
                .setStartDelay(800)
                .start();

        // Version Fade-in
        tvVersion.animate()
                .alpha(1.0f)
                .setDuration(1000)
                .setStartDelay(1200)
                .start();

        // Timer for 3 seconds
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            checkLoginStatus();
        }, 3000);
    }

    private void checkLoginStatus() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean rememberMe = prefs.getBoolean(KEY_REMEMBER, false);
        
        if (FirebaseHelper.getAuth().getCurrentUser() != null && rememberMe) {
            checkUserRoleAndNavigate();
        } else {
            // Not logged in or didn't select remember me
            navigateToLogin();
        }
    }

    private void navigateToLogin() {
        if (FirebaseHelper.getAuth().getCurrentUser() != null) {
            FirebaseHelper.getAuth().signOut();
        }
        Intent intent = new Intent(this, LoginActivity.class);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_up, R.anim.slide_out_up);
        finish();
    }

    private void checkUserRoleAndNavigate() {
        String userId = FirebaseHelper.getCurrentUserId();
        if (userId == null) {
             navigateToLogin();
             return;
        }
        
        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    String role = doc.getString("role");
                    Intent intent;
                    if (Constants.ROLE_OWNER.equals(role)) { 
                        intent = new Intent(this, OwnerDashboardActivity.class);
                    } else if (Constants.ROLE_ADMIN.equals(role)) {
                         intent = new Intent(this, AdminDashboardActivity.class);
                    } else {
                        intent = new Intent(this, TenantDashboardActivity.class);
                    }
                    startActivity(intent);
                    overridePendingTransition(R.anim.slide_in_up, R.anim.slide_out_up);
                    finish();
                })
                .addOnFailureListener(e -> {
                    navigateToLogin();
                });
    }
}
