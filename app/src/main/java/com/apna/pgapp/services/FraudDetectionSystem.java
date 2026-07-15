package com.apna.pgapp.services;

import android.util.Log;

import com.apna.pgapp.models.FraudAnalysisResult;
import com.apna.pgapp.models.Room;
import com.apna.pgapp.models.User;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Fraud Detection System
 * Analyzes property listings and owner accounts for suspicious activity.
 * Risk scoring: LOW (0-39), MEDIUM (40-69), HIGH (70+)
 */
public class FraudDetectionSystem {

    private static final String TAG = "FraudDetection";
    private final FirebaseFirestore db;
    private final SmartPricingEngine pricingEngine;

    public interface FraudCheckCallback {
        void onResult(FraudAnalysisResult result);
        void onError(String error);
    }

    public FraudDetectionSystem() {
        this.db = FirebaseFirestore.getInstance();
        this.pricingEngine = new SmartPricingEngine();
    }

    /**
     * Full fraud analysis: checks listing + owner account.
     */
    public void analyzeProperty(Room room, String ownerId, FraudCheckCallback callback) {
        // First get owner info, then run analysis
        db.collection("users").document(ownerId)
                .get()
                .addOnSuccessListener(doc -> {
                    User owner = doc.exists() ? doc.toObject(User.class) : new User();
                    if (owner != null) owner.setUserId(ownerId);

                    // Count owner's total listings
                    db.collection("rooms")
                            .whereEqualTo("ownerId", ownerId)
                            .get()
                            .addOnSuccessListener(roomQuery -> {
                                int ownerPropertyCount = roomQuery.size();
                                FraudAnalysisResult result = runAnalysis(room, owner, ownerPropertyCount);
                                callback.onResult(result);
                            })
                            .addOnFailureListener(e -> {
                                // Run analysis without listing count
                                FraudAnalysisResult result = runAnalysis(room, owner, 0);
                                callback.onResult(result);
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to fetch owner", e);
                    callback.onError("Failed to verify owner: " + e.getMessage());
                });
    }

    /**
     * Quick analysis without async Firestore calls (for inline use).
     */
    public FraudAnalysisResult analyzePropertyQuick(Room room) {
        return runAnalysis(room, null, -1);
    }

    private FraudAnalysisResult runAnalysis(Room room, User owner, int ownerPropertyCount) {
        FraudAnalysisResult result = new FraudAnalysisResult();
        int riskScore = 0;

        // 1. Price Analysis - too good to be true?
        double marketPrice = pricingEngine.predictOptimalPrice(room);
        if (room.getPricePerMonth() > 0 && room.getPricePerMonth() < marketPrice * 0.5) {
            riskScore += 30;
            result.addWarning("Price is 50% below market rate - possible scam");
        } else if (room.getPricePerMonth() > 0 && room.getPricePerMonth() < marketPrice * 0.7) {
            riskScore += 10;
            result.addWarning("Price is significantly below market rate");
        }

        // 2. Image Analysis
        List<String> images = room.getImages();
        if (images == null || images.isEmpty()) {
            riskScore += 20;
            result.addWarning("No images uploaded");
        } else if (images.size() < 3) {
            riskScore += 15;
            result.addWarning("Very few images uploaded (" + images.size() + ")");
        }

        // 3. Description Analysis
        String desc = room.getDescription();
        if (desc != null) {
            String lower = desc.toLowerCase();

            // Suspicious keywords
            String[] suspiciousWords = {"urgent", "desperate", "pay advance",
                    "western union", "moneygram", "wire transfer",
                    "send money", "deposit first", "advance payment required"};
            for (String word : suspiciousWords) {
                if (lower.contains(word)) {
                    riskScore += 20;
                    result.addWarning("Suspicious keyword: \"" + word + "\"");
                    break; // Only count once
                }
            }

            // Contact info in description
            if (lower.contains("whatsapp") || lower.contains("03") ||
                    lower.contains("call me") || lower.contains("contact directly")) {
                riskScore += 15;
                result.addWarning("Direct contact info in description");
            }

            // Too short description
            if (desc.length() < 20) {
                riskScore += 10;
                result.addWarning("Description is too short");
            }
        } else {
            riskScore += 10;
            result.addWarning("No description provided");
        }

        // 4. Owner History
        if (ownerPropertyCount > 20) {
            riskScore += 10;
            result.addWarning("Owner has unusually high number of listings (" + ownerPropertyCount + ")");
        }

        // 5. New Owner Check
        if (owner != null && owner.getCreatedAt() > 0) {
            long accountAge = System.currentTimeMillis() - owner.getCreatedAt();
            long threeDays = 3L * 24 * 60 * 60 * 1000;
            if (accountAge < threeDays) {
                riskScore += 25;
                result.addWarning("Owner account created less than 3 days ago");
            }
        }

        // 6. Missing essential fields
        if (room.getTitle() == null || room.getTitle().trim().isEmpty()) {
            riskScore += 15;
            result.addWarning("Property title is missing");
        }
        if (room.getCity() == null || room.getCity().trim().isEmpty()) {
            riskScore += 10;
            result.addWarning("City/location not specified");
        }

        // Determine risk level and action
        if (riskScore >= 70) {
            result.setRiskLevel("HIGH");
            result.setAction("BLOCK_LISTING");
            result.setMessage("This listing has been flagged for admin review.");
        } else if (riskScore >= 40) {
            result.setRiskLevel("MEDIUM");
            result.setAction("REQUIRE_VERIFICATION");
            result.setMessage("Additional verification required before listing goes live.");
        } else {
            result.setRiskLevel("LOW");
            result.setAction("APPROVE");
            result.setMessage("Listing looks legitimate.");
        }

        result.setRiskScore(riskScore);
        return result;
    }

    /**
     * Saves a flagged listing to admin review queue in Firestore.
     */
    public void flagForAdminReview(Room room, FraudAnalysisResult result) {
        Map<String, Object> flag = new HashMap<>();
        flag.put("roomId", room.getRoomId());
        flag.put("ownerId", room.getOwnerId());
        flag.put("roomTitle", room.getTitle());
        flag.put("riskLevel", result.getRiskLevel());
        flag.put("riskScore", result.getRiskScore());
        flag.put("warnings", result.getWarnings());
        flag.put("action", result.getAction());
        flag.put("timestamp", System.currentTimeMillis());
        flag.put("status", "pending");

        db.collection("flagged_listings").add(flag)
                .addOnSuccessListener(ref -> Log.d(TAG, "Listing flagged: " + ref.getId()))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to flag listing", e));
    }
}
