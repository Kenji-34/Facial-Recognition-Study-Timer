package com.studytimer.controller;

import com.studytimer.studytimerapp;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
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
 */
public class TimerController {

    // UI elements linked to timer.fxml via @FXML
    @FXML private Label timerLabel;   // Shows the elapsed time (HH:MM:SS)
    @FXML private Label statusLabel;  // Shows "Session Running", "Session Paused" etc.
    @FXML private ImageView cameraView; // Displays the live webcam feed

    // The JavaFX timeline that ticks every second to update the timer
    private Timeline sessionTimer;

    // Tracks total seconds elapsed in the current session
    private int elapsedSeconds = 0;

    // Whether the timer is currently counting up
    private boolean isRunning = false;

    // True when the user manually pauses - prevents face detection from auto-resuming
    private volatile boolean manuallyPaused = false;

    // True when the user ends the session - prevents face detection from auto-starting
    private volatile boolean sessionEnded = false;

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

    //A flag to  signal the detection loop to stop
    private volatile boolean camerActive = false;
    /**
     * Called automatically by JavaFX when the timer screen loads.
     * Sets up the session timer and starts the webcam.
     */
    @FXML
    public void initialize() {
        // Create a timer that fires every 1 second
        sessionTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            elapsedSeconds++;
            updateTimerLabel(); // Update the display each second
        }));
        sessionTimer.setCycleCount(Timeline.INDEFINITE); // Run forever until stopped

        startCamera(); // Begin webcam capture and face detection

        timerLabel.sceneProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null){
                stopCamera();
            }
        });
    }

    /**
     * Starts the webcam and launches the face detection background thread.
     * Uses OpenCV's Haar Cascade Classifier to detect faces in each frame.
     */
    private void startCamera() {
        // Try to open the default webcam (device 0)
        try {
            grabber = new OpenCVFrameGrabber(0);
            grabber.start();
        } catch (Exception e) {
            System.out.println("Camera failed to start: " + e.getMessage());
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
                        cameraView.setImage(finalImage);      // Show live camera feed
                        if (!manuallyPaused && !sessionEnded){
                            handleDetection(humanDetected);}       // Start/pause timer based on detection if the session isn't manually paused or ended
                    });

                } catch (Exception e) {
                    if (camerActive) {
                    System.out.println("Detection error: " + e.getMessage());}
                }
            }
        });

        detectionThread.setDaemon(true); // Thread dies automatically when app closes
        detectionThread.start();
    }

    /**
     * Called every frame with the result of face detection.
     * Starts the timer when a face is detected, pauses after GRACE_FRAMES
     * consecutive frames with no face detected.
     * Does nothing if the user has manually paused or ended the session.
     */
    private void handleDetection(boolean humanInFrame) {
        // Respect manual pause and session ended states
        if (manuallyPaused || sessionEnded) return;

        if (humanInFrame) {
            // Face detected - reset the no-detection counter
            noDetectionFrameCount = 0;

            // Start the timer if it isn't already running
            if (!isRunning) {
                sessionTimer.play();
                isRunning = true;
                statusLabel.setText("Session Running");
                statusLabel.setTextFill(Color.GREEN);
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
                statusLabel.setTextFill(Color.ORANGE);
            }
        }
    }

    //Stops the camera detection when leaving the timer screen
    private void stopCamera() {
        camerActive = false;

        if (detectionThread != null) {
            detectionThread.interrupt();
            try {
                detectionThread.join(60);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        if (grabber != null) {
            try {
                grabber.stop();
                grabber.release();
                grabber = null;
            } catch (Exception e) {
                System.out.println("Failed to stop grabber: " + e.getMessage());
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
            // Pause the timer and set manuallyPaused so detection won't auto-resume
            sessionTimer.pause();
            isRunning = false;
            manuallyPaused = true;
            noDetectionFrameCount = 0;  //resets frame counter
            statusLabel.setText("Session Paused");
            statusLabel.setTextFill(Color.ORANGE);
        } else {
            // Resume the timer and clear all pause/ended flags
            sessionTimer.play();
            isRunning = true;
            manuallyPaused = false;
            sessionEnded = false;
            statusLabel.setText("Session Running");
            statusLabel.setTextFill(Color.GREEN);
        }
    }

    /**
     * Called when the End Session button is clicked.
     * Stops and resets the timer. Sets sessionEnded so face detection
     * won't automatically start a new session.
     */
    @FXML
    public void onEndSession() {
        sessionTimer.stop();
        isRunning = false;
        manuallyPaused = false;
        sessionEnded = true; // Prevent auto-restart from face detection
        elapsedSeconds = 0;
        updateTimerLabel();
        statusLabel.setText("Session Ended");
        statusLabel.setTextFill(Color.RED);
        // Note: camera keeps running so the live feed stays visible
    }

    /**
     * Called when the Settings button is clicked.
     * Navigates to the settings screen.
     */
    @FXML
    public void onSettings() {
        try {
            sessionTimer.stop();
            stopCamera();
            studytimerapp.switchScene("settings.fxml");
        } catch (Exception e) {
            System.out.println("Could not open settings: " + e.getMessage());
        }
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
}