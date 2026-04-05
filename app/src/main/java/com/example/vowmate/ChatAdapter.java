package com.example.vowmate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    private List<ChatMessage> chatMessages;
    private String currentUsername;

    public ChatAdapter(List<ChatMessage> chatMessages, String currentUsername) {
        this.chatMessages = chatMessages;
        this.currentUsername = currentUsername;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.chat_item, parent, false);
        return new ChatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMessage msg = chatMessages.get(position);
        boolean isMe = msg.getSender().equalsIgnoreCase(currentUsername);

        if (isMe) {
            holder.rightLayout.setVisibility(View.VISIBLE);
            holder.leftLayout.setVisibility(View.GONE);
            holder.rightSender.setText("You");
            holder.rightMessage.setText(msg.getMessage());
            holder.rightTime.setText(formatTimestamp(msg.getTimestamp()));
        } else {
            holder.leftLayout.setVisibility(View.VISIBLE);
            holder.rightLayout.setVisibility(View.GONE);
            holder.leftSender.setText(msg.getSender());
            holder.leftMessage.setText(msg.getMessage());
            holder.leftTime.setText(formatTimestamp(msg.getTimestamp()));
        }
    }

    @Override
    public int getItemCount() {
        return chatMessages.size();
    }

    private String formatTimestamp(long timestamp) {
        return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(timestamp));
    }

    public static class ChatViewHolder extends RecyclerView.ViewHolder {
        LinearLayout leftLayout, rightLayout;
        TextView leftSender, leftMessage, leftTime;
        TextView rightSender, rightMessage, rightTime;
        ImageView leftAvatar, rightAvatar;

        public ChatViewHolder(@NonNull View itemView) {
            super(itemView);
            leftLayout = itemView.findViewById(R.id.leftMessageLayout);
            rightLayout = itemView.findViewById(R.id.rightMessageLayout);
            leftSender = itemView.findViewById(R.id.leftSender);
            leftMessage = itemView.findViewById(R.id.leftMessage);
            leftTime = itemView.findViewById(R.id.leftTime);
            rightSender = itemView.findViewById(R.id.rightSender);
            rightMessage = itemView.findViewById(R.id.rightMessage);
            rightTime = itemView.findViewById(R.id.rightTime);
            leftAvatar = itemView.findViewById(R.id.leftAvatar);
            rightAvatar = itemView.findViewById(R.id.rightAvatar);
        }
    }
}
