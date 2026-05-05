// Message.java
package com.chatapp;

public class Message {
    private String type;     // join | message | leave | create | system
    private String username;
    private String content;
    private String roomId;
    private String roomName;

    public Message() {}

    public Message(String type, String username, String content) {
        this.type = type;
        this.username = username;
        this.content = content;
    }

    public Message(String type, String username, String content, String roomId) {
        this.type = type;
        this.username = username;
        this.content = content;
        this.roomId = roomId;
    }

    public String getType()     { return type; }
    public void   setType(String type) { this.type = type; }

    public String getUsername() { return username; }
    public void   setUsername(String username) { this.username = username; }

    public String getContent()  { return content; }
    public void   setContent(String content) { this.content = content; }

    public String getRoomId()   { return roomId; }
    public void   setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomName() { return roomName; }
    public void   setRoomName(String roomName) { this.roomName = roomName; }
}
