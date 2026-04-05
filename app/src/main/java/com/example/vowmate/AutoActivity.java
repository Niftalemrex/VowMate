package com.example.vowmate;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AutoActivity extends AppCompatActivity {

    private EditText editTextNames, editTextPhones, editTextEmails, editTextMessage;
    private Button scheduleButton;
    private long weddingTimestamp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auto);

        editTextNames = findViewById(R.id.editTextNames);
        editTextPhones = findViewById(R.id.editTextNumbers);
        editTextEmails = findViewById(R.id.editTextEmails);
        editTextMessage = findViewById(R.id.editTextMessage);
        scheduleButton = findViewById(R.id.buttonStartAutoSend);

        SharedPreferences prefs = getSharedPreferences("WeddingPrefs", MODE_PRIVATE);
        weddingTimestamp = prefs.getLong("wedding_timestamp", 0);

        scheduleButton.setOnClickListener(v -> {
            String namesInput = editTextNames.getText().toString().trim();
            String phonesInput = editTextPhones.getText().toString().trim();
            String emailsInput = editTextEmails.getText().toString().trim();
            String message = editTextMessage.getText().toString().trim();

            if (TextUtils.isEmpty(namesInput) || TextUtils.isEmpty(phonesInput)
                    || TextUtils.isEmpty(emailsInput) || TextUtils.isEmpty(message)) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] names = namesInput.split(",");
            String[] phones = phonesInput.split(",");
            String[] emails = emailsInput.split(",");

            if (names.length != phones.length || phones.length != emails.length) {
                Toast.makeText(this, "Mismatch in number of names, phones, and emails", Toast.LENGTH_SHORT).show();
                return;
            }

            // Time to send (7 days before wedding)
            long triggerAtMillis = weddingTimestamp - 7L * 24 * 60 * 60 * 1000;

            for (int i = 0; i < names.length; i++) {
                String nameWithTag = names[i].trim();
                String phone = phones[i].trim();
                String email = emails[i].trim();

                // Extract tag from name (e.g. "John Doe (VIP)" -> tag: VIP, name: John Doe)
                String tag = nameWithTag.replaceAll(".*\\((.*)\\)", "$1").trim();
                String name = nameWithTag.replaceAll("\\s*\\(.*\\)", "").trim();

                if (tag.isEmpty() || tag.equals(nameWithTag)) {
                    tag = "General";  // Fallback tag if no tag is given
                }

                // Assign table number for this guest if not already set
                GuestUtils.assignGuestToTable(this, name, tag);
                String tableNumber = GuestUtils.getTableNumberForName(this, name);

                String fullMessage = message + "\n\nTable Number: " + tableNumber;

                if (System.currentTimeMillis() >= triggerAtMillis) {
                    // Less than 7 days remain — send immediately
                    AutoSendReceiver.sendNow(this, phone, email, fullMessage);
                } else {
                    // Schedule alarm for 7 days before wedding
                    Intent intent = new Intent(this, AutoSendReceiver.class);
                    intent.putExtra("phone", phone);
                    intent.putExtra("email", email);
                    intent.putExtra("message", fullMessage);

                    int requestCode = (name + phone + email).hashCode(); // Unique request code
                    PendingIntent pendingIntent = PendingIntent.getBroadcast(
                            this,
                            requestCode,
                            intent,
                            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
                    );

                    AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                    if (alarmManager != null) {
                        alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
                    }
                }
            }

            Toast.makeText(this, "Auto-send scheduled successfully", Toast.LENGTH_LONG).show();
        });
    }
}
