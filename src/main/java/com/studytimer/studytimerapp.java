package com.studytimer;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import com.studytimer.controller.controller;

public class studytimerapp extends Application {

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

        // Get the controller for THIS scene
        Object controller = loader.getController();

        // Optional: only attach key handling for specific scenes
        if (controller instanceof controller timercontroller) {
            System.out.println("Keyboard handler attached");
            scene.setOnKeyPressed((KeyEvent event) -> {
                switch (event.getCode()) {
                    case W -> timercontroller.moveUp();
                    case S -> timercontroller.moveDown();
                    case A -> timercontroller.moveLeft();
                    case D -> timercontroller.moveRight();
                }
            });
        }

        primaryStage.setScene(scene);
        scene.getRoot().requestFocus(); // IMPORTANT for key events
    }

    public static void main(String[] args) {
        launch(args);
    }
}