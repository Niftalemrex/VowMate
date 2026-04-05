package com.example.vowmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.database.*;
import java.util.ArrayList;
import java.util.List;

public class ChatActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private Button btnPersonal, btnGroup, btnBot, btnCreateGroup, btnCreatePersonalChat;
    private RecyclerView chatRecycler;
    private ChatListAdapter chatListAdapter;
    private List<ChatMessage> chatList;

    private DatabaseReference chatRef;
    private String currentUsername = "You"; // Display name
    private String currentPhone;            // Unique user ID, e.g. phone number

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        toolbar = findViewById(R.id.toolbarChat);
        btnPersonal = findViewById(R.id.btnPersonal);
        btnGroup = findViewById(R.id.btnGroup);
        btnBot = findViewById(R.id.btnBot);
        btnCreateGroup = findViewById(R.id.btnCreateGroup);
        btnCreatePersonalChat = findViewById(R.id.btnCreatePersonalChat);
        chatRecycler = findViewById(R.id.chatListRecycler);

        chatList = new ArrayList<>();

        // Load saved username and phone (UID) from SharedPreferences
        SharedPreferences prefs = getSharedPreferences("VowMatePrefs", MODE_PRIVATE);
        currentUsername = prefs.getString("username", "Unknown");
        currentPhone = prefs.getString("phone", "");

        // Create adapter with anonymous inner class to implement listener
        chatListAdapter = new ChatListAdapter(chatList, currentPhone, new ChatListAdapter.OnChatClickListener() {
            @Override
            public void onChatClick(String receiverUid, String receiverName) {
                Intent intent = new Intent(ChatActivity.this, ChatRoomActivity.class);
                intent.putExtra("receiverUid", receiverUid);
                intent.putExtra("receiverName", receiverName);
                startActivity(intent);
            }

            @Override
            public void onDeleteChat(ChatMessage chatMessage) {
                if (chatMessage.getMessageId() != null) {
                    chatRef.child("personal").child(chatMessage.getMessageId())
                            .removeValue()
                            .addOnSuccessListener(unused -> Toast.makeText(ChatActivity.this, "Chat deleted", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(ChatActivity.this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                }
            }
        });

        chatRecycler.setLayoutManager(new LinearLayoutManager(this));
        chatRecycler.setAdapter(chatListAdapter);

        chatRef = FirebaseDatabase.getInstance().getReference("chats");

        toolbar.setNavigationOnClickListener(view -> finish());

        btnPersonal.setOnClickListener(v -> {
            btnCreateGroup.setVisibility(View.GONE);
            btnCreatePersonalChat.setVisibility(View.VISIBLE);
            loadChats("personal");
        });

        btnGroup.setOnClickListener(v -> {
            btnCreatePersonalChat.setVisibility(View.GONE);
            btnCreateGroup.setVisibility(View.VISIBLE);
            loadChats("group");
        });

        btnBot.setOnClickListener(v -> {
            btnCreateGroup.setVisibility(View.GONE);
            btnCreatePersonalChat.setVisibility(View.GONE);
            loadChats("bot");
        });

        btnCreateGroup.setOnClickListener(v -> {
            Intent intent = new Intent(ChatActivity.this, CreateGroupActivity.class);
            startActivity(intent);
        });

        btnCreatePersonalChat.setOnClickListener(v -> {
            Intent intent = new Intent(ChatActivity.this, AddChatUserActivity.class);
            startActivity(intent);
        });

        // Default to personal chat on open
        btnPersonal.performClick();
    }

    private void loadChats(String type) {
        chatRef.child(type).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                chatList.clear();

                for (DataSnapshot snap : snapshot.getChildren()) {
                    ChatMessage message = snap.getValue(ChatMessage.class);
                    if (message != null &&
                            (currentPhone.equals(message.getSenderUid()) || currentPhone.equals(message.getReceiverUid()))) {
                        chatList.add(message);
                    }
                }

                chatListAdapter.notifyDataSetChanged();

                if (!chatList.isEmpty()) {
                    chatRecycler.scrollToPosition(chatList.size() - 1);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Log error if needed
            }
        });
    }
}
