package com.ashgrove.escape.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScoreCalculatorTest {
    @Test
    void perfectRunEarnsThreeStars() {
        ScoreBreakdown s = ScoreCalculator.calculate(Difficulty.MEDIUM, 12, 12, 600_000, 0, 0, true);
        assertEquals(6000, s.puzzlePoints());
        assertEquals(2400, s.timeBonus());
        assertEquals((int) Math.round(8400 * 1.5), s.total());
        assertEquals(3, s.stars());
    }

    @Test
    void penaltiesReduceScoreAndStarsButNeverBelowZero() {
        ScoreBreakdown good = ScoreCalculator.calculate(Difficulty.EASY, 12, 12, 300_000, 0, 0, true);
        ScoreBreakdown worse = ScoreCalculator.calculate(Difficulty.EASY, 12, 12, 300_000, 3, 6, true);
        assertEquals(good.total() - 3 * 300 - 6 * 75, worse.total());
        assertTrue(worse.stars() <= good.stars());
        ScoreBreakdown awful = ScoreCalculator.calculate(Difficulty.EASY, 0, 12, 0, 5, 100, true);
        assertEquals(0, awful.total());
        assertEquals(1, awful.stars());
    }

    @Test
    void losingGivesNoTimeBonusAndNoStars() {
        ScoreBreakdown s = ScoreCalculator.calculate(Difficulty.HARD, 5, 12, 0, 0, 0, false);
        assertEquals(0, s.timeBonus());
        assertEquals(0, s.stars());
        assertEquals(5000, s.total());
    }
}
