package com.example.vowmate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ChatListViewHolder> {

    public interface OnChatClickListener {
        void onChatClick(String receiverUid, String receiverName);
        void onDeleteChat(ChatMessage chatMessage);
    }

    private List<ChatMessage> chatList;
    private String currentUserUid;
    private OnChatClickListener listener;

    public ChatListAdapter(List<ChatMessage> chatList, String currentUserUid, OnChatClickListener listener) {
        this.chatList = chatList;
        this.currentUserUid = currentUserUid;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChatListViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.chat_list_item, parent, false);
        return new ChatListViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatListViewHolder holder, int position) {
        ChatMessage chat = chatList.get(position);

        String otherUserName;
        String otherUserUid;

        if (chat.getSenderUid() != null && chat.getSenderUid().equals(currentUserUid)) {
            otherUserName = chat.getReceiver() != null ? chat.getReceiver() : "Tap to chat";
            otherUserUid = chat.getReceiverUid();
        } else {
            otherUserName = chat.getSender() != null ? chat.getSender() : "Tap to chat";
            otherUserUid = chat.getSenderUid();
        }

        holder.txtName.setText(otherUserName);
        holder.txtLastMessage.setText(chat.getMessage() != null ? chat.getMessage() : "");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null && otherUserUid != null) {
                listener.onChatClick(otherUserUid, otherUserName);
            }
        });

        holder.btnDeleteChat.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteChat(chat);
            }
        });
    }

    @Override
    public int getItemCount() {
        return chatList.size();
    }

    static class ChatListViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtLastMessage;
        ImageButton btnDeleteChat;

        public ChatListViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.chatName);
            txtLastMessage = itemView.findViewById(R.id.chatLastMessage);
            btnDeleteChat = itemView.findViewById(R.id.btnDeleteChat);
        }
    }
}
