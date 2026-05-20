package com.studytimer;

import com.studytimer.controller.*;
import com.studytimer.user.UserDAO;
import com.studytimer.user.UserSettingsDAO;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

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

        // Initialize database
        UserDAO userDAO = new UserDAO();
        userDAO.createTable();

        UserSettingsDAO userSettingsDAO = new UserSettingsDAO();
        userSettingsDAO.createTable();

        // Start maximized so every screen fills the window consistently
        primaryStage.setMaximized(true);

        switchScene("login-user.fxml");
        stage.setTitle("Study Timer");
        stage.show();
    }

    public static void switchScene(String fxml) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                studytimerapp.class.getResource("/com/studytimer/" + fxml)
        );

        Parent root = loader.load();
        Object controller = loader.getController();

        // ---------------------------------------------------------------
        // Reuse the existing Scene — only swap the root.
        // This keeps the window size/maximized state stable across every
        // scene switch, preventing any cutoff or size reset.
        // ---------------------------------------------------------------
        Scene scene = primaryStage.getScene();
        if (scene == null) {
            // First load only — create the scene once
            scene = new Scene(root);
            primaryStage.setScene(scene);
        } else {
            // All subsequent switches — just replace the root
            scene.setRoot(root);
        }

        // Bind root size to scene so it always fills the window exactly
        root.prefWidth(scene.getWidth());
        root.prefHeight(scene.getHeight());
        if (root instanceof javafx.scene.layout.Region region) {
            region.prefWidthProperty().bind(scene.widthProperty());
            region.prefHeightProperty().bind(scene.heightProperty());
        }

        // Keybinds for Study Timer
        scene.setOnKeyPressed(null); // clear previous handler before assigning new one

        if (controller instanceof TimerController keyController) {
            System.out.println("Keyboard handler attached: Timer");
            scene.setOnKeyPressed((KeyEvent event) -> {
                switch (event.getCode()) {
                    case P -> keyController.SettingsKey();
                    case SPACE -> keyController.PausePlayKey();
                    case ESCAPE -> keyController.EndKey();
                }
            });
        }

        else if (controller instanceof SettingsController settingsController) {
            System.out.println("Keyboard handler attached: Settings");
            scene.addEventFilter(KeyEvent.KEY_PRESSED, settingsController::handleArrowKey);
        }

        else if (controller instanceof logincontroller loginController) {
            System.out.println("Keyboard handler attached: Login");
            scene.setOnKeyPressed((KeyEvent event) -> {
                if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                    try {
                        loginController.loginBind();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
        }

        else if (controller instanceof createusercontroller createUserController) {
            System.out.println("Keyboard handler attached: Create User");
            scene.setOnKeyPressed((KeyEvent event) -> {
                if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                    createUserController.createUserBind();
                }
            });
        }

        else if (controller instanceof resetpasswordcontroller resetPasswordController) {
            System.out.println("Keyboard handler attached: Reset Password");
            scene.setOnKeyPressed((KeyEvent event) -> {
                if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                    resetPasswordController.resetPasswordBind();
                }
            });
        }

        scene.getRoot().requestFocus();
    }

    public static void main(String[] args) {
        launch(args);
    }
}