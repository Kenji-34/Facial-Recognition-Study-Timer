package com.studytimer.controller;

import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;

public class SessionHistoryController {

    @FXML private StackPane rootPane;

    @FXML private Label totalSessionsLabel;
    @FXML private Label totalTimeLabel;
    @FXML private Label avgEfficiencyLabel;
    @FXML private Label totalInterruptionsLabel;

    @FXML private TableView<Object> sessionsTable;
    @FXML private TableColumn<Object, String> idColumn;
    @FXML private TableColumn<Object, String> durationColumn;
    @FXML private TableColumn<Object, String> timestampColumn;

    @FXML private Button backButton;
    @FXML private Button refreshButton;
    @FXML private Button clearButton;
    @FXML private Button returnToTimerButton;

    @FXML
    public void initialize() {
        totalSessionsLabel.setText("0");
        totalTimeLabel.setText("00:00:00");
        avgEfficiencyLabel.setText("0%");
        totalInterruptionsLabel.setText("0");

        Label placeholder = new Label("No sessions yet. finish a session to see it here.");
        placeholder.setStyle("-fx-text-fill: #9CA3AF; -fx-font-size: 22px; -fx-font-weight: bold;");
        sessionsTable.setPlaceholder(placeholder);
    }

    @FXML
    private void onBack() {
        try {
            studytimerapp.switchScene("timer.fxml");
        } catch (Exception e) {
            System.err.println("Failed to switch back to timer scene: " + e.getMessage());
        }
    }

    @FXML
    private void onRefresh() {
        System.out.println("Refresh pressed. will reload session list from DB once wired up.");
    }

    @FXML
    private void onClearHistory() {
        System.out.println("Clear history pressed. will clear sessions from DB once wired up.");
    }
}