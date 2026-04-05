package com.example.vowmate;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private Context context;
    private List<Task> taskList;

    public TaskAdapter(Context context, List<Task> taskList) {
        this.context = context;
        this.taskList = taskList;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = taskList.get(position);
        holder.taskTitle.setText(task.title);
        holder.taskDescription.setText(task.description);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
        holder.taskTime.setText("Due: " + sdf.format(new Date(task.timeMillis)));

        // Highlight overdue tasks in red
        if (!task.done && task.timeMillis < System.currentTimeMillis()) {
            holder.taskItemLayout.setBackgroundColor(Color.parseColor("#FFCDD2")); // light red
        } else {
            holder.taskItemLayout.setBackgroundColor(Color.WHITE);
        }

        holder.checkBoxDone.setChecked(task.done);

        holder.checkBoxDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Remove task from Firebase
                FirebaseDatabase.getInstance().getReference("tasks")
                        .child(task.id)
                        .removeValue()
                        .addOnSuccessListener(unused -> {
                            cancelNotification(context, task);
                            int removedPosition = holder.getAdapterPosition();
                            taskList.remove(removedPosition);
                            notifyItemRemoved(removedPosition);
                            Toast.makeText(context, "Task marked as done", Toast.LENGTH_SHORT).show();
                        });
            }
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    private void cancelNotification(Context context, Task task) {
        Intent intent = new Intent(context, ReminderBroadcastReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                task.id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView taskTitle, taskDescription, taskTime;
        CheckBox checkBoxDone;
        View taskItemLayout;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            taskTitle = itemView.findViewById(R.id.taskTitle);
            taskDescription = itemView.findViewById(R.id.taskDescription);
            taskTime = itemView.findViewById(R.id.taskTime);
            checkBoxDone = itemView.findViewById(R.id.checkBoxDone);
            taskItemLayout = itemView.findViewById(R.id.taskItemLayout);
        }
    }
}
