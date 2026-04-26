package com.studytimer.controller;

import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class logincontroller {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin() throws Exception {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (!username.isEmpty() && !password.isEmpty()) {
            studytimerapp.switchScene("timer.fxml");
        } else {
            System.out.println("Please enter username and password");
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
}