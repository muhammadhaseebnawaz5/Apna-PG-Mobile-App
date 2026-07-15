package com.apna.pgapp.utils;

import android.net.Uri;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreSettings;
import com.google.firebase.firestore.Query;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

public class FirebaseHelper {
    public interface OverlapCallback {
        void onResult(boolean hasOverlap);
    }


    private static FirebaseAuth auth = FirebaseAuth.getInstance();
    private static FirebaseFirestore db;
    private static FirebaseStorage storage = FirebaseStorage.getInstance();

    static {
        db = FirebaseFirestore.getInstance();
        
        // 🌐 FULL CLOUD MODE - All services online (Auth, Firestore, Storage)
        // For university project demo - most reliable setup
        
// Log removed
        // Log removed
        
        FirebaseFirestoreSettings settings = new FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build();
        db.setFirestoreSettings(settings);
    }

    public static FirebaseAuth getAuth() {
        return auth;
    }

    public static FirebaseFirestore getDb() {
        return db;
    }

    public static FirebaseStorage getStorage() {
        return storage;
    }

    public static String getCurrentUserId() {
        return auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
    }

    public interface OnImageUploadFailure {
        void onFailure(String error);
    }

    public static void uploadImage(Uri imageUri, String folder, OnSuccessListener<String> onSuccess, OnImageUploadFailure onFailure) {
// Log removed
        
        String fileName = UUID.randomUUID().toString() + ".jpg";
        StorageReference ref = storage.getReference().child(folder + "/" + fileName);

// Log removed
        
        // Use a simpler, separated approach to avoid task chaining issues
        ref.putFile(imageUri).addOnSuccessListener(taskSnapshot -> {
// Log removed
            
            // Artificial delay to allow propagation (Eventual Consistency)
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                fetchDownloadUrlWithRetry(ref, 3, onSuccess, onFailure);
            }, 1000); // Wait 1 second before first URL fetch
            
        }).addOnFailureListener(e -> {
// Log removed
            if (onFailure != null) onFailure.onFailure("Upload failed: " + e.getMessage());
        });
    }

    private static void fetchDownloadUrlWithRetry(StorageReference ref, int retriesLeft, OnSuccessListener<String> onSuccess, OnImageUploadFailure onFailure) {
        ref.getDownloadUrl().addOnSuccessListener(uri -> {
// Log removed
            onSuccess.onSuccess(uri.toString());
        }).addOnFailureListener(e -> {
// Log removed
            if (retriesLeft > 0) {
                // Retry after delay
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                    fetchDownloadUrlWithRetry(ref, retriesLeft - 1, onSuccess, onFailure);
                }, 1500); // 1.5s delay between retries
            } else {
// Log removed
                if (onFailure != null) onFailure.onFailure("Failed to get Link: " + e.getMessage());
            }
        });
    }

    public static void sendNotificationToUser(String userId, String title, String message) {
        db.collection(Constants.COLLECTION_USERS).document(userId).get()
                .addOnSuccessListener(doc -> {
                    String fcmToken = doc.getString("fcmToken");
                    if (fcmToken != null && !fcmToken.isEmpty()) {
                        Map<String, Object> notification = new HashMap<>();
                        notification.put("userId", userId);
                        notification.put("fcmToken", fcmToken);
                        notification.put("title", title);
                        notification.put("message", message);
                        notification.put("timestamp", System.currentTimeMillis());

                        db.collection(Constants.COLLECTION_NOTIFICATIONS).add(notification);
                    }
                });
    }

    public static void updateRoomAvailability(String roomId, String status) {
        db.collection(Constants.COLLECTION_ROOMS)
                .document(roomId)
                .update("availabilityStatus", status);
    }
    public static void checkOverlappingBookings(String roomId, String startDate, String endDate, OverlapCallback callback) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Query bookingsForRoom = db.collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo(Constants.KEY_ROOM_ID, roomId)
                .whereIn(Constants.KEY_STATUS, Arrays.asList(Constants.STATUS_PENDING, Constants.STATUS_CONFIRMED));

        // There are four ways a booking can overlap. Firestore limitations prevent
        // checking for two inequalities on different fields in one query.
        // So we must perform multiple queries.
        //
        // 1. New booking starts during an existing booking.
        //    existing.startDate <= new.startDate <= existing.endDate
        Query query1 = bookingsForRoom.whereLessThanOrEqualTo("endDate", endDate)
                .whereGreaterThanOrEqualTo("endDate", startDate);

        // 2. New booking ends during an existing booking.
        //    existing.startDate <= new.endDate <= existing.endDate
        Query query2 = bookingsForRoom.whereLessThanOrEqualTo("startDate", endDate)
                .whereGreaterThanOrEqualTo("startDate", startDate);


        AtomicInteger queryCount = new AtomicInteger(0);
        AtomicBoolean overlapFound = new AtomicBoolean(false);
        int totalQueries = 2;

        query1.get().addOnCompleteListener(task1 -> {
            if (task1.isSuccessful() && !task1.getResult().isEmpty()) {
                overlapFound.set(true);
            }
            if (queryCount.incrementAndGet() == totalQueries) {
                callback.onResult(overlapFound.get());
            }
        });

        query2.get().addOnCompleteListener(task2 -> {
            if (task2.isSuccessful() && !task2.getResult().isEmpty()) {
                overlapFound.set(true);
            }
            if (queryCount.incrementAndGet() == totalQueries) {
                callback.onResult(overlapFound.get());
            }
        });
    }



}
