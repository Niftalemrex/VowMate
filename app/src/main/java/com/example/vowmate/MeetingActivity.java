package com.example.vowmate;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MeetingActivity extends AppCompatActivity {

    private EditText editTextMeetingTitle, editTextNotes, editTextManualNumbers;
    private Button buttonSelectDateTime, buttonCreateMeeting, buttonSendInvites, buttonJoinMeeting;
    private TextView textViewSelectedDateTime, textViewMeetingLink;

    private long selectedDateTimeMillis = 0;
    private String meetingLink = null;

    private DatabaseReference databaseMeetings;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_meeting);

        editTextMeetingTitle = findViewById(R.id.editTextMeetingTitle);
        editTextNotes = findViewById(R.id.editTextNotes);
        editTextManualNumbers = findViewById(R.id.editTextManualNumbers);
        buttonSelectDateTime = findViewById(R.id.buttonSelectDateTime);
        buttonCreateMeeting = findViewById(R.id.buttonCreateMeeting);
        buttonSendInvites = findViewById(R.id.buttonSendInvites);
        buttonJoinMeeting = findViewById(R.id.buttonJoinMeeting);
        textViewSelectedDateTime = findViewById(R.id.textViewSelectedDateTime);
        textViewMeetingLink = findViewById(R.id.textViewMeetingLink);

        databaseMeetings = FirebaseDatabase.getInstance().getReference("meetings");

        loadSavedMeeting();

        buttonSelectDateTime.setOnClickListener(v -> showDateTimePicker());
        buttonCreateMeeting.setOnClickListener(v -> createMeeting());
        buttonSendInvites.setOnClickListener(v -> sendInvites());
        buttonJoinMeeting.setOnClickListener(v -> joinMeeting());

        updateUIState();
    }

    private void updateUIState() {
        boolean canCreate = !TextUtils.isEmpty(editTextMeetingTitle.getText()) && selectedDateTimeMillis > 0;
        buttonCreateMeeting.setEnabled(canCreate);

        boolean hasMeeting = meetingLink != null;
        buttonSendInvites.setEnabled(hasMeeting);
        buttonJoinMeeting.setEnabled(hasMeeting);
    }

    private void showDateTimePicker() {
        final Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);

                    TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                            (timeView, hourOfDay, minute) -> {
                                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                calendar.set(Calendar.MINUTE, minute);
                                calendar.set(Calendar.SECOND, 0);
                                calendar.set(Calendar.MILLISECOND, 0);

                                selectedDateTimeMillis = calendar.getTimeInMillis();

                                String formatted = String.format(Locale.getDefault(),
                                        "%02d/%02d/%04d %02d:%02d",
                                        dayOfMonth, month + 1, year, hourOfDay, minute);
                                textViewSelectedDateTime.setText("Selected: " + formatted);

                                updateUIState();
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

    private void createMeeting() {
        String title = editTextMeetingTitle.getText().toString().trim();
        String notes = editTextNotes.getText().toString().trim();

        if (TextUtils.isEmpty(title) || selectedDateTimeMillis == 0) {
            Toast.makeText(this, "Please enter title and select date/time", Toast.LENGTH_SHORT).show();
            return;
        }

        MeetingApi api = ApiClient.getClient().create(MeetingApi.class);
        api.createMeeting().enqueue(new Callback<MeetingResponse>() {
            @Override
            public void onResponse(Call<MeetingResponse> call, Response<MeetingResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    meetingLink = response.body().getUrl();

                    textViewMeetingLink.setText(meetingLink);
                    saveMeetingDetails(title, notes, selectedDateTimeMillis, meetingLink);
                    updateUIState();
                    Toast.makeText(MeetingActivity.this, "Meeting created! Share the link with your contacts.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(MeetingActivity.this, "Failed to create meeting", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MeetingResponse> call, Throwable t) {
                Toast.makeText(MeetingActivity.this, "API call failed: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveMeetingDetails(String title, String notes, long datetime, String link) {
        MeetingModel meeting = new MeetingModel(title, notes, datetime, link);
        databaseMeetings.push().setValue(meeting);

        getSharedPreferences("meetingPrefs", MODE_PRIVATE).edit()
                .putString("link", link)
                .putString("title", title)
                .putString("notes", notes)
                .putLong("datetime", datetime)
                .apply();
    }

    private void loadSavedMeeting() {
        var prefs = getSharedPreferences("meetingPrefs", MODE_PRIVATE);
        meetingLink = prefs.getString("link", null);
        if (meetingLink != null) {
            String title = prefs.getString("title", "");
            String notes = prefs.getString("notes", "");
            long datetime = prefs.getLong("datetime", 0);

            editTextMeetingTitle.setText(title);
            editTextNotes.setText(notes);
            selectedDateTimeMillis = datetime;

            Calendar cal = Calendar.getInstance();
            cal.setTimeInMillis(datetime);
            String formatted = String.format(Locale.getDefault(),
                    "%02d/%02d/%04d %02d:%02d",
                    cal.get(Calendar.DAY_OF_MONTH),
                    cal.get(Calendar.MONTH) + 1,
                    cal.get(Calendar.YEAR),
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE));
            textViewSelectedDateTime.setText("Selected: " + formatted);

            textViewMeetingLink.setText(meetingLink);
        }
        updateUIState();
    }

    private void sendInvites() {
        if (meetingLink == null) {
            Toast.makeText(this, "Create meeting first.", Toast.LENGTH_SHORT).show();
            return;
        }

        String notes = editTextNotes.getText().toString().trim();
        String title = editTextMeetingTitle.getText().toString().trim();
        String dateTime = textViewSelectedDateTime.getText().toString();

        String message = "Meeting: " + title + "\n" +
                dateTime + "\n" +
                "Link: " + meetingLink + "\n" +
                (notes.isEmpty() ? "" : "Notes: " + notes);

        boolean anyNumberSent = false;

        String manualNumbers = editTextManualNumbers.getText().toString().trim();
        if (!manualNumbers.isEmpty()) {
            String[] numbersArray = manualNumbers.split("[,;\\s]+");
            for (String number : numbersArray) {
                if (!number.isEmpty()) {
                    SmsUtils.sendSms(this, number, message);
                    anyNumberSent = true;
                }
            }
        }

        if (anyNumberSent) {
            Toast.makeText(this, "Invites sent!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Please enter at least one phone number.", Toast.LENGTH_SHORT).show();
        }
    }

    private void joinMeeting() {
        if (meetingLink != null) {
            Intent intent = new Intent(this, DailyMeetingActivity.class);
            intent.putExtra("meeting_url", meetingLink);
            startActivity(intent);
        }
    }
}
