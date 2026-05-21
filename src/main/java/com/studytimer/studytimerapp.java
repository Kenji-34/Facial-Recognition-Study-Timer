// SAFE COPY; REMOVE IF IT BECOMES USES
package com.studytimer;

import com.studytimer.controller.*;
import com.studytimer.session.StudySessionDAO;
import com.studytimer.user.UserDAO;
import com.studytimer.user.UserSettingsDAO;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import com.studytimer.speech.TextToSpeechGui;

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

    public static AppState getCurrentUser() { return currentUser; }

    public static void login(String username) {
        currentUser = new AppState(username);
    }

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;

        UserDAO userDAO = new UserDAO();
        userDAO.createTable();

        UserSettingsDAO userSettingsDAO = new UserSettingsDAO();
        userSettingsDAO.createTable();

        StudySessionDAO studySessionDAO = new StudySessionDAO();
        studySessionDAO.createTable();

        primaryStage.setMaximized(true);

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

        Parent root = loader.load();
        Object controller = loader.getController();

        Scene scene = primaryStage.getScene();
        if (scene == null) {
            scene = new Scene(root);
            primaryStage.setScene(scene);
        } else {
            scene.setRoot(root);
        }

        if (root instanceof javafx.scene.layout.Region region) {
            region.prefWidthProperty().bind(scene.widthProperty());
            region.prefHeightProperty().bind(scene.heightProperty());
        }

        // Auto scale all scenes
        final Parent finalRoot = root;
        final Scene finalScene = scene;
        Platform.runLater(() -> {
            double scaleX = finalScene.getWidth() / 1920.0;
            double scaleY = finalScene.getHeight() / 1080.0;
            double scale = Math.min(scaleX, scaleY);
            finalRoot.setScaleX(scale);
            finalRoot.setScaleY(scale);

            finalScene.widthProperty().addListener((obs, oldVal, newVal) -> {
                double sx = newVal.doubleValue() / 1920.0;
                double sy = finalScene.getHeight() / 1080.0;
                finalRoot.setScaleX(Math.min(sx, sy));
                finalRoot.setScaleY(Math.min(sx, sy));
            });

            finalScene.heightProperty().addListener((obs, oldVal, newVal) -> {
                double sx = finalScene.getWidth() / 1920.0;
                double sy = newVal.doubleValue() / 1080.0;
                finalRoot.setScaleX(Math.min(sx, sy));
                finalRoot.setScaleY(Math.min(sx, sy));
            });
        });

        scene.setOnKeyPressed(null);

        if (controller instanceof TimerController keyController) {
            scene.setOnKeyPressed((KeyEvent event) -> {
                switch (event.getCode()) {
                    case P -> keyController.SettingsKey();
                    case SPACE -> keyController.PausePlayKey();
                    case ESCAPE -> keyController.EndKey();
                }
            });
        } else if (controller instanceof SettingsController settingsController) {
            scene.addEventFilter(KeyEvent.KEY_PRESSED, settingsController::handleArrowKey);
        } else if (controller instanceof logincontroller loginController) {
            scene.setOnKeyPressed((KeyEvent event) -> {
                if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                    try {
                        loginController.loginBind();
                        //studytimerapp.switchToTTS(); //uncomment this and comment login bind to test tts
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        } else if (controller instanceof createusercontroller createUserController) {
            scene.setOnKeyPressed((KeyEvent event) -> {
                if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                    createUserController.createUserBind();
                }
            });
        } else if (controller instanceof resetpasswordcontroller resetPasswordController) {
            scene.setOnKeyPressed((KeyEvent event) -> {
                if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                    resetPasswordController.resetPasswordBind();
                }
            });
        }

        scene.setFill(javafx.scene.paint.Color.web("#0A0E1F"));
        scene.getRoot().requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}