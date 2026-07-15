package com.apna.pgapp.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.PaymentAdapter;
import com.apna.pgapp.models.Payment;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.auth.FirebaseAuth;
import java.util.ArrayList;
import java.util.List;

public class PaymentHistoryActivity extends BaseActivity {

    private RecyclerView rvPaymentHistory;
    private PaymentAdapter paymentAdapter;
    private List<Payment> paymentList = new ArrayList<>();
    private LinearLayout layoutEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_history);

        initViews();
        loadData();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Payment History");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvPaymentHistory = findViewById(R.id.rvPaymentHistory);
        layoutEmpty = findViewById(R.id.layoutEmptyPayments);

        paymentAdapter = new PaymentAdapter(this, paymentList, false);
        rvPaymentHistory.setLayoutManager(new LinearLayoutManager(this));
        rvPaymentHistory.setAdapter(paymentAdapter);
    }

    @Override
    protected void loadData() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        FirebaseHelper.getDb().collection("payments")
                .whereEqualTo("tenantId", uid)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    paymentList.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        paymentList.add(doc.toObject(Payment.class));
                    }
                    
                    if (paymentList.isEmpty()) {
                        layoutEmpty.setVisibility(View.VISIBLE);
                        rvPaymentHistory.setVisibility(View.GONE);
                    } else {
                        layoutEmpty.setVisibility(View.GONE);
                        rvPaymentHistory.setVisibility(View.VISIBLE);
                        paymentAdapter.notifyDataSetChanged();
                    }
                });
    }
}
