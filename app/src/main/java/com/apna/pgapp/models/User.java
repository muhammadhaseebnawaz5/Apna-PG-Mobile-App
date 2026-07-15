package com.apna.pgapp.models;

public class User {
    private String userId;
    private String name;
    private String email;
    private String phone;
    private String role;
    private String fcmToken;
    private String profileImage;
    private long createdAt;
    
    // Verification & Admin fields
    private String verificationStatus; // "pending", "approved", "rejected"
    private String rejectionReason;
    private boolean isBlocked;
    private String verifiedBy;
    private long verificationDate;
    private String fullName; // Added to match admin guide naming
    private String phoneNumber; // Added to match admin guide naming
    private String cnicNumber;
    private String cnicFrontImageUrl;
    private String cnicBackImageUrl;
    private long registrationDate;

    public User() {}

    public User(String userId, String name, String email, String phone, String role,
                String fcmToken, String profileImage, long createdAt) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.fcmToken = fcmToken;
        this.profileImage = profileImage;
        this.createdAt = createdAt;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getFcmToken() { return fcmToken; }
    public void setFcmToken(String fcmToken) { this.fcmToken = fcmToken; }
    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getVerificationStatus() { return verificationStatus; }
    public void setVerificationStatus(String verificationStatus) { this.verificationStatus = verificationStatus; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public boolean isBlocked() { return isBlocked; }
    public void setBlocked(boolean blocked) { isBlocked = blocked; }
    public String getVerifiedBy() { return verifiedBy; }
    public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }
    public long getVerificationDate() { return verificationDate; }
    public void setVerificationDate(long verificationDate) { this.verificationDate = verificationDate; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getCnicNumber() { return cnicNumber; }
    public void setCnicNumber(String cnicNumber) { this.cnicNumber = cnicNumber; }
    public String getCnicFrontImageUrl() { return cnicFrontImageUrl; }
    public void setCnicFrontImageUrl(String cnicFrontImageUrl) { this.cnicFrontImageUrl = cnicFrontImageUrl; }
    public String getCnicBackImageUrl() { return cnicBackImageUrl; }
    public void setCnicBackImageUrl(String cnicBackImageUrl) { this.cnicBackImageUrl = cnicBackImageUrl; }
    public long getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(long registrationDate) { this.registrationDate = registrationDate; }
}