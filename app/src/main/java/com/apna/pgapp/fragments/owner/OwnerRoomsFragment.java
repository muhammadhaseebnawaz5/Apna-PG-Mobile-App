package com.apna.pgapp.fragments.owner;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.activities.owner.AddRoomActivity;
import com.apna.pgapp.adapters.RoomAdapter;
import com.apna.pgapp.models.Room;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.appcompat.app.AlertDialog;
import com.google.firebase.firestore.ListenerRegistration;
import java.util.ArrayList;
import java.util.List;

public class OwnerRoomsFragment extends Fragment {

    private RecyclerView roomsRecyclerView;
    private android.view.View emptyStateView;
    private RoomAdapter roomAdapter;
    private List<Room> roomList;
    private ListenerRegistration roomsListener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_owner_rooms, container, false);

        roomsRecyclerView = view.findViewById(R.id.roomsRecyclerView);
        emptyStateView = view.findViewById(R.id.emptyStateView);

        roomList = new ArrayList<>();
        roomAdapter = new RoomAdapter(getContext(), roomList, room -> {
            // Handle room click - view details
        });

        // Enable Edit/Delete for Owner
        roomAdapter.setOwnerMode(true, new RoomAdapter.OnRoomActionListener() {
            @Override
            public void onEdit(Room room) {
                Intent intent = new Intent(getContext(), AddRoomActivity.class);
                intent.putExtra("isEditing", true);
                intent.putExtra("roomData", room);
                startActivity(intent);
            }

            @Override
            public void onDelete(Room room) {
                showDeleteConfirmation(room);
            }
        });

        roomsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        roomsRecyclerView.setAdapter(roomAdapter);

        loadRooms();

        return view;
    }

    private void loadRooms() {
        String ownerId = FirebaseHelper.getCurrentUserId();
// Log removed
        
        // Remove previous listener if exists
        if (roomsListener != null) {
            roomsListener.remove();
        }
        
        // Use addSnapshotListener for real-time updates
        roomsListener = FirebaseHelper.getDb().collection(Constants.COLLECTION_ROOMS)
                .whereEqualTo("ownerId", ownerId)
                .addSnapshotListener((queryDocumentSnapshots, error) -> {
                    if (error != null) {
// Log removed
                        Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                        return;
                    }
                    
                    if (queryDocumentSnapshots != null) {
                        int count = queryDocumentSnapshots.size();
// Log removed
                        
                        roomList.clear();
                        for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            Room room = doc.toObject(Room.class);
// Log removed
                            roomList.add(room);
                        }
                        
                        // Sort by createdAt in memory (newest first)
                        roomList.sort((r1, r2) -> Long.compare(r2.getCreatedAt(), r1.getCreatedAt()));
                        
                        roomAdapter.notifyDataSetChanged();
                        emptyStateView.setVisibility(roomList.isEmpty() ? View.VISIBLE : View.GONE);
// Log removed
                    }
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        // Listener is already active, no need to reload
// Log removed
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Clean up listener to prevent memory leaks
        if (roomsListener != null) {
            roomsListener.remove();
// Log removed
        }
    }

    private void showDeleteConfirmation(Room room) {
        new AlertDialog.Builder(getContext())
                .setTitle("Delete Room")
                .setMessage("Are you sure you want to delete this room listing?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    deleteRoom(room);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteRoom(Room room) {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_ROOMS)
                .document(room.getRoomId())
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Room deleted successfully", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
