package com.studytimer.settings;

import com.studytimer.LanguageManager;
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

    //Ensures valid implementations for languages listed
    @Test
    void languageSettingMustBeValidChoiceBoxOption() {
        // These are the exact options shown in the choicebox
        String[] validOptions = {"English", "French", "Spanish"};

        for (String language : validOptions) {
            String result = LanguageManager.getText("sessionRunning", language);

            // Result should not be null
            assertNotNull(result,
                    language + " should not return null");

            // Result should not be empty
            assertFalse(result.isEmpty(),
                    language + " should not return empty string");

            // Result should not return the key name, language is unrecognised
            assertNotEquals("sessionRunning", result,
                    language + " should be a recognised language with translations implemented");
        }
    }
    @Test
    void invalidLanguageNotInChoiceBoxShouldFallBackToEnglish() {
        /* These should never appear in the choicebox but testing what
        happens if they somehow do.
        Real languages, empty string, null value, white space
        */
        String[] invalidOptions = {"German", "Italian", "", null, " "};

        for (String language : invalidOptions) {
            String result = LanguageManager.getText("sessionRunning", language);
            assertEquals("Session Running", result,
                    "Invalid language '" + language + "' should fall back to English");
        }
    }
}
