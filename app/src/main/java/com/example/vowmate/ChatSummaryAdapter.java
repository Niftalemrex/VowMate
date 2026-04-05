package com.example.vowmate;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatSummaryAdapter extends RecyclerView.Adapter<ChatSummaryAdapter.ViewHolder> {

    private final List<ChatSummary> chatSummaries;
    private final String currentUserPhone;

    public ChatSummaryAdapter(List<ChatSummary> chatSummaries, String currentUserPhone) {
        this.chatSummaries = chatSummaries;
        this.currentUserPhone = currentUserPhone;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context context = parent.getContext();
        View view = LayoutInflater.from(context).inflate(R.layout.chat_summary_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatSummary chat = chatSummaries.get(position);

        holder.phoneText.setText(chat.getPhone());
        holder.timeText.setText(formatTimestamp(chat.getLastMessageTimestamp()));

        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, ChatRoomActivity.class);
            intent.putExtra("receiverUid", chat.getPhone());    // Pass phone as ID
            intent.putExtra("receiverName", chat.getUsername()); // Pass username
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return chatSummaries.size();
    }

    private String formatTimestamp(long timestamp) {
        if (timestamp == 0) return "No messages yet";
        return new SimpleDateFormat("HH:mm, MMM dd", Locale.getDefault())
                .format(new Date(timestamp));
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView phoneText, timeText;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            phoneText = itemView.findViewById(R.id.textViewPhone);
            timeText = itemView.findViewById(R.id.textViewTime);
        }
    }
}
