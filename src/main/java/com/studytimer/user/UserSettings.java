package com.studytimer.user;

public class UserSettings {
    private String username;
    private String language;
    private String textSize;
    private String voiceControl;
    private String colourBlindness;

    public UserSettings(String username, String language, String textSize, String voiceControl, String colourBlindness) {
        this.username = username;
        this.language = language;
        this.textSize = textSize;
        this.voiceControl = voiceControl;
        this.colourBlindness = colourBlindness;
    }

    public String getUsername() { return username; }
    public String getLanguage() { return language; }
    public String getTextSize() { return textSize; }
    public String getVoiceControl() { return voiceControl; }
    public String getColourBlindness() { return colourBlindness; }

    public void setLanguage(String language) { this.language = language; }
    public void setTextSize(String textSize) { this.textSize = textSize; }
    public void setVoiceControl(String voiceControl) { this.voiceControl = voiceControl; }
    public void setColourBlindness(String colourBlindness) { this.colourBlindness = colourBlindness; }
}

