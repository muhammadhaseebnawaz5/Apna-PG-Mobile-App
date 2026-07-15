package com.apna.pgapp.activities;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.apna.pgapp.R;
import com.apna.pgapp.models.Payment;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

import java.util.UUID;

public class PaymentDetailsActivity extends BaseActivity {

    private TextView tvPaymentAmount, tvOwnerAccountNumber, tvOwnerAccountName, tvBankName, tvInstructions, tvAccountLabel;
    private ImageView ivProofPreview, btnCopyNumber;
    private LinearLayout proofPlaceholder;
    private TextInputEditText etTID;
    private MaterialButton btnSubmit;

    private String selectedMethod;
    private double amount;
    private String ownerId, propertyId, bookingId, propertyTitle;
    private Uri screenshotUri;
    private ActivityResultLauncher<Intent> screenshotLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_details);

        getData();
        initViews();
        setupUI();
        setupScreenshotPicker();
    }

    private void getData() {
        Intent intent = getIntent();
        selectedMethod = intent.getStringExtra("selectedMethod");
        amount = intent.getDoubleExtra("amount", 0);
        ownerId = intent.getStringExtra("ownerId");
        propertyId = intent.getStringExtra("propertyId");
        bookingId = intent.getStringExtra("bookingId");
        propertyTitle = intent.getStringExtra("propertyTitle");
    }

    private void initViews() {
        tvPaymentAmount = findViewById(R.id.tvPaymentAmount);
        tvOwnerAccountNumber = findViewById(R.id.tvOwnerAccountNumber);
        tvOwnerAccountName = findViewById(R.id.tvOwnerAccountName);
        tvBankName = findViewById(R.id.tvBankName);
        tvInstructions = findViewById(R.id.tvInstructions);
        tvAccountLabel = findViewById(R.id.tvAccountLabel);
        ivProofPreview = findViewById(R.id.ivProofPreview);
        btnCopyNumber = findViewById(R.id.btnCopyNumber);
        proofPlaceholder = findViewById(R.id.proofPlaceholder);
        etTID = findViewById(R.id.etTID);
        btnSubmit = findViewById(R.id.btnSubmitFinalPayment);

        findViewById(R.id.toolbar).setOnClickListener(v -> finish());
        
        btnCopyNumber.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Account Number", tvOwnerAccountNumber.getText().toString());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Copied to clipboard", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.cardUploadProof).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            screenshotLauncher.launch(intent);
        });

        btnSubmit.setOnClickListener(v -> validateAndSubmit());
    }

    private void setupUI() {
        tvPaymentAmount.setText("PKR " + String.format("%,.0f", amount));
        
        // Mock data for owner details based on method
        // In a real app, these would come from the owner's profile via Firestore
        switch (selectedMethod) {
            case "JazzCash":
                tvAccountLabel.setText("JazzCash Number:");
                tvOwnerAccountNumber.setText("0300-1122334");
                tvOwnerAccountName.setText("Owner: Haseeb Ahmed");
                tvInstructions.setText("1. Open JazzCash App\n2. Select 'Send Money'\n3. Enter number above\n4. Enter amount: PKR " + (int)amount + "\n5. Complete payment and capture screenshot");
                break;
            case "Easypaisa":
                tvAccountLabel.setText("Easypaisa Number:");
                tvOwnerAccountNumber.setText("0345-5566778");
                tvOwnerAccountName.setText("Owner: Haseeb Ahmed");
                tvInstructions.setText("1. Open Easypaisa App\n2. Select 'Send Money'\n3. Enter number above\n4. Enter amount: PKR " + (int)amount + "\n5. Complete payment and capture screenshot");
                break;
            case "Bank Transfer":
                tvAccountLabel.setText("Account / IBAN:");
                tvOwnerAccountNumber.setText("PK36 MEZN 0010 0345 6789 0122");
                tvOwnerAccountName.setText("Title: Apna PG Services");
                tvBankName.setVisibility(View.VISIBLE);
                tvBankName.setText("Bank: Meezan Bank");
                tvInstructions.setText("1. Login to your banking app\n2. Select 'Transfer' or 'RAAST'\n3. Enter IBAN above\n4. Enter amount: PKR " + (int)amount + "\n5. Complete transfer and capture receipt screenshot");
                break;
        }
    }

    private void setupScreenshotPicker() {
        screenshotLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        screenshotUri = result.getData().getData();
                        if (screenshotUri != null) {
                            ivProofPreview.setImageURI(screenshotUri);
                            ivProofPreview.setVisibility(View.VISIBLE);
                            proofPlaceholder.setVisibility(View.GONE);
                        }
                    }
                }
        );
    }

    private void validateAndSubmit() {
        String tid = etTID.getText().toString().trim();
        if (screenshotUri == null) {
            Toast.makeText(this, "Please upload payment proof", Toast.LENGTH_SHORT).show();
            return;
        }
        if (tid.isEmpty()) {
            Toast.makeText(this, "Transaction ID is required", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmit.setEnabled(false);
        savePayment(tid);
    }

    private void savePayment(String tid) {
        String paymentId = UUID.randomUUID().toString();
        Payment payment = new Payment();
        payment.setPaymentId(paymentId);
        payment.setBookingId(bookingId);
        payment.setOwnerId(ownerId);
        payment.setTenantId(FirebaseAuth.getInstance().getUid());
        payment.setPropertyId(propertyId);
        payment.setPropertyTitle(propertyTitle);
        payment.setAmount(amount);
        payment.setPaymentMethod(selectedMethod);
        payment.setTransactionId(tid);
        payment.setStatus("Pending");
        payment.setTimestamp(System.currentTimeMillis());
        payment.setScreenshotUrl(screenshotUri.toString()); // Local URI for demo

        FirebaseHelper.getDb().collection("payments")
                .document(paymentId)
                .set(payment)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Payment submitted successfully!", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSubmit.setEnabled(true);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    protected void loadData() {
        // Load payment details data if needed
    }
}

