package com.apna.pgapp.activities;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.CityAdapter;
import com.apna.pgapp.models.PropertyFilter;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.slider.RangeSlider;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public class FilterActivity extends AppCompatActivity {

    private static final String TAG = "FilterActivity";
    private PropertyFilter filterData;
    private DecimalFormat currencyFormat = new DecimalFormat("#,###");

    // Views
    private RangeSlider priceSlider;
    private TextView tvPriceRange;
    private RecyclerView rvCities;
    private ImageView ivCityChevron;
    private LinearLayout layoutAmenities;
    private ImageView ivAmenitiesChevron;
    
    // Counters
    private View counterBeds, counterBaths;
    
    // Amenities
    private MaterialCheckBox cbWifi, cbParking, cbAC, cbKitchen, cbFurnished, cbGym, cbPool, cbSecurity, cbElevator, cbGarden;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_filter);

        filterData = new PropertyFilter();
        initViews();
        setupPriceSlider();
        setupCityChips();
        setupRoomCounters();
        setupExpandableSections();
        setupActionButtons();

        if (savedInstanceState != null) {
            filterData = (PropertyFilter) savedInstanceState.getSerializable("filter_data");
            updateUIFromModel();
        }
    }

    private void initViews() {
        priceSlider = findViewById(R.id.priceSlider);
        tvPriceRange = findViewById(R.id.tvPriceRange);
        rvCities = findViewById(R.id.rvCities);
        ivCityChevron = findViewById(R.id.ivCityChevron);
        layoutAmenities = findViewById(R.id.layoutAmenities);
        ivAmenitiesChevron = findViewById(R.id.ivAmenitiesChevron);

        counterBeds = findViewById(R.id.counterBeds);
        counterBaths = findViewById(R.id.counterBaths);

        cbWifi = findViewById(R.id.cbWifi);
        cbParking = findViewById(R.id.cbParking);
        cbAC = findViewById(R.id.cbAC);
        cbKitchen = findViewById(R.id.cbKitchen);
        cbFurnished = findViewById(R.id.cbFurnished);
        cbGym = findViewById(R.id.cbGym);
        cbPool = findViewById(R.id.cbPool);
        cbSecurity = findViewById(R.id.cbSecurity);
        cbElevator = findViewById(R.id.cbElevator);
        cbGarden = findViewById(R.id.cbGarden);
    }

    private void setupPriceSlider() {
        priceSlider.addOnChangeListener((slider, value, fromUser) -> {
            List<Float> values = slider.getValues();
            int min = values.get(0).intValue();
            int max = values.get(1).intValue();
            filterData.setMinPrice(min);
            filterData.setMaxPrice(max);
            tvPriceRange.setText("PKR " + currencyFormat.format(min) + " - PKR " + currencyFormat.format(max));
        });
    }

    private void setupCityChips() {
        String[] citiesArray = getResources().getStringArray(R.array.cities_array);
        CityAdapter adapter = new CityAdapter(this, Arrays.asList(citiesArray), filterData.getSelectedCities());
        rvCities.setLayoutManager(new GridLayoutManager(this, 3));
        rvCities.setAdapter(adapter);
    }

    private void setupRoomCounters() {
        setupCounter(counterBeds, "Beds", value -> filterData.setBedCount(value));
        setupCounter(counterBaths, "Bathrooms", value -> filterData.setBathCount(value));
    }

    private void setupCounter(View counterView, String label, OnCounterChangedListener listener) {
        MaterialButton btnMinus = counterView.findViewById(R.id.btnMinus);
        MaterialButton btnPlus = counterView.findViewById(R.id.btnPlus);
        TextView tvCount = counterView.findViewById(R.id.tvCount);

        final int[] count = {-1}; // -1 for Any

        btnPlus.setOnClickListener(v -> {
            if (count[0] < 5) {
                count[0]++;
                updateCounterText(tvCount, count[0]);
                listener.onChanged(count[0]);
            }
        });

        btnMinus.setOnClickListener(v -> {
            if (count[0] > -1) {
                count[0]--;
                updateCounterText(tvCount, count[0]);
                listener.onChanged(count[0]);
            }
        });
        
        updateCounterText(tvCount, count[0]);
    }

    private void updateCounterText(TextView tv, int count) {
        if (count == -1) {
            tv.setText("Any");
        } else if (count == 5) {
            tv.setText("5+");
        } else {
            tv.setText(String.valueOf(count));
        }
    }

    private void setupExpandableSections() {
        findViewById(R.id.sectionCityHeader).setOnClickListener(v -> {
            toggleSection(rvCities, ivCityChevron);
        });

        findViewById(R.id.sectionAmenitiesHeader).setOnClickListener(v -> {
            toggleSection(layoutAmenities, ivAmenitiesChevron);
        });
    }

    private void toggleSection(View section, ImageView chevron) {
        if (section.getVisibility() == View.VISIBLE) {
            section.setVisibility(View.GONE);
            rotateChevron(chevron, 0);
        } else {
            section.setVisibility(View.VISIBLE);
            rotateChevron(chevron, 180);
        }
    }

    private void rotateChevron(ImageView chevron, float toDegrees) {
        ObjectAnimator.ofFloat(chevron, "rotation", toDegrees)
                .setDuration(300)
                .start();
    }

    private void setupActionButtons() {
        findViewById(R.id.btnClear).setOnClickListener(v -> clearFilters());
        findViewById(R.id.btnApply).setOnClickListener(v -> applyFilters());
    }

    private void applyFilters() {
        collectAmenities();
        Log.d(TAG, "Applied Filters: " + filterData.getMinPrice() + " - " + filterData.getMaxPrice());
        Log.d(TAG, "Cities: " + filterData.getSelectedCities());
        Log.d(TAG, "Beds: " + filterData.getBedCount() + ", Baths: " + filterData.getBathCount());
        Log.d(TAG, "Amenities: " + filterData.getSelectedAmenities());
        
        Toast.makeText(this, "Filters Applied", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void collectAmenities() {
        HashSet<String> selected = new HashSet<>();
        if (cbWifi.isChecked()) selected.add("WiFi");
        if (cbParking.isChecked()) selected.add("Parking");
        if (cbAC.isChecked()) selected.add("AC");
        if (cbKitchen.isChecked()) selected.add("Kitchen");
        if (cbFurnished.isChecked()) selected.add("Furnished");
        if (cbGym.isChecked()) selected.add("Gym");
        if (cbPool.isChecked()) selected.add("Swimming Pool");
        if (cbSecurity.isChecked()) selected.add("Security");
        if (cbElevator.isChecked()) selected.add("Elevator");
        if (cbGarden.isChecked()) selected.add("Garden");
        filterData.setSelectedAmenities(selected);
    }

    private void clearFilters() {
        filterData = new PropertyFilter();
        updateUIFromModel();
        Toast.makeText(this, "Filters Cleared", Toast.LENGTH_SHORT).show();
    }

    private void updateUIFromModel() {
        priceSlider.setValues((float) filterData.getMinPrice(), (float) filterData.getMaxPrice());
        tvPriceRange.setText("PKR " + currencyFormat.format(filterData.getMinPrice()) + " - PKR " + currencyFormat.format(filterData.getMaxPrice()));
        
        setupCityChips(); // Refresh adapter
        
        updateCounterText(counterBeds.findViewById(R.id.tvCount), filterData.getBedCount());
        updateCounterText(counterBaths.findViewById(R.id.tvCount), filterData.getBathCount());

        HashSet<String> amenities = filterData.getSelectedAmenities();
        cbWifi.setChecked(amenities.contains("WiFi"));
        cbParking.setChecked(amenities.contains("Parking"));
        cbAC.setChecked(amenities.contains("AC"));
        cbKitchen.setChecked(amenities.contains("Kitchen"));
        cbFurnished.setChecked(amenities.contains("Furnished"));
        cbGym.setChecked(amenities.contains("Gym"));
        cbPool.setChecked(amenities.contains("Swimming Pool"));
        cbSecurity.setChecked(amenities.contains("Security"));
        cbElevator.setChecked(amenities.contains("Elevator"));
        cbGarden.setChecked(amenities.contains("Garden"));
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        collectAmenities();
        outState.putSerializable("filter_data", filterData);
    }

    interface OnCounterChangedListener {
        void onChanged(int value);
    }
}
