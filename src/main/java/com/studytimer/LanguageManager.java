package com.studytimer;

import java.util.HashMap;
import java.util.Map;

public class LanguageManager {

private static final Map<String, Map<String, String>> translations = new HashMap<>();
    static {
        addTranslation("sessionRunning", "Session Running", "Session en cours");
        addTranslation("sessionPaused",  "Session Paused",  "Session en pause");
        addTranslation("sessionEnded",   "Session Ended",   "Session terminée");
        addTranslation("startPause",     "Start/Pause Session", "Démarrer/Pause");
        addTranslation("endSession",     "End Session",     "Fin de session");
        addTranslation("settings",       "⚙ Settings",      "⚙ Paramètres");
    }

    private static void addTranslation(String key, String english, String french) {
        Map<String, String> languages = new HashMap<>();
        languages.put("English", english);
        languages.put("French", french);
        translations.put(key, languages);
    }

    public static String getText(String key, String language) {
        // Unknown key - return key name so nothing breaks
        if (!translations.containsKey(key)) {
            return key;
        }

        Map<String, String> languages = translations.get(key);

        // if there isn't a language default back to English
        if (!languages.containsKey(language)) {
            return languages.get("English");
        }

        return languages.get(language);
    }

}

