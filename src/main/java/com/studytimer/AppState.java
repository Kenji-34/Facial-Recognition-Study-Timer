package com.studytimer;

import com.studytimer.user.UserSettings;
import com.studytimer.user.UserSettingsDAO;
import javafx.scene.paint.Color;

public class AppState {

    private String username;
    private UserSettingsDAO settingsDAO;

    // Settings
    private String language;
    private String textSize;
    private String voice = "kevin16";
    private String rate = "140";
    private String volume = "5";
    private String colourBlindness;

    // Timer state - keep track when switching scenes
    private int elapsedSeconds = 0;
    private boolean wasRunning = false;
    private boolean sessionWasEnded = false;
    private boolean manualOverride = false;

    // Colour bank @@@@@@@@@@@@@@@@@@@@@ check not sure
    private Color redColour = Color.RED;
    private Color greenColour = Color.GREEN;
    private Color orangeColour = Color.ORANGE;

    // Text size bank
    private double statusLabelSize = 32;
    private double startPauseButtonSize = 26;
    private double timerLabelSize = 90;
    private double endSessionButtonSize = 30;
    private double settingsButtonSize = 30;

    // Audio Feedback State - Checks if it is turned off/on
    private boolean audioFeedback = true;
    // Boolean to check if audio feedback is enabled or disabled
    public boolean isAudioFeedback() { return audioFeedback; }
    // Sets audio feedback on/off when toggle button is clicked
    public void setAudioFeedback(boolean value) { audioFeedback = value; }

    // Loads settings on login
    public AppState(String username) {
        this(username, new UserSettingsDAO());
    }
    public AppState(String username, UserSettingsDAO settingsDAO) {
        this.username = username;
        this.settingsDAO = settingsDAO;
        loadSettingsFromDatabase();
    }

    private void loadSettingsFromDatabase() {
        UserSettings settings = settingsDAO.getByUsername(username);
        language = settings.getLanguage();
        textSize = settings.getTextSize();
        voice = settings.getVoiceControl();
        rate = "140";
        volume = "5";
        colourBlindness = settings.getColourBlindness();

        // Apply loaded settings to colour and text size banks
        applyColourBlindness(colourBlindness);
        applyTextSize(textSize);
    }

    // Saves all current settings to the database
    public void saveSettingsToDatabase() {
        settingsDAO.save(username, language, textSize, voice, colourBlindness);
    }

    public String getUsername() { return username; }
    public String getLanguage() { return language; }
    public String getTextSize() { return textSize; }
    public String getVoice() { return voice; }
    public String getRate() { return rate; }
    public String getVolume() { return volume; }
    public String getColourBlindness() { return colourBlindness; }

    // Settings setters - save to database on every change
    public void setLanguage(String value) {
            language = value;
            saveSettingsToDatabase();
    }
    public void setTextSize(String value) {
            textSize = value;
            saveSettingsToDatabase();
    }
    public void setVoice(String value) {
        voice = value; saveSettingsToDatabase();
    }
    public void setRate(String value) {
        rate = value; saveSettingsToDatabase();
    }
    public void setVolume(String value) {
        volume = value; saveSettingsToDatabase();
    }
    public void setColourBlindness(String value) {
            colourBlindness = value;
            saveSettingsToDatabase();
    }
    public int getElapsedSeconds() { return elapsedSeconds; }
    public boolean getWasRunning() { return wasRunning; }
    public boolean getSessionWasEnded() { return sessionWasEnded; }
    public boolean getManualOverride() { return manualOverride; }

    public void setElapsedSeconds(int seconds) {
        if (seconds >= 0) elapsedSeconds = seconds;
    }
    public void setWasRunning(boolean state) { wasRunning = state; }
    public void setSessionWasEnded(boolean state) { sessionWasEnded = state; }
    public void setManualOverride(boolean state) { manualOverride = state; }

    public Color getRedColour() { return redColour; }
    public Color getGreenColour() { return greenColour; }
    public Color getOrangeColour() { return orangeColour; }

    // Updates colour bank based on colour blindness setting
    public void applyColourBlindness(String setting) {
        switch (setting) {
            case "Deuteranopia" -> {
                redColour = Color.RED;
                greenColour = Color.GREEN;
                orangeColour = Color.PURPLE;
            }
            case "Protanopia" -> {
                redColour = Color.RED;
                greenColour = Color.GREEN;
                orangeColour = Color.BLUE;
            }
            case "Tritanopia" -> {
                redColour = Color.RED;
                greenColour = Color.GREEN;
                orangeColour = Color.BLUE;
            }
            default -> {
                redColour = Color.RED;
                greenColour = Color.GREEN;
                orangeColour = Color.ORANGE;
            }
        }
    }

    // Text size getters
    public double getStatusLabelSize() { return statusLabelSize; }
    public double getStartPauseButtonSize() { return startPauseButtonSize; }
    public double getTimerLabelSize() { return timerLabelSize; }
    public double getEndSessionButtonSize() { return endSessionButtonSize; }
    public double getSettingsButtonSize() { return settingsButtonSize; }

    // Updates text size bank based on text size setting
    public void applyTextSize(String setting) {
        switch (setting) {
            case "Small" -> {
                statusLabelSize = 22;
                startPauseButtonSize = 16;
                timerLabelSize = 25;
                endSessionButtonSize = 20;
                settingsButtonSize = 20;
            }
            case "Large" -> {
                statusLabelSize = 42;
                startPauseButtonSize = 36;
                timerLabelSize = 45;
                endSessionButtonSize = 40;
                settingsButtonSize = 40;
            }
            default -> {
                statusLabelSize = 32;
                startPauseButtonSize = 26;
                timerLabelSize = 90;
                endSessionButtonSize = 30;
                settingsButtonSize = 30;
            }
        }
    }
}