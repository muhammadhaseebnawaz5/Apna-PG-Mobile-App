package com.apna.pgapp.activities.owner;

import com.apna.pgapp.activities.BaseActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.RoomAdapter;
import com.apna.pgapp.models.Room;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class ManageRoomActivity extends BaseActivity {

    private RecyclerView roomsRecyclerView;
    private RoomAdapter roomAdapter;
    private List<Room> roomList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_room);

        roomsRecyclerView = findViewById(R.id.manageRoomsRecyclerView); // Updated ID

        com.google.android.material.floatingactionbutton.FloatingActionButton fabAddRoom = findViewById(R.id.fabAddRoom);
        fabAddRoom.setOnClickListener(v -> {
             android.content.Intent intent = new android.content.Intent(this, AddRoomActivity.class);
             startActivity(intent);
        });

        roomList = new ArrayList<>();
        roomAdapter = new RoomAdapter(this, roomList, room -> {
            // Handle room edit/delete
        });

        roomsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        roomsRecyclerView.setAdapter(roomAdapter);

        loadData(); // Load data directly
    }

    @Override
    protected void loadData() {
        String ownerId = FirebaseHelper.getCurrentUserId();
        FirebaseHelper.getDb().collection(Constants.COLLECTION_ROOMS)
                .whereEqualTo("ownerId", ownerId)
                .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    roomList.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Room room = doc.toObject(Room.class);
                        roomList.add(room);
                    }
                    roomAdapter.notifyDataSetChanged();
                });
    }
}
