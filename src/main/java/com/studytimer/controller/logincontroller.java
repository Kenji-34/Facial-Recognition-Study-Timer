package com.studytimer.controller;

import com.studytimer.encrypt.PasswordEncrypt;
import com.studytimer.speech.TextToSpeechController;
import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import com.studytimer.user.User;
import com.studytimer.user.UserDAO;

public class logincontroller {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;
    private boolean loginAccepted = false;

    private UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin() throws Exception {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            loginAccepted = false;
            messageLabel.setText("Please enter username and password.");
            return;
        }

        User user = userDAO.getByName(username);

        if (user != null && PasswordEncrypt.verifyPassword(password, user.getPassword())) {
            loginAccepted = true;
            studytimerapp.login(username);
            new Thread(() -> TextToSpeechController.speak(
                    "Welcome " + username,
                    "kevin16",
                    "140",
                    "5"
            )).start();
            studytimerapp.switchScene("timer.fxml");
        } else {
            loginAccepted = false;
            messageLabel.setText("Invalid username or password.");
        }
    }

    @FXML
    private void handleCreate() throws Exception {
        studytimerapp.switchScene("create-user.fxml");
    }

    @FXML
    private void handleReset() throws Exception {
        studytimerapp.switchScene("reset-password.fxml");
    }

    public void loginBind() throws Exception {
        handleLogin();
    }
}