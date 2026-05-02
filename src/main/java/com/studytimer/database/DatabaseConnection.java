package com.studytimer.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static Connection instance = null;

    private DatabaseConnection() {
    }

    public static Connection getInstance() {
        try {
            if (instance == null || instance.isClosed()) {
                String userHome = System.getProperty("user.home");
                String url = "jdbc:sqlite:" + userHome + "/study_app.db";
                Class.forName("org.sqlite.JDBC");
                instance = DriverManager.getConnection(url);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("SQLite JDBC driver not found.");
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
        }

        return instance;
    }
}