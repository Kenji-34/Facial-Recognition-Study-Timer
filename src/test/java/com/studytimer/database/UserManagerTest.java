package com.studytimer.user;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;

public class UserManagerTest {

    private UserManager userManager;
    private UserDAO userDAO;

    @BeforeEach
    void setUp() throws Exception {
        Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        userDAO = new UserDAO(connection);
        userDAO.createTable();
        userManager = new UserManager(userDAO);
    }

    @Test
    void loginShouldFailWithWrongPassword() {
        userManager.register("testuser", "correctpassword");
        User result = userManager.login("testuser", "wrongpassword");
        assertNull(result, "Login should fail with wrong password");
    }

    @Test
    void loginShouldFailWithWrongUsername() {
        User result = userManager.login("nonexistentuser", "anypassword");
        assertNull(result, "Login should fail with wrong username");
    }

    @Test
    void loginShouldSucceedWithCorrectCredentials() {
        userManager.register("testuser", "mypassword");
        User result = userManager.login("testuser", "mypassword");
        assertNotNull(result, "Login should succeed with correct credentials");
    }

    @Test
    void registerShouldFailWithBlankName() {
        boolean result = userManager.register("", "password123");
        assertFalse(result, "Register should fail with blank name");
    }

    @Test
    void registerShouldFailWithBlankPassword() {
        boolean result = userManager.register("testuser", "");
        assertFalse(result, "Register should fail with blank password");
    }

    @Test
    void registerShouldFailIfUsernameAlreadyExists() {
        userManager.register("testuser", "password123");
        boolean result = userManager.register("testuser", "differentpassword");
        assertFalse(result, "Register should fail if username already exists");
    }
}