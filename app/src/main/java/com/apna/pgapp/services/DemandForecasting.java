package com.apna.pgapp.services;

import android.util.Log;

import com.apna.pgapp.models.ForecastResult;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Demand Forecasting
 * Predicts future rental demand per city based on booking history.
 * Analyzes month-over-month growth for trend determination.
 */
public class DemandForecasting {

    private static final String TAG = "DemandForecasting";
    private final FirebaseFirestore db;

    public interface ForecastCallback {
        void onForecastReady(ForecastResult result);
        void onError(String error);
    }

    public DemandForecasting() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Predicts demand for a given city by analyzing recent booking counts.
     */
    public void predictDemand(String city, ForecastCallback callback) {
        // Get bookings from last 90 days in this city
        long ninetyDaysAgo = System.currentTimeMillis() - (90L * 24 * 60 * 60 * 1000);

        db.collection("bookings")
                .whereGreaterThan("timestamp", ninetyDaysAgo)
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    // Group bookings by month that match the city
                    Map<String, Integer> monthlyBookings = new LinkedHashMap<>();
                    SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy-MM", Locale.US);

                    int totalCityBookings = 0;

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        String roomLocation = doc.getString("roomLocation");
                        if (roomLocation != null && roomLocation.toLowerCase().contains(city.toLowerCase())) {
                            Long timestamp = doc.getLong("timestamp");
                            if (timestamp != null) {
                                String monthKey = monthFormat.format(new Date(timestamp));
                                monthlyBookings.put(monthKey,
                                        monthlyBookings.getOrDefault(monthKey, 0) + 1);
                                totalCityBookings++;
                            }
                        }
                    }

                    // Calculate growth
                    double avgGrowth = calculateAverageGrowth(monthlyBookings);

                    // Build result
                    ForecastResult result = new ForecastResult();
                    result.setCity(city);
                    result.setCurrentDemand(totalCityBookings);
                    result.setPredictedGrowth(avgGrowth);

                    if (avgGrowth > 10) {
                        result.setTrend("RISING");
                        result.setMessage("Demand is increasing in " + city +
                                "! Great time to list properties. Expected growth: " +
                                String.format(Locale.US, "%.1f%%", avgGrowth));
                    } else if (avgGrowth < -10) {
                        result.setTrend("FALLING");
                        result.setMessage("Demand is decreasing in " + city +
                                ". Consider competitive pricing. Change: " +
                                String.format(Locale.US, "%.1f%%", avgGrowth));
                    } else {
                        result.setTrend("STABLE");
                        result.setMessage("Demand is stable in " + city + ". Market is balanced.");
                    }

                    callback.onForecastReady(result);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch bookings", e);
                    callback.onError("Failed to analyze demand: " + e.getMessage());
                });
    }

    private double calculateAverageGrowth(Map<String, Integer> monthlyData) {
        if (monthlyData.size() < 2) return 0;

        int[] values = new int[monthlyData.size()];
        int i = 0;
        for (int count : monthlyData.values()) {
            values[i++] = count;
        }

        double totalGrowth = 0;
        int periods = 0;
        for (int j = 1; j < values.length; j++) {
            if (values[j - 1] > 0) {
                totalGrowth += ((values[j] - values[j - 1]) * 100.0 / values[j - 1]);
                periods++;
            }
        }

        return periods > 0 ? totalGrowth / periods : 0;
    }
}
