package com.studytimer.controller;

import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class createusercontroller {

    @FXML private TextField emailField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    @FXML
    private void handleSignUp() {
        System.out.println("Creating user: " + usernameField.getText());
    }

    @FXML
    private void handleCancel() throws Exception {
        studytimerapp.switchScene("login-user.fxml");
    }
}