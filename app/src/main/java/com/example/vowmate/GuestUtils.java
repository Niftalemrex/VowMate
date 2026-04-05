// GuestUtils.java
package com.example.vowmate;

import android.content.Context;
import android.content.SharedPreferences;

public class GuestUtils {
    public static String getTableNumberForName(Context context, String name) {
        SharedPreferences prefs = context.getSharedPreferences("GuestTables", Context.MODE_PRIVATE);
        return prefs.getString(name.trim(), "Unknown");
    }

    public static void assignGuestToTable(Context context, String name, String tag) {
        SharedPreferences prefs = context.getSharedPreferences("GuestTables", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        // Count how many guests are already assigned with the same tag
        int count = 0;
        for (String key : prefs.getAll().keySet()) {
            String savedTable = prefs.getString(key, "");
            if (savedTable.contains(tag)) {
                count++;
            }
        }

        // Assign next table number for this tag
        String table = tag + " Table " + (count + 1);
        editor.putString(name.trim(), table);
        editor.apply();
    }
}
