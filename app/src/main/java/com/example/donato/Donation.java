package com.example.donato;

/**
 * This is a "POJO" (Plain Old Java Object). It's not an activity.
 * Its only purpose is to be a blueprint for storing data.
 * Firebase uses this blueprint to automatically read and write data.
 */
public class Donation {

    // These variable names MUST match the data fields in your Firebase database.
    private String donationId;
    private String foodName;
    private String description;
    private String city;
    private String userId;
    // IMPORTANT: Firebase requires a public, empty constructor to work.
    public Donation() {
        // Default constructor required for calls to DataSnapshot.getValue(Donation.class)
    }

    // This is a helper constructor we use to create new donation objects easily.
    public Donation(String donationId, String foodName, String description, String city) {
        this.donationId = donationId;
        this.foodName = foodName;
        this.description = description;
        this.city = city;
        this.userId = userId;
    }

    // --- Getters and Setters ---
    // Firebase also requires these public methods to access the private variables.

    public String getUserId() { // <-- ADD GETTER AND SETTER FOR userId
        return userId;
    }
    public String getDonationId() {
        return donationId;
    }

    public void setDonationId(String donationId) {
        this.donationId = donationId;
    }

    public String getFoodName() {
        return foodName;
    }

    public void setFoodName(String foodName) {
        this.foodName = foodName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }
}
