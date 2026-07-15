package com.apna.pgapp.models;

import android.os.Parcel;
import android.os.Parcelable;
import java.util.ArrayList;
import java.util.List;

/**
 * Model class for Room, implementing Parcelable for efficient data passing between Activities.
 */
public class Room implements Parcelable {
    private String roomId;
    private String ownerId;
    private String ownerName;
    private String ownerPhone;
    private String title;
    private String description;
    private String city;
    private String area;
    private String street;
    private String address;
    private double pricePerMonth;
    private List<String> features;
    private List<String> images;
    private String availabilityStatus;
    private int bedroomCount;
    private int bathroomCount;
    private double latitude;
    private double longitude;
    private double rating;
    private int reviewCount;
    private long createdAt;
    private long updatedAt;

    // Default constructor required for Firebase
    public Room() {}

    // Constructor for Parcelable
    protected Room(Parcel in) {
        roomId = in.readString();
        ownerId = in.readString();
        ownerName = in.readString();
        ownerPhone = in.readString();
        title = in.readString();
        description = in.readString();
        city = in.readString();
        area = in.readString();
        street = in.readString();
        address = in.readString();
        pricePerMonth = in.readDouble();
        features = in.createStringArrayList();
        images = in.createStringArrayList();
        availabilityStatus = in.readString();
        bedroomCount = in.readInt();
        bathroomCount = in.readInt();
        latitude = in.readDouble();
        longitude = in.readDouble();
        rating = in.readDouble();
        reviewCount = in.readInt();
        createdAt = in.readLong();
        updatedAt = in.readLong();
    }

    public static final Parcelable.Creator<Room> CREATOR = new Parcelable.Creator<Room>() {
        @Override
        public Room createFromParcel(Parcel in) {
            return new Room(in);
        }

        @Override
        public Room[] newArray(int size) {
            return new Room[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(roomId);
        dest.writeString(ownerId);
        dest.writeString(ownerName);
        dest.writeString(ownerPhone);
        dest.writeString(title);
        dest.writeString(description);
        dest.writeString(city);
        dest.writeString(area);
        dest.writeString(street);
        dest.writeString(address);
        dest.writeDouble(pricePerMonth);
        dest.writeStringList(features);
        dest.writeStringList(images);
        dest.writeString(availabilityStatus);
        dest.writeInt(bedroomCount);
        dest.writeInt(bathroomCount);
        dest.writeDouble(latitude);
        dest.writeDouble(longitude);
        dest.writeDouble(rating);
        dest.writeInt(reviewCount);
        dest.writeLong(createdAt);
        dest.writeLong(updatedAt);
    }

    // Getters and Setters
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public String getOwnerId() { return ownerId; }
    public void setOwnerId(String ownerId) { this.ownerId = ownerId; }
    public String getOwnerName() { return ownerName; }
    public void setOwnerName(String ownerName) { this.ownerName = ownerName; }
    public String getOwnerPhone() { return ownerPhone; }
    public void setOwnerPhone(String ownerPhone) { this.ownerPhone = ownerPhone; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }
    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public double getPricePerMonth() { return pricePerMonth; }
    public void setPricePerMonth(double pricePerMonth) { this.pricePerMonth = pricePerMonth; }
    public List<String> getFeatures() { return features; }
    public void setFeatures(List<String> features) { this.features = features; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    public String getAvailabilityStatus() { return availabilityStatus; }
    public void setAvailabilityStatus(String availabilityStatus) { this.availabilityStatus = availabilityStatus; }
    public int getBedroomCount() { return bedroomCount; }
    public void setBedroomCount(int bedroomCount) { this.bedroomCount = bedroomCount; }
    public int getBathroomCount() { return bathroomCount; }
    public void setBathroomCount(int bathroomCount) { this.bathroomCount = bathroomCount; }
    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public int getReviewCount() { return reviewCount; }
    public void setReviewCount(int reviewCount) { this.reviewCount = reviewCount; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
