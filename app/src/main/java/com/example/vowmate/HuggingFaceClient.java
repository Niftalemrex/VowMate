package com.example.vowmate;

import android.os.Bundle;
import android.os.Handler;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class HuggingFaceClient extends AppCompatActivity {

    private EditText editTextPrompt;
    private Button buttonSend, buttonClear;
    private TextView textViewResponse;

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)  // reasonable timeouts here
            .writeTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    private final String apiUrl = "";

    private final Handler handler = new Handler();

    private static final int MAX_RETRIES = 120;  // max retry count (e.g. 120 retries)
    private static final int RETRY_DELAY_MS = 10_000;  // 10 seconds delay between retries

    private int retryCount = 0;
    private String lastPrompt = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.huggingfaceclient);

        editTextPrompt = findViewById(R.id.editTextPrompt);
        buttonSend = findViewById(R.id.buttonSend);
        buttonClear = findViewById(R.id.buttonClear);
        textViewResponse = findViewById(R.id.textViewResponse);

        buttonSend.setOnClickListener(view -> {
            String prompt = editTextPrompt.getText().toString().trim();
            if (!prompt.isEmpty()) {
                retryCount = 0;  // reset retry count for new prompt
                lastPrompt = prompt;
                textViewResponse.setText("Loading... please wait.");
                askModelWithRetry(prompt);
            } else {
                Toast.makeText(this, "Please enter a prompt", Toast.LENGTH_SHORT).show();
            }
        });

        buttonClear.setOnClickListener(view -> {
            editTextPrompt.setText("");
            textViewResponse.setText("Waiting for input...");
            retryCount = 0;
            lastPrompt = "";
            handler.removeCallbacksAndMessages(null); // cancel any pending retries
        });
    }

    private void askModelWithRetry(String prompt) {
        try {
            JSONObject jsonBody = new JSONObject();
            JSONArray dataArray = new JSONArray();
            dataArray.put(prompt);
            jsonBody.put("data", dataArray);

            RequestBody requestBody = RequestBody.create(
                    jsonBody.toString(),
                    MediaType.parse("application/json")
            );

            Request request = new Request.Builder()
                    .url(apiUrl)
                    .post(requestBody)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() -> textViewResponse.setText("❌ Request failed: " + e.getMessage()));
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String responseBody = response.body().string();

                    try {
                        JSONObject jsonResponse = new JSONObject(responseBody);

                        if (jsonResponse.has("data")) {
                            JSONArray resultArray = jsonResponse.getJSONArray("data");
                            String result = resultArray.getString(0);

                            // Check if response says model still loading
                            if (result.toLowerCase().contains("model may still be loading")
                                    || result.toLowerCase().contains("no data")
                                    || result.toLowerCase().contains("please try again")) {
                                scheduleRetry(prompt, "Model still loading, retrying...");
                            } else {
                                runOnUiThread(() -> textViewResponse.setText(result));
                            }

                        } else {
                            // no 'data' field: retry
                            scheduleRetry(prompt, "No 'data' in response, retrying...");
                        }
                    } catch (Exception e) {
                        scheduleRetry(prompt, "Error parsing response, retrying...\n" + e.getMessage());
                    }
                }
            });

        } catch (Exception e) {
            runOnUiThread(() -> textViewResponse.setText("❌ Error building request: " + e.getMessage()));
        }
    }

    private void scheduleRetry(String prompt, String message) {
        if (retryCount < MAX_RETRIES) {
            retryCount++;
            runOnUiThread(() -> textViewResponse.setText(message + "\nRetry " + retryCount + "/" + MAX_RETRIES));
            handler.postDelayed(() -> askModelWithRetry(prompt), RETRY_DELAY_MS);
        } else {
            runOnUiThread(() -> textViewResponse.setText("❌ Max retries reached. Please try again later."));
        }
    }
}
