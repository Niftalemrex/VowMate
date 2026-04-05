package com.example.vowmate;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.database.*;

public class GalleryActivity extends AppCompatActivity {

    private LinearLayout galleryContainer;
    private EditText editSearchHashtag;
    private Button buttonSearch, buttonUpload;
    private ImageButton buttonBack;
    private DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        galleryContainer = findViewById(R.id.galleryContainer);
        editSearchHashtag = findViewById(R.id.editSearchHashtag);
        buttonSearch = findViewById(R.id.buttonSearch);
        buttonUpload = findViewById(R.id.buttonUpload);
        buttonBack = findViewById(R.id.buttonBack);

        buttonUpload.setOnClickListener(v -> {
            startActivity(new Intent(this, UploadActivity.class));
        });

        buttonBack.setOnClickListener(v -> onBackPressed());

        database = FirebaseDatabase.getInstance().getReference("GalleryPosts");

        buttonSearch.setOnClickListener(v -> {
            String query = editSearchHashtag.getText().toString().trim().toLowerCase();
            filterPhotosByHashtag(query);
        });

        loadPhotosFromFirebase();
    }

    private void loadPhotosFromFirebase() {
        galleryContainer.removeAllViews();

        database.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                galleryContainer.removeAllViews();

                for (DataSnapshot child : snapshot.getChildren()) {
                    PhotoItem item = child.getValue(PhotoItem.class);
                    if (item == null || item.getImageUrl() == null) continue;

                    addPhotoItemToGallery(item);
                }

                if (galleryContainer.getChildCount() == 0) {
                    Toast.makeText(GalleryActivity.this, "No photos uploaded yet.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(GalleryActivity.this, "Failed to load: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterPhotosByHashtag(String query) {
        galleryContainer.removeAllViews();

        database.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot child : snapshot.getChildren()) {
                    PhotoItem item = child.getValue(PhotoItem.class);
                    if (item != null && item.getHashtags() != null &&
                            item.getHashtags().toLowerCase().contains(query)) {
                        addPhotoItemToGallery(item);
                    }
                }

                if (galleryContainer.getChildCount() == 0) {
                    Toast.makeText(GalleryActivity.this, "No results found for #" + query, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(GalleryActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void addPhotoItemToGallery(PhotoItem item) {
        View view = LayoutInflater.from(GalleryActivity.this)
                .inflate(R.layout.gallery_item, galleryContainer, false);

        ImageView imageView = view.findViewById(R.id.imageViewPhoto);
        TextView textVendors = view.findViewById(R.id.textVendors);
        TextView textHashtags = view.findViewById(R.id.textHashtags);
        TextView textPhone = view.findViewById(R.id.textPhone);

        Glide.with(GalleryActivity.this)
                .load(item.getImageUrl())
                .into(imageView);

        textVendors.setText("Vendors: " + item.getVendors());
        textHashtags.setText("Hashtags: " + item.getHashtags());
        textPhone.setText("Phone: " + item.getPhone());

        imageView.setOnClickListener(v -> {
            Intent intent = new Intent(GalleryActivity.this, FullScreenImageActivity.class);
            intent.putExtra("imageUrl", item.getImageUrl());
            startActivity(intent);
        });

        galleryContainer.addView(view);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPhotosFromFirebase();
    }
}
