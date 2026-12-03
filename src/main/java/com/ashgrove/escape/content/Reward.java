package com.ashgrove.escape.content;

import java.util.List;

/** What the player receives when a puzzle is solved. */
public record Reward(List<String> items, List<String> clues, List<String> flags, String message) {
    public Reward {
        items = List.copyOf(items);
        clues = List.copyOf(clues);
        flags = List.copyOf(flags);
    }

    public static Reward message(String message) {
        return new Reward(List.of(), List.of(), List.of(), message);
    }
}
