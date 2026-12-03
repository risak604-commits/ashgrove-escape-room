package com.ashgrove.escape.view.puzzle;

import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.puzzle.CipherPuzzle;
import com.ashgrove.escape.puzzle.NumberLockPuzzle;
import com.ashgrove.escape.puzzle.PatternSequencePuzzle;
import com.ashgrove.escape.puzzle.Puzzle;
import com.ashgrove.escape.puzzle.RiddlePuzzle;
import com.ashgrove.escape.puzzle.SlidingTilePuzzle;
import com.ashgrove.escape.puzzle.WiringPuzzle;

/** Chooses the widget for each puzzle type. */
public final class PuzzleViewFactory {
    private PuzzleViewFactory() {
    }

    public static PuzzleView create(Puzzle p, GameController c, AudioManager a) {
        return switch (p) {
            case NumberLockPuzzle n -> new NumberLockView(c, a, n);
            case CipherPuzzle cp -> new CipherView(c, a, cp);
            case PatternSequencePuzzle s -> new SequenceView(c, a, s);
            case RiddlePuzzle r -> new RiddleView(c, a, r);
            case WiringPuzzle w -> new WiringView(c, a, w);
            case SlidingTilePuzzle s -> new SlidingTileView(c, a, s);
            default -> throw new IllegalArgumentException("No interactive view for " + p.type().label());
        };
    }
}
