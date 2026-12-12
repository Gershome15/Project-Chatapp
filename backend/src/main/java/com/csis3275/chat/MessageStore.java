package com.csis3275.chat;

import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SQLite message history (JDBC).
 * BACKEND Gershome
 */
@Component
public class MessageStore {

    private static final String DB_URL = "jdbc:sqlite:chat.db";
    private static final int HISTORY_LIMIT = 50;

    public MessageStore() {
        init();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void init() {
        String sql = """
                CREATE TABLE IF NOT EXISTS messages (
                    id        INTEGER PRIMARY KEY AUTOINCREMENT,
                    room      TEXT NOT NULL,
                    username  TEXT NOT NULL,
                    text      TEXT NOT NULL,
                    timestamp TEXT NOT NULL
                )
                """;
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to init database", e);
        }
    }

    /** Persist one message. */
    public synchronized void save(String room, String username, String text, String timestamp) {
        String sql = "INSERT INTO messages (room, username, text, timestamp) VALUES (?, ?, ?, ?)";
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, room);
            ps.setString(2, username);
            ps.setString(3, text);
            ps.setString(4, timestamp);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to save message", e);
        }
    }

    /** Return the last HISTORY_LIMIT messages for a room, oldest first. */
    public List<Map<String, String>> history(String room) {
        String sql = "SELECT username, text, timestamp FROM messages "
                + "WHERE room = ? ORDER BY id DESC LIMIT ?";
        List<Map<String, String>> out = new ArrayList<>();
        try (Connection c = connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, room);
            ps.setInt(2, HISTORY_LIMIT);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, String> m = new LinkedHashMap<>();
                    m.put("username", rs.getString("username"));
                    m.put("text", rs.getString("text"));
                    m.put("timestamp", rs.getString("timestamp"));
                    out.add(m);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load history", e);
        }
        Collections.reverse(out); // oldest first for display
        return out;
    }
}
