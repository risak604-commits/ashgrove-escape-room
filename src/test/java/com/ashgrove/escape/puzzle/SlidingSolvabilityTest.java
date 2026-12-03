package com.ashgrove.escape.puzzle;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Solves shuffled boards with breadth-first search, then replays the solution through the puzzle API. */
class SlidingSolvabilityTest {

    static List<Integer> solve(int[] start) {
        String goal = "123456780";
        String s0 = key(start);
        Map<String, String> parent = new HashMap<>();
        Map<String, Integer> moveIdx = new HashMap<>();
        ArrayDeque<String> q = new ArrayDeque<>();
        parent.put(s0, null);
        q.add(s0);
        while (!q.isEmpty()) {
            String s = q.poll();
            if (s.equals(goal)) break;
            int g = s.indexOf('0');
            int r = g / 3, c = g % 3;
            int[][] nb = {{r - 1, c}, {r + 1, c}, {r, c - 1}, {r, c + 1}};
            for (int[] n : nb) {
                if (n[0] < 0 || n[0] > 2 || n[1] < 0 || n[1] > 2) continue;
                int idx = n[0] * 3 + n[1];
                char[] ch = s.toCharArray();
                ch[g] = ch[idx];
                ch[idx] = '0';
                String ns = new String(ch);
                if (!parent.containsKey(ns)) {
                    parent.put(ns, s);
                    moveIdx.put(ns, idx);
                    q.add(ns);
                }
            }
        }
        assertTrue(parent.containsKey(goal), "board must be solvable");
        java.util.LinkedList<Integer> path = new java.util.LinkedList<>();
        for (String s = goal; parent.get(s) != null; s = parent.get(s)) path.addFirst(moveIdx.get(s));
        return path;
    }

    private static String key(int[] t) {
        StringBuilder b = new StringBuilder();
        for (int v : t) b.append(v);
        return b.toString();
    }

    @Test
    void everyShuffleIsSolvable() {
        for (long seed = 0; seed < 40; seed++) {
            SlidingTilePuzzle p = new SlidingTilePuzzle("t", "T", "p", List.of("h"), 3, 46, seed);
            List<Integer> moves = solve(p.tiles());
            for (int m : moves) assertTrue(p.slide(m), "move " + m + " on " + Arrays.toString(p.tiles()));
            assertTrue(p.isSolved(), "seed " + seed);
        }
    }
}
