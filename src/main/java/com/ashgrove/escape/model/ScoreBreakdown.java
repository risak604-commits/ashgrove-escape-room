package com.ashgrove.escape.model;

/** Itemised score so the result screen can show exactly where points came from. */
public record ScoreBreakdown(
        int puzzlePoints,
        int timeBonus,
        double multiplier,
        int hintPenalty,
        int mistakePenalty,
        int total,
        int maxPossible,
        int stars) {
}
