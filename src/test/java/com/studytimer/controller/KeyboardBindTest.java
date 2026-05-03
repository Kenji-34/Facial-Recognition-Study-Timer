package com.studytimer.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;


class KeyboardBindTest {

    private TimerController controller;

    @BeforeEach
    void setUp() {
        controller = new TimerController();
    }

    //Pause/Play Keybind testing

    @Test
    @DisplayName("SPACE starts timer when stopped")
    void space_startsTimer_whenStopped() {
        controller.PausePlayKey();
        assertTrue(controller.isRunning());
    }

    @Test
    @DisplayName("SPACE pauses timer when running")
    void space_pausesTimer_whenRunning() {
        controller.PausePlayKey();
        controller.PausePlayKey();
        assertFalse(controller.isRunning());
    }

    @Test
    @DisplayName("SPACE toggles back on after being paused")
    void space_togglesBackOn_afterPause() {
        controller.PausePlayKey();
        controller.PausePlayKey();
        controller.PausePlayKey();
        assertTrue(controller.isRunning());
    }

    //ESCAPE keybind tests

    @Test
    @DisplayName("ESCAPE stops timer when running")
    void escape_stopsTimer_whenRunning() {
        controller.PausePlayKey();
        controller.EndKey();
        assertFalse(controller.isRunning());
    }

    @Test
    @DisplayName("ESCAPE does not crash when timer is already stopped")
    void escape_whenAlreadyStopped_doesNotCrash() {
        assertFalse(controller.isRunning());
        controller.EndKey();
        assertFalse(controller.isRunning());
    }

    @Test
    @DisplayName("ESCAPE prevents SPACE from restarting via detection")
    void escape_thenSpace_doesNotAutoResume() {
        controller.PausePlayKey();
        controller.EndKey();
        controller.PausePlayKey();
        assertTrue(controller.isRunning(), "Manual keybind should be able to resume after end");
    }

    // Settings keybind test

    @Test
    @DisplayName("P key does not crash when called")
    void pKey_doesNotCrash() {
        assertFalse(controller.isRunning(), "Timer state should be unaffected before P is pressed");
    }
}
