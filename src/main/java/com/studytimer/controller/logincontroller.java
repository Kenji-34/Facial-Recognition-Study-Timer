package com.studytimer.controller;

import com.studytimer.studytimerapp;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import com.studytimer.user.User;
import com.studytimer.user.UserDAO;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class logincontroller {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;
    private boolean loginAccepted = false;

    private UserDAO userDAO = new UserDAO();

    @FXML
    private void handleLogin() throws Exception {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            loginAccepted = false;
            messageLabel.setText("Please enter username and password.");
            return;
        }

        User user = userDAO.getByName(username);

        if (user != null && user.getPassword().equals(password)) {
            loginAccepted = true;

            studytimerapp.setLoggedInUser(user);
            studytimerapp.login(username);

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/studytimer/timer.fxml")
            );

            Parent root = loader.load();

            TimerController timerController = loader.getController();

            timerController.setCurrentUser(user);

            Stage stage = (Stage) usernameField.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } else {
            loginAccepted = false;
            messageLabel.setText("Invalid username or password.");
        }
    }

    @FXML
    private void handleCreate() throws Exception {
        studytimerapp.switchScene("create-user.fxml");
    }

    @FXML
    private void handleReset() throws Exception {
        studytimerapp.switchScene("reset-password.fxml");
    }

    public void loginBind() throws Exception {
        handleLogin();
    }
}