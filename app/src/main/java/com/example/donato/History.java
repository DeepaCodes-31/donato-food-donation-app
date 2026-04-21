package com.example.donato;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar; // Import ProgressBar
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query; // Import Query
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat; // Import for date formatting
import java.util.Date;             // Import for date formatting
import java.util.Locale;           // Import for date formatting

public class History extends AppCompatActivity {

    private TextView dataTextView;
    private ProgressBar progressBar; // Add ProgressBar
    private DatabaseReference dbRef;
    private FirebaseAuth fAuth;

    @SuppressLint({"MissingInflatedId", "SetTextI18n"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // The new XML has a different layout structure
        setContentView(R.layout.activity_history);

        // Initialize views from the new layout
        dataTextView = findViewById(R.id.history_data_textview);
        progressBar = findViewById(R.id.history_progressbar);

        fAuth = FirebaseAuth.getInstance();
        String currentUserId = (fAuth.getCurrentUser() != null) ? fAuth.getCurrentUser().getUid() : null;

        // Check if user is logged in
        if (currentUserId == null) {
            dataTextView.setText("You must be logged in to view history.");
            progressBar.setVisibility(View.GONE);
            return;
        }

        // Get reference to the "user_data" node in Firebase
        dbRef = FirebaseDatabase.getInstance().getReference("user_data");
        fetchHistoryData(currentUserId);
    }

    private void fetchHistoryData(String userId) {
        // Show progress bar while data is loading
        progressBar.setVisibility(View.VISIBLE);
        dataTextView.setVisibility(View.GONE);

        // Create a query to fetch data only for the current user, ordered by timestamp
        Query userHistoryQuery = dbRef.orderByChild("userid").equalTo(userId);

        userHistoryQuery.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                // Hide progress bar once data is fetched
                progressBar.setVisibility(View.GONE);
                dataTextView.setVisibility(View.VISIBLE);

                if (!dataSnapshot.exists()) {
                    dataTextView.setText("No history found for your account.");
                    return;
                }

                // Use StringBuilder for efficient string building
                StringBuilder historyBuilder = new StringBuilder();
                for (DataSnapshot snapshot : dataSnapshot.getChildren()) {
                    model entry = snapshot.getValue(model.class);
                    if (entry != null) {
                        // THIS IS THE KEY FIX: Format the timestamp
                        String formattedDate = formatDate(entry.getTimestamp());

                        // Append the formatted data to the StringBuilder
                        historyBuilder.append("Name: ").append(entry.getName()).append("\n");
                        historyBuilder.append("Type: ").append(entry.getType()).append("\n");
                        historyBuilder.append("Description: ").append(entry.getDescription()).append("\n");
                        historyBuilder.append("Date & Time: ").append(formattedDate).append("\n\n");
                    }
                }

                // Set the final built string to the TextView
                dataTextView.setText(historyBuilder.toString());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError databaseError) {
                // Hide progress bar on error
                progressBar.setVisibility(View.GONE);
                dataTextView.setVisibility(View.VISIBLE);
                dataTextView.setText("Failed to load history: " + databaseError.getMessage());
            }
        });
    }

    /**
     * Helper method to convert a Long timestamp into a human-readable Date string.
     * @param timestamp The time in milliseconds.
     * @return A formatted date string (e.g., "2024-10-27 09:45 AM").
     */
    private String formatDate(long timestamp) {
        // If timestamp is 0 or not available, return a default string
        if (timestamp == 0) {
            return "Date not available";
        }
        try {
            // Define the desired date format
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.getDefault());
            Date date = new Date(timestamp);
            return sdf.format(date);
        } catch (Exception e) {
            // In case of an error during formatting, return an error message
            return "Invalid Date";
        }
    }
}

