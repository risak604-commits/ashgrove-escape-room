package com.ashgrove.escape.puzzle;

/** Outcome of an attempt. INVALID means incomplete input and is never counted as a mistake. */
public enum AttemptResult {
    CORRECT, INCORRECT, INVALID, ALREADY_SOLVED;

    public boolean isMistake() { return this == INCORRECT; }
}
