// ChatEndpoint.java
package com.chatapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@ServerEndpoint("/chat")
public class ChatEndpoint {

    // roomId -> set of sessions in that room
    private static final Map<String, Set<Session>> rooms    = new ConcurrentHashMap<>();
    // roomId -> room display name
    private static final Map<String, String>       roomNames = new ConcurrentHashMap<>();
    // sessionId -> username
    private static final Map<String, String>       usernames = new ConcurrentHashMap<>();
    // sessionId -> roomId
    private static final Map<String, String>       sessionRoom = new ConcurrentHashMap<>();

    private static final ObjectMapper mapper = new ObjectMapper();

    @OnOpen
    public void onOpen(Session session) {
        // nothing until we receive join/create
    }

    @OnMessage
    public void onMessage(String json, Session session) {
        try {
            Message msg = mapper.readValue(json, Message.class);

            switch (msg.getType()) {

                case "create": {
                    // Create a new room and add this user
                    String roomId   = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                    String roomName = (msg.getRoomName() != null && !msg.getRoomName().isBlank())
                            ? msg.getRoomName() : "Room-" + roomId;
                    rooms.put(roomId, new CopyOnWriteArraySet<>());
                    roomNames.put(roomId, roomName);

                    joinRoom(session, msg.getUsername(), roomId);

                    // Send room-created confirmation only to creator
                    Message created = new Message("created", "System", "Room created", roomId);
                    created.setRoomName(roomName);
                    session.getAsyncRemote().sendText(mapper.writeValueAsString(created));
                    break;
                }

                case "join": {
                    String roomId = msg.getRoomId();
                    if (roomId == null || !rooms.containsKey(roomId.toUpperCase())) {
                        Message err = new Message("error", "System", "Room not found: " + roomId, null);
                        session.getAsyncRemote().sendText(mapper.writeValueAsString(err));
                        return;
                    }
                    roomId = roomId.toUpperCase();
                    joinRoom(session, msg.getUsername(), roomId);
                    break;
                }

                case "message": {
                    String roomId = sessionRoom.get(session.getId());
                    if (roomId == null) return;
                    msg.setUsername(usernames.get(session.getId()));
                    msg.setRoomId(roomId);
                    broadcastToRoom(roomId, msg);
                    break;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @OnClose
    public void onClose(Session session) {
        String user   = usernames.remove(session.getId());
        String roomId = sessionRoom.remove(session.getId());
        if (roomId != null && rooms.containsKey(roomId)) {
            rooms.get(roomId).remove(session);
            if (user != null) {
                Message leave = new Message("leave", user, user + " left the room", roomId);
                broadcastToRoom(roomId, leave);
            }
            // Clean up empty rooms
            if (rooms.get(roomId).isEmpty()) {
                rooms.remove(roomId);
                roomNames.remove(roomId);
            }
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        throwable.printStackTrace();
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private void joinRoom(Session session, String username, String roomId) {
        usernames.put(session.getId(), username);
        sessionRoom.put(session.getId(), roomId);
        rooms.get(roomId).add(session);

        String rName = roomNames.getOrDefault(roomId, roomId);

        // Tell existing users someone joined
        Message joinMsg = new Message("join", username, username + " joined the room", roomId);
        joinMsg.setRoomName(rName);
        broadcastToRoom(roomId, joinMsg);

        // Send the room info back to the joining session
        Message welcome = new Message("welcome", "System",
                "Welcome to " + rName + "!", roomId);
        welcome.setRoomName(rName);
        try {
            session.getAsyncRemote().sendText(mapper.writeValueAsString(welcome));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void broadcastToRoom(String roomId, Message msg) {
        try {
            String json = mapper.writeValueAsString(msg);
            Set<Session> roomSessions = rooms.get(roomId);
            if (roomSessions == null) return;
            for (Session s : roomSessions) {
                if (s.isOpen()) {
                    s.getAsyncRemote().sendText(json);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
