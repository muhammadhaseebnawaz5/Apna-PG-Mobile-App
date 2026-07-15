package com.apna.pgapp.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.models.Report;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

public class ReportsActivity extends AppCompatActivity {
    
    private RecyclerView reportsRecycler;
    private List<Report> reportsList;
    private TextView noReportsText;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);
        
        initViews();
        loadReports();
    }
    
    private void initViews() {
        reportsRecycler = findViewById(R.id.reportsRecycler);
        noReportsText = findViewById(R.id.noReportsText);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Reports & Complaints");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
        
        reportsRecycler.setLayoutManager(new LinearLayoutManager(this));
        reportsList = new ArrayList<>();
        // Note: For brevity, I'll use a simple adapter implementation here 
        // if a dedicated one isn't strictly necessary, but I'll create a basic one.
    }
    
    private void loadReports() {
        FirebaseHelper.getDb().collection("reports")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener((querySnapshot, error) -> {
                if (error != null) return;
                reportsList.clear();
                if (querySnapshot != null) {
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Report report = doc.toObject(Report.class);
                        if (report != null) {
                            report.setReportId(doc.getId());
                            reportsList.add(report);
                        }
                    }
                }
                
                if (reportsList.isEmpty()) {
                    noReportsText.setVisibility(View.VISIBLE);
                } else {
                    noReportsText.setVisibility(View.GONE);
                }
                // adapter.notifyDataSetChanged();
            });
    }
}
