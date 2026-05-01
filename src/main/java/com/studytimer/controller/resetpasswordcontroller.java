package com.studytimer.controller;

import com.studytimer.studytimerapp;
import com.studytimer.database.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import com.studytimer.user.User;
import com.studytimer.user.UserDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class resetpasswordcontroller {

    @FXML private TextField usernameField;
    @FXML private PasswordField newPasswordField;
    @FXML private Label messageLabel;

    private UserDAO userDAO = new UserDAO();

    @FXML
    private void handleSend() {
        String username = usernameField.getText().trim();
        String newPassword = newPasswordField.getText().trim();

        if (username.isEmpty() || newPassword.isEmpty()) {
            messageLabel.setText("Please fill in all fields.");
            return;
        }

        User user = userDAO.getByName(username);

        if (user == null) {
            messageLabel.setText("Username not found.");
            return;
        }

        String sql = "UPDATE users SET password = ? WHERE name = ?";
        try (Connection conn = DatabaseConnection.getInstance();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newPassword);
            stmt.setString(2, username);
            stmt.executeUpdate();
            messageLabel.setText("Password reset successful!");
            studytimerapp.switchScene("login-user.fxml");
        } catch (Exception e) {
            messageLabel.setText("Error resetting password.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() throws Exception {
        studytimerapp.switchScene("login-user.fxml");
    }

    public void resetPasswordBind(){
        handleSend();
    }
}