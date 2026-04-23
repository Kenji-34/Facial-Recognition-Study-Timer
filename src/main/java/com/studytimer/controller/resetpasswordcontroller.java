package com.studytimer.controller;

import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class resetpasswordcontroller {

    @FXML private TextField emailField;

    @FXML
    private void handleBack() throws Exception {
        studytimerapp.switchScene("login-user.fxml");
    }
    @FXML
    private void handleSend() {
        System.out.println("Reset email sent to: " + emailField.getText());
    }
}