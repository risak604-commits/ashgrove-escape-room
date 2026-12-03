package com.ashgrove.escape.model;

/** Difficulty presets: time limit, hint allowance, red herrings and score multiplier. */
public enum Difficulty {
    EASY("Easy", 20, 5, false, 1.0, true,
            "20 minutes · 5 hints · Glinting clues guide the eye"),
    MEDIUM("Medium", 15, 3, false, 1.5, false,
            "15 minutes · 3 hints · The classic investigation"),
    HARD("Hard", 10, 1, true, 2.0, false,
            "10 minutes · 1 hint · False leads planted in every room");

    private final String label;
    private final int minutes;
    private final int hints;
    private final boolean redHerrings;
    private final double multiplier;
    private final boolean sparkles;
    private final String blurb;

    Difficulty(String label, int minutes, int hints, boolean redHerrings, double multiplier,
               boolean sparkles, String blurb) {
        this.label = label;
        this.minutes = minutes;
        this.hints = hints;
        this.redHerrings = redHerrings;
        this.multiplier = multiplier;
        this.sparkles = sparkles;
        this.blurb = blurb;
    }

    public String label() { return label; }
    public int minutes() { return minutes; }
    public long timeLimitMillis() { return minutes * 60_000L; }
    public int hints() { return hints; }
    public boolean redHerrings() { return redHerrings; }
    public double multiplier() { return multiplier; }
    public boolean sparkles() { return sparkles; }
    public String blurb() { return blurb; }

    /** Lenient parse used when reading saves; returns null on unknown values. */
    public static Difficulty parse(String s) {
        if (s == null) return null;
        for (Difficulty d : values()) {
            if (d.name().equalsIgnoreCase(s.trim())) return d;
        }
        return null;
    }
}
