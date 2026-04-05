package com.example.vowmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.concurrent.TimeUnit;

public class HomeActivity extends AppCompatActivity {

    // UI Components
    private TextView countdownText, daysLeftText, homeTitleText;
    private ConstraintLayout budgetContainer, guestListContainer, vendorsContainer, tasksContainer;
    private CardView cardMeeting, cardInvitations;
    private FloatingActionButton chatButton;

    // Countdown variables
    private long weddingTimestamp;
    private final Handler handler = new Handler();
    private final Runnable countdownRunnable = new Runnable() {
        @Override
        public void run() {
            updateCountdown();
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        initializeViews();
        setupClickListeners();
        loadWeddingTimestamp();
    }

    private void initializeViews() {
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbarInvitations);
        setSupportActionBar(toolbar);

        countdownText = findViewById(R.id.weddingCountdown);
        daysLeftText = findViewById(R.id.daysLeftTextt);
        homeTitleText = findViewById(R.id.textHomeTitle);

        budgetContainer = findViewById(R.id.budgetContainer);
        guestListContainer = findViewById(R.id.guestListContainer);
        vendorsContainer = findViewById(R.id.vendorsContainer);
        tasksContainer = findViewById(R.id.tasksContainer);

        cardMeeting = findViewById(R.id.cardMeeting);
        cardInvitations = findViewById(R.id.cardInvitations);

        chatButton = findViewById(R.id.chatButton);
    }

    private void setupClickListeners() {

        budgetContainer.setOnClickListener(view -> {
            Intent intent = new Intent(HomeActivity.this, HuggingFaceClient.class);
            startActivity(intent);
        });

        guestListContainer.setOnClickListener(view -> {
            Intent intent = new Intent(HomeActivity.this, GuestsActivity.class);
            startActivity(intent);
        });

        vendorsContainer.setOnClickListener(view -> {
            Intent intent = new Intent(HomeActivity.this, GalleryActivity.class);
            startActivity(intent);
        });

        tasksContainer.setOnClickListener(view -> {
            Intent intent = new Intent(HomeActivity.this, TasksActivity.class);
            startActivity(intent);
        });

        cardMeeting.setOnClickListener(view -> {
            Intent intent = new Intent(HomeActivity.this, MeetingActivity.class);
            startActivity(intent);
        });

        cardInvitations.setOnClickListener(view -> {
            Intent intent = new Intent(HomeActivity.this, InvitationsActivity.class);
            startActivity(intent);
        });

        chatButton.setOnClickListener(view -> {
            SharedPreferences chatPrefs = getSharedPreferences("VowMatePrefs", MODE_PRIVATE);
            String phone = chatPrefs.getString("phone", null);

            if (phone != null) {
                startActivity(new Intent(HomeActivity.this, ChatActivity.class));
            } else {
                startActivity(new Intent(HomeActivity.this, ChatSignupActivity.class));
            }
        });
    }

    private void loadWeddingTimestamp() {
        new Thread(() -> {
            try {
                WeddingDetails latestWedding = AppDatabase.getInstance(this)
                        .weddingDao()
                        .getLatestWedding();

                runOnUiThread(() -> {
                    if (latestWedding != null) {
                        weddingTimestamp = latestWedding.getTimestamp();
                        startCountdown();
                    } else {
                        SharedPreferences prefs = getSharedPreferences("WeddingPrefs", MODE_PRIVATE);
                        weddingTimestamp = prefs.getLong("wedding_timestamp", 0);
                        if (weddingTimestamp > 0) {
                            startCountdown();
                        } else {
                            countdownText.setText("Set your wedding date");
                            daysLeftText.setText("");
                        }
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() ->
                        Toast.makeText(this, "Error loading wedding date", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    private void startCountdown() {
        handler.post(countdownRunnable);
    }

    private void updateCountdown() {
        long now = System.currentTimeMillis();
        long diff = weddingTimestamp - now;

        if (diff <= 0) {
            countdownText.setText("0");
            daysLeftText.setText("Wedding day is here! 🎉");
            handler.removeCallbacks(countdownRunnable);
        } else {
            long totalSeconds = TimeUnit.MILLISECONDS.toSeconds(diff);

            long days = totalSeconds / (24 * 3600);
            long hours = (totalSeconds % (24 * 3600)) / 3600;
            long minutes = (totalSeconds % 3600) / 60;
            long seconds = totalSeconds % 60;

            String countdownStr = String.format("%02d:%02d:%02d:%02d", days, hours, minutes, seconds);
            countdownText.setText(countdownStr);
            daysLeftText.setText("Days:Hours:Minutes:Seconds remaining");
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(countdownRunnable);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (weddingTimestamp > 0) {
            startCountdown();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
