package com.apna.pgapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioGroup;
import com.apna.pgapp.R;
import com.google.android.material.button.MaterialButton;

public class PaymentMethodsActivity extends BaseActivity {

    private RadioGroup paymentMethodGroup;
    private MaterialButton btnContinue;
    private String selectedMethod = "";
    
    private double rentAmount;
    private String ownerId, propertyId, bookingId, propertyTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_methods);

        // Get data from intent
        rentAmount = getIntent().getDoubleExtra("amount", 0);
        ownerId = getIntent().getStringExtra("ownerId");
        propertyId = getIntent().getStringExtra("propertyId");
        bookingId = getIntent().getStringExtra("bookingId");
        propertyTitle = getIntent().getStringExtra("propertyTitle");

        initViews();
        setupListeners();
    }

    private void initViews() {
        paymentMethodGroup = findViewById(R.id.paymentMethodGroup);
        btnContinue = findViewById(R.id.btnContinue);
        
        findViewById(R.id.toolbar).setOnClickListener(v -> finish());
    }

    private void setupListeners() {
        paymentMethodGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.radioJazzCash) {
                selectedMethod = "JazzCash";
            } else if (checkedId == R.id.radioEasypaisa) {
                selectedMethod = "Easypaisa";
            } else if (checkedId == R.id.radioBankTransfer) {
                selectedMethod = "Bank Transfer";
            } else if (checkedId == R.id.radioDebitCard) {
                selectedMethod = "Debit/Credit Card";
            }
            btnContinue.setEnabled(true);
            btnContinue.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.primary_blue)));
        });

        btnContinue.setOnClickListener(v -> navigateToDetails());
    }

    private void navigateToDetails() {
        if (selectedMethod.equals("Debit/Credit Card")) {
            // Placeholder for real gateway
            android.widget.Toast.makeText(this, "Redirecting to Payment Gateway...", android.widget.Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, PaymentDetailsActivity.class);
        intent.putExtra("selectedMethod", selectedMethod);
        intent.putExtra("amount", rentAmount);
        intent.putExtra("ownerId", ownerId);
        intent.putExtra("propertyId", propertyId);
        intent.putExtra("bookingId", bookingId);
        intent.putExtra("propertyTitle", propertyTitle);
        startActivity(intent);
    }

    @Override
    protected void loadData() {
        // Load payment methods data if needed
    }
}

