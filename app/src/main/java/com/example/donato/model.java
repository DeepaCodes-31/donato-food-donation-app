package com.example.donato;

import com.google.firebase.database.ServerValue;

import java.util.Map;

public class model {
    private String name, type, description, userid;
    private double latitude, longitude;
    private long timestamp;    // --- REQUIRED CODE: Add these two fields ---
    private String status;
    private String claimedBy;
    // --- END OF REQUIRED CODE ---

    public model() {
        // Required for Firebase
    }

    public model(String name, String type, String description, String userid, double latitude, double longitude) {
        this.name = name;
        this.type = type;
        this.description = description;
        this.userid = userid;
        this.latitude = latitude;
        this.longitude = longitude;
        this.timestamp = System.currentTimeMillis();

        // --- REQUIRED CODE: Set the initial status for new donations ---
        this.status = "available";
        this.claimedBy = null;
        // --- END OF REQUIRED CODE ---
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    // --- REQUIRED CODE: Fix the getStatus() method and add other required methods ---
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getClaimedBy() {
        return claimedBy;
    }

    public void setClaimedBy(String claimedBy) {
        this.claimedBy = claimedBy;
    }
    // --- END OF REQUIRED CODE ---
}
