package com.ashgrove.escape.puzzle;

import java.util.List;

/** Solved by combining two specific inventory items into a result item. */
public final class CombinationPuzzle extends AbstractPuzzle {
    private final String itemA;
    private final String itemB;
    private final String result;

    public CombinationPuzzle(String id, String title, String prompt, List<String> hints,
                             String itemA, String itemB, String result) {
        super(id, title, prompt, hints);
        this.itemA = itemA;
        this.itemB = itemB;
        this.result = result;
    }

    @Override public PuzzleType type() { return PuzzleType.ITEM_COMBINATION; }

    public String itemA() { return itemA; }
    public String itemB() { return itemB; }
    public String result() { return result; }

    /** Order-insensitive match. */
    public boolean matches(String a, String b) {
        return (itemA.equals(a) && itemB.equals(b)) || (itemA.equals(b) && itemB.equals(a));
    }

    /** Attempts the combination; marks solved when the right pair is used. */
    public AttemptResult combine(String a, String b) {
        if (isSolved()) return AttemptResult.ALREADY_SOLVED;
        if (matches(a, b)) {
            markSolved();
            return AttemptResult.CORRECT;
        }
        return AttemptResult.INCORRECT;
    }
}
