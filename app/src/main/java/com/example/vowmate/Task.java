package com.example.vowmate;

public class Task {
    public String id;
    public String title;
    public String description;
    public long timeMillis;
    public boolean done;

    public Task() { } // required by Firebase

    public Task(String id, String title, String description, long timeMillis, boolean done) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.timeMillis = timeMillis;
        this.done = done;
    }
}
