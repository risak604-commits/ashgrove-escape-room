package com.ashgrove.escape.view.puzzle;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.puzzle.AttemptResult;
import com.ashgrove.escape.puzzle.NumberLockPuzzle;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

/** Brass combination dials. Arrows, scroll wheel, clicks or typed digits all work. */
final class NumberLockView extends PuzzleView {
    private final NumberLockPuzzle puzzle;
    private final int[] digits;
    private final Text[] faces;
    private final StackPane[] drums;
    private final VBox root;
    private final StackPane handle;
    private int cursor;

    NumberLockView(GameController controller, AudioManager audio, NumberLockPuzzle puzzle) {
        super(controller, audio);
        this.puzzle = puzzle;
        int n = puzzle.digits();
        digits = new int[n];
        faces = new Text[n];
        drums = new StackPane[n];

        HBox dials = new HBox(n > 4 ? 8 : 14);
        dials.setAlignment(Pos.CENTER);
        for (int i = 0; i < n; i++) {
            if (n > 4 && i > 0 && i % 2 == 0) {
                Region gap = new Region();
                gap.setMinWidth(14);
                dials.getChildren().add(gap);
            }
            dials.getChildren().add(dial(i));
        }
        handle = new StackPane();
        Circle hub = new Circle(26, Theme.brassGradient());
        hub.setStroke(Theme.BRASS_DARK);
        hub.setStrokeWidth(2);
        Rectangle bar = new Rectangle(8, 70, Theme.BRASS_DARK);
        bar.setArcWidth(6);
        bar.setArcHeight(6);
        Rectangle bar2 = new Rectangle(70, 8, Theme.BRASS_DARK);
        bar2.setArcWidth(6);
        bar2.setArcHeight(6);
        handle.getChildren().addAll(bar, bar2, hub);

        StackPane plate = new StackPane();
        HBox content = new HBox(30, dials, handle);
        content.setAlignment(Pos.CENTER);
        plate.getChildren().add(content);
        plate.setPadding(new Insets(26, 34, 26, 34));
        plate.setBackground(Theme.fill(Theme.vertical(Color.web("#3c3a36"), Color.web("#1c1b19")), 14));
        plate.setBorder(Theme.border(Theme.BRASS, 3, 14));
        plate.setEffect(new InnerShadow(20, Color.BLACK));

        Button tryIt = Ui.button("Try the Dials", 220, audio, this::submit);
        Text help = new Text("Type digits · ← → select · ↑ ↓ turn · Enter to try");
        help.setFont(Theme.serifItalic(15));
        help.setFill(Theme.INK_SOFT);
        root = new VBox(18, plate, tryIt, help);
        root.setAlignment(Pos.CENTER);
        root.setFocusTraversable(true);
        highlight();
    }

    private VBox dial(int i) {
        Text face = new Text("0");
        face.setFont(Theme.monoBold(38));
        face.setFill(Theme.INK);
        faces[i] = face;
        StackPane drum = new StackPane(face);
        drum.setPrefSize(56, 72);
        drum.setBackground(Theme.fill(Theme.vertical(Color.web("#bfa36a"), Color.web("#f3e2b0")), 6));
        drum.setBorder(Theme.border(Theme.BRASS_DARK, 2, 6));
        drum.setCursor(Cursor.HAND);
        drum.setOnScroll(e -> turn(i, e.getDeltaY() > 0 ? 1 : -1));
        drum.setOnMouseClicked(e -> {
            cursor = i;
            highlight();
        });
        drums[i] = drum;
        VBox v = new VBox(6, arrow(true, () -> turn(i, 1)), drum, arrow(false, () -> turn(i, -1)));
        v.setAlignment(Pos.CENTER);
        return v;
    }

    private Node arrow(boolean up, Runnable r) {
        Polygon p = up ? new Polygon(0, 14, 13, 0, 26, 14) : new Polygon(0, 0, 26, 0, 13, 14);
        p.setFill(Theme.BRASS);
        p.setStroke(Theme.BRASS_DARK);
        p.setCursor(Cursor.HAND);
        p.setOnMouseEntered(e -> p.setFill(Theme.BRASS_LIGHT));
        p.setOnMouseExited(e -> p.setFill(Theme.BRASS));
        p.setOnMouseClicked(e -> r.run());
        return p;
    }

    private void turn(int i, int delta) {
        if (puzzle.isSolved()) return;
        digits[i] = Math.floorMod(digits[i] + delta, 10);
        faces[i].setText(Integer.toString(digits[i]));
        cursor = i;
        highlight();
        audio.play(Sfx.DIAL);
        TranslateTransition tt = new TranslateTransition(Duration.millis(90), faces[i]);
        tt.setFromY(delta > 0 ? 10 : -10);
        tt.setToY(0);
        tt.play();
    }

    private void highlight() {
        for (int i = 0; i < drums.length; i++) {
            drums[i].setEffect(i == cursor ? new DropShadow(16, Theme.CANDLE) : null);
        }
    }

    private void submit() {
        StringBuilder b = new StringBuilder();
        for (int d : digits) b.append(d);
        AttemptResult r = controller.submitAnswer(puzzle.id(), b.toString());
        reporter.accept(r, r == AttemptResult.INCORRECT ? "The dials don't budge. Wrong combination." : null);
    }

    @Override
    public Node node() { return root; }

    @Override
    public boolean handleKey(KeyEvent e) {
        KeyCode k = e.getCode();
        if (k.isDigitKey()) {
            String t = e.getText();
            if (t != null && t.length() == 1 && Character.isDigit(t.charAt(0))) {
                digits[cursor] = t.charAt(0) - '0';
                faces[cursor].setText(t);
                audio.play(Sfx.DIAL);
                cursor = Math.min(digits.length - 1, cursor + 1);
                highlight();
                return true;
            }
        }
        switch (k) {
            case LEFT, BACK_SPACE -> { cursor = Math.max(0, cursor - 1); highlight(); return true; }
            case RIGHT -> { cursor = Math.min(digits.length - 1, cursor + 1); highlight(); return true; }
            case UP -> { turn(cursor, 1); return true; }
            case DOWN -> { turn(cursor, -1); return true; }
            case ENTER -> { submit(); return true; }
            default -> { return false; }
        }
    }

    @Override
    public void celebrate() {
        for (StackPane d : drums) {
            d.setBackground(Theme.fill(Theme.vertical(Color.web("#9fc27a"), Color.web("#e8f0c0")), 6));
        }
        RotateTransition rt = new RotateTransition(Duration.millis(700), handle);
        rt.setByAngle(135);
        rt.play();
    }
}
