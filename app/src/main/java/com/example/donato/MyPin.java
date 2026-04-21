package com.example.donato;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

// REMOVED: GoogleApiClient and its related imports
import com.google.android.gms.location.FusedLocationProviderClient; // ADDED
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

// --- CHANGE 1: Remove the old, deprecated location interfaces ---
public class MyPin extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private SupportMapFragment mapFragment;
    private int REQUEST_CODE = 11;

    // --- CHANGE 2: Replace GoogleApiClient with the modern FusedLocationProviderClient ---
    private FusedLocationProviderClient fusedLocationClient;

    private DatabaseReference dbRef;
    private FirebaseAuth fAuth;
    public static final String TAG = "TAG";
    private String userID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_pin);

        fAuth = FirebaseAuth.getInstance();
        if (fAuth.getCurrentUser() == null) {
            Toast.makeText(this, "User not logged in.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        userID = fAuth.getCurrentUser().getUid();
        dbRef = FirebaseDatabase.getInstance().getReference("user_data");

        // --- CHANGE 3: Initialize the new, faster location client ---
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.google_map);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mapFragment.getMapAsync(this);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_CODE);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        mMap.setMyLocationEnabled(true);

        // --- CHANGE 4: Call the new method to get location and then load pins ---
        fetchUserLocationAndLoadPins();
    }

    // --- CHANGE 5: Create a new, faster method to get location ---
    private void fetchUserLocationAndLoadPins() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        // This gets the location much faster than the old method
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                // Once location is found, move the camera
                LatLng userLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(userLatLng, 12));
            } else {
                Toast.makeText(this, "Could not get current location.", Toast.LENGTH_SHORT).show();
            }

            // Now, load the user's pins from Firebase (your existing logic)
            loadUserHistoryPins();
        });
    }

    // --- CHANGE 6: Move your pin-loading logic into its own method ---
    private void loadUserHistoryPins() {
        // Show pins created by the user OR claimed by the user
        dbRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                mMap.clear(); // Clear old markers to prevent duplicates
                for (DataSnapshot ds : snapshot.getChildren()) {
                    model pinData = ds.getValue(model.class);

                    boolean isMyPin = (pinData != null) &&
                            (userID.equals(pinData.getUserid()) || userID.equals(pinData.getClaimedBy()));

                    if (isMyPin) {
                        LatLng loc = new LatLng(pinData.getLatitude(), pinData.getLongitude());
                        MarkerOptions mo = new MarkerOptions()
                                .position(loc)
                                .title(pinData.getName() + " (" + pinData.getStatus() + ")")
                                .snippet(pinData.getDescription());

                        // Color logic for different pin types
                        if ("Donor".equals(pinData.getType()) && userID.equals(pinData.getUserid())) {
                            mo.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));
                        } else if (userID.equals(pinData.getClaimedBy())) {
                            mo.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE));
                        } else {
                            // Default for other types like "Receiver" requests
                            mo.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE));
                        }

                        mMap.addMarker(mo);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Error loading user pins", error.toException());
            }
        });
    }

    // --- CHANGE 7: REMOVE ALL the old, slow GoogleApiClient and LocationListener methods ---
    // buildGoogleApiClient(), onLocationChanged(), onConnected(), onConnectionSuspended(), onConnectionFailed()

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                mapFragment.getMapAsync(this);
            } else {
                Toast.makeText(this, "Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
