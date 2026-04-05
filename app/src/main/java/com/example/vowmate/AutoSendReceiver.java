package com.example.vowmate;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.SmsManager;
import android.util.Log;
import android.widget.Toast;

public class AutoSendReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String phone = intent.getStringExtra("phone");
        String email = intent.getStringExtra("email");
        String message = intent.getStringExtra("message");

        sendNow(context, phone, email, message);
    }

    public static void sendNow(Context context, String phone, String email, String message) {
        try {
            if (phone != null && !phone.isEmpty()) {
                SmsManager smsManager = SmsManager.getDefault();
                smsManager.sendTextMessage(phone, null, message, null, null);
                Toast.makeText(context, "SMS sent to " + phone, Toast.LENGTH_SHORT).show();
            }

            if (email != null && !email.isEmpty()) {
                // Add your email sending logic (e.g., using JavaMail or opening an email Intent)
                Log.d("AutoSend", "Would send email to: " + email);
                Toast.makeText(context, "Email prepared for " + email, Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(context, "Error sending message: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}
