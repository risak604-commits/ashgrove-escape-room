package com.ashgrove.escape.model;

import java.time.LocalDate;

/** One leaderboard row. */
public record HighScore(String name, int score, int stars, Difficulty difficulty,
                        long remainingMillis, LocalDate date) {
}
