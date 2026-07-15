package com.apna.pgapp.fragments.tenant;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.apna.pgapp.R;
import com.apna.pgapp.activities.RoomDetailActivity;
import com.apna.pgapp.activities.tenant.RoomListActivity;
import com.apna.pgapp.adapters.RoomAdapter;
import com.apna.pgapp.models.Room;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.apna.pgapp.services.PropertyRecommendationEngine;

public class TenantHomeFragment extends Fragment {
    
    private TextView greetingText;
    private ImageView userAvatar;
    private View searchBar; // Changed to View to match layout structure
    private ImageView filterIcon;
    
    private RecyclerView featuredRoomsRecyclerView;
    private RoomAdapter featuredAdapter;
    private List<Room> featuredList;

    private RecyclerView nearbyRecyclerView;
    private RoomAdapter nearbyAdapter;
    private List<Room> nearbyList;

    private RecyclerView recommendedRecyclerView; // New
    private RoomAdapter recommendedAdapter; // New
    private List<Room> recommendedList; // New
    private TextView tvRecommendedTitle, tvRecommendedSubtitle; // New
    private PropertyRecommendationEngine recommendationEngine; // New

    private Chip chipNearMe, chipAC, chipWifi;
    private FusedLocationProviderClient fusedLocationClient;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private String currentCity = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tenant_home, container, false);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());

        greetingText = view.findViewById(R.id.greetingText);
        userAvatar = view.findViewById(R.id.userAvatar);
        searchBar = view.findViewById(R.id.searchBar);
        filterIcon = view.findViewById(R.id.filterIcon);
        
        chipNearMe = view.findViewById(R.id.chipNearMe);
        chipAC = view.findViewById(R.id.chipAC);
        chipWifi = view.findViewById(R.id.chipWifi);
        
        // Recommended Views
        tvRecommendedTitle = view.findViewById(R.id.tvRecommendedTitle);
        tvRecommendedSubtitle = view.findViewById(R.id.tvRecommendedSubtitle);
        recommendedRecyclerView = view.findViewById(R.id.recommendedRecyclerView);

        featuredRoomsRecyclerView = view.findViewById(R.id.featuredRecyclerView);
        nearbyRecyclerView = view.findViewById(R.id.nearbyRecyclerView);
        
        recommendationEngine = new PropertyRecommendationEngine();

        // Setup Featured
        featuredList = new ArrayList<>();
        featuredAdapter = new RoomAdapter(requireContext(), featuredList, this::openRoomDetail);
        featuredRoomsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        featuredRoomsRecyclerView.setAdapter(featuredAdapter);

        // Setup Nearby
        nearbyList = new ArrayList<>();
        nearbyAdapter = new RoomAdapter(requireContext(), nearbyList, this::openRoomDetail);
        nearbyRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));
        nearbyRecyclerView.setAdapter(nearbyAdapter);

        searchBar.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), RoomListActivity.class));
        });

        setupChips();
        loadUserData();
        loadFeaturedRooms();
        
        // Load Recommendations
        loadRecommendations();
        
        // Initial load for "Near You" (default or empty)
        loadNearYouRooms(null);

        return view;
    }

    private void setupChips() {
        chipNearMe.setOnClickListener(v -> {
            if (chipNearMe.isChecked()) {
                checkLocationPermissionAndLoad();
            } else {
                loadNearYouRooms(null); // Reset filter
            }
        });
        
        // Other chips can be implemented similarly
    }

    private void checkLocationPermissionAndLoad() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getCurrentLocation();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(getContext(), "Location permission denied", Toast.LENGTH_SHORT).show();
                chipNearMe.setChecked(false);
            }
        }
    }


    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        // Use getCurrentLocation to force a fresh update
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                .addOnSuccessListener(requireActivity(), location -> {
                    if (location != null) {
                        getCityFromLocation(location);
                    } else {
                         Toast.makeText(getContext(), "Unable to get location", Toast.LENGTH_SHORT).show();
                         chipNearMe.setChecked(false);
                    }
                });
    }

    private void getCityFromLocation(Location location) {
        Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
            if (addresses != null && !addresses.isEmpty()) {
                currentCity = addresses.get(0).getLocality(); // Get City Name
                Toast.makeText(getContext(), "Location: " + currentCity, Toast.LENGTH_SHORT).show();
                loadNearYouRooms(currentCity);
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Error getting city name", Toast.LENGTH_SHORT).show();
        }
    }

    private void openRoomDetail(Room room) {
        Intent intent = new Intent(requireContext(), RoomDetailActivity.class);
        intent.putExtra(Constants.KEY_ROOM_ID, room.getRoomId());
        startActivity(intent);
    }

    private void loadUserData() {
        String userId = FirebaseHelper.getCurrentUserId();
        if (userId != null) {
            FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(userId)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            String name = doc.getString("name");
                            if (name != null && !name.isEmpty()) {
                                String firstName = name.split(" ")[0];
                                greetingText.setText("Hello, " + firstName);
                            }
                        }
                    });
        }
    }

    private void loadFeaturedRooms() {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_ROOMS)
                // .whereEqualTo("availabilityStatus", Constants.AVAILABLE) // Show all rooms
                .limit(5)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    featuredList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Room room = doc.toObject(Room.class);
                        room.setRoomId(doc.getId());
                        featuredList.add(room);
                    }
                    featuredAdapter.notifyDataSetChanged();
                });
    }

    private void loadNearYouRooms(@Nullable String city) {
        Query query = FirebaseHelper.getDb().collection(Constants.COLLECTION_ROOMS);
                // .whereEqualTo("availabilityStatus", Constants.AVAILABLE); // Show all rooms

        if (city != null) {
            query = query.whereEqualTo("city", city);
        }

        query.limit(10)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    nearbyList.clear();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                         Room room = doc.toObject(Room.class);
                         room.setRoomId(doc.getId());
                         nearbyList.add(room);
                    }
                    nearbyAdapter.notifyDataSetChanged();
                    
                    if (nearbyList.isEmpty() && city != null) {
                        Toast.makeText(getContext(), "No rooms found in " + city, Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                     Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadRecommendations() {
        String userId = FirebaseHelper.getCurrentUserId();
        if (userId == null) return;

        // Setup Adapter first
        recommendedList = new ArrayList<>();
        recommendedAdapter = new RoomAdapter(requireContext(), recommendedList, this::openRoomDetail);
        recommendedAdapter.setCustomLayout(R.layout.item_room_card_small); // Use small card
        recommendedRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        recommendedRecyclerView.setAdapter(recommendedAdapter);

        recommendationEngine.getRecommendedProperties(userId, new PropertyRecommendationEngine.RecommendationCallback() {
            @Override
            public void onRecommendationsReady(List<Room> recommended) {
                if (recommended != null && !recommended.isEmpty()) {
                    recommendedList.clear();
                    recommendedList.addAll(recommended);
                    recommendedAdapter.notifyDataSetChanged();
                    
                    tvRecommendedTitle.setVisibility(View.VISIBLE);
                    tvRecommendedSubtitle.setVisibility(View.VISIBLE);
                    recommendedRecyclerView.setVisibility(View.VISIBLE);
                } else {
                     tvRecommendedTitle.setVisibility(View.GONE);
                     tvRecommendedSubtitle.setVisibility(View.GONE);
                     recommendedRecyclerView.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String error) {
                 // Hide section on error or just log
                 tvRecommendedTitle.setVisibility(View.GONE);
                 tvRecommendedSubtitle.setVisibility(View.GONE);
                 recommendedRecyclerView.setVisibility(View.GONE);
            }
        });
    }
}
