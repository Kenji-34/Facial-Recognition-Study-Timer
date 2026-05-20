package com.studytimer.controller;

import com.studytimer.studytimerapp;
import com.studytimer.session.StudySession;
import com.studytimer.session.StudySessionDAO;
import com.studytimer.user.User;
import com.studytimer.user.UserDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;

import java.util.List;
import java.util.Optional;

public class SessionHistoryController {

    @FXML private StackPane rootPane;

    @FXML private Label totalSessionsLabel;
    @FXML private Label totalTimeLabel;
    @FXML private Label avgEfficiencyLabel;
    @FXML private Label totalInterruptionsLabel;

    @FXML private TableView<StudySession> sessionsTable;
    @FXML private TableColumn<StudySession, String> idColumn;
    @FXML private TableColumn<StudySession, String> durationColumn;
    @FXML private TableColumn<StudySession, String> timestampColumn;

    @FXML private Button backButton;
    @FXML private Button refreshButton;
    @FXML private Button clearButton;
    @FXML private Button returnToTimerButton;

    private final StudySessionDAO sessionDAO = new StudySessionDAO();
    private final UserDAO userDAO = new UserDAO();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(cell -> {
            int rowIndex = sessionsTable.getItems().indexOf(cell.getValue());
            return new SimpleStringProperty(String.valueOf(rowIndex + 1));
        });

        durationColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(formatDuration(cell.getValue().getDuration())));

        timestampColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTimestamp()));

        Label placeholder = new Label("No sessions yet \u2014 finish a session to see it here.");
        placeholder.setStyle("-fx-text-fill: #9CA3AF; -fx-font-size: 22px; -fx-font-weight: bold;");
        sessionsTable.setPlaceholder(placeholder);

        loadSessions();
    }

    private void loadSessions() {
        if (studytimerapp.getCurrentUser() == null) {
            sessionsTable.setItems(FXCollections.observableArrayList());
            updateSummary(List.of());
            return;
        }

        String username = studytimerapp.getCurrentUser().getUsername();
        User user = userDAO.getByName(username);
        if (user == null) {
            sessionsTable.setItems(FXCollections.observableArrayList());
            updateSummary(List.of());
            return;
        }

        List<StudySession> sessions = sessionDAO.getByUserId(user.getId());
        ObservableList<StudySession> observable = FXCollections.observableArrayList(sessions);
        sessionsTable.setItems(observable);
        sessionsTable.refresh();
        updateSummary(sessions);
    }

    private void updateSummary(List<StudySession> sessions) {
        int totalSessions = sessions.size();
        long totalSeconds = 0;
        int totalInterruptions = 0;
        double sumEfficiency = 0;

        for (StudySession s : sessions) {
            totalSeconds += s.getDuration();
            totalInterruptions += s.getInterruptions();
            sumEfficiency += s.getEfficiency();
        }

        double avgEfficiency = totalSessions > 0 ? sumEfficiency / totalSessions : 0;

        totalSessionsLabel.setText(String.valueOf(totalSessions));
        totalTimeLabel.setText(formatDuration((int) totalSeconds));
        avgEfficiencyLabel.setText(String.format("%.0f%%", avgEfficiency));
        totalInterruptionsLabel.setText(String.valueOf(totalInterruptions));
    }

    private String formatDuration(int totalSeconds) {
        int h = totalSeconds / 3600;
        int m = (totalSeconds % 3600) / 60;
        int s = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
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
        loadSessions();
    }

    @FXML
    private void onClearHistory() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Clear History");
        confirm.setHeaderText("Delete all session history?");
        confirm.setContentText("This action cannot be undone.");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (studytimerapp.getCurrentUser() == null) return;
            String username = studytimerapp.getCurrentUser().getUsername();
            User user = userDAO.getByName(username);
            if (user != null) {
                sessionDAO.deleteAllForUser(user.getId());
                loadSessions();
            }
        }
    }
}