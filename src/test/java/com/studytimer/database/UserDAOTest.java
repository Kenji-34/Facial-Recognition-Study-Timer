package com.studytimer.user;

import com.studytimer.encrypt.PasswordEncrypt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.DriverManager;
import static org.junit.jupiter.api.Assertions.*;

public class UserDAOTest {

    private UserDAO userDAO;

    @BeforeEach
    void setUp() throws Exception {
        Connection connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        userDAO = new UserDAO(connection);
        userDAO.createTable();
    }

    @Test
    void resetPasswordShouldSucceedWithValidUsername() {
        userDAO.insert(new User("resetuser", "oldpassword"));
        boolean result = userDAO.resetPassword("resetuser", "newpassword");
        assertTrue(result, "Password reset should succeed for existing user");

        User updated = userDAO.getByName("resetuser");
        assertTrue(PasswordEncrypt.verifyPassword("newpassword", updated.getPassword()), "Password should be updated in database");
    }

    @Test
    void resetPasswordShouldFailWithInvalidUsername() {
        boolean result = userDAO.resetPassword("nonexistentuser", "newpassword");
        assertFalse(result, "Password reset should fail for non-existent user");
    }

    @Test
    void resetPasswordShouldNotAffectOtherUsers() {
        userDAO.insert(new User("user1", "password1"));
        userDAO.insert(new User("user2", "password2"));
        userDAO.resetPassword("user1", "newpassword1");

        User user2 = userDAO.getByName("user2");
        assertEquals("password2", user2.getPassword(), "Other users should not be affected");
    }

    @Test
    void insertShouldSaveUserToDatabase() {
        userDAO.insert(new User("user1", "password1"));
        User user = userDAO.getByName("user1");

        assertNotNull(user);
        assertEquals("user1", user.getName());
        assertEquals("password1", user.getPassword());
    }

    @Test
    void getAllShouldReturnAllInsertedUsers() {
        userDAO.insert(new User("userA", "passA"));
        userDAO.insert(new User("userB", "passB"));

        assertEquals(2, userDAO.getAll().size());
    }

    @Test
    void deleteShouldRemoveUserFromDatabase() {
        userDAO.insert(new User("deleteuser", "password123"));

        User user = userDAO.getByName("deleteuser");
        userDAO.delete(user.getId());
        User deletedUser = userDAO.getByName("deleteuser");

        assertNull(deletedUser);
    }
}