package com.apna.pgapp.models;

import java.util.ArrayList;
import java.util.List;

public class PaymentVerificationResult {
    private boolean isApproved;
    private double confidenceScore;
    private String detectedAmount;
    private String detectedDate;
    private String message;
    private List<String> issues;

    public PaymentVerificationResult() {
        this.issues = new ArrayList<>();
    }

    public void addIssue(String issue) {
        if (issues == null) issues = new ArrayList<>();
        issues.add(issue);
    }

    // Getters and Setters
    public boolean isApproved() { return isApproved; }
    public void setApproved(boolean approved) { isApproved = approved; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getDetectedAmount() { return detectedAmount; }
    public void setDetectedAmount(String detectedAmount) { this.detectedAmount = detectedAmount; }

    public String getDetectedDate() { return detectedDate; }
    public void setDetectedDate(String detectedDate) { this.detectedDate = detectedDate; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public List<String> getIssues() { return issues; }
    public void setIssues(List<String> issues) { this.issues = issues; }
}
