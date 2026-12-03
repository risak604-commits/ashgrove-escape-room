package com.ashgrove.escape.controller;

import com.ashgrove.escape.content.StudyRoom;
import com.ashgrove.escape.controller.InteractionResult.Kind;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.puzzle.AttemptResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Plays the Detective's Study end to end through the controller, as the UI would. */
class StudyRoomTest {
    private GameController c;

    @BeforeEach
    void setUp() {
        c = GameController.newGame(Difficulty.MEDIUM, 1);
        c.startTimer();
    }

    @Test
    void cluesAreRecordedInTheJournal() {
        assertEquals(Kind.CLUE, c.interact("note", null).kind());
        assertEquals(Kind.CLUE, c.interact("bookshelf", null).kind());
        assertTrue(c.state().journal().contains("study_note"));
        assertTrue(c.state().journal().contains("study_books"));
    }

    @Test
    void diaryIsLockedUntilTheSafeIsOpen() {
        assertEquals(Kind.LOCKED, c.interact("diary", null).kind());
        assertEquals(Kind.OPEN_PUZZLE, c.interact("safe", null).kind());
        assertEquals(AttemptResult.CORRECT, c.submitAnswer("study_safe", "3816"));
        assertTrue(c.state().inventory().contains("key_blade"));
        assertTrue(c.state().journal().contains("study_letter"));
        assertEquals(Kind.OPEN_PUZZLE, c.interact("diary", null).kind());
    }

    @Test
    void wrongAnswersCountAsMistakesButIncompleteInputDoesNot() {
        assertEquals(AttemptResult.INCORRECT, c.submitAnswer("study_safe", "1931"));
        assertEquals(AttemptResult.INVALID, c.submitAnswer("study_safe", "12"));
        assertEquals(1, c.state().mistakes());
    }

    @Test
    void doorNeedsKeyAndAllPuzzles() {
        assertEquals(Kind.LOCKED, c.interact("door", null).kind());
        c.interact("coat", null);
        c.submitAnswer("study_safe", "3816");
        assertEquals(Kind.COMBINED, c.combine("key_bow", "key_blade").kind());
        assertTrue(c.state().inventory().contains("brass_key"));
        InteractionResult early = c.interact("door", "brass_key");
        assertEquals(Kind.UNLOCKED, early.kind(), "door unlocks but two puzzles remain");
        assertTrue(early.message().contains("2 of 4") || early.message().contains("of 4"));
        assertFalse(c.isExitReached());
        c.submitAnswer("study_cipher", "lighthouse");
        c.submitSequence("study_spiral", List.of("13", "21"));
        assertEquals(Kind.EXIT, c.interact("door", null).kind());
        assertTrue(c.isExitReached());
        assertFalse(c.state().timer().isRunning(), "timer pauses for the transition");
        assertTrue(c.enterNextRoom());
        assertEquals("lab", c.currentRoom().id());
    }

    @Test
    void wrongItemCombinationIsAMistake() {
        c.interact("coat", null);
        c.submitAnswer("study_safe", "3816");
        c.submitSequence("study_spiral", List.of("13", "21"));
        assertEquals(Kind.FAILED, c.combine("key_bow", "lighthouse_map").kind());
        assertEquals(1, c.state().mistakes());
    }

    @Test
    void hintsAreProgressiveAndLimited() {
        HintResult h1 = c.requestHint("study_safe");
        assertEquals(HintResult.Status.GIVEN, h1.status());
        HintResult h2 = c.requestHint("study_safe");
        assertEquals(HintResult.Status.GIVEN, h2.status());
        assertNotEquals(h1.text(), h2.text());
        HintResult again = c.requestHint("study_safe");
        assertEquals(HintResult.Status.REPEATED, again.status(), "no charge for repeating the last hint");
        assertEquals(1, c.state().hintsRemaining());
        c.requestHint("study_spiral");
        assertEquals(HintResult.Status.NONE_LEFT, c.requestHint("study_cipher").status());
        assertEquals(3, c.state().hintsUsed());
    }

    @Test
    void redHerringsOnlyOnHard() {
        assertTrue(c.currentRoom().hotspot("sticky").isEmpty());
        GameController hard = GameController.newGame(Difficulty.HARD, 1);
        assertTrue(hard.visibleHotspots().stream().anyMatch(h -> h.id().equals("sticky")));
        hard.interact("rusty", null);
        assertEquals(Kind.FAILED, hard.interact("door", "rusty_key").kind());
    }

    @Test
    void pickedUpItemsDisappearFromTheRoom() {
        assertEquals(Kind.PICKED_UP, c.interact("coat", null).kind());
        assertTrue(c.visibleHotspots().stream().noneMatch(h -> h.id().equals("coat")));
        assertEquals(Kind.NOTHING, c.interact("coat", null).kind());
    }

    @Test
    void timeRunningOutLosesTheGame() {
        boolean[] expired = {false};
        c.addListener(new GameListener() {
            @Override public void timeExpired() { expired[0] = true; }
        });
        for (int i = 0; i < 15 * 60 * 4 + 10; i++) c.tick(250);
        assertTrue(expired[0]);
        assertTrue(c.state().isLost());
        assertEquals(Kind.NOTHING, c.interact("note", null).kind(), "no interaction after the game ends");
    }

    @Test
    void safeOpenFlagIsSet() {
        c.submitAnswer("study_safe", "3816");
        assertTrue(c.state().hasFlag(StudyRoom.SAFE_OPEN));
    }
}
