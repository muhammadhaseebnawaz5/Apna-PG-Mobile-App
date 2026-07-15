package com.apna.pgapp.activities.tenant;

import com.apna.pgapp.activities.BaseActivity;
import com.apna.pgapp.activities.RoomDetailActivity;
import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.RoomAdapter;
import com.apna.pgapp.models.Room;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.Query;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.apna.pgapp.services.MLSearchEngine;
import com.apna.pgapp.models.PropertyFilter;

public class RoomListActivity extends BaseActivity {

    private MLSearchEngine mlSearchEngine;

    private EditText searchEt;
    private ImageView btnGps, btnClearSearch;
    private TextView tvLocationDetected;
    private RecyclerView roomsRecyclerView;
    private View emptyStateView;
    private ChipGroup filterChipGroup;

    private RoomAdapter roomAdapter;
    private List<Room> roomList;
    private List<Room> fullRoomList;

    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 101;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_list);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        mlSearchEngine = new MLSearchEngine();

        initViews();
        setupRecyclerView();
        setupListeners();
        loadData();
    }

    private void initViews() {
        searchEt = findViewById(R.id.searchEt);
        btnGps = findViewById(R.id.btnGps);
        btnClearSearch = findViewById(R.id.btnClearSearch);
        tvLocationDetected = findViewById(R.id.tvLocationDetected);
        roomsRecyclerView = findViewById(R.id.roomsRecyclerView);
        emptyStateView = findViewById(R.id.emptyStateView);
        filterChipGroup = findViewById(R.id.filterChipGroup);
    }

    private void setupRecyclerView() {
        roomList = new ArrayList<>();
        fullRoomList = new ArrayList<>();
        roomAdapter = new RoomAdapter(this, roomList, room -> {
            Intent intent = new Intent(RoomListActivity.this, RoomDetailActivity.class);
            intent.putExtra(Constants.KEY_ROOM_ID, room.getRoomId());
            startActivity(intent);
        });

        roomsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        roomsRecyclerView.setAdapter(roomAdapter);
    }

    private void setupListeners() {
        // Search Text Watcher
        searchEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    btnClearSearch.setVisibility(View.VISIBLE);
                } else {
                    btnClearSearch.setVisibility(View.GONE);
                }
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Clear Search
        btnClearSearch.setOnClickListener(v -> searchEt.setText(""));

        // GPS Button
        btnGps.setOnClickListener(v -> checkLocationPermissionAndLoad());

        // Chip Filters
        filterChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> applyFilters());
    }

    private void checkLocationPermissionAndLoad() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            detectLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                detectLocation();
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void detectLocation() {
        Toast.makeText(this, "Detecting location...", Toast.LENGTH_SHORT).show();
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                try {
                    List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                    if (addresses != null && !addresses.isEmpty()) {
                        String city = addresses.get(0).getLocality();
                        if (city != null) {
                            searchEt.setText(city);
                            tvLocationDetected.setText("Location Detected: " + city);
                            tvLocationDetected.setVisibility(View.VISIBLE);
                        }
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Failed to get city name", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Unable to detect location. Try enabling GPS.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void applyFilters() {
        String query = searchEt.getText().toString().toLowerCase().trim();
        List<String> selectedFeatures = getSelectedFeatures();

        roomList.clear();

        for (Room room : fullRoomList) {
            boolean matchesSearch = true;
            boolean matchesFeatures = true;

            // 1. Search Filter (ML Powered)
            if (!query.isEmpty()) {
                PropertyFilter mlFilter = mlSearchEngine.parseSearchQuery(query);
                boolean mlMatchInfoFound = false;

                // Price Check
                if (mlFilter.getMaxPrice() < Integer.MAX_VALUE) {
                    mlMatchInfoFound = true;
                    if (room.getPricePerMonth() > mlFilter.getMaxPrice()) matchesSearch = false;
                }

                // Beds Check
                if (mlFilter.getBedCount() != -1) {
                    mlMatchInfoFound = true;
                    if (room.getBedroomCount() != mlFilter.getBedCount()) matchesSearch = false;
                }

                // City Check
                if (mlFilter.getSelectedCities() != null && !mlFilter.getSelectedCities().isEmpty()) {
                    mlMatchInfoFound = true;
                    boolean cityMatch = false;
                    for (String city : mlFilter.getSelectedCities()) {
                        if (room.getCity() != null && room.getCity().equalsIgnoreCase(city)) {
                            cityMatch = true;
                            break;
                        }
                    }
                    if (!cityMatch) matchesSearch = false;
                }
                
                // ML Amenities Check (Extracted from query)
                if (mlFilter.getSelectedAmenities() != null && !mlFilter.getSelectedAmenities().isEmpty()) {
                    mlMatchInfoFound = true;
                     if (room.getFeatures() != null) {
                        for (String required : mlFilter.getSelectedAmenities()) {
                            boolean hasIt = false;
                            for (String f : room.getFeatures()) {
                                if (f.equalsIgnoreCase(required)) {
                                    hasIt = true; 
                                    break;
                                }
                            }
                            if (!hasIt) { matchesSearch = false; break; }
                        }
                    } else {
                        matchesSearch = false;
                    }
                }

                // Fallback to strict text match ONLY if no structured info was found
                if (!mlMatchInfoFound && matchesSearch) {
                    boolean titleMatch = room.getTitle() != null && room.getTitle().toLowerCase().contains(query);
                    boolean addressMatch = room.getAddress() != null && room.getAddress().toLowerCase().contains(query);
                    boolean cityMatch = room.getCity() != null && room.getCity().toLowerCase().contains(query);
                     boolean areaMatch = room.getArea() != null && room.getArea().toLowerCase().contains(query);
                
                    if (!titleMatch && !addressMatch && !cityMatch && !areaMatch) {
                        matchesSearch = false;
                    }
                }
            }

            // 2. Feature Filter (AND Logic)
            if (!selectedFeatures.isEmpty()) {
                List<String> roomFeatures = room.getFeatures(); // Assuming Room model has getFeatures()
                if (roomFeatures == null) {
                    matchesFeatures = false;
                } else {
                    for (String feature : selectedFeatures) {
                        if (!roomFeatures.contains(feature)) {
                            matchesFeatures = false;
                            break;
                        }
                    }
                }
            }

            if (matchesSearch && matchesFeatures) {
                roomList.add(room);
            }
        }

        roomAdapter.notifyDataSetChanged();
        updateEmptyState();
    }

    private List<String> getSelectedFeatures() {
        List<String> features = new ArrayList<>();
        // Check checked chips
        // Note: This relies on Chip IDs or Text matching Firestore values
        if (isChecked(R.id.chip_ac)) features.add("AC");
        if (isChecked(R.id.chip_wifi)) features.add("WiFi");
        if (isChecked(R.id.chip_meals)) features.add("Meals");
        if (isChecked(R.id.chip_furnished)) features.add("Furnished");
        if (isChecked(R.id.chip_laundry)) features.add("Laundry");
        return features;
    }
    
    private boolean isChecked(int id) {
        Chip chip = findViewById(id);
        return chip != null && chip.isChecked();
    }

    private void updateEmptyState() {
        if (roomList.isEmpty()) {
            roomsRecyclerView.setVisibility(View.GONE);
            emptyStateView.setVisibility(View.VISIBLE);
        } else {
            roomsRecyclerView.setVisibility(View.VISIBLE);
            emptyStateView.setVisibility(View.GONE);
        }
    }

    @Override
    protected void loadData() {
        Query query = FirebaseHelper.getDb().collection(Constants.COLLECTION_ROOMS);
                //.whereEqualTo("availabilityStatus", Constants.AVAILABLE); // Removed to show all rooms including booked

        query.get().addOnSuccessListener(queryDocumentSnapshots -> {
            fullRoomList.clear();
            for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                Room room = doc.toObject(Room.class);
                room.setRoomId(doc.getId());
                fullRoomList.add(room);
            }
            applyFilters(); // Initial filter
        }).addOnFailureListener(e -> {
            Toast.makeText(this, "Failed to load rooms", Toast.LENGTH_SHORT).show();
        });
    }
}
