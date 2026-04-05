package com.example.vowmate;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class AddTaskActivity extends AppCompatActivity {

    private EditText editTextTitle, editTextDescription;
    private Button buttonDateTime, buttonSave;
    private TextView textViewDateTime;

    private long selectedTimeMillis = 0;

    private DatabaseReference tasksRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_addtask);

        editTextTitle = findViewById(R.id.editTextTitle);
        editTextDescription = findViewById(R.id.editTextDescription);
        buttonDateTime = findViewById(R.id.buttonDateTime);
        buttonSave = findViewById(R.id.buttonSave);
        textViewDateTime = findViewById(R.id.textViewDateTime);

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks");

        createNotificationChannel();

        buttonDateTime.setOnClickListener(v -> showDateTimePicker());
        buttonSave.setOnClickListener(v -> saveTask());
    }

    private void showDateTimePicker() {
        final Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                            (view1, hourOfDay, minute) -> {
                                Calendar selectedDateTime = Calendar.getInstance();
                                selectedDateTime.set(year, month, dayOfMonth, hourOfDay, minute, 0);
                                selectedTimeMillis = selectedDateTime.getTimeInMillis();
                                updateDateTimeText();
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true);
                    timePickerDialog.show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void updateDateTimeText() {
        if (selectedTimeMillis == 0) {
            textViewDateTime.setText("No date/time selected");
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            textViewDateTime.setText("Selected: " + sdf.format(selectedTimeMillis));
        }
    }

    private void saveTask() {
        String title = editTextTitle.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();

        if (title.isEmpty()) {
            editTextTitle.setError("Title is required");
            editTextTitle.requestFocus();
            return;
        }
        if (selectedTimeMillis == 0) {
            Toast.makeText(this, "Please select date and time", Toast.LENGTH_SHORT).show();
            return;
        }

        String id = UUID.randomUUID().toString();
        Task task = new Task(id, title, description, selectedTimeMillis, false);

        tasksRef.child(id).setValue(task).addOnCompleteListener(task1 -> {
            if (task1.isSuccessful()) {
                scheduleNotification(task);
                Toast.makeText(AddTaskActivity.this, "Task saved", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(AddTaskActivity.this, "Failed to save task", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void scheduleNotification(Task task) {
        Intent intent = new Intent(this, ReminderBroadcastReceiver.class);
        intent.putExtra("taskId", task.id);
        intent.putExtra("title", task.title);
        intent.putExtra("description", task.description);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, task.id.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, task.timeMillis, pendingIntent);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "TaskReminderChannel";
            String description = "Channel for Task Reminders";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("taskReminderChannel", name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null)
                notificationManager.createNotificationChannel(channel);
        }
    }
}
