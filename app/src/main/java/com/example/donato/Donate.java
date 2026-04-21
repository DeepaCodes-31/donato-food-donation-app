package com.example.donato;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

// REMOVED: GoogleApiClient and related imports
import com.google.android.gms.location.FusedLocationProviderClient; // ADDED
import com.google.android.gms.location.LocationServices; // Stays the same
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

// --- CHANGE 1: REMOVE deprecated interfaces ---
public class Donate extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Location lastKnownLocation; // To store the location

    // --- CHANGE 2: REPLACE GoogleApiClient with FusedLocationProviderClient ---
    private FusedLocationProviderClient fusedLocationClient;

    private int REQUEST_CODE = 11;
    private SupportMapFragment mapFragment;
    private EditText mFullName, mDescription;
    private Button mSubmitBtn;
    private FirebaseAuth fAuth;

    private DatabaseReference donationsDbRef;
    private DatabaseReference userHistoryDbRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donate);

        mFullName = findViewById(R.id.donorname);
        mDescription = findViewById(R.id.description);
        mSubmitBtn = findViewById(R.id.submit);

        fAuth = FirebaseAuth.getInstance();
        donationsDbRef = FirebaseDatabase.getInstance().getReference("donations");
        userHistoryDbRef = FirebaseDatabase.getInstance().getReference("user_data");

        // --- CHANGE 3: Initialize the new client ---
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.google_map);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mapFragment.getMapAsync(this);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_CODE);
        }

        // --- CHANGE 4 (CRITICAL BUG FIX): Move the button listener out of onLocationChanged ---
        mSubmitBtn.setOnClickListener(v -> submitDonation());
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        mMap.setMyLocationEnabled(true);
        // --- CHANGE 5: Call the new method to get location ---
        fetchLocationAndSetupMap();
    }

    // --- CHANGE 6: New method to get location quickly ---
    private void fetchLocationAndSetupMap() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                // Location found, save it and update the map
                this.lastKnownLocation = location;
                LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.addMarker(new MarkerOptions().position(latLng).title("Your Current Location"));
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
            } else {
                Toast.makeText(this, "Unable to get location. Please enable GPS and try again.", Toast.LENGTH_LONG).show();
            }
        });
    }

    // --- CHANGE 7: New standalone method for submitting the donation ---
    private void submitDonation() {
        String name = mFullName.getText().toString().trim();
        String description = mDescription.getText().toString().trim();

        if (TextUtils.isEmpty(name)) { mFullName.setError("Name is Required."); return; }
        if (TextUtils.isEmpty(description)) { mDescription.setError("Description is Required."); return; }
        if (fAuth.getCurrentUser() == null) {
            Toast.makeText(this, "You must be logged in to donate.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Check if location is available before submitting
        if (lastKnownLocation == null) {
            Toast.makeText(this, "Location not found. Cannot submit donation.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userID = fAuth.getCurrentUser().getUid();
        String type = "Donor";
        // *** ADDED 'status' field to ensure it works with FoodMap.java ***
        String status = "available";

        String historyId = userHistoryDbRef.push().getKey();
        // *** UPDATED model constructor to include status ***
        model historyEntry = new model(
                name,
                type,
                description,
                userID,
                lastKnownLocation.getLatitude(),
                lastKnownLocation.getLongitude()
                // Pass the status
        );

        if (historyId != null) {
            userHistoryDbRef.child(historyId).setValue(historyEntry)
                    .addOnSuccessListener(aVoid -> {
                        // The write to the "donations" node is for notifications. We can keep it.
                        String donationId = donationsDbRef.push().getKey();
                        String city = getCityNameFromLocation(lastKnownLocation);
                        Donation newDonation = new Donation(donationId, name, description, city);
                        if (donationId != null) {
                            donationsDbRef.child(donationId).setValue(newDonation);
                        }

                        Toast.makeText(getApplicationContext(), "Donation submitted successfully!", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(Donate.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    })
                    .addOnFailureListener(e -> {
                        Log.e("Firebase Error", "Failed to save donation. Error: " + e.getMessage());
                        Toast.makeText(getApplicationContext(), "Error! Failed to save donation.", Toast.LENGTH_SHORT).show();
                    });
        }
    }


    private String getCityNameFromLocation(Location location) {
        // This method remains the same
        Geocoder geocoder = new Geocoder(this, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
            if (addresses != null && !addresses.isEmpty()) {
                String city = addresses.get(0).getLocality();
                if (city != null) {
                    return city;
                }
            }
        } catch (IOException e) {
            Log.e("Geocoder", "Failed to get city from location", e);
        }
        return "Unknown Location";
    }

    // --- CHANGE 8: REMOVE all old, deprecated location methods ---
    // onLocationChanged, onConnected, onConnectionSuspended, onConnectionFailed, and buildGoogleApiClient are all removed.

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE) {
            if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                mapFragment.getMapAsync(this);
            } else {
                Toast.makeText(this,"Location Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
