package com.studytimer.speech;

import com.studytimer.speech.TextToSpeechController;
import com.studytimer.studytimerapp;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;

import java.util.Objects;

public class TextToSpeechGui {
    private static final int APP_WIDTH = 375;
    private static final int APP_HEIGHT = 475;

    private TextArea textArea;

    // build gui for TTS
    public Scene createScene() {
        VBox box = new VBox();
        box.getStyleClass().add("body");

    // Label
        Label textToSpeechLabel = new Label("Text-To-Speech");
        textToSpeechLabel.getStyleClass().add("text-to-speech-label");
        textToSpeechLabel.setMaxWidth(Double.MAX_VALUE);
        textToSpeechLabel.setAlignment(Pos.CENTER);
        box.getChildren().add(textToSpeechLabel);

    //TextBox
        textArea = new TextArea();
        textArea.setWrapText(true);
        textArea.getStyleClass().add("text-area");

        StackPane textAreaPane = new StackPane();

        // add "margin" around left and right of text area
        textAreaPane.setPadding(new Insets(0, 15, 0, 15));
        textAreaPane.getChildren().add(textArea);

        box.getChildren().add(textAreaPane);

        Button speakButton = createImageButton();
        speakButton.setOnAction(event -> {
            String msg = textArea.getText();
            String voice = studytimerapp.getCurrentUser().getVoice();
            String rate = studytimerapp.getCurrentUser().getRate();
            String volume = studytimerapp.getCurrentUser().getVolume();

            TextToSpeechController.speak(msg, voice, rate, volume);
        });

        StackPane speakButtonPane = new StackPane();
        speakButtonPane.setPadding(new Insets(40, 20, 0, 20));
        speakButtonPane.getChildren().add(speakButton);

        box.getChildren().add(speakButtonPane);


        return new Scene(box, APP_WIDTH, APP_HEIGHT);
    }

    private Button createImageButton() {
        Button button = new Button("Speak");
        button.getStyleClass().add("speak-btn");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER);

        // adds the speak.png to the button
        ImageView imageView = new ImageView(
                new Image(
                        Objects.requireNonNull(getClass().getResourceAsStream("/com/studytimer/speak.png"))
                )
        );
        imageView.setFitHeight(50);
        imageView.setFitWidth(50);
        button.setGraphic(imageView);
        return button;
    }
}