package com.studytimer.session;

import com.studytimer.database.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudySessionDAO {

    private Connection connection;

    public StudySessionDAO() {
        connection = DatabaseConnection.getInstance();
    }

    public StudySessionDAO(Connection connection) {
        this.connection = connection;
    }

    private Connection getConnection() {
        return connection;
    }

    public void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS study_sessions (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    user_id INTEGER NOT NULL,
                    duration INTEGER NOT NULL,
                    interruptions INTEGER NOT NULL DEFAULT 0,
                    efficiency REAL NOT NULL DEFAULT 0,
                    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (user_id) REFERENCES users(id)
                );
                """;
        try (Statement stmt = getConnection().createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Failed to create study_sessions table: " + e.getMessage());
        }
    }

    public void insert(StudySession session) {
        String sql = "INSERT INTO study_sessions (user_id, duration, interruptions, efficiency) VALUES (?, ?, ?, ?)";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, session.getUserId());
            stmt.setInt(2, session.getDuration());
            stmt.setInt(3, session.getInterruptions());
            stmt.setDouble(4, session.getEfficiency());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to insert session: " + e.getMessage());
        }
    }

    public List<StudySession> getByUserId(int userId) {
        List<StudySession> sessions = new ArrayList<>();
        String sql = "SELECT * FROM study_sessions WHERE user_id = ? ORDER BY timestamp DESC";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                sessions.add(mapRowToSession(rs));
            }
        } catch (SQLException e) {
            System.err.println("Failed to load sessions: " + e.getMessage());
        }
        return sessions;
    }

    public void deleteAllForUser(int userId) {
        String sql = "DELETE FROM study_sessions WHERE user_id = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to clear sessions: " + e.getMessage());
        }
    }

    private StudySession mapRowToSession(ResultSet rs) throws SQLException {
        return new StudySession(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getInt("duration"),
                rs.getInt("interruptions"),
                rs.getDouble("efficiency"),
                rs.getString("timestamp")
        );
    }
}