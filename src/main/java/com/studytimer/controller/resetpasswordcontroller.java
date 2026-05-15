package com.studytimer.controller;

import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import com.studytimer.user.UserDAO;

/**
 * Controller for the Reset Password screen in the StudyTimer application.
 */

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

        boolean success = userDAO.resetPassword(username, newPassword);

        if (success) {
            messageLabel.setText("Password reset successful!");
            try {
                studytimerapp.switchScene("login-user.fxml");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            messageLabel.setText("Username not found.");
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