package com.apna.pgapp.fragments.tenant;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.BookingAdapter;
import com.apna.pgapp.models.Booking;
import com.apna.pgapp.models.Review;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.android.material.textfield.TextInputEditText;
import android.widget.RatingBar;
import android.widget.Button;
import androidx.appcompat.app.AlertDialog;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TenantBookingsFragment extends Fragment {

    private RecyclerView bookingsRecyclerView;
    private BookingAdapter bookingAdapter;
    private List<Booking> allBookings = new ArrayList<>();
    private List<Booking> filteredList = new ArrayList<>();
    private TextView tabActive, tabPending, tabHistory;
    private String currentTab = "Active";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tenant_bookings, container, false);

        bookingsRecyclerView = view.findViewById(R.id.bookingsRecyclerView);
        tabActive = view.findViewById(R.id.tabActive);
        tabPending = view.findViewById(R.id.tabPending);
        tabHistory = view.findViewById(R.id.tabHistory);

        bookingAdapter = new BookingAdapter(getContext(), filteredList, (booking, action) -> {
            if (action.equals("cancel")) cancelBooking(booking);
            else if (action.equals("delete")) deleteBooking(booking);
            else if (action.equals("review")) showReviewDialog(booking);
            else if (action.equals("edit")) {
                android.content.Intent intent = new android.content.Intent(getContext(), com.apna.pgapp.activities.tenant.BookingActivity.class);
                intent.putExtra(Constants.KEY_ROOM_ID, booking.getRoomId());
                intent.putExtra(Constants.KEY_OWNER_ID, booking.getOwnerId());
                intent.putExtra("price", booking.getAmount());
                intent.putExtra("roomTitle", booking.getRoomTitle());
                intent.putExtra("bookingId", booking.getBookingId());
                intent.putExtra("startDate", booking.getStartDate());
                intent.putExtra("endDate", booking.getEndDate());
                startActivity(intent);
            }
        });

        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        bookingsRecyclerView.setAdapter(bookingAdapter);

        tabActive.setOnClickListener(v -> selectTab("Active"));
        tabPending.setOnClickListener(v -> selectTab("Pending"));
        tabHistory.setOnClickListener(v -> selectTab("History"));

        loadBookings();

        return view;
    }

    private void selectTab(String tab) {
        currentTab = tab;
        
        // Reset styles
        int activeColor = getResources().getColor(R.color.black);
        int inactiveColor = getResources().getColor(R.color.gray);
        
        tabActive.setBackgroundResource(tab.equals("Active") ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
        tabActive.setTextColor(tab.equals("Active") ? activeColor : inactiveColor);
        
        tabPending.setBackgroundResource(tab.equals("Pending") ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
        tabPending.setTextColor(tab.equals("Pending") ? activeColor : inactiveColor);
        
        tabHistory.setBackgroundResource(tab.equals("History") ? R.drawable.bg_tab_selected : R.drawable.bg_tab_unselected);
        tabHistory.setTextColor(tab.equals("History") ? activeColor : inactiveColor);

        filterList();
    }

    private void filterList() {
        filteredList.clear();
        for (Booking b : allBookings) {
            String status = b.getStatus();
            if (currentTab.equals("Active")) {
                if (status.equals(Constants.STATUS_CONFIRMED) || 
                    status.equals(Constants.STATUS_PAYMENT_SUBMITTED) ||
                    status.equals(Constants.STATUS_AWAITING_PAYMENT)) filteredList.add(b);
            } else if (currentTab.equals("Pending")) {
                if (status.equals(Constants.STATUS_PENDING)) filteredList.add(b);
            } else {
                if (status.equals(Constants.STATUS_CANCELLED) || status.equals(Constants.STATUS_REJECTED) || status.equals(Constants.FINISHED)) filteredList.add(b);
            }
        }
        bookingAdapter.notifyDataSetChanged();
    }

    private void cancelBooking(Booking booking) {
        new android.app.AlertDialog.Builder(getContext())
                .setTitle("Cancel Booking")
                .setMessage("Are you sure you want to cancel this booking?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                            .document(booking.getBookingId())
                            .delete() // Physically delete or just update status to CANCELLED? User said "remove", so delete might be better for "removing clean".
                            // But usually we keep record. Let's update status to CANCELLED so owner knows.
                            // Actually user said "remove krne" (remove it).
                            // If status is Pending, we can delete it.
                            .addOnSuccessListener(aVoid -> {
                                android.widget.Toast.makeText(getContext(), "Booking cancelled", android.widget.Toast.LENGTH_SHORT).show();
                                loadBookings();
                            })
                            .addOnFailureListener(e -> {
                                android.widget.Toast.makeText(getContext(), "Failed to cancel", android.widget.Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void showReviewDialog(Booking booking) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_rate_room, null);
        AlertDialog dialog = new AlertDialog.Builder(getContext(), R.style.CustomAlertDialog)
                .setView(dialogView)
                .create();

        RatingBar ratingBar = dialogView.findViewById(R.id.ratingBar);
        TextInputEditText etComment = dialogView.findViewById(R.id.etComment);
        Button btnSubmit = dialogView.findViewById(R.id.btnSubmitReview);

        btnSubmit.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            String comment = etComment.getText().toString().trim();

            if (rating == 0) {
                Toast.makeText(getContext(), "Please select a rating", Toast.LENGTH_SHORT).show();
                return;
            }

            submitReview(booking, rating, comment, dialog);
        });

        dialog.show();
    }

    private void submitReview(Booking booking, float rating, String comment, AlertDialog dialog) {
        String reviewId = UUID.randomUUID().toString();
        String userId = FirebaseHelper.getCurrentUserId();
        String userName = booking.getUserName(); // Or fetch current use name

        Review review = new Review(
                reviewId,
                booking.getRoomId(),
                userId,
                userName,
                rating,
                comment,
                System.currentTimeMillis()
        );

        FirebaseHelper.getDb().collection(Constants.COLLECTION_REVIEWS)
                .document(reviewId)
                .set(review)
                .addOnSuccessListener(aVoid -> {
                    dialog.dismiss();
                    Toast.makeText(getContext(), "Thank you for your feedback!", Toast.LENGTH_LONG).show();
                    // Optionally update specific status to 'Reviewed' if you don't want them to review again.
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to submit review: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void deleteBooking(Booking booking) {
        new android.app.AlertDialog.Builder(getContext())
                .setTitle("Delete Booking")
                .setMessage("Are you sure you want to permanently delete this booking from your history?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                            .document(booking.getBookingId())
                            .delete()
                            .addOnSuccessListener(aVoid -> {
                                android.widget.Toast.makeText(getContext(), "Booking deleted successfully", android.widget.Toast.LENGTH_SHORT).show();
                                loadBookings();
                            })
                            .addOnFailureListener(e -> {
                                android.widget.Toast.makeText(getContext(), "Failed to delete booking", android.widget.Toast.LENGTH_SHORT).show();
                            });
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void loadBookings() {
        String userId = FirebaseHelper.getCurrentUserId();
        FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allBookings.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Booking booking = doc.toObject(Booking.class);
                        allBookings.add(booking);
                    }
                    java.util.Collections.sort(allBookings, (b1, b2) -> Long.compare(b2.getTimestamp(), b1.getTimestamp()));
                    filterList();
                })
                .addOnFailureListener(e -> {
                    android.widget.Toast.makeText(getContext(), "Error: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                });
    }
}
