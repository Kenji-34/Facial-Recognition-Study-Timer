package com.studytimer.user;

import com.studytimer.database.DatabaseConnection;

import java.sql.*;

public class UserSettingsDAO {
    private Connection getConnection() {
        return DatabaseConnection.getInstance();
    }
    // Creates the user settings table if it doesn't exist
    public void createTable() {
        String sql = """
                CREATE TABLE IF NOT EXISTS user_settings (
                    username TEXT PRIMARY KEY,
                    language TEXT DEFAULT 'English',
                    text_size TEXT DEFAULT 'Medium',
                    voice_control TEXT DEFAULT 'Off',
                    colour_blindness TEXT DEFAULT 'None'
                );
                """;
        try (Statement stmt = getConnection().createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Failed to create user_settings table: " + e.getMessage());
        }
    }

    // Creates a default settings row when a new user registers
    public void insertDefault(String username) {
        String sql = "INSERT OR IGNORE INTO user_settings (username) VALUES (?)";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to insert default settings: " + e.getMessage());
        }
    }

    // Loads settings for a given username - returns defaults if not found
    public UserSettings getByUsername(String username) {
        String sql = "SELECT * FROM user_settings WHERE username = ?";
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new UserSettings(
                        rs.getString("username"),
                        rs.getString("language"),
                        rs.getString("text_size"),
                        rs.getString("voice_control"),
                        rs.getString("colour_blindness")
                );
            }
        } catch (SQLException e) {
            System.err.println("Failed to load settings: " + e.getMessage());
        }
        // Return defaults if nothing found
        return new UserSettings(username, "English", "Medium", "Off", "None");
    }

    // Saves all settings for a given username
    public void save(String username, String language, String textSize, String voiceControl, String colourBlindness) {
        String sql = """
                UPDATE user_settings
                SET language = ?, text_size = ?, voice_control = ?, colour_blindness = ?
                WHERE username = ?
                """;
        try (PreparedStatement stmt = getConnection().prepareStatement(sql)) {
            stmt.setString(1, language);
            stmt.setString(2, textSize);
            stmt.setString(3, voiceControl);
            stmt.setString(4, colourBlindness);
            stmt.setString(5, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Failed to save settings: " + e.getMessage());
        }
    }
}

