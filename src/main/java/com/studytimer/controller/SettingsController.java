package com.studytimer.controller;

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
    @FXML private ChoiceBox<String> voiceControlBox;
    @FXML private ChoiceBox<String> colourBlindnessBox;

    private String userLanguage = "";
    private String userTextSize = "";
    private String userVoiceControl = "";
    private String userColourBlindness = "";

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
        voiceControlBox.getItems().addAll(
                "On",
                "Off"
        );
        colourBlindnessBox.getItems().addAll(
                "None",
                "Deuteranopia",
                "Protanopia",
                "Tritanopia"
        );

        //Loading user settings
        languageBox.getSelectionModel().select(studytimerapp.getLanguage());
        textSizeBox.getSelectionModel().select(studytimerapp.getTextSize());
        voiceControlBox.getSelectionModel().select(studytimerapp.getVoiceControl());
        colourBlindnessBox.getSelectionModel().select(studytimerapp.getColourBlindness());

        //Set local string to match values;
        userLanguage = languageBox.getValue();
        userTextSize = textSizeBox.getValue();
        userVoiceControl = voiceControlBox.getValue();
        userColourBlindness = colourBlindnessBox.getValue();

        //Updating user settings
        languageBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldSetting, newSetting) -> {
                    studytimerapp.setLanguage(newSetting);
                }
        );
        textSizeBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldSetting, newSetting) -> {
                    studytimerapp.setTextSize((newSetting)); //think one of these is redundant need to check
                    //studytimerapp.textSizeFilter(newSetting);
                }
        );
        voiceControlBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldSetting, newSetting) ->{
                    studytimerapp.setVoiceControl(newSetting);
                }
        );
        colourBlindnessBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldSetting, newSetting) ->{
                    studytimerapp.setColourBlindness(newSetting);
                    studytimerapp.colourBlindnessFilter(newSetting); //one of these is probably redundant
                }
        );



        controls = new ChoiceBox[] {
                languageBox,
                textSizeBox,
                voiceControlBox,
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