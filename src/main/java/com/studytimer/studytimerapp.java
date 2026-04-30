package com.studytimer;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class studytimerapp extends Application {

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        new com.studytimer.user.UserDAO().createTable();
        switchScene("login-user.fxml");
        stage.setTitle("Study Timer");
        stage.show();
    }

    public static void switchScene(String fxml) throws Exception {
        java.io.File file = new java.io.File("src/main/resources/com/studytimer/" + fxml);
        FXMLLoader loader = new FXMLLoader(file.toURI().toURL());
        primaryStage.setScene(new Scene(loader.load()));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
