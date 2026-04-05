package com.example.vowmate;public class ChatSummary {


    private String phone;
    private String username;
    private long lastMessageTimestamp;

    public ChatSummary() {} // Needed for Firebase

    public ChatSummary(String phone, String username, long lastMessageTimestamp) {
        this.phone = phone;
        this.username = username;
        this.lastMessageTimestamp = lastMessageTimestamp;
    }

    public String getPhone() { return phone; }
    public String getUsername() { return username; }
    public long getLastMessageTimestamp() { return lastMessageTimestamp; }
}
