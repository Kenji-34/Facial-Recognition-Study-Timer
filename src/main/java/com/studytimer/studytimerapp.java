package com.studytimer;

import com.studytimer.controller.*;
import com.studytimer.user.User;
import com.studytimer.user.UserDAO;
import com.studytimer.user.UserSettingsDAO;
import com.studytimer.speech.TextToSpeechGui;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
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
    private static AppState currentUser;

    private static User loggedInUser;

    public static AppState getCurrentUser() {
        return currentUser;
    }

    public static void login(String username) {
        currentUser = new AppState(username);
    }

    public static void setLoggedInUser(User user) {
        loggedInUser = user;
    }

    public static User getLoggedInUser() {
        return loggedInUser;
    }
    public static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        // Initialize database
        UserDAO userDAO = new UserDAO();
        userDAO.createTable();

        UserSettingsDAO userSettingsDAO = new UserSettingsDAO();
        userSettingsDAO.createTable();

        switchScene("login-user.fxml");
        stage.setTitle("Study Timer");
        stage.show();
    }

    // Testing TTS Page use esc key on timer page to access
    public static void switchToTTS() throws Exception {
        TextToSpeechGui ttsGui = new TextToSpeechGui();
        Scene scene = ttsGui.createScene();
        scene.getStylesheets().add(
                studytimerapp.class.getResource("/com/studytimer/speak.png").toExternalForm()
        );
        scene.getStylesheets().add(
                studytimerapp.class.getResource("/com/studytimer/style.css").toExternalForm()
        );
        primaryStage.setScene(scene);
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
                            //LoginController.loginBind();
                            studytimerapp.switchToTTS();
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