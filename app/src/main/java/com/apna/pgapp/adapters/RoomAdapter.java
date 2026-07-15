package com.apna.pgapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.models.Room;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {
    private Context context;
    private List<Room> roomList;
    private OnRoomClickListener listener;
    private boolean isOwnerMode = false;
    private OnRoomActionListener actionListener;

    public interface OnRoomClickListener {
        void onRoomClick(Room room);
    }

    public interface OnRoomActionListener {
        void onEdit(Room room);
        void onDelete(Room room);
    }

    public RoomAdapter(Context context, List<Room> roomList, OnRoomClickListener listener) {
        this.context = context;
        this.roomList = roomList;
        this.listener = listener;
    }

    public void setOwnerMode(boolean ownerMode, OnRoomActionListener actionListener) {
        this.isOwnerMode = ownerMode;
        this.actionListener = actionListener;
    }

    private int customLayoutId = 0;

    public void setCustomLayout(int layoutId) {
        this.customLayoutId = layoutId;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layoutId;
        if (customLayoutId != 0) {
            layoutId = customLayoutId;
        } else {
            layoutId = isOwnerMode ? R.layout.item_manage_room : R.layout.item_room;
        }
        View view = LayoutInflater.from(context).inflate(layoutId, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);

        String title = room.getTitle();
        holder.roomTitle.setText(title != null ? title : "No Title");
        holder.roomPrice.setText("PKR " + room.getPricePerMonth() + "/mo");
        
        String location = (room.getCity() == null || room.getCity().isEmpty()) 
                ? (room.getAddress() != null ? room.getAddress() : "No Address")
                : room.getCity() + ", " + room.getArea();
        if (holder.roomLocation != null) {
            holder.roomLocation.setText(location);
        }
        
        if (holder.roomDetails != null) {
            String details = room.getBedroomCount() + " Bedrooms • " + 
                            (room.getCity() != null ? room.getCity() : "N/A");
            holder.roomDetails.setText(details);
        }

        if (room.getImages() != null && !room.getImages().isEmpty() && room.getImages().get(0) != null) {
            Glide.with(context)
                    .load(room.getImages().get(0))
                    .placeholder(R.drawable.ic_room)
                    .error(R.drawable.ic_room)
                    .into(holder.roomImage);
        } else {
            holder.roomImage.setImageResource(R.drawable.ic_room);
        }

        // Ratings
        if (holder.roomRating != null) {
            if (room.getRating() > 0) {
                holder.roomRating.setText(String.format("%.1f (%d)", room.getRating(), room.getReviewCount()));
                holder.roomRating.setVisibility(View.VISIBLE);
            } else {
                holder.roomRating.setText("New");
            }
        }

        // Handle Owner Actions vs Book logic
        if (isOwnerMode) {
            if (holder.ownerActions != null) holder.ownerActions.setVisibility(View.VISIBLE);
            if (holder.bookButton != null) holder.bookButton.setVisibility(View.GONE);
            
            if (holder.btnEditRoom != null) {
                holder.btnEditRoom.setOnClickListener(v -> {
                    if (actionListener != null) actionListener.onEdit(room);
                });
            }
            if (holder.btnDeleteRoom != null) {
                holder.btnDeleteRoom.setOnClickListener(v -> {
                    if (actionListener != null) actionListener.onDelete(room);
                });
            }
        } else {
            if (holder.ownerActions != null) holder.ownerActions.setVisibility(View.GONE);
            if (holder.bookButton != null) {
                holder.bookButton.setVisibility(View.VISIBLE);
                
                boolean isBooked = com.apna.pgapp.utils.Constants.BOOKED.equals(room.getAvailabilityStatus());
                if (isBooked) {
                    holder.bookButton.setEnabled(false);
                    holder.bookButton.setText("RESERVED");
                    holder.bookButton.setAlpha(0.6f);
                    if (holder.bookedBadge != null) holder.bookedBadge.setVisibility(View.VISIBLE);
                } else {
                    holder.bookButton.setEnabled(true);
                    holder.bookButton.setText("BOOK NOW");
                    holder.bookButton.setAlpha(1.0f);
                    if (holder.bookedBadge != null) holder.bookedBadge.setVisibility(View.GONE);
                }
                
                holder.bookButton.setOnClickListener(v -> {
                    if (listener != null) listener.onRoomClick(room);
                });
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRoomClick(room);
            }
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        ImageView roomImage;
        TextView roomTitle, roomPrice, roomLocation, roomRating, roomDetails, bookedBadge;
        LinearLayout ownerActions;
        com.google.android.material.button.MaterialButton btnEditRoom, btnDeleteRoom, bookButton;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            roomImage = itemView.findViewById(R.id.roomImage);
            roomTitle = itemView.findViewById(R.id.roomTitle);
            roomPrice = itemView.findViewById(R.id.roomPrice);
            roomLocation = itemView.findViewById(R.id.roomLocation);
            roomRating = itemView.findViewById(R.id.roomRating);
            roomDetails = itemView.findViewById(R.id.roomDetails);
            
            ownerActions = itemView.findViewById(R.id.ownerActions);
            // Support both layouts' IDs
            btnEditRoom = itemView.findViewById(R.id.btnEditRoom);
            if (btnEditRoom == null) btnEditRoom = itemView.findViewById(R.id.btnEdit);
            
            btnDeleteRoom = itemView.findViewById(R.id.btnDeleteRoom);
            if (btnDeleteRoom == null) btnDeleteRoom = itemView.findViewById(R.id.btnDelete);
            
            bookButton = itemView.findViewById(R.id.bookButton);
            bookedBadge = itemView.findViewById(R.id.bookedBadge);
        }
    }
}
