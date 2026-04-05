package com.example.vowmate;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;

public class ContactUtils {

    public static final int REQUEST_CODE_READ_CONTACTS = 100;

    // Check if permission granted, if not request it
    public static boolean checkPermissions(Activity activity) {
        if (ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_CONTACTS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity,
                    new String[]{Manifest.permission.READ_CONTACTS},
                    REQUEST_CODE_READ_CONTACTS);
            return false;
        }
        return true;
    }

    // Load contacts (simplified example)
    public static List<ContactModel> loadContacts(Context context) {
        List<ContactModel> contacts = new ArrayList<>();
        // Implement your contacts query logic here, e.g., using ContentResolver.
        // Return a list of ContactModel objects
        return contacts;
    }
}
