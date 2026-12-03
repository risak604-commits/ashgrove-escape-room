package com.ashgrove.escape.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameTimerTest {
    @Test
    void doesNotCountWhilePaused() {
        GameTimer t = new GameTimer(120_000);
        t.tick(1000);
        assertEquals(120_000, t.remainingMillis(), "not started yet");
        t.start();
        t.tick(200);
        t.pause();
        t.tick(200);
        assertEquals(119_800, t.remainingMillis());
        t.resume();
        t.tick(100);
        assertEquals(119_700, t.remainingMillis());
    }

    @Test
    void clampsLargeFrameGaps() {
        GameTimer t = new GameTimer(120_000);
        t.start();
        t.tick(30_000);
        assertEquals(120_000 - GameTimer.MAX_TICK_MILLIS, t.remainingMillis());
    }

    @Test
    void warnsOnceThenTicksEachSecondThenExpires() {
        GameTimer t = new GameTimer(61_000);
        t.start();
        int warnings = 0, seconds = 0;
        boolean expired = false;
        for (int i = 0; i < 2000 && !expired; i++) {
            switch (t.tick(50)) {
                case ENTERED_WARNING -> warnings++;
                case SECOND_ELAPSED_IN_WARNING -> seconds++;
                case EXPIRED -> expired = true;
                default -> { }
            }
        }
        assertEquals(1, warnings);
        assertTrue(seconds >= 58 && seconds <= 60, "about one tick per second, got " + seconds);
        assertTrue(expired);
        assertTrue(t.isExpired());
        assertFalse(t.isRunning());
        assertEquals("0:00", t.format());
    }

    @Test
    void formatsRoundingUp() {
        assertEquals("15:00", GameTimer.format(900_000));
        assertEquals("0:01", GameTimer.format(1));
        assertEquals("1:05", GameTimer.format(64_001));
    }
}
