package com.example.vowmate;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class EmailInvitationActivity extends AppCompatActivity {

    private EditText editTextEmails;
    private EditText editTextSubject;
    private EditText editTextMessage;
    private Button buttonSendEmail;

    private static final String SENDGRID_API_URL = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email_invitation);

        editTextEmails = findViewById(R.id.editTextEmails); // emails separated by commas
        editTextSubject = findViewById(R.id.editTextSubject);
        editTextMessage = findViewById(R.id.editTextMessage);
        buttonSendEmail = findViewById(R.id.buttonSendEmail);

        buttonSendEmail.setOnClickListener(v -> sendEmailViaApi());
        findViewById(R.id.backButton).setOnClickListener(v -> onBackPressed());

    }

    private void sendEmailViaApi() {
        String emails = editTextEmails.getText().toString().trim();
        String subject = editTextSubject.getText().toString().trim();
        String message = editTextMessage.getText().toString().trim();

        if (TextUtils.isEmpty(emails) || TextUtils.isEmpty(subject) || TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Please enter emails, subject, and message", Toast.LENGTH_SHORT).show();
            return;
        }

        // Split emails and trim each one
        String[] emailArray = emails.split(",");
        JSONArray recipientsJson = new JSONArray();
        for (String email : emailArray) {
            recipientsJson.put(email.trim());
        }

        // Run network operation in background thread
        new Thread(() -> {
            try {
                URL url = new URL(SENDGRID_API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject jsonBody = new JSONObject();
                jsonBody.put("to", recipientsJson);
                jsonBody.put("subject", subject);
                jsonBody.put("text", message);

                OutputStream os = conn.getOutputStream();
                os.write(jsonBody.toString().getBytes("UTF-8"));
                os.close();

                int responseCode = conn.getResponseCode();
                InputStream is = (responseCode >= 200 && responseCode < 300) ? conn.getInputStream() : conn.getErrorStream();

                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                runOnUiThread(() -> {
                    if (responseCode >= 200 && responseCode < 300) {
                        Toast.makeText(EmailInvitationActivity.this, "Emails sent successfully!", Toast.LENGTH_LONG).show();
                    } else {
                        Toast.makeText(EmailInvitationActivity.this, "Failed to send emails: " + response.toString(), Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(EmailInvitationActivity.this, "Error sending emails: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
