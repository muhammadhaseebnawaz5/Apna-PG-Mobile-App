package com.apna.pgapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.apna.pgapp.R;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.firestore.DocumentSnapshot;

public class AdminDashboardActivity extends AppCompatActivity {
    
    private TextView totalUsersText, pendingVerificationsText, totalPropertiesText, totalRevenueText;
    private CardView verifyOwnersCard, manageUsersCard, managePropertiesCard, paymentsCard;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);
        
        initViews();
        loadDashboardStats();
        setupCardClicks();
    }
    
    private void initViews() {
        totalUsersText = findViewById(R.id.totalUsersText);
        pendingVerificationsText = findViewById(R.id.pendingVerificationsText);
        totalPropertiesText = findViewById(R.id.totalPropertiesText);
        totalRevenueText = findViewById(R.id.totalRevenueText);
        
        verifyOwnersCard = findViewById(R.id.verifyOwnersCard);
        manageUsersCard = findViewById(R.id.manageUsersCard);
        managePropertiesCard = findViewById(R.id.managePropertiesCard);
        paymentsCard = findViewById(R.id.paymentsCard);
    }
    
    private void loadDashboardStats() {
        // Total Users
        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                totalUsersText.setText(String.valueOf(querySnapshot.size()));
            });
        
        // Pending Verifications
        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS)
            .whereEqualTo("userType", "owner")
            .whereEqualTo("verificationStatus", "pending")
            .get()
            .addOnSuccessListener(querySnapshot -> {
                pendingVerificationsText.setText(String.valueOf(querySnapshot.size()));
            });
        
        // Total Properties
        FirebaseHelper.getDb().collection("rooms") // Using 'rooms' as the collection name
            .get()
            .addOnSuccessListener(querySnapshot -> {
                totalPropertiesText.setText(String.valueOf(querySnapshot.size()));
            });
        
        // Total Revenue
        FirebaseHelper.getDb().collection("payments")
            .whereEqualTo("status", "verified")
            .get()
            .addOnSuccessListener(querySnapshot -> {
                double totalAmount = 0;
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    Double amount = doc.getDouble("amount");
                    if (amount != null) totalAmount += amount;
                }
                totalRevenueText.setText("PKR " + String.format("%,.0f", totalAmount));
            });
    }
    
    private void setupCardClicks() {
        verifyOwnersCard.setOnClickListener(v -> {
            startActivity(new Intent(this, OwnerVerificationActivity.class));
        });
        
        manageUsersCard.setOnClickListener(v -> {
            startActivity(new Intent(this, UserManagementActivity.class));
        });
        
        managePropertiesCard.setOnClickListener(v -> {
            startActivity(new Intent(this, PropertyManagementActivity.class));
        });
        
        paymentsCard.setOnClickListener(v -> {
            startActivity(new Intent(this, PaymentMonitoringActivity.class));
        });

        findViewById(R.id.reportsCard).setOnClickListener(v -> {
            startActivity(new Intent(this, ReportsActivity.class));
        });
    }
}
