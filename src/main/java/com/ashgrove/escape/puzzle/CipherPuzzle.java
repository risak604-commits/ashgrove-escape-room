package com.ashgrove.escape.puzzle;

import java.util.List;

/** A Caesar-shift cipher: the player decodes a message and enters a key word from it. */
public final class CipherPuzzle extends AbstractPuzzle implements AnswerPuzzle {
    private final String ciphertext;
    private final int shift;
    private final String answer;

    public CipherPuzzle(String id, String title, String prompt, List<String> hints,
                        String plaintext, int shift, String answer) {
        super(id, title, prompt, hints);
        this.shift = Math.floorMod(shift, 26);
        this.ciphertext = encode(plaintext, this.shift);
        this.answer = normalize(answer);
        if (!normalize(plaintext).contains(this.answer)) {
            throw new IllegalArgumentException("answer must appear in the plaintext");
        }
    }

    @Override public PuzzleType type() { return PuzzleType.CIPHER; }

    public String ciphertext() { return ciphertext; }
    public int shift() { return shift; }

    @Override
    public AttemptResult attempt(String guess) {
        if (isSolved()) return AttemptResult.ALREADY_SOLVED;
        String g = normalize(guess);
        if (g.isEmpty()) return AttemptResult.INVALID;
        return resolve(g.equals(answer));
    }

    public static String encode(String text, int shift) {
        StringBuilder b = new StringBuilder(text.length());
        int s = Math.floorMod(shift, 26);
        for (char c : text.toCharArray()) {
            if (c >= 'A' && c <= 'Z') b.append((char) ('A' + (c - 'A' + s) % 26));
            else if (c >= 'a' && c <= 'z') b.append((char) ('a' + (c - 'a' + s) % 26));
            else b.append(c);
        }
        return b.toString();
    }

    public static String decode(String text, int shift) {
        return encode(text, 26 - Math.floorMod(shift, 26));
    }
}
