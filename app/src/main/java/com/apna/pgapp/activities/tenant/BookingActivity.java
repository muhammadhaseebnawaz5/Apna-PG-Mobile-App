package com.apna.pgapp.activities.tenant;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.apna.pgapp.R;
import com.apna.pgapp.models.Booking;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.DateUtil;
import com.apna.pgapp.utils.FirebaseHelper;
import java.util.Calendar;
import java.util.List;

public class BookingActivity extends AppCompatActivity {

    private TextView roomTitleText, startDateText, endDateText, tvPriceHighlight, tvLocationLabel, tvTotalAmount;
    private Button submitBookingButton;
    private View layoutSuccess, btnFinish, layoutTotalPrice;
    private ImageView ivHeaderRoom, btnBack;
    private View btnSelectStartDate, btnSelectEndDate;

    private String roomId, ownerId, roomTitle, roomImage, location;
    private double pricePerMonth, totalAmount = 0;
    private String startDate = "", endDate = "";

    private String editBookingId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        roomId = getIntent().getStringExtra(Constants.KEY_ROOM_ID);
        ownerId = getIntent().getStringExtra(Constants.KEY_OWNER_ID);
        pricePerMonth = getIntent().getDoubleExtra("price", 0);
        roomTitle = getIntent().getStringExtra("roomTitle");
        roomImage = getIntent().getStringExtra("roomImage");
        location = getIntent().getStringExtra("location");
        
        editBookingId = getIntent().getStringExtra("bookingId");

        initViews();
        setupData();
        setupClickListeners();
    }

    private void initViews() {
        roomTitleText = findViewById(R.id.roomTitle); 
        tvPriceHighlight = findViewById(R.id.tv_price_highlight);
        tvLocationLabel = findViewById(R.id.tv_location_label);
        startDateText = findViewById(R.id.startDateInput);
        endDateText = findViewById(R.id.endDateInput);
        
        submitBookingButton = findViewById(R.id.btnConfirmBooking);
        layoutSuccess = findViewById(R.id.layout_success);
        btnFinish = findViewById(R.id.btnFinish);
        
        ivHeaderRoom = findViewById(R.id.iv_header_room);
        btnBack = findViewById(R.id.btnBack);
        
        btnSelectStartDate = findViewById(R.id.btnSelectStartDate);
        btnSelectEndDate = findViewById(R.id.btnSelectEndDate);
        tvTotalAmount = findViewById(R.id.tv_total_price);
        layoutTotalPrice = findViewById(R.id.layout_total_price);
    }

    private void setupData() {
        if (roomTitle != null) roomTitleText.setText(roomTitle);
        if (location != null) tvLocationLabel.setText(location);
        tvPriceHighlight.setText("PKR " + (int)pricePerMonth + "/month");

        if (roomImage != null) {
            Glide.with(this)
                    .load(roomImage)
                    .placeholder(R.drawable.bg_map_placeholder)
                    .into(ivHeaderRoom);
        }

        if (editBookingId != null) {
            submitBookingButton.setText("Update Request");
            startDate = getIntent().getStringExtra("startDate");
            endDate = getIntent().getStringExtra("endDate");
            
            if (startDate != null) startDateText.setText(startDate);
            if (endDate != null) endDateText.setText(endDate);
        }
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnSelectStartDate.setOnClickListener(v -> showDatePicker(true));
        btnSelectEndDate.setOnClickListener(v -> showDatePicker(false));
        submitBookingButton.setOnClickListener(v -> submitBooking());
        btnFinish.setOnClickListener(v -> finish());
    }

    private void showDatePicker(boolean isStartDate) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    String date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);

                    if (isStartDate) {
                        startDate = date;
                        startDateText.setText(date);
                    } else {
                        endDate = date;
                        endDateText.setText(date);
                    }
                    calculateTotalAmount();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void calculateTotalAmount() {
        if (!startDate.isEmpty() && !endDate.isEmpty()) {
            long days = com.apna.pgapp.utils.DateUtil.getDaysBetween(startDate, endDate);
            if (days > 0) {
                totalAmount = (pricePerMonth / 30.0) * days;
                tvTotalAmount.setText("PKR " + String.format("%,.0f", totalAmount));
                layoutTotalPrice.setVisibility(View.VISIBLE);
            } else {
                totalAmount = pricePerMonth;
                tvTotalAmount.setText("PKR " + (int)totalAmount);
            }
        } else {
            totalAmount = pricePerMonth;
            tvTotalAmount.setText("PKR " + (int)totalAmount);
        }
    }

    private void submitBooking() {
        if (startDate == null || startDate.isEmpty() || endDate == null || endDate.isEmpty()) {
            Toast.makeText(this, "Please select booking dates", Toast.LENGTH_SHORT).show();
            return;
        }

        submitBookingButton.setEnabled(false);
        submitBookingButton.setText("Sending...");

        saveBooking();
    }

    private void saveBooking() {
        String userId = FirebaseHelper.getCurrentUserId();
        String bookingId = (editBookingId != null) ? editBookingId : FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS).document().getId();

        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(userId)
                .get()
                .addOnSuccessListener(userDoc -> {
                    String userName = userDoc.getString("name");
                    String userPhone = userDoc.getString("phone");

                    FirebaseHelper.getDb().collection(Constants.COLLECTION_ROOMS).document(roomId)
                            .get()
                            .addOnSuccessListener(roomDoc -> {
                                String roomImage = null;
                                @SuppressWarnings("unchecked")
                                List<String> images = (List<String>) roomDoc.get("images");
                                if (images != null && !images.isEmpty()) {
                                    roomImage = images.get(0);
                                }

                                Booking booking = new Booking();
                                booking.setBookingId(bookingId);
                                booking.setUserId(userId);
                                booking.setUserName(userName);
                                booking.setUserPhone(userPhone);
                                booking.setRoomId(roomId);
                                booking.setRoomTitle(roomTitle);
                                booking.setRoomImage(roomImage);
                                booking.setRoomLocation(location);
                                booking.setOwnerId(ownerId);
                                booking.setStartDate(startDate);
                                booking.setEndDate(endDate);
                                booking.setStatus(Constants.STATUS_PENDING);
                                booking.setPaymentReference("Pending Payment"); 
                                booking.setPaymentMethod("Pending");
                                booking.setAmount(totalAmount > 0 ? totalAmount : pricePerMonth); 
                                booking.setTimestamp(System.currentTimeMillis());
                                booking.setUpdatedAt(System.currentTimeMillis());

                                FirebaseHelper.getDb().collection(Constants.COLLECTION_BOOKINGS)
                                        .document(bookingId)
                                        .set(booking)
                                        .addOnSuccessListener(aVoid -> {
                                            String action = (editBookingId != null) ? "Updated Booking Request" : "New Booking Request";
                                            FirebaseHelper.sendNotificationToUser(ownerId,
                                                    action,
                                                    "Booking request from " + userName + ".");

                                            showSuccessScreen();
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(this, "Failed to submit request", Toast.LENGTH_SHORT).show();
                                            submitBookingButton.setEnabled(true);
                                            submitBookingButton.setText("Send Booking Request");
                                        });
                            });
                });
    }

    private void showSuccessScreen() {
        if (layoutSuccess != null) layoutSuccess.setVisibility(View.VISIBLE);
    }
}
