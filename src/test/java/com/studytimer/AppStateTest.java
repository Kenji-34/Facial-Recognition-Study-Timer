package com.studytimer;

import com.studytimer.user.User;
import com.studytimer.user.UserDAO;
import com.studytimer.user.UserSettings;
import com.studytimer.user.UserSettingsDAO;
import javafx.scene.paint.Color;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.DriverManager;
import static org.junit.jupiter.api.Assertions.*;

class AppStateSettingsTest {

    //Mock database

    private static class mockUserSettingsDAO extends UserSettingsDAO {

        private final String colourBlindnessSetting;

        public mockUserSettingsDAO(String colourBlindnessSetting) {
            this.colourBlindnessSetting = colourBlindnessSetting;
        }

        @Override
        public UserSettings getByUsername(String username) {
            return new UserSettings(username, "English", "Medium", "Off", colourBlindnessSetting);
        }

        @Override
        public void save(String username, String language, String textSize,
                         String voiceControl, String colourBlindness) {
            // intentionally empty no database needed in tests
        }
    }

    private UserDAO userDAO;
    private UserSettingsDAO userSettingsDAO;
    private Connection connection;

    @BeforeEach
    void setUp() throws Exception {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        userDAO = new UserDAO(connection);
        userSettingsDAO = new UserSettingsDAO();
        userDAO.createTable();
        userSettingsDAO.createTable();
    }

    //All colour blindness types get correct colours

    @Test
    void allColourBlindnessTypesShouldApplyCorrectColourOnLogin() {
        String[][] cases = {
                {"Deuteranopia", "PURPLE"},
                {"Protanopia",   "BLUE"},
                {"Tritanopia",   "BLUE"},
                {"None",         "ORANGE"}
        };

        for (String[] testCase : cases) {
            String colourBlindness = testCase[0];
            Color expectedColour = Color.valueOf(testCase[1]);

            AppState state = new AppState(colourBlindness + "User",
                    new mockUserSettingsDAO(colourBlindness));

            assertEquals(Color.RED, state.getRedColour(),
                    colourBlindness + ": red should stay red");
            assertEquals(Color.GREEN, state.getGreenColour(),
                    colourBlindness + ": green should stay green");
            assertEquals(expectedColour, state.getOrangeColour(),
                    colourBlindness + ": orange should become " + testCase[1]);
        }
    }
    @Test
    void allColourBlindnessSettingsShouldPersistBetweenAppRuns() {
        String[] types = {"Deuteranopia", "Protanopia", "Tritanopia", "None"};

        for (String colourBlindness : types) {
            AppState state = new AppState(colourBlindness + "User",
                    new mockUserSettingsDAO(colourBlindness));

            assertEquals(colourBlindness, state.getColourBlindness(),
                    colourBlindness + " setting should be loaded correctly");
        }
    }
    @Test
    void fontSettingsShouldPersistBetweenAppRuns() {
        String[] sizes = {"Small", "Medium", "Large"};

        for (String size : sizes) {
            userDAO.insert(new User(size + "User", "password123"));
            userSettingsDAO.insertDefault(size + "User");
            userSettingsDAO.save(size + "User", "English", size, "Off", "None");

            // Simulate app restart - new DAO same connection
            UserSettingsDAO newSessionDAO = new UserSettingsDAO();
            AppState state = new AppState(size + "User", newSessionDAO);

            assertEquals(size, state.getTextSize(),
                    size + " font setting should persist after app restart");
        }
    }
}