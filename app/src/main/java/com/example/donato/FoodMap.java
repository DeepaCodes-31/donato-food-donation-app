package com.example.donato;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
// --- REQUIRED IMPORT FOR CUSTOM COLORS ---
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.Map;

public class FoodMap extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private DatabaseReference dbRef;
    private FirebaseAuth fAuth;
    private FusedLocationProviderClient fusedLocationClient;
    private final Map<Marker, model> markerToDonationMap = new HashMap<>();

    private static final int LOCATION_REQUEST_CODE = 1;
    public static final String TAG = "FoodMap";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_map);

        fAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("user_data");
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.google_map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        checkLocationPermission();
    }

    private void checkLocationPermission() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            setupMap();
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_REQUEST_CODE);
        }
    }

    private void setupMap() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        mMap.setMyLocationEnabled(true);

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                LatLng userLocation = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLocation, 12));
            } else {
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(new LatLng(20.5937, 78.9629), 5));
            }
        });

        loadAvailableDonations();
    }

    private void loadAvailableDonations() {
        dbRef.orderByChild("status").equalTo("available").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                mMap.clear();
                markerToDonationMap.clear();

                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    model donation = snapshot.getValue(model.class);

                    // Logic to find available donations with "Donor" type
                    if (donation != null && "Donor".equals(donation.getType()) && donation.getLatitude() != 0 && donation.getLongitude() != 0) {
                        LatLng location = new LatLng(donation.getLatitude(), donation.getLongitude());

                        // --- THIS IS THE NEW LOGIC FOR ADDING COLORED MARKERS ---
                        MarkerOptions markerOptions = new MarkerOptions()
                                .position(location)
                                .title(donation.getName())
                                .snippet(donation.getDescription());

                        // Set the pin color to GREEN for available donor items
                        markerOptions.icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN));

                        Marker marker = mMap.addMarker(markerOptions);
                        // --- END OF NEW LOGIC ---

                        if (marker != null) {
                            marker.setTag(snapshot.getKey());
                            markerToDonationMap.put(marker, donation);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                Log.e(TAG, "Failed to load donations.", databaseError.toException());
            }
        });

        mMap.setInfoWindowAdapter(new GoogleMap.InfoWindowAdapter() {
            @Nullable
            @Override
            public View getInfoWindow(@NonNull Marker marker) {
                return null;
            }

            @Nullable
            @Override
            public View getInfoContents(@NonNull Marker marker) {
                View infoView = getLayoutInflater().inflate(R.layout.custom_info_window, null);
                TextView title = infoView.findViewById(R.id.info_title);
                TextView snippet = infoView.findViewById(R.id.info_snippet);
                Button claimButton = infoView.findViewById(R.id.claim_button);

                title.setText(marker.getTitle());
                snippet.setText(marker.getSnippet());

                model donation = markerToDonationMap.get(marker);
                if (donation != null && "available".equals(donation.getStatus())) {
                    claimButton.setVisibility(View.VISIBLE);
                } else {
                    claimButton.setVisibility(View.GONE);
                }
                return infoView;
            }
        });

        mMap.setOnInfoWindowClickListener(marker -> {
            model donation = markerToDonationMap.get(marker);
            String donationKey = (String) marker.getTag();
            String currentUserId = fAuth.getCurrentUser() != null ? fAuth.getCurrentUser().getUid() : null;

            if (donation != null && donationKey != null && "available".equals(donation.getStatus()) && currentUserId != null) {
                if (currentUserId.equals(donation.getUserid())) {
                    Toast.makeText(FoodMap.this, "You cannot claim your own donation.", Toast.LENGTH_SHORT).show();
                    return;
                }
                claimDonation(donationKey, currentUserId, marker);
            }
        });
    }

    private void claimDonation(String donationKey, String receiverId, Marker marker) {
        DatabaseReference donationRef = dbRef.child(donationKey);
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "claimed");
        updates.put("claimedBy", receiverId);

        donationRef.updateChildren(updates).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                Toast.makeText(this, "Donation Claimed!", Toast.LENGTH_LONG).show();
                // When an item is claimed, remove its green pin from the map
                marker.remove();
                markerToDonationMap.remove(marker);
            } else {
                Toast.makeText(this, "Failed to claim donation. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                setupMap();
            } else {
                Toast.makeText(this, "Location permission is required to find donations.", Toast.LENGTH_LONG).show();
            }
        }
    }
}
