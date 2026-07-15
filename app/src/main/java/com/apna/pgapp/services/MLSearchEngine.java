package com.apna.pgapp.services;

import android.text.TextUtils;

import com.apna.pgapp.models.PropertyFilter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service to parse natural language search queries and convert them into structured PropertyFilter objects.
 * Example queries: "2 bed apartment in Lahore under 20000", "rooms with wifi near Johar Town"
 */
public class MLSearchEngine {

    // Regex patterns for entity extraction
    private static final Pattern PRICE_PATTERN = Pattern.compile("under\\s+(\\d+)|(\\d+)\\s*(rs|pkr|rupees)", Pattern.CASE_INSENSITIVE);
    private static final Pattern BEDROOM_PATTERN = Pattern.compile("(\\d+)\\s*(bed|bedroom|bhk)", Pattern.CASE_INSENSITIVE);
    private static final Pattern CITY_PATTERN = Pattern.compile("\\b(lahore|karachi|islamabad|rawalpindi|faisalabad|multan)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern AMENITY_PATTERN = Pattern.compile("\\b(wifi|ac|parking|furnished|kitchen|laundry|tv|geyser)\\b", Pattern.CASE_INSENSITIVE);

    /**
     * Parses a natural language query string into a structured PropertyFilter object.
     *
     * @param query The user's search query (e.g., "shared room in Lahore with AC under 15000")
     * @return A PropertyFilter object with extracted criteria
     */
    public PropertyFilter parseSearchQuery(String query) {
        PropertyFilter filter = new PropertyFilter();
        if (TextUtils.isEmpty(query)) {
            return filter;
        }

        String lowerQuery = query.toLowerCase();

        // 1. Extract Price (Max Budget)
        Matcher priceMatcher = PRICE_PATTERN.matcher(lowerQuery);
        if (priceMatcher.find()) {
            String priceStr = priceMatcher.group(1) != null ? priceMatcher.group(1) : priceMatcher.group(2);
            try {
                filter.setMaxPrice(Integer.parseInt(priceStr));
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        // 2. Extract Bedroom Count
        Matcher bedMatcher = BEDROOM_PATTERN.matcher(lowerQuery);
        if (bedMatcher.find()) {
            try {
                filter.setBedCount(Integer.parseInt(bedMatcher.group(1)));
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        // 3. Extract Valid Cities
        Matcher cityMatcher = CITY_PATTERN.matcher(lowerQuery);
        ArrayList<String> cities = new ArrayList<>();
        while (cityMatcher.find()) {
            String city = capitalize(cityMatcher.group(1));
            if (!cities.contains(city)) {
                cities.add(city);
            }
        }
        if (!cities.isEmpty()) {
            filter.setSelectedCities(cities);
        }

        // 4. Extract Amenities
        Matcher amenityMatcher = AMENITY_PATTERN.matcher(lowerQuery);
        HashSet<String> amenities = new HashSet<>();
        while (amenityMatcher.find()) {
            String amenity = capitalize(amenityMatcher.group(1));
            // Map common terms to standard feature names if needed
            if (amenity.equalsIgnoreCase("Ac")) amenity = "Air Conditioning";
            if (amenity.equalsIgnoreCase("Tv")) amenity = "TV";
            amenities.add(amenity);
        }
        if (!amenities.isEmpty()) {
            filter.setSelectedAmenities(amenities);
        }

        // 5. Infer Sort Order (Simple heuristic)
        if (lowerQuery.contains("cheap") || lowerQuery.contains("lowest price")) {
            // Logic to handle sort order could be added to filter or handled by caller
        }

        return filter;
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }
}
