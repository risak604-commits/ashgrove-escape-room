package com.ashgrove.escape.model;

/** Pure scoring rules. */
public final class ScoreCalculator {
    public static final int POINTS_PER_PUZZLE = 500;
    public static final int POINTS_PER_SECOND = 4;
    public static final int HINT_PENALTY = 300;
    public static final int MISTAKE_PENALTY = 75;
    public static final double THREE_STAR_RATIO = 0.70;
    public static final double TWO_STAR_RATIO = 0.50;

    private ScoreCalculator() {
    }

    public static ScoreBreakdown calculate(Difficulty difficulty, int puzzlesSolved, int totalPuzzles,
                                           long remainingMillis, int hintsUsed, int mistakes, boolean won) {
        int puzzlePoints = Math.max(0, puzzlesSolved) * POINTS_PER_PUZZLE;
        int timeBonus = won ? (int) (Math.max(0, remainingMillis) / 1000) * POINTS_PER_SECOND : 0;
        double mult = difficulty.multiplier();
        int hintPenalty = Math.max(0, hintsUsed) * HINT_PENALTY;
        int mistakePenalty = Math.max(0, mistakes) * MISTAKE_PENALTY;
        int gross = (int) Math.round((puzzlePoints + timeBonus) * mult);
        int total = Math.max(0, gross - hintPenalty - mistakePenalty);
        int max = (int) Math.round((totalPuzzles * POINTS_PER_PUZZLE
                + (difficulty.timeLimitMillis() / 1000) * POINTS_PER_SECOND) * mult);
        int stars = won ? stars(total, max) : 0;
        return new ScoreBreakdown(puzzlePoints, timeBonus, mult, hintPenalty, mistakePenalty, total, max, stars);
    }

    public static int stars(int total, int max) {
        if (max <= 0) return 1;
        double r = (double) total / max;
        if (r >= THREE_STAR_RATIO) return 3;
        if (r >= TWO_STAR_RATIO) return 2;
        return 1;
    }
}
