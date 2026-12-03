package com.ashgrove.escape.puzzle;

/** A puzzle solved by submitting a single textual answer. */
public interface AnswerPuzzle extends Puzzle {
    AttemptResult attempt(String answer);
}
