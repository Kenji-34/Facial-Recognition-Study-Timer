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

public class TimerController {

    @FXML private Label timerLabel;
    @FXML private Label statusLabel;
    @FXML private ImageView cameraView;

    private Timeline sessionTimer;
    private int elapsedSeconds = 0;
    private boolean isRunning = false;

    //these booleans needed to allow keybinds to take control of the timer
    private boolean manualOverride = false;
    private boolean sessionEnded = false;

    private OpenCVFrameGrabber grabber;
    private Thread detectionThread;

    private int noDetectionFrameCount = 0;
    private static final int GRACE_FRAMES = 30;

    @FXML
    public void initialize() {
        sessionTimer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            elapsedSeconds++;
            updateTimerLabel();
        }));
        sessionTimer.setCycleCount(Timeline.INDEFINITE);

        startCamera();
    }

    private void startCamera() {
        try {
            grabber = new OpenCVFrameGrabber(0);
            grabber.start();
        } catch (Exception e) {
            System.out.println("Camera failed to start: " + e.getMessage());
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

                    // Convert to BGRA for JavaFX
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

                    // Face detection
                    org.bytedeco.opencv.opencv_core.RectVector faces =
                            new org.bytedeco.opencv.opencv_core.RectVector();
                    faceDetector.detectMultiScale(mat, faces);
                    boolean humanDetected = faces.size() > 0;

                    Platform.runLater(() -> {
                        cameraView.setImage(finalImage);
                        handleDetection(humanDetected);
                    });

                } catch (Exception e) {
                    System.out.println("Detection error: " + e.getMessage());
                }
            }
        });

        detectionThread.setDaemon(true);
        detectionThread.start();
    }

    private void handleDetection(boolean humanInFrame) {
        if(sessionEnded){
            return;
        }
        if (manualOverride && !humanInFrame) {
            return;
        }
        if (humanInFrame) {
            manualOverride = false;
            noDetectionFrameCount = 0;
            if (!isRunning) {
                sessionTimer.play();
                isRunning = true;
                statusLabel.setText("Session Running");
                statusLabel.setTextFill(Color.GREEN);
            }
        } else {
            noDetectionFrameCount++;
            if (noDetectionFrameCount >= GRACE_FRAMES && isRunning) {
                sessionTimer.pause();
                isRunning = false;
                statusLabel.setText("Session Paused");
                statusLabel.setTextFill(Color.ORANGE);
            }
        }
    }

    @FXML
    public void onManualToggle() {
        if (isRunning) {
            sessionTimer.pause();
            isRunning = false;
            statusLabel.setText("Session Paused");
            statusLabel.setTextFill(Color.ORANGE);
        } else {
            sessionTimer.play();
            isRunning = true;
            statusLabel.setText("Session Running");
            statusLabel.setTextFill(Color.GREEN);
        }
    }

    @FXML
    public void onEndSession() {
        //Needed for keybinds to work
        sessionEnded = true;
        manualOverride = false;
        isRunning = false;

        sessionTimer.stop();
        isRunning = false;
        elapsedSeconds = 0;
        updateTimerLabel();
        statusLabel.setText("Session Ended");
        statusLabel.setTextFill(Color.RED);

        if (detectionThread != null) detectionThread.interrupt();
        try {
            if (grabber != null) grabber.stop();
        } catch (Exception e) {
            System.out.println("Error stopping camera: " + e.getMessage());
        }
    }

    @FXML
    public void onSettings() {
        try {
            studytimerapp.switchScene("settings.fxml");
        } catch (Exception e) {
            System.out.println("Could not open settings: " + e.getMessage());
        }
    }

    private void updateTimerLabel() {
        int h = elapsedSeconds / 3600;
        int m = (elapsedSeconds % 3600) / 60;
        int s = elapsedSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d:%02d", h, m, s));
    }

    public boolean isRunning(){
        return isRunning;
    }

    public void PausePlayKey() {
        manualOverride = true;

        if (isRunning) {
            sessionTimer.pause();
        } else {
            sessionTimer.play();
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

    //    public void PauseKey() {
//        System.out.println("Timer Paused");
//        sessionTimer.pause();
//    }

//    public void StartKey() {
//        System.out.println("Timer Started");
//        sessionTimer.play();
//    }
}