package com.apna.pgapp.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Result of fraud detection analysis on a property listing.
 * Contains risk level, score, recommended action, and warning details.
 */
public class FraudAnalysisResult {
    private String riskLevel; // LOW, MEDIUM, HIGH
    private int riskScore;
    private String action;   // APPROVE, REQUIRE_VERIFICATION, BLOCK_LISTING
    private String message;
    private List<String> warnings;

    public FraudAnalysisResult() {
        this.warnings = new ArrayList<>();
    }

    public void addWarning(String warning) {
        if (warnings == null) warnings = new ArrayList<>();
        warnings.add(warning);
    }

    // Getters and Setters
    public String getRiskLevel() { return riskLevel; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }

    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int riskScore) { this.riskScore = riskScore; }

    public int getScore() { return riskScore; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }
}
