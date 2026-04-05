package com.example.vowmate;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.InputStream;

public class UploadActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 100;
    private Uri imageUri;
    private ImageView imagePreview;
    private EditText editVendors, editHashtags, editPhone;
    private Button buttonPickImage, buttonSave;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_upload);

        imagePreview = findViewById(R.id.imagePreview);
        editVendors = findViewById(R.id.editVendors);
        editHashtags = findViewById(R.id.editHashtags);
        editPhone = findViewById(R.id.editPhone);  // New phone input
        buttonPickImage = findViewById(R.id.buttonPickImage);
        buttonSave = findViewById(R.id.buttonUpload);

        buttonPickImage.setOnClickListener(v -> {
            Intent gallery = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(gallery, PICK_IMAGE);
        });

        buttonSave.setOnClickListener(v -> {
            if (imageUri == null) {
                Toast.makeText(this, "Pick an image first", Toast.LENGTH_SHORT).show();
                return;
            }

            String vendors = editVendors.getText().toString().trim();
            String hashtags = editHashtags.getText().toString().trim();
            String phone = editPhone.getText().toString().trim();

            try {
                InputStream inputStream = getContentResolver().openInputStream(imageUri);

                ImageUploader.uploadToImageBB(imageUri, inputStream, new ImageUploader.UploadCallback() {
                    @Override
                    public void onSuccess(String imageUrl) {
                        DatabaseReference db = FirebaseDatabase.getInstance().getReference("GalleryPosts");
                        String id = db.push().getKey();
                        PhotoItem item = new PhotoItem(imageUrl, vendors, hashtags, phone);
                        db.child(id).setValue(item);
                        runOnUiThread(() -> {
                            Toast.makeText(UploadActivity.this, "Upload complete!", Toast.LENGTH_SHORT).show();
                            finish();
                        });
                    }

                    @Override
                    public void onFailure(String error) {
                        runOnUiThread(() -> Toast.makeText(UploadActivity.this, error, Toast.LENGTH_LONG).show());
                    }
                });

            } catch (Exception e) {
                Toast.makeText(this, "Failed to read image", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && requestCode == PICK_IMAGE && data != null) {
            imageUri = data.getData();
            imagePreview.setImageURI(imageUri);
        }
    }
}
