package com.apna.pgapp.models;

/**
 * Demand forecast result for a city.
 * Trend: RISING, STABLE, or FALLING.
 */
public class ForecastResult {
    private String city;
    private int currentDemand;
    private double predictedGrowth;
    private String trend;   // RISING, STABLE, FALLING
    private String message;

    public ForecastResult() {}

    // Getters and Setters
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public int getCurrentDemand() { return currentDemand; }
    public void setCurrentDemand(int currentDemand) { this.currentDemand = currentDemand; }

    public double getPredictedGrowth() { return predictedGrowth; }
    public void setPredictedGrowth(double predictedGrowth) { this.predictedGrowth = predictedGrowth; }

    public String getTrend() { return trend; }
    public void setTrend(String trend) { this.trend = trend; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
