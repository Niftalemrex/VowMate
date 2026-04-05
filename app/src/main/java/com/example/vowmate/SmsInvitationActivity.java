package com.example.vowmate;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class SmsInvitationActivity extends AppCompatActivity {

    private static final int SMS_PERMISSION_CODE = 100;

    private EditText editTextNumbers;
    private EditText editTextMessage;
    private Button buttonSendSms;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sms_invitation);

        editTextNumbers = findViewById(R.id.editTextNumbers);
        editTextMessage = findViewById(R.id.editTextMessage);
        buttonSendSms = findViewById(R.id.buttonSendSms);

        buttonSendSms.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.SEND_SMS},
                        SMS_PERMISSION_CODE);
            } else {
                sendSmsToMultiple();
            }
        });
    }

    private void sendSmsToMultiple() {
        String numbers = editTextNumbers.getText().toString().trim();
        String message = editTextMessage.getText().toString().trim();

        if (TextUtils.isEmpty(numbers) || TextUtils.isEmpty(message)) {
            Toast.makeText(this, "Please enter phone numbers and a message", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] numberArray = numbers.split(",");

        SmsManager smsManager = SmsManager.getDefault();
        int sentCount = 0;

        for (String number : numberArray) {
            number = number.trim();
            if (!number.isEmpty() && number.length() >= 9) { // Basic length check
                try {
                    if (message.length() > 160) {
                        for (String part : smsManager.divideMessage(message)) {
                            smsManager.sendTextMessage(number, null, part, null, null);
                        }
                    } else {
                        smsManager.sendTextMessage(number, null, message, null, null);
                    }
                    sentCount++;
                } catch (Exception e) {
                    Toast.makeText(this, "Failed to send to " + number, Toast.LENGTH_SHORT).show();
                }
            }
        }

        if (sentCount > 0) {
            Toast.makeText(this, "SMS sent to " + sentCount + " recipient(s)", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "No valid phone numbers found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendSmsToMultiple();
            } else {
                Toast.makeText(this, "SMS permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
