package com.studytimer;

public class LanguageManager {

    public static String getText(String key, String language) {
        switch (language) {
            case "French" -> {
                return getFrenchText(key);
            }
            default -> {
                return getEnglishText(key);
            }
        }
    }
//english bank
    private static String getEnglishText(String key) {
        switch (key) {
            case "sessionRunning" -> { return "Session Running"; }
            case "sessionPaused"  -> { return "Session Paused"; }
            case "sessionEnded"   -> { return "Session Ended"; }
            case "startPause"     -> { return "Start/Pause Session"; }
            case "endSession"     -> { return "End Session"; }
            case "settings"       -> { return "⚙Settings"; }
            default               -> { return key; }
        }
    }
//french bank
    private static String getFrenchText(String key) {
        switch (key) {
            case "sessionRunning" -> { return "Session en cours"; }
            case "sessionPaused"  -> { return "Session en pause"; }
            case "sessionEnded"   -> { return "Session terminée"; }
            case "startPause"     -> { return "Démarrer/Pause"; }
            case "endSession"     -> { return "Fin de session"; }
            case "settings"       -> { return "⚙Paramètres"; }
            default               -> { return key; }
        }
    }
}

