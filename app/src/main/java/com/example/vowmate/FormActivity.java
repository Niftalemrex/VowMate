package com.example.vowmate;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class FormActivity extends AppCompatActivity {

    private TextInputEditText partner1NameInput, partner2NameInput, weddingDateInput, guestCountInput;
    private Calendar calendar;
    private SimpleDateFormat dateFormatter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_form);

        partner1NameInput = findViewById(R.id.partner1NameInput);
        partner2NameInput = findViewById(R.id.partner2NameInput);
        weddingDateInput = findViewById(R.id.weddingDateInput);
        guestCountInput = findViewById(R.id.guestCountInput);
        MaterialButton saveButton = findViewById(R.id.saveButton);

        calendar = Calendar.getInstance();
        dateFormatter = new SimpleDateFormat("EEE, MMM d, yyyy 'at' h:mm a", Locale.getDefault());

        weddingDateInput.setOnClickListener(v -> showDatePicker());

        saveButton.setOnClickListener(v -> saveWeddingDetails());
    }

    private void showDatePicker() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    showTimePicker();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showTimePicker() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minute);
                    updateDateInput();
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                false
        );
        timePickerDialog.show();
    }

    private void updateDateInput() {
        String formattedDate = dateFormatter.format(calendar.getTime());
        weddingDateInput.setText(formattedDate);
    }

    private void saveWeddingDetails() {
        String partner1 = partner1NameInput.getText().toString().trim();
        String partner2 = partner2NameInput.getText().toString().trim();
        String dateTime = weddingDateInput.getText().toString().trim();
        String guestCountStr = guestCountInput.getText().toString().trim();

        if (partner1.isEmpty() || partner2.isEmpty() || dateTime.isEmpty() || guestCountStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int guestCount;
        try {
            guestCount = Integer.parseInt(guestCountStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Guest count must be a number", Toast.LENGTH_SHORT).show();
            return;
        }

        long timestamp = calendar.getTimeInMillis();

        // Save to SharedPreferences
        SharedPreferences prefs = getSharedPreferences("WeddingPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("partner1_name", partner1);
        editor.putString("partner2_name", partner2);
        editor.putString("wedding_date", dateTime);
        editor.putString("guest_count", guestCountStr);
        editor.putLong("wedding_timestamp", timestamp);
        editor.apply();

        // Save to Room (off main thread)
        new Thread(() -> {
            WeddingDetails details = new WeddingDetails(partner1, partner2, dateTime, guestCount, timestamp);
            AppDatabase.getInstance(getApplicationContext()).weddingDao().insertWedding(details);

            runOnUiThread(() -> {
                Toast.makeText(FormActivity.this, "Details saved!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(FormActivity.this, HomeActivity.class));
                finish();
            });
        }).start();
    }
}
