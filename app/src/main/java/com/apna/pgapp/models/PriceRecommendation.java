package com.apna.pgapp.models;

/**
 * Holds smart pricing recommendation with optimal/min/max price,
 * confidence percentage, and advisory message.
 */
public class PriceRecommendation {
    private double optimalPrice;
    private double minPrice;
    private double maxPrice;
    private int confidence;
    private String message;

    public PriceRecommendation() {}

    public double getOptimalPrice() { return optimalPrice; }
    public void setOptimalPrice(double optimalPrice) { this.optimalPrice = optimalPrice; }

    public double getMinPrice() { return minPrice; }
    public void setMinPrice(double minPrice) { this.minPrice = minPrice; }

    public double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(double maxPrice) { this.maxPrice = maxPrice; }

    public int getConfidence() { return confidence; }
    public void setConfidence(int confidence) { this.confidence = confidence; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
