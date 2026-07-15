package com.apna.pgapp.activities.owner;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.activities.BaseActivity;
import com.apna.pgapp.adapters.PaymentAdapter;
import com.apna.pgapp.models.Payment;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;
import java.util.List;

public class OwnerPaymentListActivity extends BaseActivity {

    private RecyclerView rvPayments;
    private PaymentAdapter adapter;
    private List<Payment> paymentList = new ArrayList<>();
    private LinearLayout layoutEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history); // Reusing history layout

        initViews();
        loadData();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Verify Payments");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvPayments = findViewById(R.id.rvPaymentHistory);
        layoutEmpty = findViewById(R.id.layoutEmptyPayments);

        adapter = new PaymentAdapter(this, paymentList, true);
        adapter.setOnPaymentClickListener(this::showVerificationDialog);
        
        rvPayments.setLayoutManager(new LinearLayoutManager(this));
        rvPayments.setAdapter(adapter);
    }

    @Override
    protected void loadData() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        FirebaseHelper.getDb().collection("payments")
                .whereEqualTo("ownerId", uid)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    paymentList.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        paymentList.add(doc.toObject(Payment.class));
                    }
                    
                    if (paymentList.isEmpty()) {
                        layoutEmpty.setVisibility(View.VISIBLE);
                        rvPayments.setVisibility(View.GONE);
                    } else {
                        layoutEmpty.setVisibility(View.GONE);
                        rvPayments.setVisibility(View.VISIBLE);
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void showVerificationDialog(Payment payment) {
        if (!payment.getStatus().equals("Pending")) {
            Toast.makeText(this, "This payment is already " + payment.getStatus(), Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Verify Payment");
        builder.setMessage("TID: " + payment.getTransactionId() + "\nAmount: PKR " + payment.getAmount() + "\nMethod: " + payment.getPaymentMethod());
        
        builder.setPositiveButton("Verify", (dialog, which) -> updatePaymentStatus(payment, "Verified"));
        builder.setNegativeButton("Reject", (dialog, which) -> updatePaymentStatus(payment, "Rejected"));
        builder.setNeutralButton("Cancel", null);
        
        builder.show();
    }

    private void updatePaymentStatus(Payment payment, String newStatus) {
        FirebaseHelper.getDb().collection("payments").document(payment.getPaymentId())
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Payment " + newStatus, Toast.LENGTH_SHORT).show();
                    loadData();
                });
    }
}
