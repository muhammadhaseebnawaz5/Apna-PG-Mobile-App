package com.apna.pgapp.fragments.owner;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.BookingAdapter;
import com.apna.pgapp.models.Booking;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class OwnerBookingsFragment extends Fragment {

    private RecyclerView bookingsRecyclerView;
    private BookingAdapter bookingAdapter;
    private List<Booking> bookingList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_owner_bookings, container, false);

        bookingsRecyclerView = view.findViewById(R.id.requestsRecyclerView); // Updated ID to match XML

        bookingList = new ArrayList<>();
        bookingAdapter = new BookingAdapter(getContext(), bookingList, (booking, action) -> {
            if (action.equals("approve")) {
                approveBooking(booking);
            } else if (action.equals("reject")) {
                rejectBooking(booking);
            } else if (action.equals("delete")) {
                deleteBooking(booking);
            } else if (action.equals("verify_payment")) {
                verifyPayment(booking);
            }
        });

        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        bookingsRecyclerView.setAdapter(bookingAdapter);

        loadBookings();

        return view;
    }

    private void loadBookings() {
        String ownerId = FirebaseHelper.getCurrentUserId();
        FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo("ownerId", ownerId)
                //.orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING) // Removed to avoid missing index issue
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookingList.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Booking booking = doc.toObject(Booking.class);
                        bookingList.add(booking);
                    }
                    // Simple client-side sort
                    bookingList.sort((b1, b2) -> Long.compare(b2.getTimestamp(), b1.getTimestamp()));
                    bookingAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> {
                     android.widget.Toast.makeText(getContext(), "Error loading bookings: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                });
    }

    private void approveBooking(Booking booking) {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                .document(booking.getBookingId())
                .update("status", Constants.STATUS_AWAITING_PAYMENT, "updatedAt", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    // Do NOT mark room as Booked yet. Wait for payment.
                    FirebaseHelper.sendNotificationToUser(booking.getUserId(),
                            "Booking Awaits Payment",
                            "Your booking request has been accepted. Please proceed to payment.");
                    loadBookings();
                });
    }

    private void verifyPayment(Booking booking) {
        // Verify Payment: Payment Submitted -> Confirmed
        FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                .document(booking.getBookingId())
                .update("status", Constants.STATUS_CONFIRMED, "updatedAt", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    FirebaseHelper.updateRoomAvailability(booking.getRoomId(), Constants.BOOKED);
                    FirebaseHelper.sendNotificationToUser(booking.getUserId(),
                            "Booking Confirmed",
                            "Your payment is verified and your room is successfully booked!");
                    loadBookings();
                });
    }

    private void rejectBooking(Booking booking) {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                .document(booking.getBookingId())
                .update("status", Constants.STATUS_CANCELLED, "updatedAt", System.currentTimeMillis())
                .addOnSuccessListener(aVoid -> {
                    FirebaseHelper.sendNotificationToUser(booking.getUserId(),
                            "Booking Rejected",
                            "Your booking was rejected.");
                    loadBookings();
                });
    }

    private void deleteBooking(Booking booking) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Remove Request")
                .setMessage("Are you sure you want to remove this request history? This cannot be undone.")
                .setPositiveButton("Remove", (dialog, which) -> {
                    FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                            .document(booking.getBookingId())
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                android.widget.Toast.makeText(getContext(), "Request removed", android.widget.Toast.LENGTH_SHORT).show();
                                loadBookings();
                            })
                            .addOnFailureListener(e -> {
                                android.widget.Toast.makeText(getContext(), "Failed to remove: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
