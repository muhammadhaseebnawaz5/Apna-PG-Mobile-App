package com.apna.pgapp.activities;

import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.ReviewAdapter;
import com.apna.pgapp.models.Review;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import java.util.ArrayList;
import java.util.List;

public class AllReviewsActivity extends BaseActivity {

    private RecyclerView rvAllReviews;
    private ReviewAdapter reviewAdapter;
    private List<Review> reviewList = new ArrayList<>();
    private String roomId;

    private TextView tvHugeRating, tvTotalReviewsLabel;
    private RatingBar hugeRatingBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_reviews);

        roomId = getIntent().getStringExtra(Constants.KEY_ROOM_ID);

        initViews();
        setupToolbar();

        if (roomId != null) {
            loadData();
        }
    }

    private void initViews() {
        rvAllReviews = findViewById(R.id.rvAllReviews);
        tvHugeRating = findViewById(R.id.tvHugeRating);
        tvTotalReviewsLabel = findViewById(R.id.tvTotalReviewsLabel);
        hugeRatingBar = findViewById(R.id.hugeRatingBar);

        reviewAdapter = new ReviewAdapter(this, reviewList);
        rvAllReviews.setLayoutManager(new LinearLayoutManager(this));
        rvAllReviews.setAdapter(reviewAdapter);

        // Set initial data from intent if available
        String avg = getIntent().getStringExtra("averageRating");
        String count = getIntent().getStringExtra("reviewCount");
        if (avg != null) {
            tvHugeRating.setText(avg);
            hugeRatingBar.setRating(Float.parseFloat(avg));
        }
        if (count != null) {
            tvTotalReviewsLabel.setText("Based on " + count.replace("(", "").replace(")", ""));
        }
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Reviews & Ratings");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    @Override
    protected void loadData() {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_REVIEWS)
                .whereEqualTo("roomId", roomId)
                .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    reviewList.clear();
                    int[] breakdown = new int[6]; // index 1-5 for star counts
                    float totalRating = 0;

                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Review review = doc.toObject(Review.class);
                        reviewList.add(review);
                        
                        int rating = (int) review.getRating();
                        if (rating >= 1 && rating <= 5) {
                            breakdown[rating]++;
                        }
                        totalRating += review.getRating();
                    }

                    updateReviewSummary(reviewList.size(), totalRating, breakdown);
                    reviewAdapter.notifyDataSetChanged();
                });
    }

    private void updateReviewSummary(int count, float totalRating, int[] breakdown) {
        if (count > 0) {
            float avg = totalRating / count;
            tvHugeRating.setText(String.format("%.1f", avg));
            hugeRatingBar.setRating(avg);
            tvTotalReviewsLabel.setText("Based on " + count + " reviews");

            setupBreakdownRow(R.id.row5, 5, breakdown[5], count);
            setupBreakdownRow(R.id.row4, 4, breakdown[4], count);
            setupBreakdownRow(R.id.row3, 3, breakdown[3], count);
            setupBreakdownRow(R.id.row2, 2, breakdown[2], count);
            setupBreakdownRow(R.id.row1, 1, breakdown[1], count);
        } else {
            tvHugeRating.setText("0.0");
            hugeRatingBar.setRating(0);
            tvTotalReviewsLabel.setText("Based on 0 reviews");
        }
    }

    private void setupBreakdownRow(int rowId, int stars, int ratingCount, int totalCount) {
        android.view.View row = findViewById(rowId);
        TextView tvStar = row.findViewById(R.id.tvRowStarCount);
        ProgressBar pb = row.findViewById(R.id.pbRating);
        TextView tvCount = row.findViewById(R.id.tvRowReviewCount);

        tvStar.setText(stars + " ★");
        int progress = (int) (((float) ratingCount / totalCount) * 100);
        pb.setProgress(progress);
        tvCount.setText(ratingCount + " reviews");
    }
}
