package com.ashgrove.escape.controller;

import com.ashgrove.escape.content.Hotspot;
import com.ashgrove.escape.content.HotspotAction;
import com.ashgrove.escape.controller.InteractionResult.Kind;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.model.Inventory;
import com.ashgrove.escape.model.ScoreBreakdown;
import com.ashgrove.escape.puzzle.AttemptResult;
import com.ashgrove.escape.puzzle.SlidingTilePuzzle;
import com.ashgrove.escape.puzzle.SlidingSolvabilityTestAccess;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Plays the whole game through the controller on every difficulty, as a careful player would. */
class FullPlaythroughTest {

    private static void examineEverything(GameController c) {
        for (Hotspot h : c.visibleHotspots()) {
            if (h.action() instanceof HotspotAction.Examine) {
                assertEquals(Kind.CLUE, c.interact(h.id(), null).kind(), h.id());
            }
            if (h.action() instanceof HotspotAction.PickUp) {
                assertEquals(Kind.PICKED_UP, c.interact(h.id(), null).kind(), h.id());
            }
        }
        assertTrue(c.state().inventory().items().size() <= Inventory.CAPACITY);
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void winFromStartToFinish(Difficulty d) {
        GameController c = GameController.newGame(d, 2026);
        boolean[] won = {false};
        c.addListener(new GameListener() {
            @Override public void gameWon() { won[0] = true; }
        });
        c.startTimer();

        // Chapter I
        examineEverything(c);
        assertEquals(AttemptResult.CORRECT, c.submitAnswer("study_safe", "3816"));
        assertEquals(AttemptResult.CORRECT, c.submitAnswer("study_cipher", "LIGHTHOUSE"));
        assertEquals(AttemptResult.CORRECT, c.submitSequence("study_spiral", List.of("13", "21")));
        assertEquals(Kind.COMBINED, c.combine("key_blade", "key_bow").kind());
        assertEquals(Kind.EXIT, c.interact("door", "brass_key").kind());
        assertTrue(c.enterNextRoom());
        c.resumeTimer();

        // Chapter II
        assertEquals(Kind.LOCKED, c.interact("vault", null).kind());
        assertEquals(Kind.LOCKED, c.interact("specimen", null).kind());
        examineEverything(c);
        assertEquals(Kind.MESSAGE, c.interact("chalkboard", null).kind(), "ink is invisible without UV");
        c.connectWire("lab_wiring", "RED", "III");
        c.connectWire("lab_wiring", "BLUE", "II");
        c.connectWire("lab_wiring", "YELLOW", "I");
        c.connectWire("lab_wiring", "GREEN", "IV");
        assertEquals(AttemptResult.CORRECT, c.verifyWiring("lab_wiring"));
        assertEquals(Kind.OPEN_PUZZLE, c.interact("specimen", null).kind());
        SlidingTilePuzzle tiles = (SlidingTilePuzzle) c.puzzle("lab_tiles").orElseThrow();
        for (int m : SlidingSolvabilityTestAccess.solve(tiles.tiles())) assertTrue(c.slideTile("lab_tiles", m));
        assertTrue(c.state().isSolved("lab_tiles"));
        assertEquals(Kind.COMBINED, c.combine("uv_bulb", "lamp_housing").kind());
        assertEquals(Kind.ITEM_USED, c.interact("chalkboard", "uv_lamp").kind());
        assertFalse(c.state().inventory().contains("uv_lamp"), "UV lamp is consumed");
        assertEquals(AttemptResult.CORRECT, c.submitAnswer("lab_vault", "792606"));
        assertEquals(Kind.EXIT, c.interact("tunnel", null).kind());
        assertTrue(c.enterNextRoom());
        c.resumeTimer();

        // Chapter III
        examineEverything(c);
        assertEquals(Kind.LOCKED, c.interact("sarcophagus", null).kind());
        assertEquals(AttemptResult.CORRECT, c.submitAnswer("tomb_riddle", "a map"));
        assertEquals(AttemptResult.CORRECT, c.submitSequence("tomb_glyphs", List.of("NIGHT", "SUNSET")));
        assertEquals(Kind.COMBINED, c.combine("golden_wings", "scarab_amulet").kind());
        assertEquals(Kind.UNLOCKED, c.interact("sarcophagus", "winged_scarab").kind());
        assertEquals(Kind.OPEN_PUZZLE, c.interact("sarcophagus", null).kind());
        assertEquals(AttemptResult.CORRECT, c.submitAnswer("tomb_seal", "4729"));
        assertEquals(Kind.EXIT, c.interact("chamber", null).kind());

        assertTrue(won[0]);
        assertTrue(c.state().isWon());
        assertEquals(12, c.state().solvedPuzzles().size());
        assertEquals(0, c.state().mistakes());
        ScoreBreakdown s = c.score();
        assertEquals(3, s.stars(), "a flawless instant run earns three stars");
        assertTrue(s.total() > 0 && s.total() <= s.maxPossible());
        long herringClues = c.state().journal().entries().stream()
                .filter(id -> c.clue(id).orElseThrow().redHerring()).count();
        assertEquals(d.redHerrings() ? 3 : 0, herringClues);
        assertFalse(c.enterNextRoom(), "nothing after the last room");
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void timeLimitsAndHintAllowancesMatchTheBrief(Difficulty d) {
        GameController c = GameController.newGame(d, 1);
        long minutes = c.state().timer().remainingMillis() / 60_000;
        switch (d) {
            case EASY -> { assertEquals(20, minutes); assertEquals(5, c.state().hintsRemaining()); }
            case MEDIUM -> { assertEquals(15, minutes); assertEquals(3, c.state().hintsRemaining()); }
            case HARD -> { assertEquals(10, minutes); assertEquals(1, c.state().hintsRemaining()); }
        }
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void everyPuzzleCanBeHintedUntilTheAllowanceRunsOut(Difficulty d) {
        GameController c = GameController.newGame(d, 3);
        int given = 0;
        for (int i = 0; i < 20; i++) {
            HintResult h = c.requestHint(null);
            if (h.status() == HintResult.Status.GIVEN) given++;
            assertNotNull(h.text());
        }
        assertEquals(d.hints(), given);
        assertEquals(0, c.state().hintsRemaining());
    }
}
