package com.example.vowmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

public class ChatSignupActivity extends AppCompatActivity {

    private EditText usernameEditText, phoneEditText;
    private Button signupBtn;
    private DatabaseReference usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activitychat_signup);  // fixed filename to activity_chat_signup.xml

        usernameEditText = findViewById(R.id.editUsername);
        phoneEditText = findViewById(R.id.editPhone);
        signupBtn = findViewById(R.id.btnSignup);

        usersRef = FirebaseDatabase.getInstance().getReference("users");

        signupBtn.setOnClickListener(v -> {
            String username = usernameEditText.getText().toString().trim();
            String phone = phoneEditText.getText().toString().trim();

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(phone)) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if phone already registered
            usersRef.child(phone).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        Toast.makeText(ChatSignupActivity.this, "Phone number already registered", Toast.LENGTH_SHORT).show();
                    } else {
                        // Save new user
                        usersRef.child(phone).setValue(new ChatUser(username, phone))
                                .addOnSuccessListener(aVoid -> {
                                    // Save locally
                                    SharedPreferences prefs = getSharedPreferences("VowMatePrefs", MODE_PRIVATE);
                                    prefs.edit().putString("username", username)
                                            .putString("phone", phone)
                                            .apply();

                                    Toast.makeText(ChatSignupActivity.this, "Signup successful", Toast.LENGTH_SHORT).show();

                                    // Go to add chat user screen
                                    startActivity(new Intent(ChatSignupActivity.this, AddChatUserActivity.class));
                                    finish();
                                })
                                .addOnFailureListener(e -> Toast.makeText(ChatSignupActivity.this, "Failed to signup: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(ChatSignupActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
