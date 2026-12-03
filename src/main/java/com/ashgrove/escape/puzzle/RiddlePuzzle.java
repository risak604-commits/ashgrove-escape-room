package com.ashgrove.escape.puzzle;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** A spoken riddle; accepts any of several equivalent answers. Leading articles are ignored. */
public final class RiddlePuzzle extends AbstractPuzzle implements AnswerPuzzle {
    private final String riddle;
    private final Set<String> accepted;

    public RiddlePuzzle(String id, String title, String prompt, List<String> hints,
                        String riddle, List<String> acceptedAnswers) {
        super(id, title, prompt, hints);
        this.riddle = riddle;
        this.accepted = acceptedAnswers.stream().map(RiddlePuzzle::canonical).collect(Collectors.toUnmodifiableSet());
        if (accepted.isEmpty()) throw new IllegalArgumentException("no answers");
    }

    @Override public PuzzleType type() { return PuzzleType.RIDDLE; }

    public String riddle() { return riddle; }

    @Override
    public AttemptResult attempt(String answer) {
        if (isSolved()) return AttemptResult.ALREADY_SOLVED;
        String c = canonical(answer);
        if (c.isEmpty()) return AttemptResult.INVALID;
        return resolve(accepted.contains(c));
    }

    static String canonical(String s) {
        if (s == null) return "";
        String t = s.trim().toUpperCase();
        for (String article : new String[]{"A ", "AN ", "THE "}) {
            if (t.startsWith(article)) {
                t = t.substring(article.length());
                break;
            }
        }
        return normalize(t);
    }
}
