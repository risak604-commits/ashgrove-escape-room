package com.ashgrove.escape.view.puzzle;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.puzzle.AttemptResult;
import com.ashgrove.escape.puzzle.PatternSequencePuzzle;
import com.ashgrove.escape.view.art.Glyphs;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Shows a sequence with blanks and a palette of tokens (numbers or glyphs). */
final class SequenceView extends PuzzleView {
    private final PatternSequencePuzzle puzzle;
    private final String[] chosen;
    private final List<StackPane> blankTiles = new ArrayList<>();
    private final VBox root;

    SequenceView(GameController controller, AudioManager audio, PatternSequencePuzzle puzzle) {
        super(controller, audio);
        this.puzzle = puzzle;
        this.chosen = new String[puzzle.blanks()];
        boolean glyph = puzzle.glyphs();
        double size = glyph ? 76 : 62;

        HBox seq = new HBox(8);
        seq.setAlignment(Pos.CENTER);
        for (String t : puzzle.shown()) seq.getChildren().add(tile(t, size, false));
        for (int i = 0; i < puzzle.blanks(); i++) {
            StackPane b = tile(null, size, true);
            final int idx = i;
            b.setCursor(Cursor.HAND);
            b.setOnMouseClicked(e -> clear(idx));
            blankTiles.add(b);
            seq.getChildren().add(b);
        }

        FlowPane palette = new FlowPane(10, 10);
        palette.setAlignment(Pos.CENTER);
        palette.setPrefWrapLength(640);
        for (String t : puzzle.palette()) {
            StackPane p = tile(t, glyph ? 70 : 54, false);
            p.setCursor(Cursor.HAND);
            p.setOnMouseEntered(e -> p.setEffect(new DropShadow(16, Theme.CANDLE)));
            p.setOnMouseExited(e -> p.setEffect(null));
            p.setOnMouseClicked(e -> place(t));
            palette.getChildren().add(p);
        }
        Text paletteLabel = new Text(glyph ? "Carved stones:" : "Number rollers:");
        paletteLabel.setFont(Theme.serifItalic(16));
        paletteLabel.setFill(Theme.INK_SOFT);
        Text help = new Text("Click a token to fill the next gap. Click a filled gap to clear it.");
        help.setFont(Theme.serifItalic(15));
        help.setFill(Theme.INK_SOFT);
        Button go = Ui.button(glyph ? "Press the Glyphs" : "Set the Rollers", 230, audio, this::submit);
        root = new VBox(16, seq, paletteLabel, palette, go, help);
        root.setAlignment(Pos.CENTER);
    }

    private StackPane tile(String token, double size, boolean blank) {
        StackPane p = new StackPane();
        p.setPrefSize(size, size);
        p.setMinSize(size, size);
        boolean glyph = puzzle.glyphs();
        Color bgTop = glyph ? Color.web("#c9a978") : Color.web("#f3e2b0");
        Color bgBottom = glyph ? Color.web("#8a6a42") : Color.web("#bfa36a");
        p.setBackground(Theme.fill(blank ? Theme.vertical(Color.web("#2a1a10"), Color.web("#120a05"))
                : Theme.vertical(bgTop, bgBottom), 6));
        p.setBorder(Theme.border(blank ? Theme.BRASS : Theme.BRASS_DARK, 2, 6));
        setToken(p, token, size);
        return p;
    }

    private void setToken(StackPane p, String token, double size) {
        p.getChildren().clear();
        if (token == null) {
            Text q = new Text("?");
            q.setFont(Theme.display(size * 0.5));
            q.setFill(Theme.BRASS);
            p.getChildren().add(q);
            return;
        }
        if (puzzle.glyphs()) {
            Canvas c = new Canvas(size - 12, size - 12);
            Glyphs.draw(c.getGraphicsContext2D(), token, 0, 0, size - 12, Color.web("#3a2410"));
            p.getChildren().add(c);
            javafx.scene.control.Tooltip.install(p, new javafx.scene.control.Tooltip(Glyphs.label(token)));
        } else {
            Text t = new Text(token);
            t.setFont(Theme.monoBold(size * 0.45));
            t.setFill(Theme.INK);
            p.getChildren().add(t);
        }
    }

    private void place(String token) {
        if (puzzle.isSolved()) return;
        for (int i = 0; i < chosen.length; i++) {
            if (chosen[i] == null) {
                chosen[i] = token;
                StackPane b = blankTiles.get(i);
                b.setBackground(Theme.fill(Theme.vertical(Color.web("#f3e2b0"), Color.web("#bfa36a")), 6));
                setToken(b, token, b.getPrefWidth());
                audio.play(Sfx.SLIDE);
                return;
            }
        }
        audio.play(Sfx.ERROR);
    }

    private void clear(int i) {
        if (puzzle.isSolved() || chosen[i] == null) return;
        chosen[i] = null;
        StackPane b = blankTiles.get(i);
        b.setBackground(Theme.fill(Theme.vertical(Color.web("#2a1a10"), Color.web("#120a05")), 6));
        setToken(b, null, b.getPrefWidth());
        audio.play(Sfx.CLICK);
    }

    private void submit() {
        if (Arrays.stream(chosen).anyMatch(s -> s == null)) {
            reporter.accept(AttemptResult.INVALID, "Fill every gap first.");
            return;
        }
        AttemptResult r = controller.submitSequence(puzzle.id(), Arrays.asList(chosen));
        if (r == AttemptResult.INCORRECT) {
            reporter.accept(r, "Nothing happens. That isn't the pattern.");
            for (int i = 0; i < chosen.length; i++) clear(i);
        } else {
            reporter.accept(r, null);
        }
    }

    @Override
    public Node node() { return root; }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ENTER) {
            submit();
            return true;
        }
        if (e.getCode() == KeyCode.BACK_SPACE) {
            for (int i = chosen.length - 1; i >= 0; i--) {
                if (chosen[i] != null) {
                    clear(i);
                    break;
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public void celebrate() {
        for (StackPane b : blankTiles) b.setEffect(new DropShadow(20, Color.web("#a0ff80")));
    }
}
