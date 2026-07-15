package com.apna.pgapp.services;

import android.util.Log;

import com.apna.pgapp.models.SentimentResult;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Review Sentiment Analyzer
 * Analyzes review text for positive/negative sentiment using keyword matching.
 * Also flags suspicious reviews (spam, fake, low-quality).
 */
public class SentimentAnalyzer {

    private static final String TAG = "SentimentAnalyzer";
    private final FirebaseFirestore db;

    private static final String[] POSITIVE_WORDS = {
            "good", "great", "excellent", "amazing", "wonderful", "best",
            "clean", "beautiful", "spacious", "comfortable", "convenient",
            "helpful", "responsive", "recommended", "perfect", "loved",
            "fantastic", "awesome", "brilliant", "nice", "friendly",
            "superb", "outstanding", "neat", "well-maintained", "value",
            "acha", "behtareen", "zabardast", "shandar", "munasib"
    };

    private static final String[] NEGATIVE_WORDS = {
            "bad", "worst", "terrible", "awful", "poor", "dirty",
            "small", "cramped", "noisy", "expensive", "overpriced",
            "rude", "unhelpful", "disappointing", "broken", "old",
            "uncomfortable", "unsafe", "scam", "fraud", "avoid",
            "leaking", "insects", "cockroach", "mosquito", "smelly",
            "bura", "ganda", "bakwas", "mehnga", "kharab"
    };

    public SentimentAnalyzer() {
        this.db = FirebaseFirestore.getInstance();
    }

    /**
     * Analyzes a review's sentiment.
     */
    public SentimentResult analyzeSentiment(String reviewText) {
        SentimentResult result = new SentimentResult();

        if (reviewText == null || reviewText.trim().isEmpty()) {
            result.setSentiment("NEUTRAL");
            result.setScore(0);
            return result;
        }

        String lower = reviewText.toLowerCase();
        int positiveScore = 0;
        int negativeScore = 0;

        for (String word : POSITIVE_WORDS) {
            if (lower.contains(word)) positiveScore++;
        }

        for (String word : NEGATIVE_WORDS) {
            if (lower.contains(word)) negativeScore++;
        }

        int totalWords = positiveScore + negativeScore;
        if (totalWords == 0) {
            result.setSentiment("NEUTRAL");
            result.setScore(0);
        } else {
            double ratio = (positiveScore - negativeScore) / (double) totalWords;

            if (ratio > 0.3) {
                result.setSentiment("POSITIVE");
                result.setScore((int) (ratio * 100));
            } else if (ratio < -0.3) {
                result.setSentiment("NEGATIVE");
                result.setScore((int) (ratio * 100));
            } else {
                result.setSentiment("NEUTRAL");
                result.setScore(0);
            }
        }

        result.setPositiveKeywords(positiveScore);
        result.setNegativeKeywords(negativeScore);

        return result;
    }

    /**
     * Analyzes multiple reviews and returns an aggregated result.
     */
    public SentimentResult analyzeSentiment(List<String> reviews) {
        if (reviews == null || reviews.isEmpty()) {
            return analyzeSentiment("");
        }
        // For simplicity, join and analyze
        return analyzeSentiment(String.join(" ", reviews));
    }

    /**
     * Checks if a review is suspicious and flags it for moderation.
     * Returns true if the review was flagged.
     */
    public boolean flagSuspiciousReview(String reviewText, String userId, String roomId) {
        if (reviewText == null) return false;

        List<String> reasons = new ArrayList<>();

        // 1. Too short
        if (reviewText.length() < 20) {
            reasons.add("Review too short (" + reviewText.length() + " chars)");
        }

        // 2. All caps
        if (reviewText.length() > 10 && reviewText.equals(reviewText.toUpperCase())) {
            reasons.add("Written entirely in capital letters");
        }

        // 3. Repetitive text
        if (hasRepetitivePattern(reviewText)) {
            reasons.add("Repetitive content detected");
        }

        // 4. Spam keywords / links
        String lower = reviewText.toLowerCase();
        if (lower.contains("click here") || lower.contains("visit") ||
                lower.contains("http") || lower.contains("www.") ||
                lower.contains("buy now") || lower.contains("free money")) {
            reasons.add("Contains spam links or keywords");
        }

        if (!reasons.isEmpty()) {
            saveFlag(userId, roomId, reviewText, reasons);
            return true;
        }
        return false;
    }

    private boolean hasRepetitivePattern(String text) {
        String[] words = text.split("\\s+");
        if (words.length < 5) return false;

        Map<String, Integer> wordCount = new HashMap<>();
        for (String word : words) {
            String lower = word.toLowerCase();
            wordCount.put(lower, wordCount.getOrDefault(lower, 0) + 1);
        }

        for (int count : wordCount.values()) {
            if (count > words.length / 3) { // Same word > 33%
                return true;
            }
        }
        return false;
    }

    private void saveFlag(String userId, String roomId, String review, List<String> reasons) {
        Map<String, Object> flag = new HashMap<>();
        flag.put("userId", userId);
        flag.put("roomId", roomId);
        flag.put("reviewText", review);
        flag.put("reasons", reasons);
        flag.put("timestamp", System.currentTimeMillis());
        flag.put("status", "pending");

        db.collection("flagged_reviews").add(flag)
                .addOnSuccessListener(ref -> Log.d(TAG, "Review flagged: " + ref.getId()))
                .addOnFailureListener(e -> Log.e(TAG, "Failed to flag review", e));
    }
}
