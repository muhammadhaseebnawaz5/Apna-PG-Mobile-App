package com.apna.pgapp.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;

public class PropertyFilter implements Serializable {
    private int minPrice;
    private int maxPrice;
    private ArrayList<String> selectedCities;
    private int bedCount; // -1 for "Any"
    private int bathCount; // -1 for "Any"
    private HashSet<String> selectedAmenities;

    public PropertyFilter() {
        this.minPrice = 0;
        this.maxPrice = Integer.MAX_VALUE;
        this.selectedCities = new ArrayList<>();
        this.bedCount = -1;
        this.bathCount = -1;
        this.selectedAmenities = new HashSet<>();
    }

    // Getters and Setters
    public int getMinPrice() { return minPrice; }
    public void setMinPrice(int minPrice) { this.minPrice = minPrice; }

    public int getMaxPrice() { return maxPrice; }
    public void setMaxPrice(int maxPrice) { this.maxPrice = maxPrice; }

    public ArrayList<String> getSelectedCities() { return selectedCities; }
    public void setSelectedCities(ArrayList<String> selectedCities) { this.selectedCities = selectedCities; }

    public int getBedCount() { return bedCount; }
    public void setBedCount(int bedCount) { this.bedCount = bedCount; }

    public int getBathCount() { return bathCount; }
    public void setBathCount(int bathCount) { this.bathCount = bathCount; }

    public HashSet<String> getSelectedAmenities() { return selectedAmenities; }
    public void setSelectedAmenities(HashSet<String> selectedAmenities) { this.selectedAmenities = selectedAmenities; }
}
