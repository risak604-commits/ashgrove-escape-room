package com.ashgrove.escape.view.puzzle;

import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.puzzle.AttemptResult;
import javafx.scene.Node;
import javafx.scene.input.KeyEvent;

import java.util.function.BiConsumer;

/** Base class for interactive puzzle widgets hosted in a {@link PuzzleOverlay}. */
public abstract class PuzzleView {
    protected final GameController controller;
    protected final AudioManager audio;
    /** Reports an attempt result plus an optional message to the overlay. */
    protected BiConsumer<AttemptResult, String> reporter = (r, m) -> { };

    protected PuzzleView(GameController controller, AudioManager audio) {
        this.controller = controller;
        this.audio = audio;
    }

    void setReporter(BiConsumer<AttemptResult, String> reporter) {
        this.reporter = reporter;
    }

    public abstract Node node();

    /** Gives keyboard focus to the main input. */
    public void focus() {
        node().requestFocus();
    }

    /** Puzzle-specific keys (digits, arrows, Enter). */
    public boolean handleKey(KeyEvent e) {
        return false;
    }

    /** Called when the puzzle is solved so the view can play its own unlock animation. */
    public void celebrate() {
    }
}
