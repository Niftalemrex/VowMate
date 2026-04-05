package com.example.vowmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import androidx.gridlayout.widget.GridLayout;
import java.lang.reflect.Type;
import android.view.View;
import java.util.*;

public class GuestsActivity extends AppCompatActivity {

    private List<String> guestList = new ArrayList<>();
    private LinearLayout guestNamesLayout;
    private GridLayout tableGrid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guests);

        guestNamesLayout = findViewById(R.id.guestNamesLayout);
        tableGrid = findViewById(R.id.tableGrid);

        // Load guest list from SharedPreferences
        loadGuestList();

        // If guestList empty, ask for initial guest count from Intent
        if (guestList.isEmpty()) {
            Intent intent = getIntent();
            int guestCount = intent.getIntExtra("guest_count", 0);
            if (guestCount > 0) {
                askGuestNames(guestCount);
            }
        } else {
            // If loaded from prefs, display saved guests and tables
            sortGuests();
            displayGuestNames();
            displayTables();
        }

        MaterialButton addButton = findViewById(R.id.addGuestButton);
        addButton.setOnClickListener(v -> askGuestNames(1));

        MaterialButton manageGuestsButton = findViewById(R.id.manageGuestsButton);
        manageGuestsButton.setOnClickListener(v -> {
            Intent intentManage = new Intent(GuestsActivity.this, GuestManagerActivity.class);
            intentManage.putStringArrayListExtra("guest_list", new ArrayList<>(guestList));
            startActivityForResult(intentManage, 1001);
        });
    }

    private void askGuestNames(int count) {
        LinearLayout inputLayout = new LinearLayout(this);
        inputLayout.setOrientation(LinearLayout.VERTICAL);

        List<EditText> nameInputs = new ArrayList<>();
        List<Spinner> tagInputs = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setPadding(0, 8, 0, 8);

            EditText input = new EditText(this);
            input.setHint("Enter full name");
            input.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f));

            Spinner tagSpinner = new Spinner(this);
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_item,
                    new String[]{"Family/VIP", "Front", "Middle", "Back"});
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            tagSpinner.setAdapter(adapter);
            tagSpinner.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            rowLayout.addView(input);
            rowLayout.addView(tagSpinner);
            inputLayout.addView(rowLayout);

            nameInputs.add(input);
            tagInputs.add(tagSpinner);
        }

        new AlertDialog.Builder(this)
                .setTitle("Enter Guest Names")
                .setView(inputLayout)
                .setPositiveButton("OK", (dialog, which) -> {
                    for (int i = 0; i < nameInputs.size(); i++) {
                        String name = nameInputs.get(i).getText().toString().trim();
                        String tag = tagInputs.get(i).getSelectedItem().toString().trim();
                        if (!name.isEmpty()) {
                            guestList.add(name + " (" + tag + ")");
                        }
                    }
                    sortGuests();
                    displayGuestNames();
                    displayTables();
                    saveGuestList();
                })
                .setCancelable(false)
                .show();
    }

    private void sortGuests() {
        Collections.sort(guestList, Comparator.comparing(name -> name.toLowerCase()));
    }

    private void displayGuestNames() {
        guestNamesLayout.removeAllViews();
        for (String name : guestList) {
            TextView tv = new TextView(this);
            tv.setText(name);
            tv.setPadding(8, 8, 8, 8);
            tv.setTextSize(16f);

        }
    }

    private void displayTables() {
        tableGrid.removeAllViews();
        int guestsPerTable = 8;
        int totalTables = (int) Math.ceil((double) guestList.size() / guestsPerTable);

        for (int i = 0; i < totalTables; i++) {
            View tableView = getLayoutInflater().inflate(R.layout.item_table, tableGrid, false);
            TextView label = tableView.findViewById(R.id.tableLabel);
            label.setText("Table " + (i + 1));

            LinearLayout guestsContainer = tableView.findViewById(R.id.guestsContainer);
            guestsContainer.removeAllViews();

            int startIndex = i * guestsPerTable;
            int endIndex = Math.min(startIndex + guestsPerTable, guestList.size());

            for (int j = startIndex; j < endIndex; j++) {
                TextView guestName = new TextView(this);
                guestName.setText(guestList.get(j));
                guestName.setPadding(4, 4, 4, 4);
                guestName.setTextSize(14f);
                guestsContainer.addView(guestName);
            }

            tableGrid.addView(tableView);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1001 && resultCode == RESULT_OK && data != null) {
            guestList = data.getStringArrayListExtra("updated_guest_list");
            if (guestList == null) guestList = new ArrayList<>();
            sortGuests();
            displayGuestNames();
            displayTables();
            saveGuestList();
        }
    }

    private void saveGuestList() {
        SharedPreferences prefs = getSharedPreferences("GuestsPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(guestList);
        editor.putString("guest_list_json", json);
        editor.apply();
    }

    private void loadGuestList() {
        SharedPreferences prefs = getSharedPreferences("GuestsPrefs", MODE_PRIVATE);
        String json = prefs.getString("guest_list_json", null);
        if (json != null) {
            Gson gson = new Gson();
            Type type = new TypeToken<List<String>>() {}.getType();
            guestList = gson.fromJson(json, type);
        } else {
            guestList = new ArrayList<>();
        }
    }

    public static String getTableNumberForName(String name) {
        if (name == null || name.isEmpty()) return "Unknown";

        // Simulate logic based on alphabetical order
        char firstChar = Character.toUpperCase(name.charAt(0));
        if (firstChar >= 'A' && firstChar <= 'H') {
            return "1";
        } else if (firstChar >= 'I' && firstChar <= 'P') {
            return "2";
        } else if (firstChar >= 'Q' && firstChar <= 'Z') {
            return "3";
        } else {
            return "4"; // default/fallback table
        }
    }
}
