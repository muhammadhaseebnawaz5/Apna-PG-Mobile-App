package com.apna.pgapp.models;

import java.util.List;

public class Conversation {
    private String chatId;
    private List<String> participants;
    private String lastMessage;
    private long timestamp;
    private String roomId;
    private String roomTitle;
    
    // Cached other user details (for list display optimization)
    private String otherUserId;
    private String otherUserName;
    private String otherUserImage;

    public Conversation() {}

    public Conversation(String chatId, List<String> participants, String lastMessage, long timestamp, String roomId) {
        this.chatId = chatId;
        this.participants = participants;
        this.lastMessage = lastMessage;
        this.timestamp = timestamp;
        this.roomId = roomId;
    }

    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }

    public List<String> getParticipants() { return participants; }
    public void setParticipants(List<String> participants) { this.participants = participants; }

    public String getLastMessage() { return lastMessage; }
    public void setLastMessage(String lastMessage) { this.lastMessage = lastMessage; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomTitle() { return roomTitle; }
    public void setRoomTitle(String roomTitle) { this.roomTitle = roomTitle; }

    public String getOtherUserId() { return otherUserId; }
    public void setOtherUserId(String otherUserId) { this.otherUserId = otherUserId; }

    public String getOtherUserName() { return otherUserName; }
    public void setOtherUserName(String otherUserName) { this.otherUserName = otherUserName; }

    public String getOtherUserImage() { return otherUserImage; }
    public void setOtherUserImage(String otherUserImage) { this.otherUserImage = otherUserImage; }
}
