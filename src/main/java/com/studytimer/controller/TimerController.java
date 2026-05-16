package com.studytimer.controller;

import com.studytimer.studytimerapp;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.text.Font;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.OpenCVFrameGrabber;
import org.bytedeco.javacv.OpenCVFrameConverter;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.global.opencv_imgproc;

/**
 * TimerController handles the study timer screen.
 * It connects to the webcam, runs face detection using OpenCV's
 * Haar Cascade Classifier (a trained AI model), and automatically
 * starts/pauses the timer based on whether a face is detected.
 * Also supports manual keybind control via PausePlayKey, SettingsKey, EndKey.
 */
public class TimerController {

    // UI elements linked to timer.fxml via @FXML
    @FXML private Label timerLabel;
    @FXML private Label statusLabel;
    @FXML private ImageView cameraView;
    @FXML private Button manualToggleButton;
    @FXML private Button endSessionButton;
    @FXML private Button settingsButton;
    @FXML private Button hoursUpButton;
    @FXML private Button hoursDownButton;
    @FXML private Button minutesUpButton;
    @FXML private Button minutesDownButton;

    // Countdown state
    private int countdownHours = 0;
    private int countdownMinutes = 0;
    private boolean countdownMode = false;

    // The JavaFX timeline that ticks every second to update the timer
    private Timeline sessionTimer;

    // Tracks total seconds elapsed in the current session
    private int elapsedSeconds = 0;

    // Whether the timer is currently counting up
    private boolean isRunning = false;

    // True when manually paused via button or keybind
    private boolean manualOverride = false;

    // True when the user ends the session
    private boolean sessionEnded = false;

    // True once user has explicitly started — prevents face detection auto-starting on login
    private boolean sessionStarted = false;

    // JavaCV webcam grabber
    private OpenCVFrameGrabber grabber;

    // Background thread for face detection
    private Thread detectionThread;

    // Counts consecutive frames where no face was detected
    private int noDetectionFrameCount = 0;

    // Grace period before pausing — 90 frames ≈ 3 seconds at 30fps
    private static final int GRACE_FRAMES = 90;

    /**
     * Called automatically by JavaFX when the timer screen loads.
     */
    @FXML
    public void initialize() {
        // Restore saved elapsed time
        elapsedSeconds = studytimerapp.getCurrentUser().getElapsedSeconds();
        updateTimerLabel();

        // Create a timer that fires every 1 second
        sessionTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (countdownMode) {
                elapsedSeconds--;
                if (elapsedSeconds <= 0) {
                    elapsedSeconds = 0;
                    isRunning = false;
                    sessionEnded = true;
                    sessionStarted = false;
                    countdownMode = false;
                    sessionTimer.stop();
                    statusLabel.setText("Time's Up! Take a break!");
                    statusLabel.setTextFill(Color.RED);
                }
            } else {
                elapsedSeconds++;
            }
            updateTimerLabel();
        }));
        sessionTimer.setCycleCount(Timeline.INDEFINITE);

        // Restore session ended state
        if (studytimerapp.getCurrentUser().getSessionWasEnded()) {
            sessionEnded = true;
            statusLabel.setText("Session Ended");
            statusLabel.setTextFill(studytimerapp.getCurrentUser().getRedColour());
        }

        startCamera();

        if (isRunning && !sessionEnded) {
            sessionTimer.play();
            statusLabel.setText("Session Running");
            statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
        } else if (manualOverride && !sessionEnded) {
            statusLabel.setText("Session Paused");
            statusLabel.setTextFill(studytimerapp.getCurrentUser().getOrangeColour());
        }

        applyTextSizes();
    }

    /**
     * Starts the webcam and launches the face detection background thread.
     */
    private void startCamera() {
        // Try camera indexes 0, 1, 2 until one works
        for (int i = 0; i <= 2; i++) {
            try {
                grabber = new OpenCVFrameGrabber(i);
                grabber.start();
                System.out.println("Camera started on index: " + i);
                break;
            } catch (Exception e) {
                System.out.println("Camera index " + i + " failed: " + e.getMessage());
                grabber = null;
            }
        }

        if (grabber == null) {
            System.out.println("No camera found on any index!");
            return;
        }

        OpenCVFrameConverter.ToMat converter = new OpenCVFrameConverter.ToMat();

        org.bytedeco.opencv.opencv_objdetect.CascadeClassifier faceDetector =
                new org.bytedeco.opencv.opencv_objdetect.CascadeClassifier();

        try {
            java.io.InputStream is = getClass().getResourceAsStream("/haarcascade_frontalface_default.xml");
            java.io.File temp = java.io.File.createTempFile("haarcascade", ".xml");
            temp.deleteOnExit();
            java.nio.file.Files.copy(is, temp.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            faceDetector.load(temp.getAbsolutePath());
        } catch (Exception e) {
            System.out.println("Failed to load face detector: " + e.getMessage());
            return;
        }

        detectionThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    Frame frame = grabber.grab();
                    if (frame == null) continue;

                    Mat mat = converter.convert(frame);
                    if (mat == null || mat.empty()) continue;

                    Mat bgraMat = new Mat();
                    opencv_imgproc.cvtColor(mat, bgraMat, opencv_imgproc.COLOR_BGR2BGRA);

                    int width = bgraMat.cols();
                    int height = bgraMat.rows();
                    int channels = bgraMat.channels();
                    byte[] data = new byte[width * height * channels];
                    bgraMat.data().get(data);

                    WritableImage writableImage = new WritableImage(width, height);
                    writableImage.getPixelWriter().setPixels(
                            0, 0, width, height,
                            PixelFormat.getByteBgraInstance(),
                            data, 0, width * channels
                    );

                    final WritableImage finalImage = writableImage;

                    org.bytedeco.opencv.opencv_core.RectVector faces =
                            new org.bytedeco.opencv.opencv_core.RectVector();
                    faceDetector.detectMultiScale(mat, faces);

                    boolean humanDetected = faces.size() > 0;

                    Platform.runLater(() -> {
                        cameraView.setImage(finalImage);
                        handleDetection(humanDetected);
                    });

                    Thread.sleep(33);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.out.println("Detection error: " + e.getMessage());
                }
            }
        });

        detectionThread.setDaemon(true);
        detectionThread.start();
    }

    /**
     * Stops the camera and detection thread cleanly.
     */
    private void stopCamera() {
        if (detectionThread != null) detectionThread.interrupt();
        try {
            if (grabber != null) grabber.stop();
        } catch (Exception e) {
            System.out.println("Error stopping camera: " + e.getMessage());
        }
    }

    /**
     * Called every frame with the result of face detection.
     * Does not auto-start until the user has explicitly pressed Start or Set.
     */
    private void handleDetection(boolean humanInFrame) {
        if (sessionEnded) return;
        if (manualOverride) return;
        if (!sessionStarted) return;

        if (humanInFrame) {
            noDetectionFrameCount = 0;
            if (!isRunning) {
                sessionTimer.play();
                isRunning = true;
                statusLabel.setText("Session Running");
                statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
            }
        } else {
            noDetectionFrameCount++;
            if (noDetectionFrameCount >= GRACE_FRAMES && isRunning) {
                sessionTimer.pause();
                isRunning = false;
                statusLabel.setText("Session Paused");
                statusLabel.setTextFill(studytimerapp.getCurrentUser().getOrangeColour());
            }
        }
    }

    /**
     * Called when the Start/Pause button is clicked.
     */
    @FXML
    public void onManualToggle() {
        if (isRunning) {
            if (sessionTimer != null) sessionTimer.pause();
            isRunning = false;
            manualOverride = true;
            sessionEnded = false;
            if (statusLabel != null) statusLabel.setText("Session Paused");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getOrangeColour());
        } else {
            if (sessionTimer != null) sessionTimer.play();
            isRunning = true;
            manualOverride = false;
            sessionEnded = false;
            sessionStarted = true;
            if (statusLabel != null) statusLabel.setText("Session Running");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
        }
    }

    /**
     * Called when the End Session button is clicked.
     */
    @FXML
    public void onEndSession() {
        sessionEnded = true;
        manualOverride = false;
        isRunning = false;
        countdownMode = false;
        sessionStarted = false;
        countdownHours = 0;
        countdownMinutes = 0;   

        if (sessionTimer != null) sessionTimer.stop();
        elapsedSeconds = 0;
        if (studytimerapp.getCurrentUser() != null) {
            studytimerapp.getCurrentUser().setElapsedSeconds(0);
            studytimerapp.getCurrentUser().setWasRunning(false);
            studytimerapp.getCurrentUser().setSessionWasEnded(true);
            studytimerapp.getCurrentUser().setManualOverride(false);
        }
        if (timerLabel != null) updateTimerLabel();
        if (statusLabel != null) statusLabel.setText("Session Ended");
        if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getRedColour());
    }

    /**
     * Called when the Settings button is clicked.
     */
    @FXML
    public void onSettings() {
        try {
            studytimerapp.getCurrentUser().setWasRunning(isRunning);
            studytimerapp.getCurrentUser().setElapsedSeconds(elapsedSeconds);
            studytimerapp.getCurrentUser().setSessionWasEnded(sessionEnded);
            studytimerapp.getCurrentUser().setManualOverride(manualOverride);
            if (sessionTimer != null) sessionTimer.pause();
            stopCamera();
            studytimerapp.switchScene("settings.fxml");
        } catch (Exception e) {
            System.out.println("Could not open settings: " + e.getMessage());
        }
    }

    /**
     * Countdown button handlers — update timerLabel directly on each press.
     */
    @FXML
    public void onHoursUp() {
        countdownHours = Math.min(23, countdownHours + 1);
        onSetTimer();
    }

    @FXML
    public void onHoursDown() {
        if (countdownHours > 0) {
            countdownHours--;
        } else if (countdownMinutes > 0) {
            countdownMinutes = 0;
        }
        onSetTimer();
    }

    @FXML
    public void onMinutesUp() {
        countdownMinutes++;
        if (countdownMinutes >= 60) {
            countdownMinutes = 0;
            countdownHours = Math.min(23, countdownHours + 1);
        }
        onSetTimer();
    }

    @FXML
    public void onMinutesDown() {
        countdownMinutes--;
        if (countdownMinutes < 0) {
            if (countdownHours > 0) {
                    countdownMinutes = 59;
                    countdownHours --;
            } else {
                countdownMinutes = 0;
            }
        }
        onSetTimer();
    }

    /**
     * Sets the countdown timer and updates the main timerLabel directly.
     */
    public void onSetTimer() {
        int totalSeconds = (countdownHours * 3600) + (countdownMinutes * 60);
        if (totalSeconds > 0) {
            countdownMode = true;
            elapsedSeconds = totalSeconds;
            sessionEnded = false;
            manualOverride = false;
            sessionStarted = false;
            updateTimerLabel();
            statusLabel.setText("Countdown Set: " + String.format("%02d:%02d", countdownHours, countdownMinutes));
            statusLabel.setTextFill(Color.YELLOW);
        } else {
            countdownMode = false;
            elapsedSeconds = 0;
            updateTimerLabel();
        }
    }

    /**
     * Updates text sizes from user settings.
     */
    private void applyTextSizes() {
        statusLabel.setFont(Font.font("Arial Bold", studytimerapp.getCurrentUser().getStatusLabelSize()));
        timerLabel.setStyle("-fx-font-size: " + studytimerapp.getCurrentUser().getTimerLabelSize() + "px; -fx-font-weight: bold;");
        manualToggleButton.setFont(Font.font("System Bold", studytimerapp.getCurrentUser().getStartPauseButtonSize()));
        endSessionButton.setStyle("-fx-text-fill: red; -fx-font-weight: bold; -fx-font-size: " + studytimerapp.getCurrentUser().getEndSessionButtonSize() + "px;");
        settingsButton.setStyle("-fx-font-weight: bold; -fx-font-size: " + studytimerapp.getCurrentUser().getSettingsButtonSize() + "px;");
    }

    /**
     * Updates the timer label to show elapsed time in HH:MM:SS format.
     */
    private void updateTimerLabel() {
        int h = elapsedSeconds / 3600;
        int m = (elapsedSeconds % 3600) / 60;
        int s = elapsedSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d:%02d", h, m, s));
    }

    public boolean isRunning() {
        return isRunning;
    }

    public void PausePlayKey() {
        manualOverride = true;
        if (isRunning) {
            if (sessionTimer != null) sessionTimer.pause();
            isRunning = false;
            if (statusLabel != null) statusLabel.setText("Session Paused");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getOrangeColour());
        } else {
            if (sessionTimer != null) sessionTimer.play();
            isRunning = true;
            manualOverride = false;
            sessionEnded = false;
            sessionStarted = true;
            if (statusLabel != null) statusLabel.setText("Session Running");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
        }
    }

    public void SettingsKey() {
        System.out.println("Settings Selected");
        onSettings();
    }

    public void EndKey() {
        System.out.println("Session Ended");
        onEndSession();
    }
}