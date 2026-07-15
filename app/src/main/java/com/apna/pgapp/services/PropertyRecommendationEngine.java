package com.apna.pgapp.services;

import android.util.Log;

import com.apna.pgapp.models.PropertyScore;
import com.apna.pgapp.models.Room;
import com.apna.pgapp.models.UserPreferences;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Property Recommendation Engine
 * Scores all available rooms against a tenant's preferences and returns
 * the top 10 personalized recommendations via callback.
 *
 * Scoring weights:
 *  - Price match:   40%
 *  - Location:      30%
 *  - Room type:     15%
 *  - Amenities:     10%
 *  - Popularity:     5%
 */
public class PropertyRecommendationEngine {

    private static final String TAG = "RecommendationEngine";
    private final FirebaseFirestore db;

    public interface RecommendationCallback {
        void onRecommendationsReady(List<Room> recommended);
        void onError(String error);
    }

    public PropertyRecommendationEngine() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Fetches user preferences from Firestore, then scores all available rooms.
     */
    public void getRecommendedProperties(String userId, RecommendationCallback callback) {
        // Step 1: Load user preferences
        db.collection("users").document(userId)
                .collection("preferences").document("current")
                .get()
                .addOnSuccessListener(doc -> {
                    UserPreferences prefs = new UserPreferences();
                    if (doc.exists()) {
                        Number minB = doc.getDouble("minBudget");
                        Number maxB = doc.getDouble("maxBudget");
                        if (minB != null) prefs.setMinBudget(minB.doubleValue());
                        if (maxB != null) prefs.setMaxBudget(maxB.doubleValue());

                        List<String> cities = (List<String>) doc.get("cities");
                        if (cities != null) prefs.setPreferredCities(cities);

                        Long beds = doc.getLong("beds");
                        if (beds != null) prefs.setPreferredBeds(beds.intValue());

                        List<String> amenities = (List<String>) doc.get("amenities");
                        if (amenities != null) prefs.setPreferredAmenities(amenities);
                    }

                    // Step 2: Score all available rooms
                    scoreAllProperties(prefs, callback);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load preferences", e);
                    // Fall back to default preferences
                    scoreAllProperties(new UserPreferences(), callback);
                });
    }

    /**
     * Overload: recommend with explicit preferences (no Firestore read needed).
     */
    public void getRecommendedProperties(UserPreferences prefs, RecommendationCallback callback) {
        scoreAllProperties(prefs, callback);
    }

    private void scoreAllProperties(UserPreferences prefs, RecommendationCallback callback) {
        db.collection("rooms")
                .whereEqualTo("availabilityStatus", "available")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<PropertyScore> scored = new ArrayList<>();

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Room room = doc.toObject(Room.class);
                        if (room != null) {
                            room.setRoomId(doc.getId());
                            double score = calculateScore(room, prefs);
                            scored.add(new PropertyScore(room, score));
                        }
                    }

                    // Sort descending by score
                    Collections.sort(scored);

                    // Return top 10
                    List<Room> recommended = new ArrayList<>();
                    for (int i = 0; i < Math.min(10, scored.size()); i++) {
                        recommended.add(scored.get(i).getRoom());
                    }

                    callback.onRecommendationsReady(recommended);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load rooms", e);
                    callback.onError("Failed to load properties: " + e.getMessage());
                });
    }

    /**
     * Computes a 0-100 recommendation score for a room against user preferences.
     */
    private double calculateScore(Room room, UserPreferences prefs) {
        double score = 0;

        // 1. Price Match (40%)
        double price = room.getPricePerMonth();
        if (price >= prefs.getMinBudget() && price <= prefs.getMaxBudget()) {
            score += 40;
        } else {
            double priceDiff = Math.min(
                    Math.abs(price - prefs.getMinBudget()),
                    Math.abs(price - prefs.getMaxBudget())
            );
            score += Math.max(0, 40 - (priceDiff / 1000));
        }

        // 2. Location Match (30%)
        List<String> preferredCities = prefs.getPreferredCities();
        if (preferredCities != null && !preferredCities.isEmpty()) {
            for (String city : preferredCities) {
                if (city.equalsIgnoreCase(room.getCity())) {
                    score += 30;
                    break;
                }
            }
        } else {
            score += 15; // No preference = neutral score
        }

        // 3. Room Type Match (15%)
        int prefBeds = prefs.getPreferredBeds();
        if (prefBeds < 0) {
            score += 7.5; // "Any" = neutral
        } else if (room.getBedroomCount() == prefBeds) {
            score += 15;
        } else {
            int diff = Math.abs(room.getBedroomCount() - prefBeds);
            score += Math.max(0, 15 - (diff * 5));
        }

        // 4. Amenities Match (10%)
        List<String> prefAmenities = prefs.getPreferredAmenities();
        List<String> roomFeatures = room.getFeatures();
        if (prefAmenities != null && !prefAmenities.isEmpty() && roomFeatures != null) {
            int matched = 0;
            for (String amenity : prefAmenities) {
                for (String feature : roomFeatures) {
                    if (feature.equalsIgnoreCase(amenity)) {
                        matched++;
                        break;
                    }
                }
            }
            score += (matched * 10.0 / prefAmenities.size());
        } else {
            score += 5; // Neutral
        }

        // 5. Popularity Bonus (5%)
        score += Math.min(5, room.getReviewCount() * 0.5);

        return score;
    }

    /**
     * Saves/updates user preferences to Firestore for future recommendations.
     */
    public void saveUserPreferences(String userId, UserPreferences prefs) {
        db.collection("users").document(userId)
                .collection("preferences").document("current")
                .set(prefs)
                .addOnSuccessListener(aVoid -> Log.d(TAG, "Preferences saved"))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to save preferences", e));
    }
    /**
     * Finds properties similar to the target room (same city, similar price/size).
     */
    public void findSimilarProperties(Room targetRoom, RecommendationCallback callback) {
        if (targetRoom == null || targetRoom.getCity() == null) {
            callback.onError("Invalid target room");
            return;
        }

        db.collection("rooms")
                .whereEqualTo("city", targetRoom.getCity())
                .whereEqualTo("availabilityStatus", "available")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<PropertyScore> scored = new ArrayList<>();

                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        Room room = doc.toObject(Room.class);
                        if (room != null && !doc.getId().equals(targetRoom.getRoomId())) { // Exclude self
                            room.setRoomId(doc.getId());
                            double similarity = calculateSimilarity(targetRoom, room);
                            scored.add(new PropertyScore(room, similarity));
                        }
                    }

                    // Sort descending by similarity
                    Collections.sort(scored);

                    // Return top 5
                    List<Room> similar = new ArrayList<>();
                    for (int i = 0; i < Math.min(5, scored.size()); i++) {
                        similar.add(scored.get(i).getRoom());
                    }

                    callback.onRecommendationsReady(similar);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to load similar rooms", e);
                    callback.onError("Failed to load similar properties: " + e.getMessage());
                });
    }

    private double calculateSimilarity(Room target, Room candidate) {
        double score = 0;
        
        // Price Similarity (40%)
        double priceDiff = Math.abs(target.getPricePerMonth() - candidate.getPricePerMonth());
        double percentDiff = priceDiff / target.getPricePerMonth();
        if (percentDiff <= 0.1) score += 40; // Within 10%
        else if (percentDiff <= 0.2) score += 20; // Within 20%
        else if (percentDiff <= 0.3) score += 10;
        
        // Bedroom Match (30%)
        if (target.getBedroomCount() == candidate.getBedroomCount()) score += 30;
        else if (Math.abs(target.getBedroomCount() - candidate.getBedroomCount()) == 1) score += 15;

        // Amenities Overlap (30%)
        List<String> targetFeatures = target.getFeatures();
        List<String> candidateFeatures = candidate.getFeatures();
        
        if (targetFeatures != null && candidateFeatures != null && !targetFeatures.isEmpty()) {
            int matches = 0;
            for (String f : targetFeatures) {
                if (candidateFeatures.contains(f)) matches++;
            }
            score += (matches * 30.0 / targetFeatures.size());
        }

        return score;
    }
}
