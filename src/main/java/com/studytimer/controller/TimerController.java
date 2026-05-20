package com.studytimer.controller;

import com.studytimer.session.StudySessionDAO;
import com.studytimer.session.StudySession;
import com.studytimer.studytimerapp;
import com.studytimer.user.User;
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
    @FXML private Label timerLabel;          // Shows the elapsed time (HH:MM:SS)
    @FXML private Label statusLabel;         // Shows "Session Running", "Session Paused" etc.
    @FXML private ImageView cameraView;      // Displays the live webcam feed
    @FXML private Button manualToggleButton; //Button to start/pause time and session
    @FXML private Button endSessionButton;   //Ends current session
    @FXML private Button settingsButton;     //Navigates to settings scene

    // The JavaFX timeline that ticks every second to update the timer
    private Timeline sessionTimer;

    // Tracks total seconds elapsed in the current session
    private int elapsedSeconds = 0;

    // Whether the timer is currently counting up
    private boolean isRunning = false;

    // True when manually paused via button or keybind
    // Prevents face detection from auto-resuming until a face is detected again
    private boolean manualOverride = false;

    // True when the user ends the session - prevents face detection from auto-starting
    private boolean sessionEnded = false;

    // JavaCV webcam grabber - captures frames from the default camera (index 0)
    private OpenCVFrameGrabber grabber;

    // Background thread that continuously grabs frames and runs face detection
    private Thread detectionThread;

    // Counts consecutive frames where no face was detected
    // Used to avoid pausing the timer if someone briefly looks away
    private int noDetectionFrameCount = 0;

    // Number of consecutive no-face frames before the timer pauses
    // 90 frames ≈ 3 seconds at 30fps - gives a grace period before pausing
    private static final int GRACE_FRAMES = 90;

    /**
     * Called automatically by JavaFX when the timer screen loads.
     * Sets up the session timer and starts the webcam.
     */
    @FXML
    public void initialize() {
        //Restores saved elapsed time
        elapsedSeconds = studytimerapp.getCurrentUser().getElapsedSeconds();
        updateTimerLabel();

        // Create a timer that fires every 1 second
        sessionTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            elapsedSeconds++;
            updateTimerLabel(); // Update the display each second
        }));
        sessionTimer.setCycleCount(Timeline.INDEFINITE); // Run forever until stopped

        // Restore session ended state before starting camera if session was ended
        if (studytimerapp.getCurrentUser().getSessionWasEnded()) {
            sessionEnded = true;
            statusLabel.setText("Session Ended");
            statusLabel.setTextFill(studytimerapp.getCurrentUser().getRedColour());
        }

        startCamera(); // Begin webcam capture and face detection

        if (isRunning && !sessionEnded) {
            sessionTimer.play();
            statusLabel.setText("Session Running");
            statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
        } else if (manualOverride && !sessionEnded) {
            statusLabel.setText("Session Paused");
            statusLabel.setTextFill(studytimerapp.getCurrentUser().getOrangeColour());
        }

        // Apply text sizes
        applyTextSizes();
    }

    /**
     * Starts the webcam and launches the face detection background thread.
     * Uses OpenCV's Haar Cascade Classifier to detect faces in each frame.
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

        // Converter to turn webcam frames into OpenCV Mat objects for processing
        OpenCVFrameConverter.ToMat converter = new OpenCVFrameConverter.ToMat();

        // Load the Haar Cascade face detector - this is the AI model
        // It was pre-trained on thousands of face images to recognise facial patterns
        org.bytedeco.opencv.opencv_objdetect.CascadeClassifier faceDetector =
                new org.bytedeco.opencv.opencv_objdetect.CascadeClassifier();

        try {
            // The classifier XML file is stored in resources and extracted to a temp file
            // because OpenCV needs a file path, not a Java resource stream
            java.io.InputStream is = getClass().getResourceAsStream("/haarcascade_frontalface_default.xml");
            java.io.File temp = java.io.File.createTempFile("haarcascade", ".xml");
            temp.deleteOnExit(); // Clean up temp file when app closes
            java.nio.file.Files.copy(is, temp.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            faceDetector.load(temp.getAbsolutePath());
        } catch (Exception e) {
            System.out.println("Failed to load face detector: " + e.getMessage());
            return;
        }

        // Run detection in a background thread so the UI doesn't freeze
        detectionThread = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    // Grab the next frame from the webcam
                    Frame frame = grabber.grab();
                    if (frame == null) continue;

                    // Convert the frame to an OpenCV Mat for processing
                    Mat mat = converter.convert(frame);
                    if (mat == null || mat.empty()) continue;

                    // Convert BGR (OpenCV format) to BGRA (JavaFX format) for display
                    Mat bgraMat = new Mat();
                    opencv_imgproc.cvtColor(mat, bgraMat, opencv_imgproc.COLOR_BGR2BGRA);

                    // Extract pixel data from the Mat into a byte array
                    int width = bgraMat.cols();
                    int height = bgraMat.rows();
                    int channels = bgraMat.channels(); // 4 channels: B, G, R, A
                    byte[] data = new byte[width * height * channels];
                    bgraMat.data().get(data);

                    // Create a JavaFX WritableImage from the pixel data for display
                    WritableImage writableImage = new WritableImage(width, height);
                    writableImage.getPixelWriter().setPixels(
                            0, 0, width, height,
                            PixelFormat.getByteBgraInstance(),
                            data, 0, width * channels
                    );

                    final WritableImage finalImage = writableImage;

                    // Run the Haar Cascade face detector on the current frame
                    // detectMultiScale scans the image at multiple scales to find faces
                    org.bytedeco.opencv.opencv_core.RectVector faces =
                            new org.bytedeco.opencv.opencv_core.RectVector();
                    faceDetector.detectMultiScale(mat, faces);

                    // If any faces were found, a human is present
                    boolean humanDetected = faces.size() > 0;

                    // Update the UI on the JavaFX thread (required for thread safety)
                    Platform.runLater(() -> {
                        cameraView.setImage(finalImage);   // Show live camera feed
                        handleDetection(humanDetected);     // Start/pause timer based on detection
                    });

                    // Limit to ~30fps to prevent flooding the JavaFX thread
                    Thread.sleep(33);

                } catch (InterruptedException e) {
                    // Thread was interrupted cleanly by stopCamera() - just exit
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.out.println("Detection error: " + e.getMessage());
                }
            }
        });

        detectionThread.setDaemon(true); // Thread dies automatically when app closes
        detectionThread.start();
    }

    /**
     * Stops the camera and detection thread cleanly.
     * Called before navigating away from the timer screen to free up the webcam.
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
     * Starts the timer when a face is detected, pauses after GRACE_FRAMES
     * consecutive frames with no face detected.
     * Does nothing if session has ended.
     * If manually overridden, waits for manual resume.
     */
    private void handleDetection(boolean humanInFrame) {
        // Don't do anything if session has ended
        if (sessionEnded) return;

        // If manually paused, stay paused regardless of face detection
        if (manualOverride) return;

        if (humanInFrame) {
            // Face detected - reset no-detection counter
            // manualOverride is only cleared when user manually resumes
            noDetectionFrameCount = 0;

            // Start the timer if it isn't already running
            if (!isRunning) {
                sessionTimer.play();
                isRunning = true;
                statusLabel.setText("Session Running");
                statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
            }
        } else {
            // No face detected - increment the grace period counter
            noDetectionFrameCount++;

            // Only pause after enough consecutive no-face frames
            // This prevents brief interruptions (e.g. looking away) from pausing the timer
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
     * Manually toggles the timer on or off, overriding face detection.
     */
    @FXML
    public void onManualToggle() {
        if (isRunning) {
            // Pause the timer and set manualOverride so detection won't auto-resume
            if (sessionTimer != null) sessionTimer.pause();
            isRunning = false;
            manualOverride = true;
            sessionEnded = false;
            if (statusLabel != null) statusLabel.setText("Session Paused");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getOrangeColour());
        } else {
            // Resume the timer and clear all flags
            if (sessionTimer != null) sessionTimer.play();
            isRunning = true;
            manualOverride = false;
            sessionEnded = false;
            if (statusLabel != null) statusLabel.setText("Session Running");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
        }
    }

    /**
     * Called when the End Session button is clicked.
     * Stops and resets the timer. Camera keeps running for live feed.
     * Sets sessionEnded so face detection won't auto-start a new session.
     */
    @FXML
    public void onEndSession() {

        saveStudySession();
        // Set flags first so detection thread stops interfering
        sessionEnded = true;
        manualOverride = false;
        isRunning = false;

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
        // Note: camera keeps running so the live feed stays visible
    }

    private void saveStudySession() {

        System.out.println("saveStudySession called");

        if (currentUser == null) {
            System.out.println("No logged in user.");
            return;
        }

        int durationMinutes = elapsedSeconds; // testing only

        System.out.println("Elapsed seconds: " + elapsedSeconds);

        if (durationMinutes <= 0) {
            System.out.println("Session too short.");
            return;
        }

        StudySession session = new StudySession(
                currentUser.getId(),
                durationMinutes
        );

        studySessionDAO.insert(session);

        System.out.println("Study session saved: " + durationMinutes);
    }

    /**
     * Called when the Settings button is clicked.
     * Stops the camera before navigating away to free up the webcam.
     */
    @FXML
    public void onSettings() {
        try {
            studytimerapp.getCurrentUser().setWasRunning(isRunning);
            studytimerapp.getCurrentUser().setElapsedSeconds(elapsedSeconds);
            studytimerapp.getCurrentUser().setSessionWasEnded(sessionEnded);
            studytimerapp.getCurrentUser().setManualOverride(manualOverride);
            sessionTimer.pause();
            stopCamera(); // Release camera before leaving the screen
            studytimerapp.switchScene("settings.fxml");
        } catch (Exception e) {
            System.out.println("Could not open settings: " + e.getMessage());
        }
    }

    // Updates text size from AppState to all labels and buttons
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

    /**
     * Returns whether the timer is currently running.
     * Used by keybind system to check timer state.
     */
    public boolean isRunning() {
        return isRunning;
    }

    /**
     * Called by keybind to toggle pause/play.
     * Sets manualOverride so face detection doesn't interfere.
     */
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
            if (statusLabel != null) statusLabel.setText("Session Running");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
        }
    }

    /**
     * Called by keybind to open settings.
     */
    public void SettingsKey() {
        System.out.println("Settings Selected");
        onSettings();
    }

    /**
     * Called by keybind to end the session.
     */
    public void EndKey() {
        System.out.println("Session Ended");
        onEndSession();
    }

    private User currentUser;

    private StudySessionDAO studySessionDAO = new StudySessionDAO();

    public void setCurrentUser(User user) {
        this.currentUser = user;

        studySessionDAO.createTable();
    }
}