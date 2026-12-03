package com.ashgrove.escape.content;

/** What happens when the player clicks (or uses an item on) a hotspot. */
public sealed interface HotspotAction {

    /** Read a clue; it is recorded in the journal. */
    record Examine(String clueId) implements HotspotAction { }

    /** Pick up an item. The hotspot disappears once taken. */
    record PickUp(String itemId, String message) implements HotspotAction { }

    /**
     * Open a puzzle. If {@code requiresFlag} is not yet set, the player sees {@code lockedMessage};
     * using {@code unlockItem} on the hotspot sets the flag (and consumes the item).
     */
    record OpenPuzzle(String puzzleId, String requiresFlag, String lockedMessage,
                      String unlockItem, String unlockMessage) implements HotspotAction {
        public OpenPuzzle(String puzzleId) {
            this(puzzleId, null, null, null, null);
        }

        public OpenPuzzle(String puzzleId, String requiresFlag, String lockedMessage) {
            this(puzzleId, requiresFlag, lockedMessage, null, null);
        }
    }

    /**
     * Use an item on the hotspot. Before use, clicking shows {@code beforeMessage}. Using the item
     * sets {@code flag}, optionally consumes it, and reveals {@code revealedClueId}.
     */
    record UseItem(String itemId, String flag, String beforeMessage, String revealedClueId,
                   boolean consume) implements HotspotAction { }

    /** Leave the room. Optionally needs an item to unlock; always needs every room puzzle solved. */
    record Exit(String requiredItem, String lockedMessage, String unlockMessage) implements HotspotAction { }
}
