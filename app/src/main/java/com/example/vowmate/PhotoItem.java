package com.example.vowmate;

public class PhotoItem {
    private String imageUrl;
    private String vendors;
    private String hashtags;
    private String phone;  // Add this

    public PhotoItem() { }

    public PhotoItem(String imageUrl, String vendors, String hashtags, String phone) {
        this.imageUrl = imageUrl;
        this.vendors = vendors;
        this.hashtags = hashtags;
        this.phone = phone;
    }

    // Existing getters
    public String getImageUrl() { return imageUrl; }
    public String getVendors() { return vendors; }
    public String getHashtags() { return hashtags; }

    // New getter
    public String getPhone() { return phone; }
}
