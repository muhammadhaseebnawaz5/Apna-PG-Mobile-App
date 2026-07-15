package com.apna.pgapp.activities.owner;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.BookingRequestAdapter;
import com.apna.pgapp.models.Booking;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class BookingRequestsActivity extends AppCompatActivity {

    private RecyclerView requestsRecyclerView;
    private BookingRequestAdapter adapter;
    private List<Booking> requestList = new ArrayList<>();
    private TextView noRequestsText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_requests);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        requestsRecyclerView = findViewById(R.id.requestsRecyclerView);
        noRequestsText = findViewById(R.id.noRequestsText);

        adapter = new BookingRequestAdapter(this, requestList, new BookingRequestAdapter.OnRequestActionListener() {
            @Override
            public void onAccept(Booking booking) {
                acceptBooking(booking);
            }

            @Override
            public void onDecline(Booking booking) {
                declineBooking(booking);
            }

            @Override
            public void onItemClick(Booking booking) {
                if (booking.getStatus().equals(Constants.STATUS_PAYMENT_SUBMITTED)) {
                    android.content.Intent intent = new android.content.Intent(BookingRequestsActivity.this, PaymentApprovalActivity.class);
                    intent.putExtra("bookingId", booking.getBookingId());
                    startActivity(intent);
                }
            }
        });

        requestsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        requestsRecyclerView.setAdapter(adapter);

        // Swipe to Delete
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Booking booking = requestList.get(position);
                removeRequest(booking, position);
            }
        }).attachToRecyclerView(requestsRecyclerView);

        loadRequests();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRequests();
    }

    private void loadRequests() {
        String ownerId = FirebaseHelper.getCurrentUserId();
        FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo("ownerId", ownerId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    requestList.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Booking booking = doc.toObject(Booking.class);
                        // Filter status locally to avoid FAILED_PRECONDITION (Index) error
                        if (Constants.STATUS_PENDING.equals(booking.getStatus()) || 
                            Constants.STATUS_PAYMENT_SUBMITTED.equals(booking.getStatus())) {
                            requestList.add(booking);
                        }
                    }
                    requestList.sort((b1, b2) -> Long.compare(b2.getTimestamp(), b1.getTimestamp()));
                    adapter.notifyDataSetChanged();
                    noRequestsText.setVisibility(requestList.isEmpty() ? View.VISIBLE : View.GONE);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void acceptBooking(Booking booking) {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                .document(booking.getBookingId())
                .update("status", Constants.STATUS_AWAITING_PAYMENT, "updatedAt", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Request Accepted! Waiting for payment.", Toast.LENGTH_SHORT).show();
                    loadRequests();
                    
                    FirebaseHelper.sendNotificationToUser(booking.getUserId(),
                            "Booking Request Accepted",
                            "Your request for " + booking.getRoomTitle() + " has been accepted. Please proceed to payment.");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to accept: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void declineBooking(Booking booking) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Decline Request");
        builder.setMessage("Are you sure you want to decline this booking?");
        // Optional: Add Edit Text for reason here if needed.
        builder.setPositiveButton("Yes, Decline", (dialog, which) -> {
            FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                    .document(booking.getBookingId())
                    .update("status", Constants.STATUS_REJECTED, "updatedAt", System.currentTimeMillis())
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Request Declined", Toast.LENGTH_SHORT).show();
                        loadRequests();
                        FirebaseHelper.sendNotificationToUser(booking.getUserId(),
                                "Booking Declined",
                                "Sorry, your request for " + booking.getRoomTitle() + " was declined.");
                    });
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void removeRequest(Booking booking, int position) {
        // Just hide from list or delete from DB? Swipe usually means "clear/dismiss".
        // If it's still pending, we shouldn't just "clear" without action.
        // But user asked for "Swipe to Delete gesture if the owner wants to clear old requests".
        // For pending, maybe we just notify them.
        new AlertDialog.Builder(this)
                .setTitle("Clear Request")
                .setMessage("Do you want to dismiss this request from your view?")
                .setPositiveButton("Dismiss", (dialog, which) -> {
                    requestList.remove(position);
                    adapter.notifyItemRemoved(position);
                    // Optionally update a flag in DB like 'dismissedByOwner' = true
                })
                .setNegativeButton("Cancel", (dialog, which) -> adapter.notifyItemChanged(position))
                .show();
    }
}
