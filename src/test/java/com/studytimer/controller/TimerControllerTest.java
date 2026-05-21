package com.studytimer.controller;

import com.studytimer.TimerLogic;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for TimerLogic.
 * Written in TDD style - each test defines expected behaviour
 * that the implementation must satisfy.
 */
public class TimerControllerTest {

    private TimerLogic logic;

    @BeforeEach
    void setUp() {
        // Create a fresh TimerLogic before each test
        logic = new TimerLogic();
    }

    @Test
    void timerIsNotRunningOnStart() {
        // Timer should not be running when first created
        assertFalse(logic.isRunning());
    }

    @Test
    void toggleStartsTimerWhenStopped() {
        // Pressing toggle when stopped should start the timer
        logic.toggle();
        assertTrue(logic.isRunning());
    }

    @Test
    void togglePausesTimerWhenRunning() {
        // Pressing toggle when running should pause the timer
        logic.toggle(); // start
        logic.toggle(); // pause
        assertFalse(logic.isRunning());
    }

    @Test
    void manualOverrideSetAfterPause() {
        // After manually pausing, manualOverride should be true
        logic.toggle(); // start
        logic.toggle(); // pause
        assertTrue(logic.isManualOverride());
    }

    @Test
    void manualOverrideClearedAfterResume() {
        // After resuming, manualOverride should be false
        logic.toggle(); // start
        logic.toggle(); // pause
        logic.toggle(); // resume
        assertFalse(logic.isManualOverride());
    }

    @Test
    void endSessionResetsTimer() {
        // End session should reset elapsed seconds to 0
        logic.toggle(); // start
        logic.tick();
        logic.tick();
        logic.endSession();
        assertEquals(0, logic.getElapsedSeconds());
    }

    @Test
    void endSessionStopsTimer() {
        // End session should stop the timer
        logic.toggle(); // start
        logic.endSession();
        assertFalse(logic.isRunning());
    }

    @Test
    void sessionEndedFlagPreventsAutoStart() {
        // After ending, face detection should not restart the timer
        logic.endSession();
        logic.handleDetection(true); // face detected
        assertFalse(logic.isRunning());
    }

    @Test
    void faceDetectionStartsTimer() {
        // Timer should start when face is detected after session has been started
        logic.start(); // user must press start first
        logic.handleDetection(true);
        assertTrue(logic.isRunning());
    }

    @Test
    void timerFormatsZeroCorrectly() {
        // Timer at zero should show 00:00:00
        assertEquals("00:00:00", logic.formatTime());
    }

    @Test
    void timerFormatsOneHourCorrectly() {
        // 3661 seconds should format as 01:01:01
        for (int i = 0; i < 3661; i++) {
            logic.start();
            logic.tick();
        }
        assertEquals("01:01:01", logic.formatTime());
    }

    @Test
    void manualOverridePreventsAutoResume() {
        // When manually paused, face detection should not resume timer
        logic.toggle(); // start
        logic.toggle(); // manual pause
        logic.handleDetection(true); // face detected
        assertFalse(logic.isRunning()); // should still be paused
    }
}