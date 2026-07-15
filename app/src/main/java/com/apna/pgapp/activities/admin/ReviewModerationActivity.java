package com.apna.pgapp.activities.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.apna.pgapp.R;
import com.apna.pgapp.activities.BaseActivity;
import com.apna.pgapp.models.Review;
import com.apna.pgapp.models.SentimentResult;
import com.apna.pgapp.services.SentimentAnalyzer;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReviewModerationActivity extends BaseActivity {

    private RecyclerView rvReviews;
    private TextView tvEmptyState;
    private ReviewAdapter adapter;
    private List<ReviewWithSentiment> flaggedReviews;
    private SentimentAnalyzer sentimentAnalyzer;

    @Override
    protected void loadData() {
        loadReviewsAndAnalyze();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_review_moderation);

        initViews();
        setupRecyclerView();
        
        sentimentAnalyzer = new SentimentAnalyzer();
        
        loadReviewsAndAnalyze();
    }

    private void initViews() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Review Moderation");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvReviews = findViewById(R.id.rvReviews);
        tvEmptyState = findViewById(R.id.tvEmptyState);
    }

    private void setupRecyclerView() {
        flaggedReviews = new ArrayList<>();
        adapter = new ReviewAdapter(flaggedReviews);
        rvReviews.setLayoutManager(new LinearLayoutManager(this));
        rvReviews.setAdapter(adapter);
    }

    private void loadReviewsAndAnalyze() {
        showProgressDialog("Analyzing reviews...");
        FirebaseHelper.getDb().collection(Constants.COLLECTION_REVIEWS)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(50) // Analyze last 50 reviews
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    hideProgressDialog();
                    flaggedReviews.clear();
                    
                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                        Review review = doc.toObject(Review.class);
                        if (review != null) {
                            review.setReviewId(doc.getId());
                            
                            // Analyze Sentiment
                            List<String> comments = Collections.singletonList(review.getComment());
                            SentimentResult result = sentimentAnalyzer.analyzeSentiment(comments);
                            
                            boolean isFlagged = false;
                            
                            // Flag if Negative or Very Negative
                            String sentiment = result.getDominantSentiment();
                            if (sentiment.contains("Negative") || sentiment.contains("Toxic")) {
                                isFlagged = true;
                            }
                            
                            // Also flag if rating is low (<= 2) regardless of sentiment
                            if (review.getRating() <= 2.0f) {
                                isFlagged = true;
                            }
                            
                            if (isFlagged) {
                                flaggedReviews.add(new ReviewWithSentiment(review, sentiment));
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                    updateEmptyState();
                    
                    if (!flaggedReviews.isEmpty()) {
                        Toast.makeText(this, "Found " + flaggedReviews.size() + " flagged reviews.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "No harmful reviews detected.", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    hideProgressDialog();
                    Toast.makeText(this, "Error loading reviews: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateEmptyState() {
        if (flaggedReviews.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvReviews.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvReviews.setVisibility(View.VISIBLE);
        }
    }
    
    // Wrapper class
    static class ReviewWithSentiment {
        Review review;
        String sentiment;
        
        ReviewWithSentiment(Review review, String sentiment) {
            this.review = review;
            this.sentiment = sentiment;
        }
    }

    // Inner Adapter Class
    class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ViewHolder> {
        private List<ReviewWithSentiment> list;

        public ReviewAdapter(List<ReviewWithSentiment> list) {
            this.list = list;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_review_moderation, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ReviewWithSentiment item = list.get(position);
            Review review = item.review;
            
            holder.tvReviewerName.setText(review.getUserName() != null ? review.getUserName() : "Anonymous");
            holder.tvReviewText.setText(review.getComment());
            holder.chipSentiment.setText(item.sentiment);
            
            // Delete Logic
            holder.btnDelete.setOnClickListener(v -> deleteReview(review, position));
            
            // Ignore Logic
            holder.btnIgnore.setOnClickListener(v -> {
                list.remove(position);
                notifyItemRemoved(position);
                notifyItemRangeChanged(position, list.size());
                updateEmptyState();
            });
        }
        
        private void deleteReview(Review review, int position) {
            FirebaseHelper.getDb().collection(Constants.COLLECTION_REVIEWS).document(review.getReviewId())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(ReviewModerationActivity.this, "Review deleted", Toast.LENGTH_SHORT).show();
                        list.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, list.size());
                        updateEmptyState();
                    })
                    .addOnFailureListener(e -> Toast.makeText(ReviewModerationActivity.this, "Failed to delete", Toast.LENGTH_SHORT).show());
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvReviewerName, tvReviewText;
            Chip chipSentiment;
            MaterialButton btnIgnore, btnDelete;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvReviewerName = itemView.findViewById(R.id.tvReviewerName);
                tvReviewText = itemView.findViewById(R.id.tvReviewText);
                chipSentiment = itemView.findViewById(R.id.chipSentiment);
                btnIgnore = itemView.findViewById(R.id.btnIgnore);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }
}
