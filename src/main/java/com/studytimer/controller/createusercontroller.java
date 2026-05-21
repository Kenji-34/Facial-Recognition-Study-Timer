package com.studytimer.controller;

import com.studytimer.encrypt.PasswordEncrypt;
import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import com.studytimer.user.User;
import com.studytimer.user.UserDAO;
import com.studytimer.user.UserSettingsDAO;

public class createusercontroller {

    @FXML private TextField emailField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private UserDAO userDAO = new UserDAO();

    @FXML
    private void handleSignUp() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String email    = emailField.getText().trim();

        if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
            messageLabel.setText("All fields are required.");
            return;
        }

        if (userDAO.getByName(username) != null) {
            messageLabel.setText("Username already taken.");
            return;
        }

        User newUser = new User(username, PasswordEncrypt.hashPassword(password));
        userDAO.insert(newUser);

        // Insert default settings row for the new user
        UserSettingsDAO userSettingsDAO = new UserSettingsDAO();
        userSettingsDAO.insertDefault(username);

        try {
            studytimerapp.switchScene("login-user.fxml");
        } catch (Exception e) {
            messageLabel.setText("Account created! But failed to redirect.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBack() throws Exception {
        studytimerapp.switchScene("login-user.fxml");
    }

    public void createUserBind(){
        handleSignUp();
    }
}