package com.studytimer.controller;

import com.studytimer.speech.TextToSpeechController;
import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;

/**
 * Controller for the Settings screen of the Study Timer application.
 * <p>
 * This controller manages application accessibility and configuration options,
 * options include a language, text size, voice control, and color blindness modes.
 * The settings screen is also designed to be fully operable using solely the keyboard
 * </p>
 *
 * <p>
 * Keyboard navigation controls:
 * <ul>
 *     <li>UP / DOWN arrow keys move focus between settings</li>
 *     <li>ENTER or SPACE opens the focused ChoiceBox</li>
 *     <li>ESCAPE exits the Settings screen</li>
 * </ul>
 * </p>
 */

public class SettingsController {

    @FXML private ChoiceBox<String> languageBox;
    @FXML private ChoiceBox<String> textSizeBox;
    @FXML private ChoiceBox<String> colourBlindnessBox;
    @FXML private ChoiceBox<String> voiceBox;
    @FXML private ChoiceBox<String> rateBox;
    @FXML private ChoiceBox<String> volumeBox;

    private int focusedIndex = 0;
    private ChoiceBox<String>[] controls;

    @FXML
    public void initialize(){
        languageBox.getItems().addAll(
                "English",
                "Spanish",
                "French"
        );
        textSizeBox.getItems().addAll(
                "Small",
                "Medium",
                "Large"
        );

        voiceBox.getItems().addAll(TextToSpeechController.getVoices());
        rateBox.getItems().addAll(TextToSpeechController.getSpeedRates());
        volumeBox.getItems().addAll(TextToSpeechController.getVolumeLevels());

        voiceBox.setValue(voiceBox.getItems().get(0));
        rateBox.setValue(rateBox.getItems().get(0));
        volumeBox.setValue(volumeBox.getItems().get(0));

        colourBlindnessBox.getItems().addAll(
                "None",
                "Deuteranopia",
                "Protanopia",
                "Tritanopia"
        );
        // Load saved settings from current user AppState
        languageBox.getSelectionModel().select(studytimerapp.getCurrentUser().getLanguage());
        textSizeBox.getSelectionModel().select(studytimerapp.getCurrentUser().getTextSize());
        voiceBox.getSelectionModel().select(studytimerapp.getCurrentUser().getVoice());
        rateBox.getSelectionModel().select(studytimerapp.getCurrentUser().getRate());
        volumeBox.getSelectionModel().select(studytimerapp.getCurrentUser().getVolume());
        colourBlindnessBox.getSelectionModel().select(studytimerapp.getCurrentUser().getColourBlindness());

        //Update current user's AppState and save to database
        languageBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldSetting, newSetting) -> {
                    studytimerapp.getCurrentUser().setLanguage(newSetting);
                });

        textSizeBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldSetting, newSetting) -> {
                    studytimerapp.getCurrentUser().setTextSize(newSetting);
                    studytimerapp.getCurrentUser().applyTextSize(newSetting);
                }
        );

        voiceBox.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> studytimerapp.getCurrentUser().setVoice(newVal));

        rateBox.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> studytimerapp.getCurrentUser().setRate(newVal));

        volumeBox.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> studytimerapp.getCurrentUser().setVolume(newVal));

        colourBlindnessBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldSetting, newSetting) -> {
                    studytimerapp.getCurrentUser().setColourBlindness(newSetting);
                    studytimerapp.getCurrentUser().applyColourBlindness(newSetting);
                }
        );

        controls = new ChoiceBox[] {
                languageBox,
                textSizeBox,
                voiceBox,
                rateBox,
                volumeBox,
                colourBlindnessBox
        };

        focusedIndex = 0;
        controls[focusedIndex].requestFocus();

    }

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

    public void handleArrowKey(KeyEvent event){
        if (event.getTarget() instanceof ChoiceBox<?>) {
            event.consume();
        }

        switch (event.getCode()){

            case DOWN -> {
                focusedIndex = (focusedIndex + 1) % controls.length;
                controls[focusedIndex].requestFocus();
                event.consume();
            }

            case UP -> {
                focusedIndex = (focusedIndex - 1 + controls.length) % controls.length;
                controls[focusedIndex].requestFocus();
                event.consume();
            }

            case ENTER, SPACE -> {
                ChoiceBox<String> box = controls[focusedIndex];
                box.show();
                event.consume();
            }

            case ESCAPE -> {
                LeaveSettingsKey();
            }

            default -> {}
        }
    }
}