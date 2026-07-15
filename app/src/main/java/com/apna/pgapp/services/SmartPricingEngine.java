package com.apna.pgapp.services;

import com.apna.pgapp.models.PriceRecommendation;
import com.apna.pgapp.models.Room;

import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Smart Pricing Engine
 * Predicts optimal rental price based on location, features, amenities,
 * seasonal demand, and market competition.
 */
public class SmartPricingEngine {

    private static final Map<String, Double> CITY_MULTIPLIERS = new HashMap<>();
    static {
        CITY_MULTIPLIERS.put("Karachi", 1.2);
        CITY_MULTIPLIERS.put("Lahore", 1.15);
        CITY_MULTIPLIERS.put("Islamabad", 1.3);
        CITY_MULTIPLIERS.put("Rawalpindi", 1.1);
        CITY_MULTIPLIERS.put("Faisalabad", 0.9);
        CITY_MULTIPLIERS.put("Multan", 0.85);
        CITY_MULTIPLIERS.put("Peshawar", 0.8);
        CITY_MULTIPLIERS.put("Quetta", 0.75);
        CITY_MULTIPLIERS.put("Hyderabad", 0.85);
        CITY_MULTIPLIERS.put("Sialkot", 0.9);
    }

    /**
     * Predicts the optimal monthly rent for a property.
     */
    public double predictOptimalPrice(Room room) {
        double basePrice;

        // 1. Location-based base price
        double locationMultiplier = getLocationMultiplier(room.getCity());
        basePrice = 20000 * locationMultiplier; // Base: PKR 20,000

        // 2. Room count adjustment
        basePrice += (room.getBedroomCount() * 5000);
        basePrice += (room.getBathroomCount() * 3000);

        // 3. Amenities premium
        List<String> features = room.getFeatures();
        if (features != null) {
            for (String feature : features) {
                String lower = feature.toLowerCase();
                if (lower.contains("parking"))        basePrice += 2000;
                if (lower.contains("furnished"))      basePrice += 8000;
                if (lower.contains("ac") || lower.contains("air condition")) basePrice += 3000;
                if (lower.contains("wifi") || lower.contains("internet"))     basePrice += 1000;
                if (lower.contains("gym"))            basePrice += 4000;
                if (lower.contains("pool") || lower.contains("swimming"))     basePrice += 5000;
                if (lower.contains("garden"))         basePrice += 2000;
                if (lower.contains("security"))       basePrice += 1500;
                if (lower.contains("generator"))      basePrice += 2500;
                if (lower.contains("elevator") || lower.contains("lift"))     basePrice += 1500;
            }
        }

        // 4. Seasonal adjustment
        int month = Calendar.getInstance().get(Calendar.MONTH);
        if (month >= 5 && month <= 7) { // June-August (peak season - summer)
            basePrice *= 1.10;
        } else if (month == 11 || month == 0) { // Dec-Jan (winter peak)
            basePrice *= 1.05;
        }

        // 5. Rating bonus
        if (room.getRating() >= 4.5) {
            basePrice *= 1.08;
        } else if (room.getRating() >= 4.0) {
            basePrice *= 1.05;
        }

        // Round to nearest 1000
        return Math.round(basePrice / 1000.0) * 1000;
    }

    /**
     * Returns a full price recommendation with min/max range and advisory.
     */
    public PriceRecommendation getPriceRecommendation(Room room) {
        double optimal = predictOptimalPrice(room);

        PriceRecommendation recommendation = new PriceRecommendation();
        recommendation.setOptimalPrice(optimal);
        recommendation.setMinPrice(optimal * 0.9);  // -10%
        recommendation.setMaxPrice(optimal * 1.15);  // +15%
        recommendation.setConfidence(85);

        double currentPrice = room.getPricePerMonth();
        if (currentPrice > 0) {
            if (currentPrice < optimal * 0.8) {
                long difference = Math.round(optimal - currentPrice);
                recommendation.setMessage("Your price is too low! You could earn PKR " +
                        difference + " more per month.");
            } else if (currentPrice > optimal * 1.2) {
                recommendation.setMessage("Your price might be too high. Consider reducing to PKR " +
                        Math.round(optimal) + " for faster booking.");
            } else {
                recommendation.setMessage("Your pricing is competitive! Keep it up.");
            }
        } else {
            recommendation.setMessage("We recommend setting the price at PKR " +
                    Math.round(optimal) + " per month.");
        }

        return recommendation;
    }

    private double getLocationMultiplier(String city) {
        if (city == null) return 1.0;
        // Try exact match first, then case-insensitive
        Double multiplier = CITY_MULTIPLIERS.get(city);
        if (multiplier != null) return multiplier;

        for (Map.Entry<String, Double> entry : CITY_MULTIPLIERS.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(city)) {
                return entry.getValue();
            }
        }
        return 1.0;
    }
}
