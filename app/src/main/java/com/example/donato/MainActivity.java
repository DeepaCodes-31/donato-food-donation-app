package com.example.donato;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MainActivity extends AppCompatActivity {

    // You were missing the declaration for the 'history' card here.
    CardView donate, receive, logout, foodmap, about, contact, mypin, history;
    FirebaseAuth fAuth;

    private DatabaseReference donationsRef;
    private ChildEventListener donationsListener;
    private static boolean isListenerAttached = false;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    Log.d("Permission", "Notification permission granted.");
                } else {
                    Log.d("Permission", "Notification permission denied.");
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Ask for permissions and set up the notification channel
        askNotificationPermission();
        NotificationHelper.createNotificationChannel(this);

        // Attach the database listener only once
        if (!isListenerAttached) {
            listenForNewDonations();
            isListenerAttached = true;
        }

        // --- THIS IS THE CRITICAL FIX ---
        // You were missing the findViewById call for the history card.
        donate = findViewById(R.id.cardDonate);
        receive = findViewById(R.id.cardReceive);
        logout = findViewById(R.id.cardLogout);
        foodmap = findViewById(R.id.cardFoodmap);
        mypin = findViewById(R.id.cardMyPin);
        history = findViewById(R.id.cardHistory);
        about = findViewById(R.id.cardAboutus);
        contact = findViewById(R.id.cardContact);
        // --- END OF FIX ---

        fAuth = FirebaseAuth.getInstance();
        if (fAuth.getCurrentUser() == null) {
            // If user is not logged in, redirect to landing page
            Intent intent = new Intent(MainActivity.this, landingpage.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish(); // Finish MainActivity so the user can't come back to it
            return;
        }

        // Set up all the click listeners
        setupClickListeners();
    }

    private void setupClickListeners() {
        donate.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), Donate.class)));
        receive.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), Receive.class)));
        foodmap.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), FoodMap.class)));
        mypin.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), MyPin.class)));
        // This listener will now work correctly because the 'history' variable is not null
        history.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), History.class)));

        contact.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), Contact.class)));
        about.setOnClickListener(v -> startActivity(new Intent(getApplicationContext(), About.class)));

        logout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(MainActivity.this, landingpage.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void listenForNewDonations() {
        donationsRef = FirebaseDatabase.getInstance().getReference("donations");

        donationsListener = new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {
                Donation newDonation = snapshot.getValue(Donation.class);
                if (newDonation != null) {
                    Log.d("DB_LISTENER", "New donation detected: " + newDonation.getFoodName());
                    NotificationHelper.showDonationNotification(MainActivity.this, newDonation.getFoodName(), newDonation.getCity());
                }
            }

            @Override public void onChildChanged(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}
            @Override public void onChildRemoved(@NonNull DataSnapshot snapshot) {}
            @Override public void onChildMoved(@NonNull DataSnapshot snapshot, @Nullable String previousChildName) {}
            @Override public void onCancelled(@NonNull DatabaseError error) {
                Log.w("DB_LISTENER", "Database listener was cancelled", error.toException());
            }
        };

        donationsRef.addChildEventListener(donationsListener);
        Log.d("DB_LISTENER", "Successfully attached the donation listener.");
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
                    PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (donationsRef != null && donationsListener != null) {
            donationsRef.removeEventListener(donationsListener);
            isListenerAttached = false;
            Log.d("DB_LISTENER", "Donation listener removed.");
        }
    }
}
