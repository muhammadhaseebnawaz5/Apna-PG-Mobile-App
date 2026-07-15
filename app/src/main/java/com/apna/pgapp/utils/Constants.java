package com.apna.pgapp.utils;

public class Constants {
    public static final String COLLECTION_USERS = "Users";
    public static final String COLLECTION_ROOMS = "Rooms";
    public static final String COLLECTION_BOOKINGS = "Bookings";
    public static final String COLLECTION_PAYMENTS = "Payments";
    public static final String COLLECTION_REVIEWS = "Reviews";
    public static final String COLLECTION_CHATS = "Chats";
    public static final String COLLECTION_CONVERSATIONS = "Conversations";
    public static final String COLLECTION_NOTIFICATIONS = "Notifications";

    public static final String ROLE_TENANT = "tenant";
    public static final String ROLE_OWNER = "owner";
    public static final String ROLE_ADMIN = "admin";

    public static final String STATUS_PENDING = "Pending";
    public static final String STATUS_ACCEPTED = "Accepted";
    public static final String STATUS_AWAITING_PAYMENT = "Awaiting Payment";
    public static final String STATUS_PAYMENT_SUBMITTED = "Payment Submitted";
    public static final String STATUS_PAID = "Paid";
    public static final String STATUS_CONFIRMED = "Confirmed";
    public static final String STATUS_CANCELLED = "Cancelled";
    public static final String STATUS_REJECTED = "Rejected";
    public static final String FINISHED = "Finished";

    public static final String AVAILABLE = "Available";
    public static final String BOOKED = "Booked";

    public static final String PAYMENT_JAZZCASH = "JazzCash";
    public static final String PAYMENT_EASYPAISA = "Easypaisa";
    public static final String PAYMENT_BANK = "Bank Transfer";

    public static final String STORAGE_ROOMS = "rooms";
    public static final String STORAGE_PROFILES = "profiles";

    public static final String KEY_ROOM_ID = "roomId";
    public static final String KEY_BOOKING_ID = "bookingId";
    public static final String KEY_RECEIVER_ID = "receiverId";
    public static final String KEY_STATUS = "status";

    public static final String[] CITIES = {
            "All Cities", "Lahore", "Karachi", "Islamabad", "Rawalpindi"
    };

    public static final String[] FEATURES = {
            "WiFi", "AC", "Heating", "Parking", "Kitchen", "Laundry"
    };

    public static final String KEY_OWNER_ID = "ownerId"; // Add this line


}