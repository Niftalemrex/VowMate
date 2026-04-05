package com.example.vowmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class ChatListActivity extends AppCompatActivity {

    private DatabaseReference chatRef;
    private List<ChatMessage> chatList;
    private ChatListAdapter chatListAdapter;
    private String currentPhone;

    private RecyclerView recyclerView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        SharedPreferences prefs = getSharedPreferences("VowMatePrefs", MODE_PRIVATE);
        currentPhone = prefs.getString("phone", "");

        chatList = new ArrayList<>();
        chatListAdapter = new ChatListAdapter(chatList, currentPhone, new ChatListAdapter.OnChatClickListener() {
            @Override
            public void onChatClick(String receiverUid, String receiverName) {
                Intent intent = new Intent(ChatListActivity.this, ChatRoomActivity.class);
                intent.putExtra("receiverUid", receiverUid);
                intent.putExtra("receiverName", receiverName);
                startActivity(intent);
            }

            @Override
            public void onDeleteChat(ChatMessage chatMessage) {
                if (chatMessage.getMessageId() != null) {
                    chatRef.child("personal").child(chatMessage.getMessageId())
                            .removeValue()
                            .addOnSuccessListener(unused -> {
                                Toast.makeText(ChatListActivity.this, "Chat deleted", Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(ChatListActivity.this, "Failed to delete chat: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                }
            }
        });
        recyclerView.setAdapter(chatListAdapter);

        chatRef = FirebaseDatabase.getInstance().getReference("chats");

        loadChats("personal");
    }

    private void loadChats(String chatType) {
        chatRef.child(chatType).addValueEventListener(new ValueEventListener() {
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
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ChatListActivity.this, "Failed to load chats: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
