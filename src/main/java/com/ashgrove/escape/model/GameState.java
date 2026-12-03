package com.ashgrove.escape.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

/** Mutable state of a run. Owned and mutated only by the GameController. */
public final class GameState {
    private final Difficulty difficulty;
    private final GameTimer timer;
    private final Inventory inventory = new Inventory();
    private final Journal journal = new Journal();
    private final Set<String> flags = new HashSet<>();
    private final Set<String> solvedPuzzles = new LinkedHashSet<>();
    private final long seed;
    private int roomIndex;
    private int hintsUsed;
    private int mistakes;
    private boolean won;
    private boolean lost;

    public GameState(Difficulty difficulty, long remainingMillis, long seed) {
        this.difficulty = difficulty;
        this.timer = new GameTimer(remainingMillis);
        this.seed = seed;
    }

    public Difficulty difficulty() { return difficulty; }
    public GameTimer timer() { return timer; }
    public Inventory inventory() { return inventory; }
    public Journal journal() { return journal; }
    public long seed() { return seed; }

    public int roomIndex() { return roomIndex; }
    public void setRoomIndex(int i) { roomIndex = i; }

    public int hintsUsed() { return hintsUsed; }
    public int hintsRemaining() { return Math.max(0, difficulty.hints() - hintsUsed); }
    public void useHint() { hintsUsed++; }
    public void setHintsUsed(int n) { hintsUsed = Math.max(0, n); }

    public int mistakes() { return mistakes; }
    public void addMistake() { mistakes++; }
    public void setMistakes(int n) { mistakes = Math.max(0, n); }

    public boolean hasFlag(String f) { return f == null || flags.contains(f); }
    public void setFlag(String f) { if (f != null) flags.add(f); }
    public Set<String> flags() { return Collections.unmodifiableSet(flags); }

    public boolean isSolved(String puzzleId) { return solvedPuzzles.contains(puzzleId); }
    public void markSolved(String puzzleId) { solvedPuzzles.add(puzzleId); }
    public Set<String> solvedPuzzles() { return Collections.unmodifiableSet(solvedPuzzles); }

    /** Hint levels are stored as flags ("hint.<puzzle>.<n>") so they survive save/load. */
    public int hintLevel(String puzzleId) {
        int level = 0;
        while (flags.contains("hint." + puzzleId + "." + (level + 1))) level++;
        return level;
    }

    public void setHintLevel(String puzzleId, int level) {
        for (int i = 1; i <= level; i++) flags.add("hint." + puzzleId + "." + i);
    }

    public boolean isWon() { return won; }
    public void setWon() { won = true; timer.pause(); }
    public boolean isLost() { return lost; }
    public void setLost() { lost = true; timer.pause(); }
    public boolean isOver() { return won || lost; }
}
