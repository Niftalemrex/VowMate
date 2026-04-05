package com.example.vowmate;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class ChatRoomActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private EditText inputMessage;
    private ImageButton sendButton;

    private ChatMessageAdapter chatMessageAdapter;
    private final List<ChatMessage> messages = new ArrayList<>();

    private DatabaseReference chatRef;
    private String currentUsername, currentPhone;
    private String receiverUid, receiverName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chatroom);

        // UI components
        recyclerView = findViewById(R.id.recyclerViewChat);
        inputMessage = findViewById(R.id.editTextMessage);
        sendButton = findViewById(R.id.buttonSend);

        // Load current user info from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("VowMatePrefs", MODE_PRIVATE);
        currentUsername = prefs.getString("username", "User");
        currentPhone = prefs.getString("phone", "");

        // Get receiver info from intent extras
        receiverUid = getIntent().getStringExtra("receiverUid");
        receiverName = getIntent().getStringExtra("receiverName");

        if (receiverUid == null || receiverName == null) {
            Toast.makeText(this, "Chat data missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Generate chat room ID by sorting phone numbers (consistent)
        String chatRoomId = getChatRoomId(currentPhone, receiverUid);
        chatRef = FirebaseDatabase.getInstance().getReference("chats").child("personal").child(chatRoomId);

        // Setup RecyclerView and Adapter
        chatMessageAdapter = new ChatMessageAdapter(messages, currentPhone);  // Pass currentPhone (senderUid)
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(chatMessageAdapter);

        // Load existing messages from Firebase
        loadMessages();

        // Send button click listener
        sendButton.setOnClickListener(v -> sendMessage());
    }

    private void sendMessage() {
        String text = inputMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        String messageId = chatRef.push().getKey();
        if (messageId == null) return;

        // Create ChatMessage with full details (all 7 parameters)
        ChatMessage message = new ChatMessage(
                messageId,
                currentUsername,   // sender display name
                currentPhone,      // sender UID (phone)
                receiverName,      // receiver display name
                receiverUid,       // receiver UID (phone)
                text,
                System.currentTimeMillis()
        );

        // Push message to Firebase under chatRoomId
        chatRef.child(messageId).setValue(message)
                .addOnSuccessListener(aVoid -> inputMessage.setText(""))  // clear input
                .addOnFailureListener(e -> Toast.makeText(this, "Send failed", Toast.LENGTH_SHORT).show());
    }

    private void loadMessages() {
        chatRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messages.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    ChatMessage msg = snap.getValue(ChatMessage.class);
                    if (msg != null) messages.add(msg);
                }
                chatMessageAdapter.notifyDataSetChanged();
                recyclerView.scrollToPosition(messages.size() - 1);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ChatRoomActivity.this, "Failed to load messages", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String getChatRoomId(String phone1, String phone2) {
        // Alphabetically sort phone numbers so chatRoomId is consistent between users
        return (phone1.compareTo(phone2) < 0) ? phone1 + "_" + phone2 : phone2 + "_" + phone1;
    }
}
