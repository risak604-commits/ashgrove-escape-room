package com.ashgrove.escape.puzzle;

import java.util.List;
import java.util.Random;

/**
 * N×N sliding tile puzzle. Tile values 1..N²-1 with 0 as the gap. The start position is made by
 * applying random legal moves to the solved board, so it is always solvable.
 */
public final class SlidingTilePuzzle extends AbstractPuzzle {
    private final int size;
    private final int shuffleMoves;
    private final long seed;
    private final int[] tiles;
    private int moves;

    public SlidingTilePuzzle(String id, String title, String prompt, List<String> hints,
                             int size, int shuffleMoves, long seed) {
        super(id, title, prompt, hints);
        if (size < 2) throw new IllegalArgumentException("size");
        this.size = size;
        this.shuffleMoves = Math.max(2, shuffleMoves);
        this.seed = seed;
        this.tiles = new int[size * size];
        shuffle();
    }

    @Override public PuzzleType type() { return PuzzleType.SLIDING_TILES; }

    public int size() { return size; }
    public int moves() { return moves; }
    public int tileAt(int index) { return tiles[index]; }
    public int[] tiles() { return tiles.clone(); }

    public int gapIndex() {
        for (int i = 0; i < tiles.length; i++) if (tiles[i] == 0) return i;
        throw new IllegalStateException("no gap");
    }

    public boolean canSlide(int index) {
        if (isSolved() || index < 0 || index >= tiles.length) return false;
        int g = gapIndex();
        int r1 = index / size, c1 = index % size, r2 = g / size, c2 = g % size;
        return Math.abs(r1 - r2) + Math.abs(c1 - c2) == 1;
    }

    /** Slides the tile at index into the gap. Returns true if it moved. */
    public boolean slide(int index) {
        if (!canSlide(index)) return false;
        int g = gapIndex();
        tiles[g] = tiles[index];
        tiles[index] = 0;
        moves++;
        if (isArrangementSolved()) markSolved();
        return true;
    }

    public boolean isArrangementSolved() {
        for (int i = 0; i < tiles.length - 1; i++) if (tiles[i] != i + 1) return false;
        return tiles[tiles.length - 1] == 0;
    }

    @Override
    public void markSolved() {
        super.markSolved();
        for (int i = 0; i < tiles.length - 1; i++) tiles[i] = i + 1;
        tiles[tiles.length - 1] = 0;
    }

    @Override
    public void reset() {
        super.reset();
        shuffle();
    }

    private void shuffle() {
        Random rnd = new Random(seed);
        do {
            for (int i = 0; i < tiles.length - 1; i++) tiles[i] = i + 1;
            tiles[tiles.length - 1] = 0;
            int last = -1;
            for (int m = 0; m < shuffleMoves; m++) {
                int g = gapIndex();
                int[] candidates = neighbours(g);
                int pick;
                do {
                    pick = candidates[rnd.nextInt(candidates.length)];
                } while (pick == last && candidates.length > 1);
                tiles[g] = tiles[pick];
                tiles[pick] = 0;
                last = g;
            }
        } while (isArrangementSolved());
        moves = 0;
    }

    private int[] neighbours(int index) {
        int r = index / size, c = index % size;
        int[] buf = new int[4];
        int n = 0;
        if (r > 0) buf[n++] = index - size;
        if (r < size - 1) buf[n++] = index + size;
        if (c > 0) buf[n++] = index - 1;
        if (c < size - 1) buf[n++] = index + 1;
        int[] out = new int[n];
        System.arraycopy(buf, 0, out, 0, n);
        return out;
    }
}
