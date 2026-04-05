package com.example.vowmate;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

public class AddChatUserActivity extends AppCompatActivity {

    private EditText searchPhoneEditText;
    private Button startChatBtn;
    private DatabaseReference usersRef;
    private DatabaseReference chatsRef;

    private String currentUsername;
    private String currentPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_chatuser);

        searchPhoneEditText = findViewById(R.id.editSearchPhone);
        startChatBtn = findViewById(R.id.btnStartChat);
        usersRef = FirebaseDatabase.getInstance().getReference("users");
        chatsRef = FirebaseDatabase.getInstance().getReference("chats").child("personal");

        SharedPreferences prefs = getSharedPreferences("VowMatePrefs", MODE_PRIVATE);
        currentUsername = prefs.getString("username", "Unknown");
        currentPhone = prefs.getString("phone", "");

        startChatBtn.setOnClickListener(v -> {
            String targetPhone = searchPhoneEditText.getText().toString().trim();

            if (TextUtils.isEmpty(targetPhone)) {
                Toast.makeText(this, "Please enter a phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            if (targetPhone.equals(currentPhone)) {
                Toast.makeText(this, "You cannot chat with yourself", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if target user exists
            usersRef.child(targetPhone).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        String tmpTargetName = snapshot.child("username").getValue(String.class);
                        final String targetName = (tmpTargetName == null || tmpTargetName.isEmpty()) ? targetPhone : tmpTargetName;

                        final String pairKey = createPairKey(currentPhone, targetPhone);

                        // Check if chat between currentPhone and targetPhone already exists
                        chatsRef.orderByChild("pairKey").equalTo(pairKey)
                                .addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(DataSnapshot chatSnapshot) {
                                        if (chatSnapshot.exists()) {
                                            Toast.makeText(AddChatUserActivity.this, "Chat already exists", Toast.LENGTH_SHORT).show();
                                        } else {
                                            String chatId = chatsRef.push().getKey();

                                            ChatMessage chat = new ChatMessage(
                                                    chatId,
                                                    currentUsername,  // sender display name
                                                    currentPhone,     // sender UID (phone)
                                                    targetName,       // receiver display name
                                                    targetPhone,      // receiver UID (phone)
                                                    "Tap to start chatting",
                                                    System.currentTimeMillis()
                                            );

                                            // Save pairKey inside chat object (add pairKey field to ChatMessage)
                                            chat.setPairKey(pairKey);

                                            chatsRef.child(chatId).setValue(chat)
                                                    .addOnSuccessListener(unused -> {
                                                        Toast.makeText(AddChatUserActivity.this, "Chat created", Toast.LENGTH_SHORT).show();
                                                        finish(); // go back to chat list
                                                    })
                                                    .addOnFailureListener(e ->
                                                            Toast.makeText(AddChatUserActivity.this, "Failed to create chat: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                                                    );
                                        }
                                    }

                                    @Override
                                    public void onCancelled(DatabaseError error) {
                                        Toast.makeText(AddChatUserActivity.this, "Error checking chat: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                                    }
                                });
                    } else {
                        Toast.makeText(AddChatUserActivity.this, "User not found", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onCancelled(DatabaseError error) {
                    Toast.makeText(AddChatUserActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    // Create an order-insensitive unique key for chat pairs
    private String createPairKey(String uid1, String uid2) {
        if (uid1.compareTo(uid2) < 0) {
            return uid1 + "_" + uid2;
        } else {
            return uid2 + "_" + uid1;
        }
    }
}
