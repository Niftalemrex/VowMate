package com.example.vowmate;

public class ChatMessage {
    private String messageId;
    private String sender;         // Display name
    private String senderUid;      // UID
    private String receiver;       // Display name
    private String receiverUid;    // UID
    private String message;
    private long timestamp;
    private String pairKey;        // Unique key for chat pair (order-independent)

    // Empty constructor required by Firebase
    public ChatMessage() {}

    public ChatMessage(String messageId, String sender, String senderUid, String receiver, String receiverUid, String message, long timestamp) {
        this.messageId = messageId;
        this.sender = sender;
        this.senderUid = senderUid;
        this.receiver = receiver;
        this.receiverUid = receiverUid;
        this.message = message;
        this.timestamp = timestamp;

    }
    // Getters and setters
    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getSenderUid() { return senderUid; }
    public void setSenderUid(String senderUid) { this.senderUid = senderUid; }

    public String getReceiver() { return receiver; }
    public void setReceiver(String receiver) { this.receiver = receiver; }

    public String getReceiverUid() { return receiverUid; }
    public void setReceiverUid(String receiverUid) { this.receiverUid = receiverUid; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getPairKey() { return pairKey; }
    public void setPairKey(String pairKey) { this.pairKey = pairKey; }
}
