package com.apna.pgapp.activities;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.AdminPropertyAdapter;
import com.apna.pgapp.models.Room;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

public class PropertyManagementActivity extends AppCompatActivity {
    
    private RecyclerView propertiesRecycler;
    private AdminPropertyAdapter adapter;
    private List<Room> properties;
    private Spinner statusFilter;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_property_management);
        
        initViews();
        setupRecyclerView();
        setupFilters();
        loadProperties("all");
    }
    
    private void initViews() {
        propertiesRecycler = findViewById(R.id.propertiesRecycler);
        statusFilter = findViewById(R.id.statusFilter);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Property Management");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void setupRecyclerView() {
        properties = new ArrayList<>();
        adapter = new AdminPropertyAdapter(this, properties, new AdminPropertyAdapter.OnPropertyActionListener() {
            @Override
            public void onDelete(Room property) {
                deleteProperty(property);
            }
            
            @Override
            public void onToggleStatus(Room property) {
                togglePropertyStatus(property);
            }
        });
        
        propertiesRecycler.setLayoutManager(new LinearLayoutManager(this));
        propertiesRecycler.setAdapter(adapter);
    }
    
    private void setupFilters() {
        String[] statuses = {"All Properties", "Available", "Rented", "Inactive"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statuses);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusFilter.setAdapter(statusAdapter);
        
        statusFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String status = position == 0 ? "all" : statuses[position].toLowerCase();
                loadProperties(status);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
    
    private void loadProperties(String status) {
        Query query = FirebaseHelper.getDb().collection("rooms");
        
        if (!"all".equals(status)) {
            query = query.whereEqualTo("availabilityStatus", status);
        }
        
        query.addSnapshotListener((querySnapshot, error) -> {
            if (error != null) return;
            properties.clear();
            if (querySnapshot != null) {
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    Room room = doc.toObject(Room.class);
                    if (room != null) {
                        room.setRoomId(doc.getId());
                        properties.add(room);
                    }
                }
            }
            adapter.notifyDataSetChanged();
        });
    }
    
    private void deleteProperty(Room property) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Property")
            .setMessage("Are you sure you want to delete this property? This action is permanent.")
            .setPositiveButton("Delete", (dialog, which) -> {
                FirebaseHelper.getDb().collection("rooms").document(property.getRoomId()).delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Property deleted", Toast.LENGTH_SHORT).show();
                    });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void togglePropertyStatus(Room property) {
        String currentStatus = property.getAvailabilityStatus();
        String newStatus = "available".equals(currentStatus) ? "inactive" : "available";
        
        FirebaseHelper.getDb().collection("rooms").document(property.getRoomId())
            .update("availabilityStatus", newStatus)
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Status updated to " + newStatus, Toast.LENGTH_SHORT).show();
            });
    }
}
