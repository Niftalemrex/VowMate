package com.example.vowmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class InvitationsActivity extends AppCompatActivity {

    private Button buttonSms;
    private Button buttonEmail;
    private Button buttonAutoSender; // 🔹 Add this line

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invitations);

        Toolbar toolbar = findViewById(R.id.toolbarInvitations);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_arrow_back);
        }

        buttonSms = findViewById(R.id.buttonSms);
        buttonEmail = findViewById(R.id.buttonEmail);
        buttonAutoSender = findViewById(R.id.buttonAutoSender); // 🔹 Link XML button

        buttonSms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent smsIntent = new Intent(InvitationsActivity.this, SmsInvitationActivity.class);
                startActivity(smsIntent);
            }
        });

        buttonEmail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent emailIntent = new Intent(InvitationsActivity.this, EmailInvitationActivity.class);
                startActivity(emailIntent);
            }
        });

        buttonAutoSender.setOnClickListener(new View.OnClickListener() { // 🔹 Handle click
            @Override
            public void onClick(View v) {
                Intent autoIntent = new Intent(InvitationsActivity.this, AutoActivity.class);
                startActivity(autoIntent);
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
