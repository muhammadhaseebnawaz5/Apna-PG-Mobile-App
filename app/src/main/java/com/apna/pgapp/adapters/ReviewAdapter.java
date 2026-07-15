package com.apna.pgapp.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.models.Review;
import com.apna.pgapp.utils.DateUtil;
import com.bumptech.glide.Glide;
import java.util.List;

public class ReviewAdapter extends RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder> {

    private Context context;
    private List<Review> reviewList;

    public ReviewAdapter(Context context, List<Review> reviewList) {
        this.context = context;
        this.reviewList = reviewList;
    }

    @NonNull
    @Override
    public ReviewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_review, parent, false);
        return new ReviewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReviewViewHolder holder, int position) {
        Review review = reviewList.get(position);

        holder.userName.setText(review.getUserName() != null ? review.getUserName() : "Anonymous");
        holder.ratingBar.setRating(review.getRating());
        holder.comment.setText(review.getComment());
        holder.timestamp.setText(DateUtil.getRelativeTime(review.getTimestamp()));

        if (review.getUserProfileImage() != null && !review.getUserProfileImage().isEmpty()) {
            Glide.with(context).load(review.getUserProfileImage()).placeholder(R.drawable.ic_profile).into(holder.ivReviewerProfile);
        } else {
            holder.ivReviewerProfile.setImageResource(R.drawable.ic_profile);
        }

        holder.tvHelpfulCount.setText("Helpful (" + review.getHelpfulCount() + ")");
        if (review.isHelpfulByUser()) {
            holder.ivHelpful.setColorFilter(ContextCompat.getColor(context, R.color.primary_blue));
            holder.tvHelpfulCount.setTextColor(ContextCompat.getColor(context, R.color.primary_blue));
        } else {
            holder.ivHelpful.setColorFilter(ContextCompat.getColor(context, R.color.secondary_gray));
            holder.tvHelpfulCount.setTextColor(ContextCompat.getColor(context, R.color.secondary_gray));
        }

        holder.layoutHelpful.setOnClickListener(v -> {
            // Toggle local state for demo purposes
            review.setHelpfulByUser(!review.isHelpfulByUser());
            review.setHelpfulCount(review.isHelpfulByUser() ? review.getHelpfulCount() + 1 : review.getHelpfulCount() - 1);
            notifyItemChanged(position);
        });

        // Expandable logic
        holder.comment.setOnClickListener(v -> {
            if (holder.comment.getMaxLines() == 5) {
                holder.comment.setMaxLines(Integer.MAX_VALUE);
            } else {
                holder.comment.setMaxLines(5);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reviewList.size();
    }

    static class ReviewViewHolder extends RecyclerView.ViewHolder {
        TextView userName, comment, timestamp, tvHelpfulCount;
        RatingBar ratingBar;
        ImageView ivReviewerProfile, ivHelpful;
        View layoutHelpful;

        public ReviewViewHolder(@NonNull View itemView) {
            super(itemView);
            userName = itemView.findViewById(R.id.tvUserName);
            comment = itemView.findViewById(R.id.tvComment);
            timestamp = itemView.findViewById(R.id.tvTimestamp);
            ratingBar = itemView.findViewById(R.id.ratingBar);
            ivReviewerProfile = itemView.findViewById(R.id.ivReviewerProfile);
            ivHelpful = itemView.findViewById(R.id.ivHelpful);
            tvHelpfulCount = itemView.findViewById(R.id.tvHelpfulCount);
            layoutHelpful = itemView.findViewById(R.id.layoutHelpful);
        }
    }
}
