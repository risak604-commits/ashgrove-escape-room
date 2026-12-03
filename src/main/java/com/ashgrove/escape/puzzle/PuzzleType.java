package com.ashgrove.escape.puzzle;

/** The kinds of puzzle the engine supports. */
public enum PuzzleType {
    NUMBER_LOCK("Number Lock"),
    CIPHER("Cipher"),
    PATTERN_SEQUENCE("Pattern Sequence"),
    RIDDLE("Riddle"),
    ITEM_COMBINATION("Item Combination"),
    WIRING("Wiring"),
    SLIDING_TILES("Sliding Tiles");

    private final String label;

    PuzzleType(String label) { this.label = label; }

    public String label() { return label; }
}
