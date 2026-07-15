package com.apna.pgapp.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores tenant preferences for the recommendation engine.
 * Persisted in Firestore: users/{uid}/preferences/current
 */
public class UserPreferences {
    private double minBudget;
    private double maxBudget;
    private List<String> preferredCities;
    private int preferredBeds;
    private List<String> preferredAmenities;

    public UserPreferences() {
        this.minBudget = 0;
        this.maxBudget = 50000;
        this.preferredCities = new ArrayList<>();
        this.preferredBeds = -1; // Any
        this.preferredAmenities = new ArrayList<>();
    }

    // Getters and Setters
    public double getMinBudget() { return minBudget; }
    public void setMinBudget(double minBudget) { this.minBudget = minBudget; }

    public double getMaxBudget() { return maxBudget; }
    public void setMaxBudget(double maxBudget) { this.maxBudget = maxBudget; }

    public List<String> getPreferredCities() { return preferredCities; }
    public void setPreferredCities(List<String> preferredCities) { this.preferredCities = preferredCities; }

    public int getPreferredBeds() { return preferredBeds; }
    public void setPreferredBeds(int preferredBeds) { this.preferredBeds = preferredBeds; }

    public List<String> getPreferredAmenities() { return preferredAmenities; }
    public void setPreferredAmenities(List<String> preferredAmenities) { this.preferredAmenities = preferredAmenities; }
}
