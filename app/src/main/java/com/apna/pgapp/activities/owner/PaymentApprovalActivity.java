package com.apna.pgapp.activities.owner;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.apna.pgapp.R;
import com.apna.pgapp.models.Booking;
import com.apna.pgapp.models.ChatMessage;
import com.apna.pgapp.models.Conversation;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.bumptech.glide.Glide;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class PaymentApprovalActivity extends AppCompatActivity {

    private TextView tvTenantName, tvRoomTitle, tvAmount, tvTransactionId;
    private ImageView imgScreenshot;
    private String bookingId;
    private Booking booking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment_approval);

        bookingId = getIntent().getStringExtra("bookingId");
        if (bookingId == null) {
            finish();
            return;
        }

        initViews();
        loadBookingDetails();

        findViewById(R.id.btnApprove).setOnClickListener(v -> approvePayment());
        findViewById(R.id.btnReject).setOnClickListener(v -> showRejectDialog());
    }

    private void initViews() {
        tvTenantName = findViewById(R.id.tvTenantName);
        tvRoomTitle = findViewById(R.id.tvRoomTitle);
        tvAmount = findViewById(R.id.tvAmount);
        tvTransactionId = findViewById(R.id.tvTransactionId);
        imgScreenshot = findViewById(R.id.imgScreenshot);
    }

    private void loadBookingDetails() {
        FirebaseFirestore.getInstance().collection(Constants.COLLECTION_BOOKINGS).document(bookingId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    booking = documentSnapshot.toObject(Booking.class);
                    if (booking != null) {
                        displayData();
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load data", Toast.LENGTH_SHORT).show());
    }

    private void displayData() {
        tvTenantName.setText(booking.getUserName());
        tvRoomTitle.setText(booking.getRoomTitle());
        tvAmount.setText("PKR " + (int)booking.getAmount());
        tvTransactionId.setText("TID: " + (booking.getPaymentTID() != null ? booking.getPaymentTID() : "N/A"));

        if (booking.getPaymentProof() != null) {
            String path = booking.getPaymentProof();
            if (path.startsWith("http")) {
                Glide.with(this).load(path).placeholder(R.drawable.bg_map_placeholder).into(imgScreenshot);
            } else {
                // For local paths, use the requested File based decoding check
                java.io.File imgFile = new java.io.File(path);
                if (imgFile.exists()) {
                    android.graphics.Bitmap myBitmap = android.graphics.BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                    if (myBitmap != null) {
                        imgScreenshot.setImageBitmap(myBitmap);
                    } else {
                        // If decode fails
                        imgScreenshot.setImageResource(R.drawable.bg_map_placeholder);
                        Toast.makeText(this, "Cannot decode local image", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // File not found
                    imgScreenshot.setImageResource(R.drawable.bg_map_placeholder);
                    Toast.makeText(this, "Screenshot path invalid or file not found", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void approvePayment() {
        if (booking == null) return;

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        WriteBatch batch = db.batch();

        // 1. Update Current Booking Status to Confirmed
        Map<String, Object> bookingUpdates = new HashMap<>();
        bookingUpdates.put("status", Constants.STATUS_CONFIRMED);
        bookingUpdates.put("updatedAt", System.currentTimeMillis());
        batch.set(db.collection(Constants.COLLECTION_BOOKINGS).document(bookingId), 
                 bookingUpdates, SetOptions.merge());

        // 2. Update Room Availability to BOOKED
        Map<String, Object> roomUpdates = new HashMap<>();
        roomUpdates.put("availabilityStatus", Constants.BOOKED);
        batch.set(db.collection(Constants.COLLECTION_ROOMS).document(booking.getRoomId()), 
                 roomUpdates, SetOptions.merge());

        // 3. Find and Reject all other Pending or Awaiting Payment requests for this room
        db.collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo("roomId", booking.getRoomId())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String otherBookingId = doc.getId();
                        if (otherBookingId.equals(bookingId)) continue;
                        
                        String status = doc.getString("status");
                        if (Constants.STATUS_PENDING.equals(status) || Constants.STATUS_AWAITING_PAYMENT.equals(status)) {
                            Map<String, Object> rejectUpdates = new HashMap<>();
                            rejectUpdates.put("status", Constants.STATUS_REJECTED);
                            rejectUpdates.put("rejectionReason", "Room already booked by another tenant");
                            rejectUpdates.put("updatedAt", System.currentTimeMillis());
                            batch.set(db.collection(Constants.COLLECTION_BOOKINGS).document(otherBookingId), 
                                     rejectUpdates, SetOptions.merge());
                        }
                    }

                    // Commit all changes
                    batch.commit().addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Room Booked! Other requests auto-rejected.", Toast.LENGTH_LONG).show();
                        finish();
                    }).addOnFailureListener(e -> Toast.makeText(this, "Error committing batch: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to fetch other requests: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void showRejectDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_input_reason, null);
        EditText etReason = view.findViewById(R.id.etReason);
        builder.setView(view);

        builder.setPositiveButton("Reject", (dialog, which) -> {
            String reason = etReason.getText().toString().trim();
            if (reason.isEmpty()) {
                Toast.makeText(this, "Please provide a reason", Toast.LENGTH_SHORT).show();
                return;
            }
            rejectPayment(reason);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void rejectPayment(String reason) {
        if (booking == null) return;

        // 1. Update status to Rejected
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", Constants.STATUS_REJECTED);
        updates.put("rejectionReason", reason);
        updates.put("updatedAt", System.currentTimeMillis());

        FirebaseFirestore.getInstance().collection(Constants.COLLECTION_BOOKINGS).document(bookingId)
                .set(updates, SetOptions.merge())
                .addOnSuccessListener(aVoid -> {
                    sendRejectionToChat(reason);
                    Toast.makeText(this, "Payment Rejected", Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    private void sendRejectionToChat(String reason) {
        String senderId = FirebaseHelper.getCurrentUserId();
        String receiverId = booking.getUserId();
        String roomId = booking.getRoomId();
        
        // Chat ID logic matches ChatActivity
        String chatId;
        if (senderId.compareTo(receiverId) < 0) {
            chatId = senderId + "_" + receiverId;
        } else {
            chatId = receiverId + "_" + senderId;
        }

        String message = "Your payment was rejected. Reason: " + reason;
        String messageId = FirebaseFirestore.getInstance().collection(Constants.COLLECTION_CONVERSATIONS)
                .document(chatId).collection("Messages").document().getId();
        long timestamp = System.currentTimeMillis();

        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setMessageId(messageId);
        chatMessage.setChatId(chatId);
        chatMessage.setSenderId(senderId);
        chatMessage.setSenderName(booking.getOwnerName());
        chatMessage.setReceiverId(receiverId);
        chatMessage.setMessage(message);
        chatMessage.setTimestamp(timestamp);

        Conversation conversation = new Conversation();
        conversation.setChatId(chatId);
        conversation.setParticipants(Arrays.asList(senderId, receiverId));
        conversation.setLastMessage(message);
        conversation.setTimestamp(timestamp);
        conversation.setRoomId(roomId);

        WriteBatch batch = FirebaseFirestore.getInstance().batch();
        batch.set(FirebaseFirestore.getInstance().collection(Constants.COLLECTION_CONVERSATIONS)
                .document(chatId).collection("Messages").document(messageId), chatMessage);
        batch.set(FirebaseFirestore.getInstance().collection(Constants.COLLECTION_CONVERSATIONS).document(chatId), conversation, SetOptions.merge());
        batch.commit();
    }


}
