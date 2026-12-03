package com.ashgrove.escape.puzzle;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PuzzleTest {
    private static final List<String> H = List.of("h1", "h2");

    @Test
    void numberLock() {
        NumberLockPuzzle p = new NumberLockPuzzle("n", "N", "p", H, "3816");
        assertEquals(AttemptResult.INVALID, p.attempt("38"));
        assertEquals(AttemptResult.INCORRECT, p.attempt("1931"));
        assertEquals(AttemptResult.CORRECT, p.attempt("3 8 1 6"));
        assertTrue(p.isSolved());
        assertEquals(AttemptResult.ALREADY_SOLVED, p.attempt("3816"));
    }

    @Test
    void cipherRoundTripAndAnswer() {
        assertEquals("VHDUFK", CipherPuzzle.encode("SEARCH", 3));
        assertEquals("SEARCH", CipherPuzzle.decode("VHDUFK", 3));
        assertEquals("abc XYZ!", CipherPuzzle.decode(CipherPuzzle.encode("abc XYZ!", 29), 29));
        CipherPuzzle c = new CipherPuzzle("c", "C", "p", H, "SEARCH BENEATH THE LIGHTHOUSE", 3, "LIGHTHOUSE");
        assertEquals("VHDUFK EHQHDWK WKH OLJKWKRXVH", c.ciphertext());
        assertEquals(AttemptResult.INVALID, c.attempt("  "));
        assertEquals(AttemptResult.INCORRECT, c.attempt("OLJKWKRXVH"));
        assertEquals(AttemptResult.CORRECT, c.attempt(" lighthouse "));
    }

    @Test
    void riddleIgnoresArticlesAndCase() {
        RiddlePuzzle r = new RiddlePuzzle("r", "R", "p", H, "?", List.of("MAP", "CHART"));
        assertEquals(AttemptResult.INCORRECT, r.attempt("globe"));
        assertEquals(AttemptResult.CORRECT, r.attempt("A map."));
    }

    @Test
    void sequence() {
        PatternSequencePuzzle s = new PatternSequencePuzzle("s", "S", "p", H,
                List.of("1", "1", "2", "3", "5", "8"), List.of("13", "21"), List.of("11", "13", "21", "34"), false);
        assertEquals(AttemptResult.INVALID, s.attempt(List.of("13")));
        assertEquals(AttemptResult.INCORRECT, s.attempt(List.of("21", "13")));
        assertEquals(AttemptResult.CORRECT, s.attempt("13, 21"));
        assertThrows(IllegalArgumentException.class, () -> new PatternSequencePuzzle("x", "X", "p", H,
                List.of("1"), List.of("2"), List.of("3"), false));
    }

    @Test
    void combinationIsOrderInsensitive() {
        CombinationPuzzle c = new CombinationPuzzle("k", "K", "p", H, "a", "b", "ab");
        assertTrue(c.matches("b", "a"));
        assertEquals(AttemptResult.INCORRECT, c.combine("a", "c"));
        assertEquals(AttemptResult.CORRECT, c.combine("b", "a"));
    }

    @Test
    void wiringMovesWiresOffOccupiedTerminals() {
        WiringPuzzle w = new WiringPuzzle("w", "W", "p", H, List.of("RED", "BLUE"), List.of("I", "II"),
                Map.of("RED", "II", "BLUE", "I"));
        assertEquals(AttemptResult.INVALID, w.verify());
        w.connect("RED", "I");
        w.connect("BLUE", "I");
        assertNull(w.terminalOf("RED"), "RED was unplugged when BLUE took terminal I");
        w.connect("RED", "II");
        assertEquals(AttemptResult.CORRECT, w.verify(), "RED on II and BLUE on I is the solution");
    }

    @Test
    void wiringSolves() {
        WiringPuzzle w = new WiringPuzzle("w", "W", "p", H, List.of("RED", "BLUE"), List.of("I", "II"),
                Map.of("RED", "II", "BLUE", "I"));
        w.connect("RED", "I");
        w.connect("BLUE", "II");
        assertEquals(AttemptResult.INCORRECT, w.verify());
        assertEquals(0, w.correctCount());
        w.connect("RED", "II");
        w.connect("BLUE", "I");
        assertEquals(AttemptResult.CORRECT, w.verify());
    }

    @Test
    void slidingStartsShuffledAndOnlyMovesNeighbours() {
        SlidingTilePuzzle s = new SlidingTilePuzzle("t", "T", "p", H, 3, 30, 42);
        assertFalse(s.isArrangementSolved());
        int gap = s.gapIndex();
        int far = (gap + 4) % 9;
        if (!s.canSlide(far)) assertFalse(s.slide(far));
        assertEquals(0, s.moves());
        int[] before = s.tiles();
        SlidingTilePuzzle again = new SlidingTilePuzzle("t", "T", "p", H, 3, 30, 42);
        assertArrayEquals(before, again.tiles(), "same seed, same shuffle");
    }
}
