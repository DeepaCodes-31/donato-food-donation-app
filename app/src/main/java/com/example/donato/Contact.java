package com.example.donato;

import androidx.appcompat.app.AppCompatActivity;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;

public class Contact extends AppCompatActivity {
    EditText name, email, message;
    // 1. ADD THE NEW BUTTON VARIABLE HERE
    Button submit, aboutUsButton;
    boolean isNameValid, isEmailValid, isMessageValid;
    FirebaseAuth fAuth;
    DatabaseReference contactRef;
    String userID;
    public static final String TAG = "TAG";
    TextInputLayout nameError, emailError, messageError;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact);

        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        message = findViewById(R.id.message);
        submit = findViewById(R.id.submit);
        nameError = findViewById(R.id.nameError);
        emailError = findViewById(R.id.emailError);
        messageError = findViewById(R.id.messageError);

        // 2. FIND THE NEW BUTTON BY ITS ID
        aboutUsButton = findViewById(R.id.aboutUsButton);

        fAuth = FirebaseAuth.getInstance();
        contactRef = FirebaseDatabase.getInstance().getReference("contact_data");

        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SetValidation();
            }
        });

        // 3. ADD THE CLICK LISTENER FOR THE "ABOUT US" BUTTON
        aboutUsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Create an Intent to launch AboutUsActivity
                Intent intent = new Intent(Contact.this, About.class);
                startActivity(intent);
            }
        });
    }

    public void SetValidation() {

        // Validate name
        if (name.getText().toString().isEmpty()) {
            nameError.setError(getResources().getString(R.string.name_error));
            isNameValid = false;
        } else {
            isNameValid = true;
            nameError.setErrorEnabled(false);
        }

        // Validate email
        if (email.getText().toString().isEmpty()) {
            emailError.setError(getResources().getString(R.string.email_error));
            isEmailValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email.getText().toString()).matches()) {
            emailError.setError(getResources().getString(R.string.error_invalid_email));
            isEmailValid = false;
        } else {
            isEmailValid = true;
            emailError.setErrorEnabled(false);
        }

        // Validate message
        if (message.getText().toString().isEmpty()) {
            // CORRECTED: Use a specific error message for this field
            messageError.setError(getResources().getString(R.string.message_error));
            isMessageValid = false;
        } else {
            isMessageValid = true;
            messageError.setErrorEnabled(false);
        }

        if (isNameValid && isEmailValid && isMessageValid) {

            String Name = name.getText().toString().trim();
            String Email = email.getText().toString().trim();
            String Message = message.getText().toString().trim();
            userID = fAuth.getCurrentUser() != null ? fAuth.getCurrentUser().getUid() : "Guest";

            // Generate a unique ID for each contact entry
            String contactId = contactRef.push().getKey();

            Map<String, Object> contactData = new HashMap<>();
            contactData.put("timestamp", System.currentTimeMillis());
            contactData.put("name", Name);
            contactData.put("email", Email);
            contactData.put("message", Message);
            contactData.put("userid", userID);

            if (contactId != null) {
                contactRef.child(contactId).setValue(contactData)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(getApplicationContext(), "Message sent successfully!", Toast.LENGTH_SHORT).show();
                            Log.d(TAG, "Successfully! We will shortly revert you back.");

                            Intent intent = new Intent(Contact.this, MainActivity.class);
                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
                            startActivity(intent);
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(getApplicationContext(), "Error! " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            Log.w(TAG, "Error!", e);
                        });
            }
        }
    }
}
