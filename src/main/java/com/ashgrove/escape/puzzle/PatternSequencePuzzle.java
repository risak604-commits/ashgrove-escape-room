package com.ashgrove.escape.puzzle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A sequence with missing trailing elements. The player chooses tokens from a palette.
 * Tokens are plain strings: numbers, or symbol names when {@link #glyphs()} is true.
 */
public final class PatternSequencePuzzle extends AbstractPuzzle implements AnswerPuzzle {
    private final List<String> shown;
    private final List<String> answer;
    private final List<String> palette;
    private final boolean glyphs;

    public PatternSequencePuzzle(String id, String title, String prompt, List<String> hints,
                                 List<String> shown, List<String> answer, List<String> palette, boolean glyphs) {
        super(id, title, prompt, hints);
        this.shown = List.copyOf(shown);
        this.answer = List.copyOf(answer);
        this.palette = List.copyOf(palette);
        this.glyphs = glyphs;
        if (!this.palette.containsAll(this.answer)) {
            throw new IllegalArgumentException("palette must contain every answer token");
        }
    }

    @Override public PuzzleType type() { return PuzzleType.PATTERN_SEQUENCE; }

    public List<String> shown() { return shown; }
    public List<String> palette() { return palette; }
    public int blanks() { return answer.size(); }
    public boolean glyphs() { return glyphs; }

    /** Accepts tokens separated by commas or whitespace. */
    @Override
    public AttemptResult attempt(String answerText) {
        if (answerText == null) return AttemptResult.INVALID;
        List<String> parts = new ArrayList<>();
        for (String p : answerText.split("[,\\s]+")) if (!p.isBlank()) parts.add(p.trim());
        return attempt(parts);
    }

    public AttemptResult attempt(List<String> tokens) {
        if (isSolved()) return AttemptResult.ALREADY_SOLVED;
        if (tokens == null || tokens.size() != answer.size()) return AttemptResult.INVALID;
        for (String t : tokens) if (t == null || t.isBlank()) return AttemptResult.INVALID;
        List<String> upper = tokens.stream().map(t -> t.trim().toUpperCase()).toList();
        List<String> expected = answer.stream().map(String::toUpperCase).toList();
        return resolve(upper.equals(expected));
    }

    @Override
    public String toString() {
        return "Sequence" + Arrays.toString(shown.toArray());
    }
}
