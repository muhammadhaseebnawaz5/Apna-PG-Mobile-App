package com.apna.pgapp.activities;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.PaymentsAdapter;
import com.apna.pgapp.models.Payment;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;
import com.squareup.picasso.Picasso;
import java.util.ArrayList;
import java.util.List;

public class PaymentMonitoringActivity extends AppCompatActivity {
    
    private RecyclerView paymentsRecycler;
    private PaymentsAdapter adapter;
    private List<Payment> payments;
    private TextView totalRevenueText;
    private Spinner statusFilter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_monitoring);
        
        initViews();
        setupRecyclerView();
        setupFilters();
        loadPayments("all");
        calculateTotalRevenue();
    }
    
    private void initViews() {
        paymentsRecycler = findViewById(R.id.paymentsRecycler);
        totalRevenueText = findViewById(R.id.totalRevenueText);
        statusFilter = findViewById(R.id.statusFilter);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Payment Monitoring");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void setupRecyclerView() {
        payments = new ArrayList<>();
        adapter = new PaymentsAdapter(this, payments, new PaymentsAdapter.OnPaymentActionListener() {
            @Override
            public void onViewPayment(Payment payment) {
                showPaymentDetails(payment);
            }
        });
        
        paymentsRecycler.setLayoutManager(new LinearLayoutManager(this));
        paymentsRecycler.setAdapter(adapter);
    }
    
    private void setupFilters() {
        String[] statuses = {"All Payments", "Verified", "Pending", "Rejected"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusFilter.setAdapter(statusAdapter);
        
        statusFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String status = position == 0 ? "all" : statuses[position].toLowerCase();
                loadPayments(status);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    private void loadPayments(String status) {
        Query query = FirebaseHelper.getDb().collection("payments");
        
        if (!"all".equals(status)) {
            query = query.whereEqualTo("status", status);
        }
        
        query.addSnapshotListener((querySnapshot, error) -> {
            if (error != null) return;
            payments.clear();
            if (querySnapshot != null) {
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    Payment payment = doc.toObject(Payment.class);
                    if (payment != null) {
                        payment.setPaymentId(doc.getId());
                        payments.add(payment);
                    }
                }
            }
            adapter.notifyDataSetChanged();
        });
    }
    
    private void calculateTotalRevenue() {
        FirebaseHelper.getDb().collection("payments")
            .whereEqualTo("status", "verified")
            .addSnapshotListener((querySnapshot, error) -> {
                if (error != null) return;
                double total = 0;
                if (querySnapshot != null) {
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Double amount = doc.getDouble("amount");
                        if (amount != null) total += amount;
                    }
                }
                totalRevenueText.setText("PKR " + String.format("%,.0f", total));
            });
    }
    
    private void showPaymentDetails(Payment payment) {
        Dialog dialog = new Dialog(this, android.R.style.Theme_Material_Light_NoActionBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_payment_details_admin);
        
        ImageView screenshotImage = dialog.findViewById(R.id.screenshotImage);
        TextView amountText = dialog.findViewById(R.id.amountText);
        TextView methodText = dialog.findViewById(R.id.methodText);
        TextView statusText = dialog.findViewById(R.id.statusText);
        TextView dateText = dialog.findViewById(R.id.dateText);
        TextView txnIdText = dialog.findViewById(R.id.txnIdText);
        
        amountText.setText("PKR " + String.format("%,.0f", payment.getAmount()));
        methodText.setText(payment.getPaymentMethod());
        statusText.setText(payment.getStatus().toUpperCase());
        dateText.setText("Date: " + payment.getPaymentDate()); // Assuming date is a string or formatted
        txnIdText.setText("Txn ID: " + payment.getTransactionId());
        
        Picasso.get().load(payment.getScreenshotUrl()).placeholder(R.drawable.ic_launcher_background).into(screenshotImage);
        
        dialog.findViewById(R.id.closeBtn).setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
}
