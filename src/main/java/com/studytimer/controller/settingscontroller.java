package com.studytimer.controller;

import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;

public class settingscontroller {

    @FXML private ChoiceBox<String> languageBox;
    @FXML private ChoiceBox<String> textSizeBox;
    @FXML private ChoiceBox<String> voiceControlBox;
    @FXML private ChoiceBox<String> colourBlindnessBox;

    @FXML
    private void handleBack() throws Exception {
        //back button now takes user back to timer instead of login
        studytimerapp.switchScene("timer.fxml");
    }
}