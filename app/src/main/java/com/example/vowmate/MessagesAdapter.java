package com.example.vowmate;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import java.util.List;
import java.util.ArrayList;
import androidx.annotation.NonNull;

import androidx.recyclerview.widget.RecyclerView;

public class MessagesAdapter extends RecyclerView.Adapter<MessagesAdapter.MsgViewHolder> {
    private List<Message> messages = new ArrayList<>();
    private String currentUid;

    public void setMessages(List<Message> newMsgs, String uid) {
        messages = newMsgs;
        currentUid = uid;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MsgViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        TextView tv = new TextView(parent.getContext());
        tv.setPadding(16, 8, 16, 8);
        return new MsgViewHolder(tv);
    }

    @Override
    public void onBindViewHolder(@NonNull MsgViewHolder holder, int position) {
        Message msg = messages.get(position);
        TextView tv = (TextView) holder.itemView;
        tv.setText(msg.text);
        tv.setBackgroundColor(msg.senderId.equals(currentUid) ? 0xFFD0F0C0 : 0xFFE0E0E0);
        ((ViewGroup.MarginLayoutParams) tv.getLayoutParams()).setMargins(
                msg.senderId.equals(currentUid) ? 200 : 16, 8,
                msg.senderId.equals(currentUid) ? 16 : 200, 8
        );
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MsgViewHolder extends RecyclerView.ViewHolder {
        MsgViewHolder(@NonNull View itemView) {
            super(itemView);
        }
    }
}
