package com.example.vowmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UsersListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private UsersAdapter usersAdapter;
    private List<UserItem> userList = new ArrayList<>();
    private FirebaseFirestore firestore;
    private FirebaseAuth auth;

    private Button btnCreateGroup;

    private String chatType;  // "personal" or "group"

    private List<UserItem> selectedUsers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users_list);

        recyclerView = findViewById(R.id.recyclerViewUsers);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        btnCreateGroup = findViewById(R.id.btnCreateGroup);

        firestore = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        chatType = getIntent().getStringExtra("chat_type");

        if ("group".equals(chatType)) {
            btnCreateGroup.setVisibility(View.VISIBLE);
            // Adapter for group chat allows multiple selection
            usersAdapter = new UsersAdapter(userList, user -> {
                toggleUserSelection(user);
            }, true); // pass true to enable multi-select
        } else {
            btnCreateGroup.setVisibility(View.GONE);
            // Adapter for personal chat single tap starts chat immediately
            usersAdapter = new UsersAdapter(userList, user -> {
                createChatWithUser(user);
            }, false);
        }

        recyclerView.setAdapter(usersAdapter);

        btnCreateGroup.setOnClickListener(v -> {
            if (selectedUsers.size() < 2) {
                Toast.makeText(this, "Select at least two users for a group chat", Toast.LENGTH_SHORT).show();
                return;
            }
            createGroupChat();
        });

        loadUsers();
    }

    private void loadUsers() {
        String currentUserId = auth.getCurrentUser().getUid();

        firestore.collection("users")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    userList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String uid = doc.getString("uid");
                        if (!uid.equals(currentUserId)) {
                            userList.add(new UserItem(
                                    uid,
                                    doc.getString("name"),
                                    doc.getString("email")
                            ));
                        }
                    }
                    usersAdapter.notifyDataSetChanged();
                });
    }

    private void toggleUserSelection(UserItem user) {
        if (selectedUsers.contains(user)) {
            selectedUsers.remove(user);
            user.setSelected(false);
        } else {
            selectedUsers.add(user);
            user.setSelected(true);
        }
        usersAdapter.notifyDataSetChanged();
    }

    private void createChatWithUser(UserItem user) {
        String currentUserId = auth.getCurrentUser().getUid();
        // Create chatId in consistent way so it's same for both users (order ids alphabetically)
        String chatId = currentUserId.compareTo(user.getUid()) < 0 ?
                currentUserId + "_" + user.getUid() : user.getUid() + "_" + currentUserId;

        Map<String, Object> chatData = new HashMap<>();
        chatData.put("chatName", user.getName());
        chatData.put("type", "personal");
        chatData.put("lastMessage", "");
        List<String> members = new ArrayList<>();
        members.add(currentUserId);
        members.add(user.getUid());
        chatData.put("members", members);

        firestore.collection("chats").document(chatId)
                .set(chatData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Chat created.", Toast.LENGTH_SHORT).show();
                    finish(); // or navigate back to ChatActivity
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void createGroupChat() {
        String currentUserId = auth.getCurrentUser().getUid();

        // Generate a new unique group chat ID (e.g. using Firestore auto id)
        String groupChatId = firestore.collection("chats").document().getId();

        // Get group name (for simplicity, combine names or you can prompt user to input name)
        StringBuilder groupName = new StringBuilder("Group: ");
        for (UserItem user : selectedUsers) {
            groupName.append(user.getName()).append(", ");
        }
        groupName.setLength(groupName.length() - 2); // Remove last comma

        Map<String, Object> chatData = new HashMap<>();
        chatData.put("chatName", groupName.toString());
        chatData.put("type", "group");
        chatData.put("lastMessage", "");
        List<String> members = new ArrayList<>();
        members.add(currentUserId);
        for (UserItem user : selectedUsers) {
            members.add(user.getUid());
        }
        chatData.put("members", members);

        firestore.collection("chats").document(groupChatId)
                .set(chatData)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Group chat created.", Toast.LENGTH_SHORT).show();
                    finish(); // or navigate back to ChatActivity
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
