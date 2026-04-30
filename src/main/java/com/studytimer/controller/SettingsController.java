package com.studytimer.controller;

import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;

public class SettingsController {

    @FXML private ChoiceBox<String> languageBox;
    @FXML private ChoiceBox<String> textSizeBox;
    @FXML private ChoiceBox<String> voiceControlBox;
    @FXML private ChoiceBox<String> colourBlindnessBox;

    @FXML
    private void handleBack(){
        //back button now takes user back to timer instead of login
        try {
            studytimerapp.switchScene("timer.fxml");
        } catch (Exception event) {
            System.err.println("Failed to switch back to timer scene");
        }

    }

    public void LeaveSettingsKey() {
        System.out.println("Session Ended");
        handleBack();
    }
}