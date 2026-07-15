package com.apna.pgapp.activities.tenant;

import com.apna.pgapp.activities.BaseActivity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.BookingAdapter;
import com.apna.pgapp.models.Booking;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class BookingStatusActivity extends BaseActivity {

    private RecyclerView bookingsRecyclerView;
    private BookingAdapter bookingAdapter;
    private List<Booking> bookingList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_status);

        bookingsRecyclerView = findViewById(R.id.bookingsRecyclerView);

        bookingList = new ArrayList<>();
        bookingAdapter = new BookingAdapter(this, bookingList, null);
        bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        bookingsRecyclerView.setAdapter(bookingAdapter);
        
        loadData();
    }

    @Override
    protected void loadData() {
        String userId = FirebaseHelper.getCurrentUserId();
        FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    bookingList.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Booking booking = doc.toObject(Booking.class);
                        bookingList.add(booking);
                    }
                    bookingAdapter.notifyDataSetChanged();
                });
    }
}
