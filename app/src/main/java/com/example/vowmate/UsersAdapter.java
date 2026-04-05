package com.example.vowmate;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import android.widget.CheckBox;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserViewHolder> {

    private List<UserItem> users;
    private OnUserClickListener listener;
    private boolean multiSelectEnabled;

    public interface OnUserClickListener {
        void onUserClick(UserItem user);
    }

    // Updated constructor with multiSelectEnabled
    public UsersAdapter(List<UserItem> users, OnUserClickListener listener, boolean multiSelectEnabled) {
        this.users = users;
        this.listener = listener;
        this.multiSelectEnabled = multiSelectEnabled;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        UserItem user = users.get(position);
        holder.nameTextView.setText(user.getName());
        holder.emailTextView.setText(user.getEmail());

        if (multiSelectEnabled) {
            holder.checkbox.setVisibility(View.VISIBLE);
            holder.checkbox.setChecked(user.isSelected());
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onUserClick(user);
            });
            holder.checkbox.setOnClickListener(v -> {
                if (listener != null) listener.onUserClick(user);
            });
        } else {
            holder.checkbox.setVisibility(View.GONE);
            holder.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onUserClick(user);
            });
        }
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public List<UserItem> getSelectedUsers() {
        List<UserItem> selectedUsers = new ArrayList<>();
        for (UserItem user : users) {
            if (user.isSelected()) {
                selectedUsers.add(user);
            }
        }
        return selectedUsers;
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, emailTextView;
        CheckBox checkbox;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.textViewName);
            emailTextView = itemView.findViewById(R.id.textViewEmail);
            checkbox = itemView.findViewById(R.id.checkboxSelect); // Add this checkbox in your item_user.xml
        }
    }
}
