package com.ashgrove.escape.puzzle;

import java.util.List;

/** Exposes the test solver to other test packages. */
public final class SlidingSolvabilityTestAccess {
    private SlidingSolvabilityTestAccess() {
    }

    public static List<Integer> solve(int[] tiles) {
        return SlidingSolvabilityTest.solve(tiles);
    }
}
