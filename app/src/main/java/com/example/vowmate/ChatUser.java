package com.example.vowmate;

public class ChatUser {
    private String username;
    private String phone;

    // Required no-arg constructor for Firebase
    public ChatUser() { }

    public ChatUser(String username, String phone) {
        this.username = username;
        this.phone = phone;
    }

    // Getter and setters
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) {
        this.phone = phone;
    }
}
