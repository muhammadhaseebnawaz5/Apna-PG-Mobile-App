package com.apna.pgapp.models;

public class Admin {
    private String adminId;
    private String fullName;
    private String email;
    private String role; // "super_admin", "moderator", "support"
    private String profileImage;
    private boolean isActive;
    private long createdAt;
    private long lastLoginAt;
    
    // Permissions
    private boolean canVerifyOwners;
    private boolean canManageProperties;
    private boolean canManageUsers;
    private boolean canViewPayments;
    private boolean canModerateReviews;

    public Admin() {}

    // Getters and Setters
    public String getAdminId() { return adminId; }
    public void setAdminId(String adminId) { this.adminId = adminId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getProfileImage() { return profileImage; }
    public void setProfileImage(String profileImage) { this.profileImage = profileImage; }
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(long lastLoginAt) { this.lastLoginAt = lastLoginAt; }
    public boolean isCanVerifyOwners() { return canVerifyOwners; }
    public void setCanVerifyOwners(boolean canVerifyOwners) { this.canVerifyOwners = canVerifyOwners; }
    public boolean isCanManageProperties() { return canManageProperties; }
    public void setCanManageProperties(boolean canManageProperties) { this.canManageProperties = canManageProperties; }
    public boolean isCanManageUsers() { return canManageUsers; }
    public void setCanManageUsers(boolean canManageUsers) { this.canManageUsers = canManageUsers; }
    public boolean isCanViewPayments() { return canViewPayments; }
    public void setCanViewPayments(boolean canViewPayments) { this.canViewPayments = canViewPayments; }
    public boolean isCanModerateReviews() { return canModerateReviews; }
    public void setCanModerateReviews(boolean canModerateReviews) { this.canModerateReviews = canModerateReviews; }
}
