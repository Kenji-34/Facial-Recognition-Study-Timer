package com.studytimer;

import com.studytimer.controller.*;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.input.KeyEvent;
import javafx.scene.text.Font;
import javafx.stage.Stage;

// Imports needed for keyboard controls

import java.security.Key;
import java.sql.Time;

/**
 * Main application entry point for the Study Timer application.
 *
 * <p>
 * This class is responsible for starting the JavaFX application,
 * manages scene transitions, and routing keyboard input to the active scene controller.
 * The main application does not implement logic directly, this behaviour is handled by
 * individual controllers.
 * </p>
 */

public class studytimerapp extends Application {
    //Default settings fix formatting maybe
    private static String language = "English";
    private static String textSize = "Medium";
    private static String voiceControl = "Off";
    private static String colourBlindness = "None";

    //private static int
    private static int elapsedSeconds = 0;
    private static boolean wasRunning = false;
    private static boolean wasSessionEnded = false;
    private static boolean manualOverride = false;

    // Text size bank - default size
    private static int statusLabelSize = 32;
    private static int startPauseButtonSize = 26;
    private static int timerLabelSize = 35;
    private static int endSessionButtonSize = 30;
    private static int settingsButtonSize = 30;

    //Colour bank for different settings
    private static Color redColour = Color.RED;
    private static Color greenColour = Color.GREEN;
    private static Color orangeColour = Color.ORANGE;

    //Get set settings
    public static String getLanguage() { return language; }
    public static String getTextSize() { return textSize; }
    public static String getVoiceControl() { return voiceControl; }
    public static String getColourBlindness() { return colourBlindness; }

    public static void setLanguage(String value) { language = value; }
    public static void setTextSize(String value) { textSize = value; }
    public static void setVoiceControl(String value) { voiceControl = value; }
    public static void setColourBlindness(String value) { colourBlindness = value; }

    //Timer
    public static int getElapsedSeconds() { return elapsedSeconds; }
    public static boolean getWasRunning() { return wasRunning; }
    public static boolean getSessionWasEnded() { return wasSessionEnded; }

    public static void setElapsedSeconds(int seconds) {
        if (seconds >= 0)
            elapsedSeconds = seconds;
    }
    public static void setWasRunning(boolean state) { wasRunning = state; }

    public static void setSessionWasEnded(boolean state) { wasSessionEnded = state; }

    public static boolean getManualOverride() { return manualOverride; }
    public static void setManualOverride(boolean state) { manualOverride = state; }

    public static double getStatusLabelSize() { return statusLabelSize; }
    public static double getStartPauseButtonSize() { return startPauseButtonSize; }
    public static double getTimerLabelSize() { return timerLabelSize; }
    public static double getEndSessionButtonSize() { return endSessionButtonSize; }
    public static double getSettingsButtonSize() { return settingsButtonSize; }

    // Updates the text size bank based on the current text size setting think of a better name
    /*public static void textSizeFilter(String setting) {
        switch (setting) {
            case "Small" -> {
                statusLabelSize = 12;
                startPauseButtonSize = 6;
                timerLabelSize = 15;
                endSessionButtonSize = 10;
                settingsButtonSize = 10;
            }
            case "Large" -> {
                statusLabelSize = 52;
                startPauseButtonSize = 46;
                timerLabelSize = 55;
                endSessionButtonSize = 50;
                settingsButtonSize = 50;
            }
            default -> {
                statusLabelSize = 32;
                startPauseButtonSize = 26;
                timerLabelSize = 35;
                endSessionButtonSize = 30;
                settingsButtonSize = 30;
            }
        }
    }
*/
    public static Color getRedColour() { return redColour; }
    public static Color getGreenColour() { return greenColour; }
    public static Color getOrangeColour() { return orangeColour; }

    public static void colourBlindnessFilter(String setting) {
        switch (setting) {
            case "Deuteranopia" -> {
                redColour = Color.RED;
                greenColour = Color.GREEN;
                orangeColour = Color.PURPLE;
            }
            case "Protanopia" -> {
                redColour = Color.RED;
                greenColour = Color.GREEN;
                orangeColour = Color.BLUE;
            }
            case "Tritanopia" -> {
                redColour = Color.RED;
                greenColour = Color.GREEN;
                orangeColour = Color.BLUE;
            }
            default -> {
                // "None" - reset to defaults
                redColour = Color.RED;
                greenColour = Color.GREEN;
                orangeColour = Color.ORANGE;
            }
        }
    }

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        switchScene("login-user.fxml");
        stage.setTitle("Study Timer");
        stage.show();
    }

    public static void switchScene(String fxml) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                studytimerapp.class.getResource("/com/studytimer/" + fxml)
        );

        Scene scene = new Scene(loader.load());

        Object controller = loader.getController();

        //Keybinds for Study timer
        if (controller instanceof TimerController KeyController) {
            System.out.println("Keyboard handler attached");
            scene.setOnKeyPressed((KeyEvent event) -> {
                switch (event.getCode()) {
                    case P -> KeyController.SettingsKey();
                    case SPACE -> KeyController.PausePlayKey();
                    case ESCAPE -> KeyController.EndKey();
                }
            });
        }

        //Keybinds for Settings
        else if (controller instanceof SettingsController settingsController) {
            System.out.println("Keyboard handler attached");
            scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                settingsController.handleArrowKey(event);
            });
        }

        else if (controller instanceof logincontroller LoginController){
            System.out.println("Keyboard handler attached");
            scene.setOnKeyPressed((KeyEvent event) -> {
                switch (event.getCode()) {
                    case ENTER-> {
                        try {
                            LoginController.loginBind();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
        }

        else if (controller instanceof createusercontroller createUserController){
            System.out.println("Keyboard handler attached");
            scene.setOnKeyPressed((KeyEvent event) -> {
                switch (event.getCode()) {
                    case ENTER -> {
                        createUserController.createUserBind();
                    }
                }
            });
        }

        else if (controller instanceof resetpasswordcontroller resetPasswordController){
            System.out.println("Keyboard handler attached");
            scene.setOnKeyPressed((KeyEvent event) -> {
                switch (event.getCode()) {
                    case ENTER -> {
                        resetPasswordController.resetPasswordBind();
                    }
                }
            });
        }

        primaryStage.setScene(scene);
        scene.getRoot().requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}