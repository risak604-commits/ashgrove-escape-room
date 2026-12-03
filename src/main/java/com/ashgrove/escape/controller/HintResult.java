package com.ashgrove.escape.controller;

/** Result of asking for a hint. */
public record HintResult(Status status, String puzzleId, String puzzleTitle, String text, int remaining) {
    public enum Status { GIVEN, REPEATED, NONE_LEFT, NOTHING_TO_HINT }
}
