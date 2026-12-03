package com.ashgrove.escape.model;

import java.util.List;
import java.util.Set;

/** Immutable, persistence-friendly copy of a game in progress. */
public record GameSnapshot(
        Difficulty difficulty,
        int roomIndex,
        long remainingMillis,
        int hintsUsed,
        int mistakes,
        Set<String> solvedPuzzles,
        List<String> inventorySlots,
        List<String> journal,
        Set<String> flags,
        long seed) {

    public GameSnapshot {
        solvedPuzzles = Set.copyOf(solvedPuzzles);
        inventorySlots = List.copyOf(inventorySlots);
        journal = List.copyOf(journal);
        flags = Set.copyOf(flags);
    }
}
