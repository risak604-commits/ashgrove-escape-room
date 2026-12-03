package com.ashgrove.escape.controller;

/** Outcome of clicking a hotspot or combining items, for the view to present. */
public record InteractionResult(Kind kind, String message, String clueId, String itemId, String puzzleId) {

    public enum Kind {
        NOTHING, MESSAGE, LOCKED, CLUE, PICKED_UP, OPEN_PUZZLE, UNLOCKED, ITEM_USED, COMBINED, FAILED, EXIT
    }

    public static InteractionResult nothing() { return new InteractionResult(Kind.NOTHING, "", null, null, null); }
    public static InteractionResult message(String m) { return new InteractionResult(Kind.MESSAGE, m, null, null, null); }
    public static InteractionResult locked(String m) { return new InteractionResult(Kind.LOCKED, m, null, null, null); }
    public static InteractionResult failed(String m) { return new InteractionResult(Kind.FAILED, m, null, null, null); }
    public static InteractionResult clue(String clueId, String m) { return new InteractionResult(Kind.CLUE, m, clueId, null, null); }
    public static InteractionResult pickedUp(String itemId, String m) { return new InteractionResult(Kind.PICKED_UP, m, null, itemId, null); }
    public static InteractionResult openPuzzle(String puzzleId) { return new InteractionResult(Kind.OPEN_PUZZLE, "", null, null, puzzleId); }
    public static InteractionResult unlocked(String m) { return new InteractionResult(Kind.UNLOCKED, m, null, null, null); }
    public static InteractionResult itemUsed(String clueId, String m) { return new InteractionResult(Kind.ITEM_USED, m, clueId, null, null); }
    public static InteractionResult combined(String itemId, String m) { return new InteractionResult(Kind.COMBINED, m, null, itemId, null); }
    public static InteractionResult exit(String m) { return new InteractionResult(Kind.EXIT, m, null, null, null); }
}
