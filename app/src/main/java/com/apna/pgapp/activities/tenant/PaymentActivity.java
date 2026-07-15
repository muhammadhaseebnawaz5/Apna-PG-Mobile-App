package com.apna.pgapp.activities.tenant;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.apna.pgapp.R;
import com.apna.pgapp.models.Booking;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PaymentActivity extends AppCompatActivity {

    private TextView tvAmount, tvBookingId;
    private MaterialCardView cardEasyPaisa, cardJazzCash, cardBank, cardUploadScreenshot;
    private RadioButton rbEasyPaisa, rbJazzCash, rbBank;
    private LinearLayout uploadPlaceholder;
    private ImageView imgScreenshotPreview, btnBack;
    private TextInputEditText etTransactionId;
    private MaterialButton btnSubmitPayment;

    private String bookingId;
    private double amount;
    private String selectedMethod = "";
    private Uri screenshotUri;
    private ActivityResultLauncher<Intent> screenshotLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        initViews();
        setupData();
        setupListeners();
        setupScreenshotPicker();
    }

    private void initViews() {
        tvAmount = findViewById(R.id.tvAmount);
        tvBookingId = findViewById(R.id.tvBookingId);

        
        cardEasyPaisa = findViewById(R.id.cardEasyPaisa);
        cardJazzCash = findViewById(R.id.cardJazzCash);
        cardBank = findViewById(R.id.cardBank);
        cardUploadScreenshot = findViewById(R.id.cardUploadScreenshot);
        
        rbEasyPaisa = findViewById(R.id.rbEasyPaisa);
        rbJazzCash = findViewById(R.id.rbJazzCash);
        rbBank = findViewById(R.id.rbBank);
        
        uploadPlaceholder = findViewById(R.id.uploadPlaceholder);
        imgScreenshotPreview = findViewById(R.id.imgScreenshotPreview);
        btnBack = findViewById(R.id.btnBack);
        
        etTransactionId = findViewById(R.id.etTransactionId);
        btnSubmitPayment = findViewById(R.id.btnSubmitPayment);
    }

    private void setupData() {
        bookingId = getIntent().getStringExtra("bookingId");
        amount = getIntent().getDoubleExtra("amount", 0);

        if (bookingId == null) {
            Toast.makeText(this, "Error: Booking ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvAmount.setText("PKR " + String.format("%,.0f", amount));
        tvBookingId.setText("Booking ID: #" + bookingId.substring(0, Math.min(bookingId.length(), 8)).toUpperCase());
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        cardEasyPaisa.setOnClickListener(v -> selectMethod("EasyPaisa", rbEasyPaisa, cardEasyPaisa));
        cardJazzCash.setOnClickListener(v -> selectMethod("JazzCash", rbJazzCash, cardJazzCash));
        cardBank.setOnClickListener(v -> selectMethod("Bank Transfer", rbBank, cardBank));

        cardUploadScreenshot.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            screenshotLauncher.launch(intent);
        });

        btnSubmitPayment.setOnClickListener(v -> validateAndSubmit());
    }

    private void selectMethod(String method, RadioButton rb, MaterialCardView card) {
        selectedMethod = method;
        
        // Reset all
        rbEasyPaisa.setChecked(false);
        rbJazzCash.setChecked(false);
        rbBank.setChecked(false);
        cardEasyPaisa.setSelected(false);
        cardJazzCash.setSelected(false);
        cardBank.setSelected(false);
        cardEasyPaisa.setStrokeColor(getResources().getColor(android.R.color.transparent));
        cardJazzCash.setStrokeColor(getResources().getColor(android.R.color.transparent));
        cardBank.setStrokeColor(getResources().getColor(android.R.color.transparent));

        // Select one
        rb.setChecked(true);
        card.setSelected(true);
        card.setStrokeColor(getResources().getColor(R.color.primary));


    }

    private void setupScreenshotPicker() {
        screenshotLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        screenshotUri = result.getData().getData();
                        if (screenshotUri != null) {
                            imgScreenshotPreview.setImageURI(screenshotUri);
                            imgScreenshotPreview.setVisibility(View.VISIBLE);
                            uploadPlaceholder.setVisibility(View.GONE);
                        }
                    }
                }
        );
    }

    private void validateAndSubmit() {
        if (TextUtils.isEmpty(selectedMethod)) {
            Toast.makeText(this, "Please select a payment method", Toast.LENGTH_SHORT).show();
            return;
        }

        if (screenshotUri == null) {
            Toast.makeText(this, "Please upload a screenshot of the transaction", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSubmitPayment.setEnabled(false);
        btnSubmitPayment.setText("Submitting...");
        submitPaymentWithLocalPath();
    }

    private void submitPaymentWithLocalPath() {
        // DIRECTLY use the local URI string instead of uploading
        String localPath = screenshotUri.toString();
        updateFirestore(localPath);
    }

    private void updateFirestore(String imageUrl) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", Constants.STATUS_PAYMENT_SUBMITTED);
        updates.put("paymentMethod", selectedMethod);
        updates.put("paymentProof", imageUrl);
        updates.put("paymentTID", etTransactionId.getText().toString().trim());
        updates.put("updatedAt", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection(Constants.COLLECTION_BOOKINGS).document(bookingId)
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(aVoid -> showSuccessDialog())
                .addOnFailureListener(e -> {
                    btnSubmitPayment.setEnabled(true);
                    btnSubmitPayment.setText("SUBMIT PAYMENT");
                    Toast.makeText(this, "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void showSuccessDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_payment_success, null);
        builder.setView(view);
        builder.setCancelable(false);
        AlertDialog dialog = builder.create();
        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        view.findViewById(R.id.btnDone).setOnClickListener(v -> {
            dialog.dismiss();
            finish();
        });

        dialog.show();
    }
}
