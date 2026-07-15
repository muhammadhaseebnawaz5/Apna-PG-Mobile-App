package com.apna.pgapp.models;

/**
 * Result of sentiment analysis on a review.
 * Score ranges from -100 (very negative) to +100 (very positive).
 */
public class SentimentResult {
    private String sentiment; // POSITIVE, NEGATIVE, NEUTRAL
    private int score;        // -100 to +100
    private int positiveKeywords;
    private int negativeKeywords;

    public SentimentResult() {}

    // Getters and Setters
    public String getSentiment() { return sentiment; }
    public void setSentiment(String sentiment) { this.sentiment = sentiment; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getPositiveKeywords() { return positiveKeywords; }
    public void setPositiveKeywords(int positiveKeywords) { this.positiveKeywords = positiveKeywords; }

    public int getNegativeKeywords() { return negativeKeywords; }
    public void setNegativeKeywords(int negativeKeywords) { this.negativeKeywords = negativeKeywords; }

    public String getDominantSentiment() {
        return sentiment != null ? sentiment : "NEUTRAL";
    }

    public java.util.Map<String, Integer> getTopKeywords() {
        return new java.util.HashMap<>(); // Placeholder or implement logic
    }
}
