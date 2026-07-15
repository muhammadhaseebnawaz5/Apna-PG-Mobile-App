package com.apna.pgapp.services;

import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.util.Log;

import com.apna.pgapp.models.ImageAnalysisResult;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.label.ImageLabel;
import com.google.mlkit.vision.label.ImageLabeler;
import com.google.mlkit.vision.label.ImageLabeling;
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Image Analysis Service using Firebase ML Kit.
 * Detects amenities from property photos and checks for suspicious content
 * (watermarks, phone numbers).
 */
public class ImageAnalysisService {

    private static final String TAG = "ImageAnalysisService";
    private final ImageLabeler labeler;
    private final TextRecognizer textRecognizer;

    public interface AnalysisCallback {
        void onSuccess(ImageAnalysisResult result);
        void onError(String error);
    }

    public interface TextDetectionCallback {
        void onTextDetected(String text, boolean suspicious);
        void onError(String error);
    }

    public ImageAnalysisService() {
        labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS);
        textRecognizer = TextRecognition.getClient(new TextRecognizerOptions.Builder().build());
    }

    /**
     * Analyzes a property image from URL for amenity detection and quality.
     */
    public void analyzePropertyImage(String imageUrl, AnalysisCallback callback) {
        Picasso.get().load(imageUrl).into(new Target() {
            @Override
            public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                InputImage image = InputImage.fromBitmap(bitmap, 0);

                labeler.process(image)
                        .addOnSuccessListener(labels -> {
                            List<String> detectedFeatures = new ArrayList<>();

                            for (ImageLabel label : labels) {
                                if (label.getConfidence() > 0.7f) {
                                    detectedFeatures.add(label.getText());
                                }
                            }

                            ImageAnalysisResult result = mapFeaturesToAmenities(detectedFeatures);
                            callback.onSuccess(result);
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Label detection failed", e);
                            callback.onError("Image analysis failed: " + e.getMessage());
                        });
            }

            @Override
            public void onBitmapFailed(Exception e, Drawable errorDrawable) {
                callback.onError("Failed to load image from URL");
            }

            @Override
            public void onPrepareLoad(Drawable placeHolderDrawable) {}
        });
    }

    /**
     * Analyzes a bitmap directly (e.g., from camera capture).
     */
    public void analyzePropertyBitmap(Bitmap bitmap, AnalysisCallback callback) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);

        labeler.process(image)
                .addOnSuccessListener(labels -> {
                    List<String> detectedFeatures = new ArrayList<>();
                    for (ImageLabel label : labels) {
                        if (label.getConfidence() > 0.7f) {
                            detectedFeatures.add(label.getText());
                        }
                    }
                    ImageAnalysisResult result = mapFeaturesToAmenities(detectedFeatures);
                    callback.onSuccess(result);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Label detection failed", e);
                    callback.onError("Image analysis failed: " + e.getMessage());
                });
    }

    /**
     * Alias for analyzePropertyBitmap to match AddRoomActivity usage.
     */
    public void analyzeImage(Bitmap bitmap, AnalysisCallback callback) {
        analyzePropertyBitmap(bitmap, callback);
    }

    private ImageAnalysisResult mapFeaturesToAmenities(List<String> features) {
        ImageAnalysisResult result = new ImageAnalysisResult();
        Set<String> amenities = new HashSet<>();

        for (String feature : features) {
            String lower = feature.toLowerCase();

            if (lower.contains("bed") || lower.contains("bedroom")) {
                amenities.add("Bedroom");
            }
            if (lower.contains("kitchen") || lower.contains("stove") || lower.contains("oven")) {
                amenities.add("Kitchen");
            }
            if (lower.contains("bathroom") || lower.contains("toilet") || lower.contains("shower")) {
                amenities.add("Bathroom");
            }
            if (lower.contains("sofa") || lower.contains("couch") || lower.contains("furniture")) {
                amenities.add("Furnished");
            }
            if (lower.contains("pool") || lower.contains("swimming")) {
                amenities.add("Swimming Pool");
            }
            if (lower.contains("car") || lower.contains("vehicle") || lower.contains("garage")) {
                amenities.add("Parking");
            }
            if (lower.contains("gym") || lower.contains("treadmill") || lower.contains("exercise")) {
                amenities.add("Gym");
            }
            if (lower.contains("garden") || lower.contains("plant") || lower.contains("lawn")) {
                amenities.add("Garden");
            }
            if (lower.contains("air condition") || lower.contains("ac")) {
                amenities.add("AC");
            }
        }

        result.setDetectedAmenities(new ArrayList<>(amenities));
        result.setConfidence(85);

        // Quality assessment based on detectable features
        if (features.size() < 3) {
            result.setQualityScore(40);
            result.setQualityMessage("Image quality is poor. Please upload clearer photos.");
        } else if (features.size() < 7) {
            result.setQualityScore(70);
            result.setQualityMessage("Image quality is average.");
        } else {
            result.setQualityScore(95);
            result.setQualityMessage("Excellent image quality!");
        }

        return result;
    }

    /**
     * Detects text in an image - useful for finding watermarks or phone numbers.
     */
    public void detectTextInImage(String imageUrl, TextDetectionCallback callback) {
        Picasso.get().load(imageUrl).into(new Target() {
            @Override
            public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                InputImage image = InputImage.fromBitmap(bitmap, 0);

                textRecognizer.process(image)
                        .addOnSuccessListener(visionText -> {
                            String fullText = visionText.getText();
                            boolean suspicious = checkForSuspiciousText(fullText);
                            callback.onTextDetected(fullText, suspicious);
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Text detection failed", e);
                            callback.onError("Text detection failed: " + e.getMessage());
                        });
            }

            @Override
            public void onBitmapFailed(Exception e, Drawable errorDrawable) {
                callback.onError("Failed to load image for text detection");
            }

            @Override
            public void onPrepareLoad(Drawable placeHolderDrawable) {}
        });
    }

    private boolean checkForSuspiciousText(String text) {
        if (text == null || text.isEmpty()) return false;

        String lower = text.toLowerCase();

        // Check for watermarks from other property websites
        if (lower.contains("zameen.com") || lower.contains("olx.com") ||
                lower.contains("lamudi") || lower.contains("graana") ||
                lower.contains("jagah.com")) {
            return true;
        }

        // Check for Pakistani phone numbers (03XX-XXXXXXX pattern)
        if (text.matches(".*03[0-9]{2}[\\s-]?[0-9]{7}.*")) {
            return true;
        }

        return false;
    }
}
