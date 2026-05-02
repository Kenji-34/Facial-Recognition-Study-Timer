package com.studytimer;

/**
 * Contains pure timer logic extracted from TimerController.
 * Separated so it can be unit tested without JavaFX dependencies.
 */
public class TimerLogic {

    private int elapsedSeconds = 0;
    private boolean isRunning = false;
    private boolean manualOverride = false;
    private boolean sessionEnded = false;
    private static final int GRACE_FRAMES = 90;
    private int noDetectionFrameCount = 0;

    public void start() {
        isRunning = true;
        manualOverride = false;
        sessionEnded = false;
    }

    public void pause() {
        isRunning = false;
        manualOverride = true;
    }

    public void toggle() {
        if (isRunning) {
            pause();
        } else {
            start();
        }
    }

    public void endSession() {
        sessionEnded = true;
        manualOverride = false;
        isRunning = false;
        elapsedSeconds = 0;
    }

    public void tick() {
        if (isRunning) elapsedSeconds++;
    }

    public boolean handleDetection(boolean humanInFrame) {
        if (sessionEnded) return isRunning;
        if (manualOverride) return isRunning;

        if (humanInFrame) {
            noDetectionFrameCount = 0;
            if (!isRunning) {
                isRunning = true;
            }
        } else {
            noDetectionFrameCount++;
            if (noDetectionFrameCount >= GRACE_FRAMES && isRunning) {
                isRunning = false;
            }
        }
        return isRunning;
    }

    public String formatTime() {
        int h = elapsedSeconds / 3600;
        int m = (elapsedSeconds % 3600) / 60;
        int s = elapsedSeconds % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    public boolean isRunning() { return isRunning; }
    public boolean isSessionEnded() { return sessionEnded; }
    public boolean isManualOverride() { return manualOverride; }
    public int getElapsedSeconds() { return elapsedSeconds; }
}