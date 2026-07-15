package com.apna.pgapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.LinearLayout; // For indicators

import androidx.recyclerview.widget.GridLayoutManager; // For amenities
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import com.apna.pgapp.R;
import com.apna.pgapp.activities.tenant.BookingActivity;
import com.apna.pgapp.adapters.AmenityAdapter; // New adapter
import com.apna.pgapp.adapters.ImageSliderAdapter;
import com.apna.pgapp.adapters.ReviewAdapter;
import com.apna.pgapp.adapters.RoomAdapter;
import com.apna.pgapp.models.Review;
import com.apna.pgapp.models.Room;
import com.apna.pgapp.models.User;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton; // Update button type
import com.apna.pgapp.services.SmartPricingEngine;
import com.apna.pgapp.services.PropertyRecommendationEngine;
import com.apna.pgapp.services.SentimentAnalyzer;
import com.apna.pgapp.models.PriceRecommendation;
import com.apna.pgapp.models.SentimentResult;

import java.util.ArrayList;
import java.util.List;

public class RoomDetailActivity extends BaseActivity {

    private ViewPager2 vpRoomImages;
    private ImageView roomImagePlaceholder, btnBack, btnFavorite;
    private LinearLayout indicatorContainer;
    private TextView roomTitle, roomPrice, roomLocation, roomDescription, tvRatingSmall, tvRatingLarge, tvReviewCountSmall, tvOwnerName, tvOwnerPhone;
    private ImageView ivOwnerProfile, btnChatOwnerSmall, ivStaticMap;
    private RecyclerView rvAmenities;
    private RatingBar averageRating;
    private MaterialButton btnBookNow, btnSeeAllReviews;
    private RecyclerView reviewsRecyclerView;
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList = new ArrayList<>();

    private String roomId;
    private Room currentRoom;
    private User ownerUser;

    // ML Services
    private SmartPricingEngine smartPricingEngine;
    private PropertyRecommendationEngine recommendationEngine;
    private SentimentAnalyzer sentimentAnalyzer;
    
    // ML Views
    private com.google.android.material.card.MaterialCardView cardPriceInsight;
    private TextView tvPriceInsight;
    private RecyclerView rvSimilarProperties;
    private TextView tvSentimentSummary;
    private RoomAdapter similarPropertiesAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_detail);
        
        // Initialize ML Services
        smartPricingEngine = new SmartPricingEngine();
        recommendationEngine = new PropertyRecommendationEngine();
        sentimentAnalyzer = new SentimentAnalyzer();

        roomId = getIntent().getStringExtra(Constants.KEY_ROOM_ID);

        initViews();
        setupRecyclerViews();

        if (roomId != null) {
            loadData();
        } else {
            Toast.makeText(this, "Error: Room ID not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        setupClickListeners();
    }

    private void initViews() {
        vpRoomImages = findViewById(R.id.vp_room_images);
        roomImagePlaceholder = findViewById(R.id.roomImagePlaceholder);
        btnBack = findViewById(R.id.btnBack);
        btnFavorite = findViewById(R.id.btnFavorite);

        indicatorContainer = findViewById(R.id.indicatorContainer);
        
        roomTitle = findViewById(R.id.roomTitle);
        roomPrice = findViewById(R.id.roomPrice);
        roomLocation = findViewById(R.id.roomLocation);
        roomDescription = findViewById(R.id.roomDescription);
        tvRatingSmall = findViewById(R.id.tvRatingSmall);
        
        ivOwnerProfile = findViewById(R.id.ivOwnerProfile);
        tvOwnerName = findViewById(R.id.tvOwnerName);
        tvOwnerPhone = findViewById(R.id.tvOwnerPhone);
        btnChatOwnerSmall = findViewById(R.id.btnChatOwnerSmall);
        
        ivStaticMap = findViewById(R.id.ivStaticMap);
        
        rvAmenities = findViewById(R.id.rv_amenities);
        
        averageRating = findViewById(R.id.averageRating);
        
        btnBookNow = findViewById(R.id.btnBookNow);
        reviewsRecyclerView = findViewById(R.id.reviewsRecyclerView);
        
        tvRatingLarge = findViewById(R.id.tvAverageRatingLarge);
        tvReviewCountSmall = findViewById(R.id.tvReviewCountSmall);
        btnSeeAllReviews = findViewById(R.id.btnSeeAllReviews);
        
        // ML Views
        cardPriceInsight = findViewById(R.id.cardPriceInsight);
        tvPriceInsight = findViewById(R.id.tvPriceInsight);
        rvSimilarProperties = findViewById(R.id.rvSimilarProperties);
        tvSentimentSummary = findViewById(R.id.tvSentimentSummary);
    }

    private void setupRecyclerViews() {
        reviewAdapter = new ReviewAdapter(this, reviewList);
        reviewsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        reviewsRecyclerView.setAdapter(reviewAdapter);
        
        rvAmenities.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        
        // Similar Properties Init
        rvSimilarProperties.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
        
        btnBookNow.setOnClickListener(v -> {
            if (currentRoom == null) return;
            Intent intent = new Intent(this, BookingActivity.class);
            intent.putExtra(Constants.KEY_ROOM_ID, roomId);
            intent.putExtra(Constants.KEY_OWNER_ID, currentRoom.getOwnerId());
            intent.putExtra("price", currentRoom.getPricePerMonth());
            intent.putExtra("roomTitle", currentRoom.getTitle());
            
            // Pass image URL
            if (currentRoom.getImages() != null && !currentRoom.getImages().isEmpty()) {
                intent.putExtra("roomImage", currentRoom.getImages().get(0));
            }
            
            // Pass location
            String loc = currentRoom.getCity();
            if (currentRoom.getAddress() != null) loc = currentRoom.getAddress() + ", " + loc;
            intent.putExtra("location", loc);

            startActivity(intent);
        });

        btnChatOwnerSmall.setOnClickListener(v -> {
            if (currentRoom == null) return;
            Intent intent = new Intent(this, ChatActivity.class);
            intent.putExtra(Constants.KEY_RECEIVER_ID, currentRoom.getOwnerId());
            intent.putExtra(Constants.KEY_ROOM_ID, roomId);
            startActivity(intent);
        });

        findViewById(R.id.mapPreviewCard).setOnClickListener(v -> {
             if (currentRoom == null) return;
             String uri = "geo:" + currentRoom.getLatitude() + "," + currentRoom.getLongitude() + "?q=" + currentRoom.getAddress();
             Intent intent = new Intent(Intent.ACTION_VIEW, android.net.Uri.parse(uri));
             startActivity(intent);
        });

        btnSeeAllReviews.setOnClickListener(v -> {
            Intent intent = new Intent(this, AllReviewsActivity.class);
            intent.putExtra(Constants.KEY_ROOM_ID, roomId);
            intent.putExtra("averageRating", tvRatingLarge.getText().toString());
            intent.putExtra("reviewCount", tvReviewCountSmall.getText().toString());
            startActivity(intent);
        });
    }

    @Override
    protected void loadData() {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_ROOMS).document(roomId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    currentRoom = documentSnapshot.toObject(Room.class);
                    if (currentRoom != null) {
                        displayRoomDetails();
                        loadOwnerData(currentRoom.getOwnerId());
                        loadReviews();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to load room: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadOwnerData(String ownerId) {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(ownerId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    ownerUser = documentSnapshot.toObject(User.class);
                    if (ownerUser != null) {
                        tvOwnerName.setText(ownerUser.getName());
                        tvOwnerPhone.setText(ownerUser.getPhone());
                        if (ownerUser.getProfileImage() != null && !ownerUser.getProfileImage().isEmpty()) {
                            Glide.with(this).load(ownerUser.getProfileImage()).placeholder(R.drawable.ic_profile).into(ivOwnerProfile);
                        }
                    }
                });
    }

    private void displayRoomDetails() {
        if (currentRoom == null) return;

        roomTitle.setText(currentRoom.getTitle());
        roomPrice.setText("PKR " + (int)currentRoom.getPricePerMonth() + "/month");
        
        String address = currentRoom.getAddress();
        if (currentRoom.getCity() != null) address = currentRoom.getCity(); // Preference as per screenshot
        roomLocation.setText(address);

        roomDescription.setText(currentRoom.getDescription());
        tvRatingSmall.setText(String.valueOf(currentRoom.getRating()));
        averageRating.setRating((float) currentRoom.getRating());

        // Static Map (using a placeholder or dynamic query if API key available)
        // Here we just set the placeholder since we don't have a static maps API key in view
        ivStaticMap.setImageResource(R.drawable.bg_map_placeholder);

        // Amenities Grid
        if (currentRoom.getFeatures() != null) {
            AmenityAdapter amenityAdapter = new AmenityAdapter(currentRoom.getFeatures());
            rvAmenities.setAdapter(amenityAdapter);
        }

        // Image Slider logic
        if (currentRoom.getImages() != null && !currentRoom.getImages().isEmpty()) {
            vpRoomImages.setVisibility(View.VISIBLE);
            roomImagePlaceholder.setVisibility(View.GONE);
            vpRoomImages.setAdapter(new ImageSliderAdapter(this, currentRoom.getImages()));
            setupIndicators(currentRoom.getImages().size());
            
             vpRoomImages.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
                @Override
                public void onPageSelected(int position) {
                    super.onPageSelected(position);
                    updateIndicators(position);
                }
            });
        } else {
            vpRoomImages.setVisibility(View.GONE);
            roomImagePlaceholder.setVisibility(View.VISIBLE);
        }

        if (Constants.BOOKED.equals(currentRoom.getAvailabilityStatus())) {
            btnBookNow.setEnabled(false);
            btnBookNow.setText("ALREADY RESERVED");
            btnBookNow.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.gray)));
        }
        
        // 🤖 ML Features: Price Insight
        if (smartPricingEngine != null) analyzePrice();
        
        // 🤖 ML Features: Similar Properties
        if (recommendationEngine != null) loadSimilarProperties();
    }
    
    private void setupIndicators(int count) {
        indicatorContainer.removeAllViews();
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 0, 8, 0);

        for (int i = 0; i < count; i++) {
            View dot = new View(this);
            dot.setBackgroundResource(R.drawable.selector_dots);
            dot.setLayoutParams(new LinearLayout.LayoutParams(20, 20)); // Size logic
            dot.setSelected(i == 0);
            
            // Apply margins via layoutparams if needed
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(24, 24);
            lp.setMargins(8,0,8,0);
            dot.setLayoutParams(lp);

            indicatorContainer.addView(dot);
        }
    }

    private void updateIndicators(int position) {
        for (int i = 0; i < indicatorContainer.getChildCount(); i++) {
            indicatorContainer.getChildAt(i).setSelected(i == position);
        }
    }

    private void loadReviews() {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_REVIEWS)
                .whereEqualTo("roomId", roomId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    reviewList.clear();
                    float totalRating = 0;
                    int count = 0;
                    List<String> commentsForAi = new ArrayList<>();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Review review = doc.toObject(Review.class);
                        reviewList.add(review);
                        totalRating += review.getRating();
                        count++;
                        if (review.getComment() != null && !review.getComment().isEmpty()) {
                            commentsForAi.add(review.getComment());
                        }
                    }
                    if (count > 0) {
                        float avg = totalRating / count;
                        averageRating.setRating(avg);
                        tvRatingSmall.setText(String.format("%.1f", avg));
                        if (tvRatingLarge != null) tvRatingLarge.setText(String.format("%.1f", avg));
                        if (tvReviewCountSmall != null) tvReviewCountSmall.setText("(" + count + " reviews)");
                        
                        // 🤖 ML Features: Analyze Sentiment
                        if (sentimentAnalyzer != null) analyzeSentiment(commentsForAi);
                        
                    } else {
                        averageRating.setRating(0);
                        tvRatingSmall.setText("0.0");
                        if (tvRatingLarge != null) tvRatingLarge.setText("0.0");
                        if (tvReviewCountSmall != null) tvReviewCountSmall.setText("(0 reviews)");
                        if (tvSentimentSummary != null) tvSentimentSummary.setVisibility(View.GONE);
                    }
                    reviewAdapter.notifyDataSetChanged();
                });
    }

    // --- ML Helper Methods ---

    private void analyzePrice() {
        if (currentRoom == null) return;
        PriceRecommendation recommendation = smartPricingEngine.getPriceRecommendation(currentRoom);
        if (recommendation != null && tvPriceInsight != null) {
            tvPriceInsight.setText(recommendation.getMessage());
            
            // Color coding based on recommendation logic (simplified)
            if (recommendation.getMessage().toLowerCase().contains("fair") || recommendation.getMessage().toLowerCase().contains("good")) {
                tvPriceInsight.setTextColor(getResources().getColor(R.color.green)); // Assuming green exists or use standard
            } else if (recommendation.getMessage().toLowerCase().contains("high")) {
                tvPriceInsight.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else {
                 tvPriceInsight.setTextColor(getResources().getColor(R.color.gray_dark));
            }
        }
    }

    private void loadSimilarProperties() {
        if (currentRoom == null) return;
        recommendationEngine.findSimilarProperties(currentRoom, new PropertyRecommendationEngine.RecommendationCallback() {
            @Override
            public void onRecommendationsReady(List<Room> recommended) {
                if (recommended == null || recommended.isEmpty()) {
                    if (rvSimilarProperties != null) rvSimilarProperties.setVisibility(View.GONE);
                } else {
                    if (rvSimilarProperties != null) {
                        rvSimilarProperties.setVisibility(View.VISIBLE);
                        similarPropertiesAdapter = new RoomAdapter(RoomDetailActivity.this, recommended, room -> {
                            // Navigate to clicked room
                            Intent intent = new Intent(RoomDetailActivity.this, RoomDetailActivity.class);
                            intent.putExtra(Constants.KEY_ROOM_ID, room.getRoomId());
                            startActivity(intent);
                            // finish(); // Optional: finish current so back goes to list, or stack them
                        });
                        similarPropertiesAdapter.setCustomLayout(R.layout.item_room_card_small); // Use new small card layout
                        rvSimilarProperties.setAdapter(similarPropertiesAdapter);
                    }
                }
            }

            @Override
            public void onError(String error) {
                if (rvSimilarProperties != null) rvSimilarProperties.setVisibility(View.GONE);
            }
        });
    }

    private void analyzeSentiment(List<String> comments) {
        if (comments == null || comments.isEmpty()) return;
        
        SentimentResult result = sentimentAnalyzer.analyzeSentiment(comments);
        
        if (tvSentimentSummary != null) {
            String summary = "✨ AI Summary: " + result.getDominantSentiment();
            if (result.getTopKeywords() != null && !result.getTopKeywords().isEmpty()) {
                 // Basic keyword highlighting
                 List<String> top3 = new ArrayList<>(result.getTopKeywords().keySet());
                 if (top3.size() > 3) top3 = top3.subList(0, 3);
                 if (!top3.isEmpty()) {
                    summary += " mentioned: " + String.join(", ", top3);
                 }
            }
            
            tvSentimentSummary.setText(summary);
            tvSentimentSummary.setVisibility(View.VISIBLE);
        }
    }
}