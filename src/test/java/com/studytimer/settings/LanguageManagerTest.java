package com.studytimer.settings;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LanguageManagerTest {

    // English

    @Test
    void englishSessionRunningShouldBeCorrect() {
        assertEquals("Session Running",
                LanguageManager.getText("sessionRunning", "English"),
                "English session running text should be correct");
    }

    @Test
    void englishSessionPausedShouldBeCorrect() {
        assertEquals("Session Paused",
                LanguageManager.getText("sessionPaused", "English"),
                "English session paused text should be correct");
    }

    @Test
    void englishSessionEndedShouldBeCorrect() {
        assertEquals("Session Ended",
                LanguageManager.getText("sessionEnded", "English"),
                "English session ended text should be correct");
    }

    @Test
    void englishStartPauseButtonShouldBeCorrect() {
        assertEquals("Start/Pause Session",
                LanguageManager.getText("startPause", "English"),
                "English start/pause button text should be correct");
    }

    @Test
    void englishEndSessionButtonShouldBeCorrect() {
        assertEquals("End Session",
                LanguageManager.getText("endSession", "English"),
                "English end session button text should be correct");
    }

    @Test
    void englishSettingsButtonShouldBeCorrect() {
        assertEquals("⚙ Settings",
                LanguageManager.getText("settings", "English"),
                "English settings button text should be correct");
    }

    @Test
    void frenchSessionRunningShouldBeCorrect() {
        assertEquals("Session en cours",
                LanguageManager.getText("sessionRunning", "French"),
                "French session running text should be correct");
    }

    @Test
    void frenchSessionPausedShouldBeCorrect() {
        assertEquals("Session en pause",
                LanguageManager.getText("sessionPaused", "French"),
                "French session paused text should be correct");
    }

    @Test
    void frenchSessionEndedShouldBeCorrect() {
        assertEquals("Session terminée",
                LanguageManager.getText("sessionEnded", "French"),
                "French session ended text should be correct");
    }

    @Test
    void frenchStartPauseButtonShouldBeCorrect() {
        assertEquals("Démarrer/Pause",
                LanguageManager.getText("startPause", "French"),
                "French start/pause button text should be correct");
    }

    @Test
    void frenchEndSessionButtonShouldBeCorrect() {
        assertEquals("Fin de session",
                LanguageManager.getText("endSession", "French"),
                "French end session button text should be correct");
    }

    @Test
    void frenchSettingsButtonShouldBeCorrect() {
        assertEquals("⚙ Paramètres",
                LanguageManager.getText("settings", "French"),
                "French settings button text should be correct");
    }
    //Switching Languages
    @Test
    void switchingFromEnglishToFrenchShouldReturnFrenchText() {
        assertEquals("Session Running",
                LanguageManager.getText("sessionRunning", "English"));
        assertEquals("Session en cours",
                LanguageManager.getText("sessionRunning", "French"));
    }
    @Test
    void switchingFromFrenchToEnglishShouldReturnEnglishText() {
        assertEquals("Session en cours",
                LanguageManager.getText("sessionRunning", "French"));
        assertEquals("Session Running",
                LanguageManager.getText("sessionRunning", "English"));
    }
}
