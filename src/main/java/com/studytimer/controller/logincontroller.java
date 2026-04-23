package com.studytimer.controller;

import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class logincontroller {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleLogin() {
        System.out.println("Login: " + usernameField.getText());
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