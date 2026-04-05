package com.example.vowmate;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class PersonalChatAdapter extends RecyclerView.Adapter<PersonalChatAdapter.UserViewHolder> {

    private final List<ChatUser> userList;
    private final Context context;

    public PersonalChatAdapter(Context context, List<ChatUser> userList) {
        this.context = context;
        this.userList = userList;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Use item_chat_user.xml for the user list item layout
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat_user, parent, false);
        return new UserViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        ChatUser user = userList.get(position);
        holder.nameText.setText(user.getUsername());  // Display username

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChatRoomActivity.class);
            intent.putExtra("receiverUid", user.getPhone());      // use phone as UID (or change if you have a real UID)
            intent.putExtra("receiverName", user.getUsername());  // pass username as name

            // If context is not an Activity context, add FLAG_ACTIVITY_NEW_TASK
            if (!(context instanceof android.app.Activity)) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView nameText;

        UserViewHolder(View itemView) {
            super(itemView);
            nameText = itemView.findViewById(R.id.textViewUserName);
        }
    }
}
