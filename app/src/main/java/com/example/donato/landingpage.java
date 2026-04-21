package com.example.donato;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class landingpage extends AppCompatActivity {

    // 1. Declare variables for all your clickable cards
    CardView cardLogin, cardRegister, cardAboutUs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landingpage);

        // 2. Initialize the variables by finding them in the layout
        //    A NullPointerException happens if you skip this step!
        cardLogin = findViewById(R.id.cardLogin);
        cardRegister = findViewById(R.id.cardRegister);
        cardAboutUs = findViewById(R.id.cardAboutus); // Corrected ID from 'cardAboutus'

        // 3. Set up the click listener for the Login card
        cardLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // IMPORTANT: Replace 'Login.class' with your actual Login activity name
                Intent intent = new Intent(landingpage.this, Logup.class);
                startActivity(intent);
            }
        });

        // 4. Set up the click listener for the Register card
        cardRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // IMPORTANT: Replace 'Register.class' with your actual Register activity name
                Intent intent = new Intent(landingpage.this, Signup.class);
                startActivity(intent);
            }
        });

        // 5. Set up the click listener for the "About Us" card
        cardAboutUs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // This creates an intent to open your existing AboutUsActivity
                Intent intent = new Intent(landingpage.this, About.class);
                startActivity(intent);
            }
        });
    }
}
