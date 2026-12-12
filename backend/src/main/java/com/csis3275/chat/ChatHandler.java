package com.csis3275.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles all chat WebSocket traffic.
 * BACKEND Gershome
 *
 */
@Component
public class ChatHandler extends TextWebSocketHandler {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final ObjectMapper mapper = new ObjectMapper();
    private final MessageStore store;

    // All open sessions. Each session stores "username" and "room" in its attributes.
    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();

    public ChatHandler(MessageStore store) {
        this.store = store;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
    }

    @Override
    @SuppressWarnings("unchecked")
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Map<String, Object> data = mapper.readValue(message.getPayload(), Map.class);
        String type = String.valueOf(data.getOrDefault("type", ""));
        switch (type) {
            case "join" -> onJoin(session, data);
            case "message" -> onMessage(session, data);
            case "typing" -> onTyping(session, data);
            default -> { /* ignore unknown */ }
        }
    }

    private void onJoin(WebSocketSession session, Map<String, Object> data) {
        String username = str(data.get("username"), "Anonymous");
        String room = str(data.get("room"), "general");
        session.getAttributes().put("username", username);
        session.getAttributes().put("room", room);

        // 1. history to the joining client only
        Map<String, Object> hist = new LinkedHashMap<>();
        hist.put("type", "history");
        hist.put("messages", store.history(room));
        sendSafe(session, hist);

        // 2. refreshed online list + 3. join notice to the whole room
        broadcastUserList(room);
        broadcast(room, system(username + " joined the room"));
    }

    private void onMessage(WebSocketSession session, Map<String, Object> data) {
        String room = (String) session.getAttributes().get("room");
        String username = (String) session.getAttributes().get("username");
        if (room == null) return;
        String text = str(data.get("text"), "");
        if (text.isEmpty()) return;

        String ts = now();
        store.save(room, username, text, ts);

        Map<String, Object> msg = new LinkedHashMap<>();
        msg.put("type", "message");
        msg.put("username", username);
        msg.put("text", text);
        msg.put("timestamp", ts);
        broadcast(room, msg);
    }

    private void onTyping(WebSocketSession session, Map<String, Object> data) {
        String room = (String) session.getAttributes().get("room");
        String username = (String) session.getAttributes().get("username");
        if (room == null) return;

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "typing");
        payload.put("username", username);
        payload.put("is_typing", Boolean.TRUE.equals(data.get("is_typing")));

        // everyone in the room except the sender
        for (WebSocketSession s : sessions) {
            if (s.isOpen()
                    && room.equals(s.getAttributes().get("room"))
                    && !s.getId().equals(session.getId())) {
                sendSafe(s, payload);
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        String room = (String) session.getAttributes().get("room");
        String username = (String) session.getAttributes().get("username");
        if (room == null) return;
        broadcastUserList(room);
        broadcast(room, system((username == null ? "Someone" : username) + " left the room"));
    }

    // ---- helpers -----------------------------------------------------------

    private void broadcastUserList(String room) {
        List<String> users = new ArrayList<>();
        for (WebSocketSession s : sessions) {
            if (s.isOpen() && room.equals(s.getAttributes().get("room"))) {
                Object u = s.getAttributes().get("username");
                if (u != null) users.add(u.toString());
            }
        }
        Collections.sort(users);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("type", "user_list");
        payload.put("users", users);
        broadcast(room, payload);
    }

    private Map<String, Object> system(String text) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", "system");
        m.put("text", text);
        m.put("timestamp", now());
        return m;
    }

    private void broadcast(String room, Map<String, Object> payload) {
        for (WebSocketSession s : sessions) {
            if (s.isOpen() && room.equals(s.getAttributes().get("room"))) {
                sendSafe(s, payload);
            }
        }
    }

    /** Send JSON; synchronized per session so concurrent broadcasts can't interleave frames. */
    private void sendSafe(WebSocketSession session, Map<String, Object> payload) {
        try {
            String json = mapper.writeValueAsString(payload);
            synchronized (session) {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(json));
                }
            }
        } catch (IOException ignored) {
            // client went away mid-send; disconnect handler will clean up
        }
    }

    private static String str(Object o, String def) {
        if (o == null) return def;
        String s = o.toString().trim();
        return s.isEmpty() ? def : s;
    }

    private static String now() {
        return LocalTime.now().format(FMT);
    }
}
