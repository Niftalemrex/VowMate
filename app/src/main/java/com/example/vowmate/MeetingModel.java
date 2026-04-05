package com.example.vowmate;

public class MeetingModel {

    private String title;
    private String notes;
    private long datetime;
    private String link;

    public MeetingModel() {
        // Default constructor required for Firebase
    }

    public MeetingModel(String title, String notes, long datetime, String link) {
        this.title = title;
        this.notes = notes;
        this.datetime = datetime;
        this.link = link;
    }

    public String getTitle() {
        return title;
    }

    public String getNotes() {
        return notes;
    }

    public long getDatetime() {
        return datetime;
    }

    public String getLink() {
        return link;
    }
}
