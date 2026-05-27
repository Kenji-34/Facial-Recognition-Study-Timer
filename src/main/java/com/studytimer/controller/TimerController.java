package com.studytimer.controller;

import com.studytimer.audio.MusicPlayer;
import java.net.URL;
import com.studytimer.speech.TextToSpeechController;
import com.studytimer.studytimerapp;
import com.studytimer.session.StudySession;
import com.studytimer.session.StudySessionDAO;
import com.studytimer.user.User;
import com.studytimer.user.UserDAO;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ToggleButton;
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

public class TimerController {

    @FXML private Label timerLabel;
    @FXML private Label statusLabel;
    @FXML private ImageView cameraView;
    @FXML private Button manualToggleButton;
    @FXML private Button endSessionButton;
    @FXML private ToggleButton audioFeedbackButton;
    @FXML private Button settingsButton;
    @FXML private ToggleButton musicToggleButton;
    @FXML private ToggleButton hideUIButton;
    @FXML private Button historyButton;
    @FXML private Button hoursUpButton;
    @FXML private Button hoursDownButton;
    @FXML private Button minutesUpButton;
    @FXML private Button minutesDownButton;
    @FXML private Button logoutButton;
    @FXML private javafx.scene.layout.StackPane rootPane;

    private int countdownHours = 0;
    private int countdownMinutes = 0;
    private boolean countdownMode = false;

    private Timeline sessionTimer;
    private int elapsedSeconds = 0;
    private boolean isRunning = false;
    private boolean manualOverride = false;
    private boolean sessionEnded = false;
    private boolean sessionStarted = false;

    private int interruptionCount = 0;
    private int sessionStartSeconds = 0;

    private OpenCVFrameGrabber grabber;
    private Thread detectionThread;
    private int noDetectionFrameCount = 0;
    private static final int GRACE_FRAMES = 15;

    @FXML
    public void initialize() {
        addHoverSpeak(manualToggleButton, "Start or Pause Session");
        addHoverSpeak(endSessionButton, "End Session");
        addHoverSpeak(settingsButton, "Settings");
        addHoverSpeak(historyButton, "Session History");
        addHoverSpeak(logoutButton, "Log Out");
        addHoverSpeak(hoursUpButton, "Hours Up");
        addHoverSpeak(hoursDownButton, "Hours Down");
        addHoverSpeak(minutesUpButton, "Minutes Up");
        addHoverSpeak(minutesDownButton, "Minutes Down");
        addHoverSpeak(audioFeedbackButton, "Audio Feedback");
        addHoverSpeak(musicToggleButton, "Background Music");
        addHoverSpeak(hideUIButton, "Hide User Interface");

        elapsedSeconds = studytimerapp.getCurrentUser().getElapsedSeconds();
        updateTimerLabel();

        // initializes the audio feedback button as blue to match default state
        audioFeedbackButton.setStyle("-fx-background-color: #0EA5E9; -fx-background-radius: 30;");
        // Initializes specific Lo-Fi audio
        MusicPlayer.load("/com/studytimer/audio/sonican-lo-fi-background-music-loop-calm-study-462843.mp3");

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
                    saveSessionToDatabase();
                    statusLabel.setText("Time's Up! Take a break!");
                    statusLabel.setTextFill(Color.RED);
                    speak("Time's Up! Take a break!");
                }
                // Plays audio at remaining 5min/15min/30min/1hr intervals
                if (elapsedSeconds == 3600) speak("1 hour remaining");
                if (elapsedSeconds == 1800) speak("30 minutes remaining");
                if (elapsedSeconds == 900)  speak("15 minutes remaining");
                if (elapsedSeconds == 300)  speak("5 minutes remaining");

            } else {
                elapsedSeconds++;
            }
            updateTimerLabel();
        }));
        sessionTimer.setCycleCount(Timeline.INDEFINITE);

        if (studytimerapp.getCurrentUser().getSessionWasEnded()) {
            sessionEnded = true;
            statusLabel.setText("Session Ended");
            statusLabel.setTextFill(studytimerapp.getCurrentUser().getRedColour());
        }

        startCamera();
        applyTextSizes();

        Platform.runLater(() -> {
            double scaleX = rootPane.getScene().getWidth() / 1920.0;
            double scaleY = rootPane.getScene().getHeight() / 1080.0;
            double scale = Math.min(scaleX, scaleY);
            rootPane.setScaleX(scale);
            rootPane.setScaleY(scale);

            rootPane.getScene().widthProperty().addListener((obs, oldVal, newVal) -> {
                double sx = newVal.doubleValue() / 1920.0;
                double sy = rootPane.getScene().getHeight() / 1080.0;
                rootPane.setScaleX(Math.min(sx, sy));
                rootPane.setScaleY(Math.min(sx, sy));
            });

            rootPane.getScene().heightProperty().addListener((obs, oldVal, newVal) -> {
                double sx = rootPane.getScene().getWidth() / 1920.0;
                double sy = newVal.doubleValue() / 1080.0;
                rootPane.setScaleX(Math.min(sx, sy));
                rootPane.setScaleY(Math.min(sx, sy));
            });
        });
    }

    private void speak(String message) {
        if (!studytimerapp.getCurrentUser().isAudioFeedback()) return;
        String voice = studytimerapp.getCurrentUser().getVoice();
        String rate = studytimerapp.getCurrentUser().getRate();
        String volume = studytimerapp.getCurrentUser().getVolume();
        new Thread(() -> TextToSpeechController.speak(message, voice, rate, volume)).start();
    }

    private void startCamera() {
        // Stop any existing camera session first to prevent errors on re-login
        stopCamera();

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
                    if (grabber == null) break;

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

                    org.bytedeco.opencv.opencv_core.RectVector faces =
                            new org.bytedeco.opencv.opencv_core.RectVector();
                    faceDetector.detectMultiScale(mat, faces);
                    boolean humanDetected = faces.size() > 0;

                    final WritableImage finalImage = writableImage;
                    Platform.runLater(() -> {
                        cameraView.setImage(finalImage);
                        handleDetection(humanDetected);
                    });

                    Thread.sleep(33);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    if (Thread.currentThread().isInterrupted()) break;
                    System.out.println("Detection error: " + e.getMessage());
                    try { Thread.sleep(100); } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        });

        detectionThread.setDaemon(true);
        detectionThread.start();
    }

    private void stopCamera() {
        if (detectionThread != null) {
            detectionThread.interrupt();
            detectionThread = null;
        }
        try {
            if (grabber != null) {
                grabber.stop();
                grabber = null;
            }
        } catch (Exception e) {
            System.out.println("Error stopping camera: " + e.getMessage());
        }
    }

    private void handleDetection(boolean humanInFrame) {
        if (sessionEnded) return;
        if (!sessionStarted) return;
        if (manualOverride) return;

        if (humanInFrame) {
            noDetectionFrameCount = 0;
            if (!isRunning) {
                sessionTimer.play();
                isRunning = true;
                statusLabel.setText("Session Running");
                statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
                speak("Session Running");
            }
        } else {
            noDetectionFrameCount++;
            if (noDetectionFrameCount >= GRACE_FRAMES && isRunning) {
                sessionTimer.pause();
                isRunning = false;
                interruptionCount++;
                statusLabel.setText("Session Paused - Away from desk");
                statusLabel.setTextFill(studytimerapp.getCurrentUser().getOrangeColour());
                speak("Session Paused");
            }
        }
    }

    @FXML
    public void onManualToggle() {
        if (!sessionStarted) {
            sessionStarted = true;
            sessionEnded = false;
            manualOverride = false;
            isRunning = true;
            interruptionCount = 0;
            sessionStartSeconds = elapsedSeconds;
            if (sessionTimer != null) sessionTimer.play();
            if (statusLabel != null) statusLabel.setText("Session Running");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
            speak("Session Running");
            return;
        }

        if (isRunning) {
            if (sessionTimer != null) sessionTimer.pause();
            isRunning = false;
            manualOverride = true;
            if (statusLabel != null) statusLabel.setText("Session Paused");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getOrangeColour());
            speak("Session Paused");
        } else {
            manualOverride = false;
            if (statusLabel != null) statusLabel.setText("Session Running");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
            speak("Session Running");
        }
    }

    @FXML
    public void onEndSession() {
        if (sessionStarted || elapsedSeconds > 0) {
            saveSessionToDatabase();
        }

        sessionEnded = true;
        manualOverride = false;
        isRunning = false;
        countdownMode = false;
        sessionStarted = false;
        countdownHours = 0;
        countdownMinutes = 0;
        interruptionCount = 0;
        sessionStartSeconds = 0;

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
        speak("Session Ended");
        if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getRedColour());
    }

    private void saveSessionToDatabase() {
        int durationSeconds;
        if (countdownMode) {
            int originalTotal = (countdownHours * 3600) + (countdownMinutes * 60);
            durationSeconds = originalTotal - elapsedSeconds;
        } else {
            durationSeconds = elapsedSeconds;
        }

        if (durationSeconds <= 0) return;

        double efficiency = Math.max(0.0, 100.0 - (interruptionCount * 5.0));

        String username = studytimerapp.getCurrentUser().getUsername();
        UserDAO userDAO = new UserDAO();
        User user = userDAO.getByName(username);
        if (user == null) {
            System.err.println("Cannot save session: user not found.");
            return;
        }

        StudySession session = new StudySession(
                user.getId(),
                durationSeconds,
                interruptionCount,
                efficiency
        );

        StudySessionDAO dao = new StudySessionDAO();
        dao.insert(session);
        System.out.println("Session saved — duration: " + durationSeconds + "s, interruptions: " + interruptionCount + ", efficiency: " + efficiency + "%");
    }

    @FXML
    public void onSettings() {
        try {
            studytimerapp.getCurrentUser().setWasRunning(isRunning);
            studytimerapp.getCurrentUser().setElapsedSeconds(elapsedSeconds);
            studytimerapp.getCurrentUser().setSessionWasEnded(sessionEnded);
            studytimerapp.getCurrentUser().setManualOverride(manualOverride);
            if (sessionTimer != null) sessionTimer.pause();
            speak("settings");
            stopCamera();
            studytimerapp.switchScene("settings.fxml");
        } catch (Exception e) {
            System.out.println("Could not open settings: " + e.getMessage());
        }
    }

    @FXML
    public void onHistory() {
        try {
            studytimerapp.getCurrentUser().setWasRunning(isRunning);
            studytimerapp.getCurrentUser().setElapsedSeconds(elapsedSeconds);
            studytimerapp.getCurrentUser().setSessionWasEnded(sessionEnded);
            studytimerapp.getCurrentUser().setManualOverride(manualOverride);
            if (sessionTimer != null) sessionTimer.pause();
            stopCamera();
            studytimerapp.switchScene("session-history.fxml");
        } catch (Exception e) {
            System.out.println("Could not open session history: " + e.getMessage());
        }
    }

    @FXML
    public void onAudioFeedback() {
        boolean enabled = audioFeedbackButton.isSelected();
        studytimerapp.getCurrentUser().setAudioFeedback(enabled);

        if (enabled) {
            audioFeedbackButton.setStyle("-fx-background-color: #0EA5E9; -fx-background-radius: 30;");
        } else {
            audioFeedbackButton.setStyle("-fx-background-color: crimson; -fx-background-radius: 30;");
        }

    }

    @FXML
    public void onMusicToggle() {
        if (musicToggleButton.isSelected()) {
            MusicPlayer.play();
            musicToggleButton.setStyle("-fx-background-color: #0EA5E9; -fx-background-radius: 30;");
        } else {
            MusicPlayer.pause();
            musicToggleButton.setStyle("-fx-background-color: crimson; -fx-background-radius: 30;");
        }
    }

    private void addHoverSpeak(Button button, String message) {
        PauseTransition pause = new PauseTransition(Duration.seconds(0.5));
        pause.setOnFinished(event -> speak(message));
        button.setOnMouseEntered(event -> {
            pause.playFromStart();
            button.setOpacity(0.7);
        });
        button.setOnMouseExited(event -> {
            pause.stop();
            button.setOpacity(1.0);
        });
    }

    private void addHoverSpeak(ToggleButton button, String message) {
        PauseTransition pause = new PauseTransition(Duration.seconds(0.5));
        pause.setOnFinished(event -> speak(message));
        button.setOnMouseEntered(event -> {
            pause.playFromStart();
            button.setOpacity(0.7);
        });
        button.setOnMouseExited(event -> {
            pause.stop();
            button.setOpacity(1.0);
        });
    }

    @FXML
    public void onHideUI() {
        boolean hide = hideUIButton.isSelected();

        // Hides these buttons when hide button is toggled
        manualToggleButton.setVisible(!hide);
        endSessionButton.setVisible(!hide);
        settingsButton.setVisible(!hide);
        audioFeedbackButton.setVisible(!hide);
        musicToggleButton.setVisible(!hide);
        historyButton.setVisible(!hide);
        hoursUpButton.setVisible(!hide);
        hoursDownButton.setVisible(!hide);
        minutesUpButton.setVisible(!hide);
        minutesDownButton.setVisible(!hide);
        logoutButton.setVisible(!hide);

        if (hide) {
            hideUIButton.setStyle("-fx-background-color: #0EA5E9; -fx-background-radius: 30;");
            URL imageUrl = getClass().getResource("/com/studytimer/background/studytimerbackground.jpg");
            System.out.println("Image URL: " + imageUrl);
            if (imageUrl != null) {
                rootPane.setStyle("-fx-background-image: url('" + imageUrl.toExternalForm() + "'); " +
                        "-fx-background-size: cover; " +
                        "-fx-background-position: center;");
            }
        } else {
            hideUIButton.setStyle("-fx-background-color: crimson; -fx-background-radius: 30;");
            rootPane.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, #050816 0%, #0A0E1F 50%, #0F0524 100%);");
        }
    }


    @FXML
    public void onHoursUp() {
        if (isRunning && !countdownMode) return;
        if (isRunning && sessionStarted) {
            elapsedSeconds += 3600;
            updateTimerLabel();
        } else {
            countdownHours = Math.min(23, countdownHours + 1);
            onSetTimer();
        }
    }

    @FXML
    public void onHoursDown() {
        if (isRunning && !countdownMode) return;
        if (isRunning && sessionStarted) {
            elapsedSeconds = Math.max(0, elapsedSeconds - 3600);
            updateTimerLabel();
        } else {
            if (countdownHours > 0) {
                countdownHours--;
            } else if (countdownMinutes > 0) {
                countdownMinutes = 0;
            }
            onSetTimer();
        }
    }

    @FXML
    public void onMinutesUp() {
        if (isRunning && !countdownMode) return;
        if (isRunning && sessionStarted) {
            elapsedSeconds += 60;
            updateTimerLabel();
        } else {
            countdownMinutes++;
            if (countdownMinutes >= 60) {
                countdownMinutes = 0;
                countdownHours = Math.min(23, countdownHours + 1);
            }
            onSetTimer();
        }
    }

    @FXML
    public void onMinutesDown() {
        if (isRunning && !countdownMode) return;
        if (isRunning && sessionStarted) {
            elapsedSeconds = Math.max(0, elapsedSeconds - 60);
            updateTimerLabel();
        } else {
            countdownMinutes--;
            if (countdownMinutes < 0) {
                if (countdownHours > 0) {
                    countdownMinutes = 59;
                    countdownHours--;
                } else {
                    countdownMinutes = 0;
                }
            }
            onSetTimer();
        }
    }

    public void onSetTimer() {
        int totalSeconds = (countdownHours * 3600) + (countdownMinutes * 60);
        if (totalSeconds > 0) {
            countdownMode = true;
            elapsedSeconds = totalSeconds;
            sessionEnded = false;
            manualOverride = false;
            sessionStarted = false;
            updateTimerLabel();
            if (statusLabel != null) statusLabel.setText("Countdown Set: " +
                    String.format("%02d:%02d", countdownHours, countdownMinutes) + " — Press Start");
            if (statusLabel != null) statusLabel.setTextFill(Color.YELLOW);
        } else {
            countdownMode = false;
            elapsedSeconds = 0;
            updateTimerLabel();
            if (statusLabel != null) statusLabel.setText("SESSION STATUS");
        }
    }

    private void applyTextSizes() {
        statusLabel.setFont(Font.font("Arial Bold", studytimerapp.getCurrentUser().getStatusLabelSize()));
        timerLabel.setStyle("-fx-font-size: " + studytimerapp.getCurrentUser().getTimerLabelSize() + "px; -fx-font-weight: bold;");
        manualToggleButton.setFont(Font.font("System Bold", studytimerapp.getCurrentUser().getStartPauseButtonSize()));
        endSessionButton.setStyle("-fx-text-fill: white; -fx-background-color: crimson; -fx-font-weight: bold; -fx-font-size: " + studytimerapp.getCurrentUser().getEndSessionButtonSize() + "px;");
        settingsButton.setStyle("-fx-font-weight: bold; -fx-font-size: " + studytimerapp.getCurrentUser().getSettingsButtonSize() + "px;");
    }

    private void updateTimerLabel() {
        int h = elapsedSeconds / 3600;
        int m = (elapsedSeconds % 3600) / 60;
        int s = elapsedSeconds % 60;
        timerLabel.setText(String.format("%02d:%02d:%02d", h, m, s));
    }

    public boolean isRunning() { return isRunning; }

    public void PausePlayKey() {
        if (isRunning) {
            if (sessionTimer != null) sessionTimer.pause();
            isRunning = false;
            manualOverride = true;
            if (statusLabel != null) statusLabel.setText("Session Paused");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getOrangeColour());
        } else {
            manualOverride = false;
            sessionEnded = false;
            sessionStarted = true;
            isRunning = true;
            if (sessionTimer != null) sessionTimer.play();
            if (statusLabel != null) statusLabel.setText("Session Running");
            if (statusLabel != null) statusLabel.setTextFill(studytimerapp.getCurrentUser().getGreenColour());
        }
    }

    public void SettingsKey() { onSettings(); }
    public void EndKey() { onEndSession(); }

    @FXML
    public void onLogout() {
        try {
            sessionEnded = true;
            manualOverride = false;
            isRunning = false;
            countdownMode = false;
            sessionStarted = false;
            countdownHours = 0;
            countdownMinutes = 0;
            stopCamera(); // stop camera before logging out
            speak("Log out");
            studytimerapp.switchScene("login-user.fxml");
        } catch (Exception e) {
            System.out.println("Could not log out: " + e.getMessage());
        }
    }
}