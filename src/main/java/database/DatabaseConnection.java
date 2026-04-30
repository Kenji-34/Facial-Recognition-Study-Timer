package main.java.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static Connection instance = null;

    private DatabaseConnection() {
    }

    public static Connection getInstance() {
        if (instance == null) {
            String url = "jdbc:sqlite:study_app.db";

            try {
                Class.forName("org.sqlite.JDBC");
                instance = DriverManager.getConnection(url);
            } catch (ClassNotFoundException e) {
                System.err.println("SQLite JDBC driver not found.");
            } catch (SQLException e) {
                System.err.println("Database connection failed: " + e.getMessage());
            }
        }

        return instance;
    }
}