package com.ashgrove.escape.puzzle;

import java.util.List;

/** A dial lock opened by an exact digit code. */
public final class NumberLockPuzzle extends AbstractPuzzle implements AnswerPuzzle {
    private final String code;

    public NumberLockPuzzle(String id, String title, String prompt, List<String> hints, String code) {
        super(id, title, prompt, hints);
        if (code == null || code.isEmpty() || !code.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("code must be digits");
        }
        this.code = code;
    }

    @Override public PuzzleType type() { return PuzzleType.NUMBER_LOCK; }

    public int digits() { return code.length(); }

    @Override
    public AttemptResult attempt(String answer) {
        if (isSolved()) return AttemptResult.ALREADY_SOLVED;
        String digits = answer == null ? "" : answer.replaceAll("[^0-9]", "");
        if (digits.length() != code.length()) return AttemptResult.INVALID;
        return resolve(digits.equals(code));
    }
}
