package com.apna.pgapp.services;

import com.apna.pgapp.models.PaymentVerificationResult;
import java.util.Random;

public class MLPaymentVerifier {

    /**
     * Simulates ML-based verification of a payment screenshot.
     * In a real app, this would use Cloud Vision API or ML Kit Text Recognition.
     */
    public PaymentVerificationResult verifyPayment(String imageUrl, String transactionId, double expectedAmount) {
        PaymentVerificationResult result = new PaymentVerificationResult();
        
        if (imageUrl == null || imageUrl.isEmpty()) {
            result.setApproved(false);
            result.setMessage("No receipt image provided.");
            result.addIssue("Missing receipt image.");
            return result;
        }

        // Simulate processing (randomized for demo purposes)
        // In reality, this would extract text from image and compare with transactionId and amount
        
        Random random = new Random();
        boolean isClear = random.nextDouble() > 0.1; // 90% chance image is clear
        boolean matchesAmount = random.nextDouble() > 0.1; // 90% chance amount matches
        
        if (!isClear) {
            result.setApproved(false);
            result.setConfidenceScore(0.4);
            result.setMessage("Image is blurry or unreadable.");
            result.addIssue("Low image quality.");
        } else if (!matchesAmount) {
            result.setApproved(false);
            result.setConfidenceScore(0.6);
            result.setMessage("Detected amount does not match expected amount.");
            result.addIssue("Amount mismatch.");
            result.setDetectedAmount("PKR " + (expectedAmount - 500)); // Simulate mismatch
        } else {
            result.setApproved(true);
            result.setConfidenceScore(0.95);
            result.setMessage("Payment verified successfully.");
            result.setDetectedAmount("PKR " + expectedAmount);
            result.setDetectedDate("2023-10-25"); // Mock date
        }
        
        // Check for duplicate transaction ID (Mock logic)
        // In real app, query DB
        if (transactionId != null && transactionId.length() < 5) {
             result.setApproved(false);
             result.setMessage("Invalid Transaction ID format.");
             result.addIssue("Transaction ID too short.");
        }

        return result;
    }
}
