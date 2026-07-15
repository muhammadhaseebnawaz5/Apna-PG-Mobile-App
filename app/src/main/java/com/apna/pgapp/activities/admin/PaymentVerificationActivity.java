package com.apna.pgapp.activities.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.apna.pgapp.R;
import com.apna.pgapp.activities.BaseActivity;
import com.apna.pgapp.models.Payment;
import com.apna.pgapp.models.PaymentVerificationResult;
import com.apna.pgapp.services.MLPaymentVerifier;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PaymentVerificationActivity extends BaseActivity {

    private RecyclerView rvPendingPayments;
    private TextView tvEmptyState;
    private PaymentAdapter adapter;
    private List<Payment> paymentList;
    private MLPaymentVerifier paymentVerifier;

    @Override
    protected void loadData() {
        loadPendingPayments();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_verification);

        initViews();
        setupRecyclerView();
        
        paymentVerifier = new MLPaymentVerifier();
        
        loadPendingPayments();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Payment Verification");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvPendingPayments = findViewById(R.id.rvPendingPayments);
        tvEmptyState = findViewById(R.id.tvEmptyState);
    }

    private void setupRecyclerView() {
        paymentList = new ArrayList<>();
        adapter = new PaymentAdapter(paymentList);
        rvPendingPayments.setLayoutManager(new LinearLayoutManager(this));
        rvPendingPayments.setAdapter(adapter);
    }

    private void loadPendingPayments() {
        showProgressDialog("Loading payments...");
        FirebaseHelper.getDb().collection(Constants.COLLECTION_PAYMENTS)
                .whereEqualTo("status", "Pending")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    hideProgressDialog();
                    paymentList.clear();
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Payment payment = doc.toObject(Payment.class);
                        if (payment != null) {
                            payment.setPaymentId(doc.getId());
                            paymentList.add(payment);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    updateEmptyState();
                })
                .addOnFailureListener(e -> {
                    hideProgressDialog();
                    Toast.makeText(this, "Error loading payments: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateEmptyState() {
        if (paymentList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvPendingPayments.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvPendingPayments.setVisibility(View.VISIBLE);
        }
    }

    private void showVerificationDialog(Payment payment) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        // Using simple text-based dialog as the layout R.layout.dialog_payment_verification is missing
        // Using strict programmatic approach for simpler dialog if complex
        
        // Let's analyze first synchronously (mock) or pretend async
        // In real app, we'd show progress then result.
        PaymentVerificationResult result = paymentVerifier.verifyPayment(payment.getScreenshotUrl(), payment.getTransactionId(), payment.getAmount());

        StringBuilder message = new StringBuilder();
        message.append("Transaction ID: ").append(payment.getTransactionId()).append("\n");
        message.append("Claimed Amount: PKR ").append(payment.getAmount()).append("\n\n");
        
        message.append("🤖 ML Analysis:\n");
        message.append("• Result: ").append(result.isApproved() ? "✅ Likely Valid" : "⚠️ Potential Issues").append("\n");
        message.append("• Confidence: ").append((int)(result.getConfidenceScore() * 100)).append("%\n");
        if (result.getDetectedAmount() != null) {
            message.append("• Detected Amount: ").append(result.getDetectedAmount()).append("\n");
        }
        if (!result.getIssues().isEmpty()) {
            message.append("• Issues: ").append(String.join(", ", result.getIssues())).append("\n");
        }

        builder.setTitle("Verify Payment");
        builder.setMessage(message.toString());
        
        // Show screenshot in dialog? No image view in standard dialog. 
        // We'd need custom view. For simplicity, just text result.
        
        builder.setPositiveButton("Approve", (dialog, which) -> {
            updatePaymentStatus(payment, "Verified");
        });
        
        builder.setNegativeButton("Reject", (dialog, which) -> {
            updatePaymentStatus(payment, "Rejected");
        });
        
        builder.setNeutralButton("Cancel", null);
        builder.show();
    }

    private void updatePaymentStatus(Payment payment, String status) {
        showProgressDialog("Updating status...");
        FirebaseHelper.getDb().collection(Constants.COLLECTION_PAYMENTS).document(payment.getPaymentId())
                .update("status", status)
                .addOnSuccessListener(aVoid -> {
                    hideProgressDialog();
                    Toast.makeText(this, "Payment " + status, Toast.LENGTH_SHORT).show();
                    loadPendingPayments(); // Refresh
                })
                .addOnFailureListener(e -> {
                    hideProgressDialog();
                    Toast.makeText(this, "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    // Inner Adapter Class
    class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.ViewHolder> {
        private List<Payment> list;

        public PaymentAdapter(List<Payment> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment_verification, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Payment payment = list.get(position);
            holder.tvTenantName.setText(payment.getTenantName() != null ? payment.getTenantName() : "Unknown Tenant");
            holder.tvPropertyTitle.setText(payment.getPropertyTitle());
            holder.tvAmount.setText("PKR " + payment.getAmount());
            holder.tvTransactionId.setText(payment.getTransactionId());
            
            SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            holder.tvDate.setText(sdf.format(new Date(payment.getTimestamp())));

            holder.btnVerify.setOnClickListener(v -> showVerificationDialog(payment));
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTenantName, tvPropertyTitle, tvAmount, tvDate, tvTransactionId;
            MaterialButton btnVerify;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTenantName = itemView.findViewById(R.id.tvTenantName);
                tvPropertyTitle = itemView.findViewById(R.id.tvPropertyTitle);
                tvAmount = itemView.findViewById(R.id.tvAmount);
                tvDate = itemView.findViewById(R.id.tvDate);
                tvTransactionId = itemView.findViewById(R.id.tvTransactionId);
                btnVerify = itemView.findViewById(R.id.btnVerify);
            }
        }
    }
}
