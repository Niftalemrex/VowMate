package com.example.vowmate;

import android.content.Context;
import android.telephony.SmsManager;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class SmsUtils {

    public static void sendSms(Context context, String phoneNumber, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            if (message.length() > 160) {
                // Convert List to ArrayList as required by sendMultipartTextMessage
                List<String> parts = smsManager.divideMessage(message);
                ArrayList<String> partsArrayList = new ArrayList<>(parts);
                smsManager.sendMultipartTextMessage(phoneNumber, null, partsArrayList, null, null);
            } else {
                smsManager.sendTextMessage(phoneNumber, null, message, null, null);
            }
        } catch (Exception e) {
            Toast.makeText(context, "Failed to send SMS to " + phoneNumber, Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}
