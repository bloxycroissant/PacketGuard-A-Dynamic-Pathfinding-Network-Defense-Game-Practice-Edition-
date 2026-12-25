package io.github.Fanatic_Four_PacketGuard.components;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:packetguard.db";
    private static Connection connection;

    public static void init() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            try (Statement stmt = connection.createStatement()) {
                // 1. Player profile & campaign progress
                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS player_progress (
                        id INTEGER PRIMARY KEY CHECK (id = 1),
                        highest_wave INTEGER DEFAULT 1,
                        total_score INTEGER DEFAULT 0,
                        active_lens INTEGER DEFAULT 0
                    )
                """);

                // 2. Lesson Notebook read/mastered tracking
                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS notebook_progress (
                        topic_title TEXT PRIMARY KEY,
                        completed INTEGER DEFAULT 0,
                        last_viewed TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """);

                // Seed default row if empty
                stmt.execute("INSERT OR IGNORE INTO player_progress (id) VALUES (1)");
            }
        } catch (SQLException e) {
            System.err.println("[PacketGuard DB] Init failed: " + e.getMessage());
        }
    }

    public static void saveNotebookTopic(String topicTitle) {
        String sql = "INSERT INTO notebook_progress (topic_title, completed) VALUES (?, 1) "
                   + "ON CONFLICT(topic_title) DO UPDATE SET completed = 1, last_viewed = CURRENT_TIMESTAMP";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, topicTitle);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[PacketGuard DB] Save failed: " + e.getMessage());
        }
    }

    public static void saveLensPreference(int lensIndex) {
        String sql = "UPDATE player_progress SET active_lens = ? WHERE id = 1";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, lensIndex);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[PacketGuard DB] Lens update failed: " + e.getMessage());
        }
    }

    public static int loadLensPreference() {
        String sql = "SELECT active_lens FROM player_progress WHERE id = 1";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt("active_lens");
        } catch (SQLException e) {
            System.err.println("[PacketGuard DB] Load failed: " + e.getMessage());
        }
        return 0;
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException ignored) {}
    }
}
