package com.ashgrove.escape.puzzle;

import java.util.List;
import java.util.Objects;

/** Shared bookkeeping for puzzles. */
public abstract class AbstractPuzzle implements Puzzle {
    private final String id;
    private final String title;
    private final String prompt;
    private final List<String> hints;
    private boolean solved;

    protected AbstractPuzzle(String id, String title, String prompt, List<String> hints) {
        this.id = Objects.requireNonNull(id);
        this.title = Objects.requireNonNull(title);
        this.prompt = Objects.requireNonNull(prompt);
        this.hints = List.copyOf(hints);
        if (this.hints.isEmpty()) throw new IllegalArgumentException("puzzle " + id + " needs at least one hint");
    }

    @Override public String id() { return id; }
    @Override public String title() { return title; }
    @Override public String prompt() { return prompt; }
    @Override public List<String> hints() { return hints; }
    @Override public boolean isSolved() { return solved; }
    @Override public void markSolved() { solved = true; }
    @Override public void reset() { solved = false; }

    /** Upper-cases and strips everything but letters and digits. */
    protected static String normalize(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder();
        for (char c : s.toUpperCase().toCharArray()) {
            if (Character.isLetterOrDigit(c)) b.append(c);
        }
        return b.toString();
    }

    /** Helper for answer puzzles: records success and maps a boolean to a result. */
    protected AttemptResult resolve(boolean correct) {
        if (correct) {
            markSolved();
            return AttemptResult.CORRECT;
        }
        return AttemptResult.INCORRECT;
    }
}
