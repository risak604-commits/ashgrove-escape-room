package com.ashgrove.escape.puzzle;

import java.util.List;

/** Common contract for every puzzle. Implementations hold their own interaction state. */
public interface Puzzle {
    String id();
    String title();
    PuzzleType type();
    /** Short instruction shown above the puzzle. */
    String prompt();
    /** Progressive hints, gentlest first. */
    List<String> hints();
    boolean isSolved();
    /** Forces the solved state (used by save restore and by combination puzzles). */
    void markSolved();
    /** Restores the unsolved starting state. */
    void reset();
}
