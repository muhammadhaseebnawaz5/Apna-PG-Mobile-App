package com.apna.pgapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.models.Booking;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.DateUtil;
import com.bumptech.glide.Glide;
import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private Context context;
    private List<Booking> bookingList;
    private OnBookingActionListener listener;

    public interface OnBookingActionListener {
        void onAction(Booking booking, String action);
    }

    public BookingAdapter(Context context, List<Booking> bookingList, OnBookingActionListener listener) {
        this.context = context;
        this.bookingList = bookingList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);
        String currentUserId = com.apna.pgapp.utils.FirebaseHelper.getCurrentUserId();

        holder.roomTitle.setText(booking.getRoomTitle());
        // Location simplified in layout, but can bind if view visible
        if (holder.locationLabel.getVisibility() == View.VISIBLE && booking.getRoomLocation() != null) {
            holder.locationLabel.setText(booking.getRoomLocation());
        }
        
        holder.dates.setText(DateUtil.formatDateForDisplay(booking.getStartDate()) +
                " - " + DateUtil.formatDateForDisplay(booking.getEndDate()));
        holder.amount.setText("PKR " + (int)booking.getAmount());

        if (booking.getRoomImage() != null && !booking.getRoomImage().isEmpty()) {
            Glide.with(context)
                    .load(booking.getRoomImage())
                    .placeholder(R.drawable.ic_room)
                    .into(holder.roomImage);
        }

        // Status Badge Logic
        holder.statusBadge.setText(booking.getStatus());
        int badgeColor = 0xFF92400E; // Default brown/amber
        int badgeBg = R.drawable.bg_status_pending;

        if (Constants.STATUS_CONFIRMED.equals(booking.getStatus())) {
            badgeColor = 0xFF065F46; // Dark Green
            badgeBg = R.drawable.bg_status_accepted;
        } else if (Constants.STATUS_AWAITING_PAYMENT.equals(booking.getStatus())) {
            badgeColor = 0xFF1E40AF; // Dark Blue
            badgeBg = R.drawable.bg_status_accepted;
        } else if (Constants.STATUS_PAYMENT_SUBMITTED.equals(booking.getStatus())) {
            badgeColor = 0xFF92400E; // Amber/Orange
            badgeBg = R.drawable.bg_status_pending;
        } else if (Constants.STATUS_CANCELLED.equals(booking.getStatus()) || Constants.STATUS_REJECTED.equals(booking.getStatus())) {
            badgeColor = 0xFF991B1B; // Dark Red
            badgeBg = R.drawable.bg_status_pending;
        }

        holder.statusBadge.setTextColor(badgeColor);
        holder.statusBadge.setBackgroundResource(badgeBg);

        // Visibility Logic
        holder.tenantActions.setVisibility(View.GONE);
        holder.payNowButton.setVisibility(View.GONE);
        holder.btnGiveReview.setVisibility(View.GONE);
        holder.deleteIcon.setVisibility(View.GONE); // Default hidden

        if (currentUserId.equals(booking.getUserId())) {
            holder.tenantActions.setVisibility(View.VISIBLE);
            
            // Delete Icon is visible for user to manage their history/requests
            // Logic: Allow delete if Pending (as Cancel) or if Final State (Delete History)
            // But usually "Cancel" is a specific action. The user asked for "Delete Request".
            // So we show Delete Icon always for the user, and logic handles what it does.
            holder.deleteIcon.setVisibility(View.VISIBLE);
            
            holder.deleteIcon.setOnClickListener(v -> {
                if (listener != null) listener.onAction(booking, "delete"); // Trigger delete
            });


            if (Constants.STATUS_PENDING.equals(booking.getStatus())) {
                 // No extra buttons needed if we have delete icon acting as cancel/delete
                 // But payNowButton logic:
            } else if (Constants.STATUS_AWAITING_PAYMENT.equals(booking.getStatus())) {
                holder.payNowButton.setVisibility(View.VISIBLE);
                holder.payNowButton.setOnClickListener(v -> {
                    if (booking.getBookingId() == null || booking.getAmount() <= 0) {
                        return;
                    }
                    try {
                        android.content.Intent intent = new android.content.Intent(context, com.apna.pgapp.activities.tenant.PaymentActivity.class);
                        intent.putExtra("bookingId", booking.getBookingId());
                        intent.putExtra("amount", booking.getAmount());
                        context.startActivity(intent);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            } else if (Constants.STATUS_CONFIRMED.equals(booking.getStatus())) {
                holder.btnGiveReview.setVisibility(View.VISIBLE);
                holder.btnGiveReview.setOnClickListener(v -> {
                    if (listener != null) listener.onAction(booking, "review");
                });
            }
        }
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        ImageView roomImage, deleteIcon;
        TextView roomTitle, userName, dates, status, amount, statusBadge, locationLabel;
        Button payNowButton, btnGiveReview;
        View tenantActions;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            roomImage = itemView.findViewById(R.id.roomImage);
            roomTitle = itemView.findViewById(R.id.roomTitle);
            locationLabel = itemView.findViewById(R.id.locationLabel);
            userName = itemView.findViewById(R.id.userName);
            dates = itemView.findViewById(R.id.dates);
            status = itemView.findViewById(R.id.status);
            amount = itemView.findViewById(R.id.amount);
            statusBadge = itemView.findViewById(R.id.statusBadge);
            deleteIcon = itemView.findViewById(R.id.deleteIcon);
            
            tenantActions = itemView.findViewById(R.id.tenantActions);
            payNowButton = itemView.findViewById(R.id.payNowButton);
            btnGiveReview = itemView.findViewById(R.id.btnGiveReview);
            
            // Note: ownerActions and other buttons are hidden/removed in new layout logic for Tenant view
            // but if used by Owner, logic needs separate handling.
            // Assuming this adapter is primarily for Tenant "My Bookings".
        }
    }
}
