package com.ashgrove.escape.view.puzzle;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.puzzle.AttemptResult;
import com.ashgrove.escape.puzzle.WiringPuzzle;
import com.ashgrove.escape.view.art.Art;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

import java.util.Map;

/** Patch-panel: drag (or click then click) from a cable plug to a numbered terminal. */
final class WiringView extends PuzzleView {
    private static final double W = 640, H = 330;
    private static final double PLUG_X = 110, TERM_X = 530, TOP = 60, GAP = 70;
    private static final Map<String, Color> COLORS = Map.of(
            "RED", Color.web("#c83a2a"), "BLUE", Color.web("#3a6ad0"),
            "YELLOW", Color.web("#e0c040"), "GREEN", Color.web("#3a9a4a"));

    private final WiringPuzzle puzzle;
    private final Canvas canvas = new Canvas(W, H);
    private final VBox root;
    private String selected;
    private double dragX = -1, dragY = -1;
    private boolean powered;

    WiringView(GameController controller, AudioManager audio, WiringPuzzle puzzle) {
        super(controller, audio);
        this.puzzle = puzzle;
        canvas.setCursor(Cursor.HAND);
        canvas.setOnMousePressed(this::pressed);
        canvas.setOnMouseDragged(e -> {
            if (selected != null) {
                dragX = e.getX();
                dragY = e.getY();
                redraw();
            }
        });
        canvas.setOnMouseReleased(this::released);
        Text help = new Text("Drag a cable to a terminal (or click one, then the other). Right-click a cable to unplug it.");
        help.setFont(Theme.serifItalic(15));
        help.setFill(Theme.INK_SOFT);
        root = new VBox(14, canvas, Ui.button("Throw the Switch", 240, audio, this::verify), help);
        root.setAlignment(Pos.CENTER);
        powered = puzzle.isSolved();
        redraw();
    }

    private int plugAt(double x, double y) {
        for (int i = 0; i < puzzle.wires().size(); i++) {
            if (Math.hypot(x - PLUG_X, y - (TOP + i * GAP)) < 26) return i;
        }
        return -1;
    }

    private int terminalAt(double x, double y) {
        for (int i = 0; i < puzzle.terminals().size(); i++) {
            if (Math.hypot(x - TERM_X, y - (TOP + i * GAP)) < 28) return i;
        }
        return -1;
    }

    private void pressed(MouseEvent e) {
        if (puzzle.isSolved()) return;
        int p = plugAt(e.getX(), e.getY());
        if (p >= 0) {
            String wire = puzzle.wires().get(p);
            if (e.isSecondaryButtonDown()) {
                controller.disconnectWire(puzzle.id(), wire);
                audio.play(Sfx.WIRE);
                selected = null;
            } else {
                selected = wire;
                dragX = e.getX();
                dragY = e.getY();
            }
            redraw();
            return;
        }
        int t = terminalAt(e.getX(), e.getY());
        if (t >= 0 && selected != null) {
            connect(selected, puzzle.terminals().get(t));
        }
    }

    private void released(MouseEvent e) {
        if (selected == null) return;
        int t = terminalAt(e.getX(), e.getY());
        if (t >= 0) {
            connect(selected, puzzle.terminals().get(t));
        } else {
            dragX = -1;
            redraw();
        }
    }

    private void connect(String wire, String terminal) {
        controller.connectWire(puzzle.id(), wire, terminal);
        audio.play(Sfx.WIRE);
        selected = null;
        dragX = -1;
        redraw();
    }

    private void verify() {
        AttemptResult r = controller.verifyWiring(puzzle.id());
        String msg = switch (r) {
            case INVALID -> "Every cable needs a terminal before you throw the switch.";
            case INCORRECT -> "BANG! The breaker trips. " + puzzle.correctCount() + " of 4 cables were correct.";
            default -> null;
        };
        if (r == AttemptResult.INCORRECT) audio.play(Sfx.SPARK);
        reporter.accept(r, msg);
        redraw();
    }

    private void redraw() {
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.setFill(Theme.vertical(Color.web("#3a3834"), Color.web("#1e1d1a")));
        g.fillRoundRect(0, 0, W, H, 18, 18);
        g.setStroke(Theme.BRASS);
        g.setLineWidth(3);
        g.strokeRoundRect(1.5, 1.5, W - 3, H - 3, 18, 18);
        for (double[] rv : new double[][]{{14, 14}, {W - 22, 14}, {14, H - 22}, {W - 22, H - 22}}) {
            Art.brassKnob(g, rv[0] + 4, rv[1] + 4, 5);
        }
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.setFont(Theme.serifBold(14));
        g.setFill(Theme.BRASS_LIGHT);
        g.fillText("CABLES", PLUG_X, 24);
        g.fillText("TERMINALS", TERM_X, 24);
        // connected wires
        for (int i = 0; i < puzzle.wires().size(); i++) {
            String w = puzzle.wires().get(i);
            String term = puzzle.terminalOf(w);
            if (term != null) {
                int ti = puzzle.terminals().indexOf(term);
                cable(g, PLUG_X, TOP + i * GAP, TERM_X, TOP + ti * GAP, COLORS.get(w));
            }
        }
        if (selected != null && dragX >= 0) {
            int i = puzzle.wires().indexOf(selected);
            cable(g, PLUG_X, TOP + i * GAP, dragX, dragY, COLORS.get(selected));
        }
        for (int i = 0; i < puzzle.wires().size(); i++) {
            String w = puzzle.wires().get(i);
            double y = TOP + i * GAP;
            if (w.equals(selected)) Art.glow(g, PLUG_X, y, 40, Theme.CANDLE, 0.8);
            g.setFill(Color.web("#111"));
            g.fillOval(PLUG_X - 22, y - 22, 44, 44);
            g.setFill(COLORS.get(w));
            g.fillOval(PLUG_X - 16, y - 16, 32, 32);
            g.setFill(Color.web("#ffffff", 0.35));
            g.fillOval(PLUG_X - 10, y - 12, 10, 8);
            g.setFont(Theme.serifBold(15));
            g.setFill(Theme.PAPER_LIGHT);
            g.setTextAlign(TextAlignment.RIGHT);
            g.fillText(w.charAt(0) + w.substring(1).toLowerCase(), PLUG_X - 32, y);
        }
        for (int i = 0; i < puzzle.terminals().size(); i++) {
            double y = TOP + i * GAP;
            Art.brassKnob(g, TERM_X, y, 18);
            g.setStroke(Color.web("#3a2a10"));
            g.setLineWidth(3);
            g.strokeLine(TERM_X - 9, y, TERM_X + 9, y);
            g.setFont(Theme.display(20));
            g.setFill(Theme.PAPER_LIGHT);
            g.setTextAlign(TextAlignment.LEFT);
            g.fillText(puzzle.terminals().get(i), TERM_X + 32, y);
        }
        // indicator bulb
        double bx = W / 2, by = H - 34;
        if (powered) Art.glow(g, bx, by, 70, Color.web("#fff2a0"), 0.9);
        g.setFill(powered ? Color.web("#fff6c0") : Color.web("#4a4030"));
        g.fillOval(bx - 14, by - 14, 28, 28);
        g.setFont(Theme.serif(12));
        g.setFill(Theme.PAPER);
        g.setTextAlign(TextAlignment.CENTER);
        g.fillText(powered ? "POWER" : "NO POWER", bx, by + 24);
    }

    private static void cable(GraphicsContext g, double x1, double y1, double x2, double y2, Color c) {
        g.setLineCap(StrokeLineCap.ROUND);
        g.setStroke(Color.web("#000000", 0.5));
        g.setLineWidth(10);
        bezier(g, x1, y1 + 3, x2, y2 + 3);
        g.setStroke(c);
        g.setLineWidth(7);
        bezier(g, x1, y1, x2, y2);
        g.setStroke(Color.web("#ffffff", 0.25));
        g.setLineWidth(2);
        bezier(g, x1, y1 - 2, x2, y2 - 2);
    }

    private static void bezier(GraphicsContext g, double x1, double y1, double x2, double y2) {
        double mx = (x1 + x2) / 2;
        g.beginPath();
        g.moveTo(x1, y1);
        g.bezierCurveTo(mx, y1 + 40, mx, y2 + 40, x2, y2);
        g.stroke();
    }

    @Override
    public Node node() { return root; }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ENTER) {
            verify();
            return true;
        }
        return false;
    }

    @Override
    public void celebrate() {
        powered = true;
        audio.play(Sfx.SPARK);
        redraw();
    }
}
