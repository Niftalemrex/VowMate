package com.example.vowmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.gson.Gson;
import java.util.ArrayList;

public class GuestManagerActivity extends AppCompatActivity {

    private ArrayList<String> guestList;
    private LinearLayout guestListLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_guest_manager);

        guestListLayout = findViewById(R.id.guestListLayout);
        guestList = getIntent().getStringArrayListExtra("guest_list");
        if (guestList == null) guestList = new ArrayList<>();

        displayGuests();
    }

    private void displayGuests() {
        guestListLayout.removeAllViews();
        for (int i = 0; i < guestList.size(); i++) {
            String guest = guestList.get(i);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            TextView nameView = new TextView(this);
            nameView.setText(guest);
            nameView.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            ImageButton editBtn = new ImageButton(this);
            editBtn.setImageResource(android.R.drawable.ic_menu_edit);
            int finalI = i;
            editBtn.setOnClickListener(v -> showEditDialog(finalI));

            ImageButton deleteBtn = new ImageButton(this);
            deleteBtn.setImageResource(android.R.drawable.ic_menu_delete);
            deleteBtn.setOnClickListener(v -> {
                guestList.remove(finalI);
                saveGuestList();
                displayGuests();
            });

            row.addView(nameView);
            row.addView(editBtn);
            row.addView(deleteBtn);

            guestListLayout.addView(row);
        }
    }

    private void showEditDialog(int index) {
        String fullEntry = guestList.get(index);
        String nameOnly = fullEntry.replaceAll("\\s*\\(.*\\)", "").trim();
        String tagOnly = fullEntry.replaceAll(".*\\((.*)\\)", "$1");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        EditText input = new EditText(this);
        input.setText(nameOnly);
        layout.addView(input);

        Spinner tagSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"VIP", "Front", "Middle", "Back"});
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tagSpinner.setAdapter(adapter);
        tagSpinner.setSelection(adapter.getPosition(tagOnly));
        layout.addView(tagSpinner);

        new AlertDialog.Builder(this)
                .setTitle("Edit Guest")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    String newTag = tagSpinner.getSelectedItem().toString();
                    if (!newName.isEmpty()) {
                        guestList.set(index, newName + " (" + newTag + ")");
                        saveGuestList();
                        displayGuests();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveGuestList() {
        // Save guest list persistently in SharedPreferences so GuestsActivity can load it too
        SharedPreferences prefs = getSharedPreferences("GuestsPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        Gson gson = new Gson();
        String json = gson.toJson(guestList);
        editor.putString("guest_list_json", json);
        editor.apply();
    }

    @Override
    public void onBackPressed() {
        Intent result = new Intent();
        result.putStringArrayListExtra("updated_guest_list", guestList);
        setResult(RESULT_OK, result);
        super.onBackPressed();
    }
}
