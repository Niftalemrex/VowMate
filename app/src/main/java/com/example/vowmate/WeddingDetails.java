package com.example.vowmate;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "wedding_details")
public class WeddingDetails {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String partner1Name;
    private String partner2Name;
    private String weddingDate; // formatted string
    private int guestCount;
    private long timestamp;

    public WeddingDetails(String partner1Name, String partner2Name, String weddingDate, int guestCount, long timestamp) {
        this.partner1Name = partner1Name;
        this.partner2Name = partner2Name;
        this.weddingDate = weddingDate;
        this.guestCount = guestCount;
        this.timestamp = timestamp;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPartner1Name() { return partner1Name; }
    public void setPartner1Name(String partner1Name) { this.partner1Name = partner1Name; }

    public String getPartner2Name() { return partner2Name; }
    public void setPartner2Name(String partner2Name) { this.partner2Name = partner2Name; }

    public String getWeddingDate() { return weddingDate; }
    public void setWeddingDate(String weddingDate) { this.weddingDate = weddingDate; }

    public int getGuestCount() { return guestCount; }
    public void setGuestCount(int guestCount) { this.guestCount = guestCount; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
