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
import com.apna.pgapp.models.User;
import com.apna.pgapp.utils.DateUtil;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.bumptech.glide.Glide;
import java.util.List;

public class BookingRequestAdapter extends RecyclerView.Adapter<BookingRequestAdapter.ViewHolder> {

    private Context context;
    private List<Booking> requests;
    private OnRequestActionListener listener;

    public interface OnRequestActionListener {
        void onAccept(Booking booking);
        void onDecline(Booking booking);
        void onItemClick(Booking booking);
    }

    public BookingRequestAdapter(Context context, List<Booking> requests, OnRequestActionListener listener) {
        this.context = context;
        this.requests = requests;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_booking_request, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = requests.get(position);
        
        holder.tenantName.setText(booking.getUserName());
        holder.tenantPhone.setText(booking.getUserPhone());
        holder.roomTitle.setText(booking.getRoomTitle());
        holder.requestDate.setText("Requested on: " + DateUtil.formatDate(booking.getTimestamp()));

        // Fetch user profile image
        FirebaseHelper.getDb().collection("Users").document(booking.getUserId())
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        User user = documentSnapshot.toObject(User.class);
                        if (user != null && user.getProfileImage() != null && !user.getProfileImage().isEmpty()) {
                            Glide.with(context)
                                    .load(user.getProfileImage())
                                    .placeholder(R.drawable.ic_person)
                                    .circleCrop()
                                    .into(holder.tenantImage);
                        }
                    }
                });

        if (booking.getStatus().equals(Constants.STATUS_PAYMENT_SUBMITTED)) {
            holder.btnAccept.setVisibility(View.GONE);
            holder.btnDecline.setVisibility(View.GONE);
            holder.statusText.setVisibility(View.VISIBLE);
            holder.statusText.setText("Payment Submitted - Click to Verify");
            holder.statusText.setTextColor(context.getResources().getColor(R.color.primary));
        } else {
            holder.btnAccept.setVisibility(View.VISIBLE);
            holder.btnDecline.setVisibility(View.VISIBLE);
            holder.statusText.setVisibility(View.GONE);
        }

        holder.btnAccept.setOnClickListener(v -> {
            if (listener != null) listener.onAccept(booking);
        });

        holder.btnDecline.setOnClickListener(v -> {
            if (listener != null) listener.onDecline(booking);
        });

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(booking);
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView tenantImage;
        TextView tenantName, tenantPhone, roomTitle, requestDate, statusText;
        Button btnAccept, btnDecline;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tenantImage = itemView.findViewById(R.id.tenantImage);
            tenantName = itemView.findViewById(R.id.tenantName);
            tenantPhone = itemView.findViewById(R.id.tenantPhone);
            roomTitle = itemView.findViewById(R.id.roomTitle);
            requestDate = itemView.findViewById(R.id.requestDate);
            statusText = itemView.findViewById(R.id.statusText);
            btnAccept = itemView.findViewById(R.id.btnAccept);
            btnDecline = itemView.findViewById(R.id.btnDecline);
        }
    }
}
