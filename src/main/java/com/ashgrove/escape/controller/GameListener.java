package com.ashgrove.escape.controller;

import com.ashgrove.escape.content.Reward;
import com.ashgrove.escape.puzzle.Puzzle;

/** Callbacks from the controller to the view. All methods are optional. */
public interface GameListener {
    default void puzzleSolved(Puzzle puzzle, Reward reward) { }
    default void mistakeMade() { }
    default void inventoryChanged() { }
    default void journalChanged(String clueId) { }
    default void flagsChanged() { }
    default void finalMinuteStarted() { }
    default void warningSecond(long remainingMillis) { }
    default void timeExpired() { }
    default void roomChanged(int roomIndex) { }
    default void gameWon() { }
}
