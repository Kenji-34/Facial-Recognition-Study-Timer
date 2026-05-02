package com.studytimer.database;

import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import static org.junit.jupiter.api.Assertions.*;

public class DatabaseConnectionTest {

    private Connection getTestConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:sqlite::memory:");
    }

    @Test
    void connectionShouldNotBeNull() throws SQLException {
        Connection connection = getTestConnection();
        assertNotNull(connection, "Database connection should not be null");
        connection.close();
    }

    @Test
    void connectionShouldBeOpen() throws SQLException {
        Connection connection = getTestConnection();
        assertFalse(connection.isClosed(), "Database connection should be open");
        connection.close();
    }

    @Test
    void connectionShouldCloseSuccessfully() throws SQLException {
        Connection connection = getTestConnection();
        connection.close();
        assertTrue(connection.isClosed(), "Database connection should be closed after close()");
    }
}