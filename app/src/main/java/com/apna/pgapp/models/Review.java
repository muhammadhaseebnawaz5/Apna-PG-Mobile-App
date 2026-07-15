package com.apna.pgapp.models;

public class Review {
    private String reviewId;
    private String roomId;
    private String userId;
    private String userName;
    private String userProfileImage;
    private float rating;
    private String comment;
    private long timestamp;
    private int helpfulCount;
    private boolean isHelpfulByUser;

    public Review() {}

    public Review(String reviewId, String roomId, String userId, String userName, float rating, String comment, long timestamp) {
        this.reviewId = reviewId;
        this.roomId = roomId;
        this.userId = userId;
        this.userName = userName;
        this.rating = rating;
        this.comment = comment;
        this.timestamp = timestamp;
    }

    public String getReviewId() { return reviewId; }
    public void setReviewId(String reviewId) { this.reviewId = reviewId; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getUserProfileImage() { return userProfileImage; }
    public void setUserProfileImage(String userProfileImage) { this.userProfileImage = userProfileImage; }

    public int getHelpfulCount() { return helpfulCount; }
    public void setHelpfulCount(int helpfulCount) { this.helpfulCount = helpfulCount; }

    public boolean isHelpfulByUser() { return isHelpfulByUser; }
    public void setHelpfulByUser(boolean helpfulByUser) { isHelpfulByUser = helpfulByUser; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}