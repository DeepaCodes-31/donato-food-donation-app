package com.example.donato;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

// REMOVED: GoogleApiClient and related old imports
import com.google.android.gms.location.FusedLocationProviderClient; // ADDED
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

// --- CHANGE 1: REMOVE deprecated location interfaces ---
public class Receive extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private Location lastKnownLocation; // Variable to store the found location

    // --- CHANGE 2: REPLACE GoogleApiClient with the modern client ---
    private FusedLocationProviderClient fusedLocationClient;

    private int REQUEST_CODE = 11;
    private SupportMapFragment mapFragment;
    private EditText mFullName, mDescription;
    private Button mSubmitBtn;
    private FirebaseAuth fAuth;
    private DatabaseReference dbRef;
    public static final String TAG = "TAG";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_receive);

        mFullName = findViewById(R.id.receivername);
        mDescription = findViewById(R.id.description);
        mSubmitBtn = findViewById(R.id.submit);

        fAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("user_data");

        // --- CHANGE 3: Initialize the new, faster client ---
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        mapFragment = (SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.google_map);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            mapFragment.getMapAsync(this);
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_CODE);
        }

        // --- CHANGE 4 (CRITICAL BUG FIX): Set the button listener in onCreate ---
        mSubmitBtn.setOnClickListener(v -> submitRequest());
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        mMap.setMyLocationEnabled(true);
        // --- CHANGE 5: Call our new method to get location ---
        fetchLocationAndSetupMap();
    }

    // --- CHANGE 6: New method to get location quickly and update the map ---
    private void fetchLocationAndSetupMap() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                // Location found! Save it and update the map.
                this.lastKnownLocation = location;
                LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());
                mMap.addMarker(new MarkerOptions().position(latLng).title("You are here"));
                mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
            } else {
                Toast.makeText(this, "Unable to get location. Please enable GPS.", Toast.LENGTH_LONG).show();
            }
        });
    }

    // --- CHANGE 7: New standalone method to handle the submission ---
    private void submitRequest() {
        String fullname = mFullName.getText().toString().trim();
        String description = mDescription.getText().toString().trim();

        if (TextUtils.isEmpty(fullname)) { mFullName.setError("Name is Required."); return; }
        if (TextUtils.isEmpty(description)) { mDescription.setError("Description is Required."); return; }
        if (fAuth.getCurrentUser() == null) {
            Toast.makeText(this, "You must be logged in to make a request.", Toast.LENGTH_SHORT).show();
            return;
        }
        // Check that we have a location before proceeding
        if (lastKnownLocation == null) {
            Toast.makeText(this, "Location not available. Cannot submit request.", Toast.LENGTH_SHORT).show();
            return;
        }

        String userID = fAuth.getCurrentUser().getUid();
        String type = "Receiver";
        String status = "request"; // A receiver's entry is a request
        String key = dbRef.push().getKey();

        // Use the constructor that accepts all fields, including status
        model userRequest = new model(fullname, type, description, userID, lastKnownLocation.getLatitude(), lastKnownLocation.getLongitude());

        if (key != null) {
            dbRef.child(key).setValue(userRequest)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getApplicationContext(), "Request Submitted Successfully!", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Success!");
                        Intent intent = new Intent(Receive.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(getApplicationContext(), "Error! Could not submit request.", Toast.LENGTH_SHORT).show();
                        Log.w(TAG, "Error!", e);
                    });
        }
    }

    // --- CHANGE 8: REMOVED all old and slow location methods ---
    // (onLocationChanged, onConnected, onConnectionSuspended, onConnectionFailed, buildGoogleApiClient)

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
