package com.example.vowmate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class IntroActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);

        Button btnNext = findViewById(R.id.btnNext);
        btnNext.setOnClickListener(view -> {
            // Navigate to AuthActivity (Login/SignIn)
            Intent intent = new Intent(IntroActivity.this, AuthActivity.class);
            startActivity(intent);
            // Optional: finish the intro activity so that it can't be returned to
            finish();
        });
    }
}
