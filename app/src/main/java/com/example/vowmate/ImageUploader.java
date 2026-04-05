package com.example.vowmate;

import android.net.Uri;
import android.util.Base64;
import android.util.Log;
import androidx.annotation.NonNull;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import okhttp3.*;
import java.io.IOException;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
public class ImageUploader {

    public interface UploadCallback {
        void onSuccess(String imageUrl);
        void onFailure(String error);
    }

    public static void uploadToImageBB(Uri imageUri, InputStream inputStream, UploadCallback callback) {
        try {
            // Convert image to base64
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }

            String base64Image = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
            OkHttpClient client = new OkHttpClient();

            RequestBody formBody = new FormBody.Builder()
                    .add("key", "13145b0d00e858674ba10a602bce48bb")
                    .add("image", base64Image)
                    .build();

            Request request = new Request.Builder()
                    .url("")
                    .post(formBody)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    callback.onFailure("Upload failed: " + e.getMessage());
                }

                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) {
                    try {
                        String responseStr = response.body().string();
                        String imageUrl = new org.json.JSONObject(responseStr)
                                .getJSONObject("data")
                                .getString("url");
                        callback.onSuccess(imageUrl);
                    } catch (Exception e) {
                        callback.onFailure("Parsing error: " + e.getMessage());
                    }
                }
            });

        } catch (Exception e) {
            callback.onFailure("Image encoding failed: " + e.getMessage());
        }
    }
}
