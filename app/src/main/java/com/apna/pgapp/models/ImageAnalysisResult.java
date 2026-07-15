package com.apna.pgapp.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Result of ML Kit image analysis on a property photo.
 * Contains detected amenities, quality score, and confidence.
 */
public class ImageAnalysisResult {
    private List<String> detectedAmenities;
    private int qualityScore;
    private String qualityMessage;
    private int confidence;

    public ImageAnalysisResult() {
        this.detectedAmenities = new ArrayList<>();
    }

    // Getters and Setters
    public List<String> getDetectedAmenities() { return detectedAmenities; }
    public void setDetectedAmenities(List<String> detectedAmenities) { this.detectedAmenities = detectedAmenities; }

    public int getQualityScore() { return qualityScore; }
    public void setQualityScore(int qualityScore) { this.qualityScore = qualityScore; }

    public String getQualityMessage() { return qualityMessage; }
    public void setQualityMessage(String qualityMessage) { this.qualityMessage = qualityMessage; }

    public int getConfidence() { return confidence; }
    public void setConfidence(int confidence) { this.confidence = confidence; }
}
