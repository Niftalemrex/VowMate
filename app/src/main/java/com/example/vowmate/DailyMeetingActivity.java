package com.example.vowmate;

import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DailyMeetingActivity extends AppCompatActivity {

    private WebView webView;
    private Button leaveButton;
    private TextView meetingTitleView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daily_meeting);

        webView = findViewById(R.id.dailyWebView);
        leaveButton = findViewById(R.id.leaveMeetingButton);
        meetingTitleView = findViewById(R.id.meetingTitle);

        // Get meeting URL from intent, fallback to SharedPreferences
        String url = getIntent().getStringExtra("meeting_url");
        if (url == null || url.isEmpty()) {
            url = getSharedPreferences("meetingPrefs", MODE_PRIVATE).getString("link", null);
        }

        if (url == null) {
            // No URL, close activity
            finish();
            return;
        }

        // Get saved meeting title from prefs and show
        String title = getSharedPreferences("meetingPrefs", MODE_PRIVATE).getString("title", "");
        if (!title.isEmpty()) {
            meetingTitleView.setText(title);
        }

        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setMediaPlaybackRequiresUserGesture(false);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());

        webView.loadUrl(url);

        leaveButton.setOnClickListener(v -> finish());
    }

    // Handle back navigation inside the WebView
    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
