package com.studytimer;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import com.studytimer.controller.TimerController;

import java.security.Key;
import java.sql.Time;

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


        Object controller = loader.getController();


        if (controller instanceof TimerController KeyController) {
            System.out.println("Keyboard handler attached");
            scene.setOnKeyPressed((KeyEvent event) -> {
                switch (event.getCode()) {
                    case P -> KeyController.SettingsKey();
                    case SPACE -> {
                        if(KeyController.isRunning()){
                            KeyController.PauseKey();
                        }
                        else {
                            KeyController.StartKey();
                        }
                    }
                    case ESCAPE -> KeyController.EndKey();
                    //case SPACE -> KeyController.StartKey();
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