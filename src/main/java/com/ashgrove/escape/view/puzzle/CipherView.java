package com.ashgrove.escape.view.puzzle;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.puzzle.AttemptResult;
import com.ashgrove.escape.puzzle.CipherPuzzle;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/** A rotating brass cipher disk plus a word lock. */
final class CipherView extends PuzzleView {
    private final CipherPuzzle puzzle;
    private final Canvas disk = new Canvas(250, 250);
    private final Text preview = new Text();
    private final TextField answer;
    private final VBox root;
    private int shift;

    CipherView(GameController controller, AudioManager audio, CipherPuzzle puzzle) {
        super(controller, audio);
        this.puzzle = puzzle;
        Text letter = new Text(puzzle.ciphertext());
        letter.setFont(Theme.monoBold(26));
        letter.setFill(Theme.INK);
        Text letterLabel = new Text("The letter from the safe:");
        letterLabel.setFont(Theme.serifItalic(16));
        letterLabel.setFill(Theme.INK_SOFT);

        preview.setFont(Theme.mono(20));
        preview.setFill(Color.web("#5a3a1a"));

        Button left = Ui.smallButton("◀ Turn", audio, () -> rotate(-1));
        Button right = Ui.smallButton("Turn ▶", audio, () -> rotate(1));
        // Turning the disk must not steal focus from the answer field (Enter should submit).
        left.setFocusTraversable(false);
        right.setFocusTraversable(false);
        HBox turnRow = new HBox(12, left, right);
        turnRow.setAlignment(Pos.CENTER);
        disk.setOnScroll(e -> rotate(e.getDeltaY() > 0 ? 1 : -1));
        VBox diskBox = new VBox(8, disk, turnRow);
        diskBox.setAlignment(Pos.CENTER);

        answer = Ui.textField("word for the lock", 300);
        answer.setOnAction(e -> {
            e.consume();
            submit();
        });
        Button open = Ui.button("Open the Lock", 220, audio, this::submit);
        Text decodedLabel = new Text("Reading the letter through the disk:");
        decodedLabel.setFont(Theme.serifItalic(16));
        decodedLabel.setFill(Theme.INK_SOFT);
        VBox right1 = new VBox(12, letterLabel, letter, decodedLabel, preview, Ui.spacer(8), answer, open);
        right1.setAlignment(Pos.CENTER_LEFT);
        right1.setPrefWidth(420);

        HBox body = new HBox(30, diskBox, right1);
        body.setAlignment(Pos.CENTER);
        root = new VBox(body);
        root.setAlignment(Pos.CENTER);
        redraw();
    }

    private void rotate(int d) {
        shift = Math.floorMod(shift + d, 26);
        audio.play(Sfx.DIAL);
        redraw();
    }

    private void redraw() {
        preview.setText(CipherPuzzle.decode(puzzle.ciphertext(), shift));
        GraphicsContext g = disk.getGraphicsContext2D();
        double c = 125;
        g.clearRect(0, 0, 250, 250);
        g.setFill(Theme.brassGradient());
        g.fillOval(4, 4, 242, 242);
        g.setStroke(Theme.BRASS_DARK);
        g.setLineWidth(2);
        g.strokeOval(4, 4, 242, 242);
        g.setFill(Color.web("#efe0b8"));
        g.fillOval(38, 38, 174, 174);
        g.setStroke(Theme.BRASS_DARK);
        g.strokeOval(38, 38, 174, 174);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        for (int i = 0; i < 26; i++) {
            double a = -Math.PI / 2 + i * 2 * Math.PI / 26;
            g.setFont(Theme.monoBold(15));
            g.setFill(Theme.INK);
            g.fillText(String.valueOf((char) ('A' + i)), c + Math.cos(a) * 104, c + Math.sin(a) * 104);
            // inner ring: the cipher letter shown against each plain letter
            g.setFont(Theme.mono(13));
            g.setFill(Color.web("#7a2a1a"));
            char inner = (char) ('A' + Math.floorMod(i + shift, 26));
            g.fillText(String.valueOf(inner), c + Math.cos(a) * 72, c + Math.sin(a) * 72);
        }
        g.setFill(Theme.BLOOD);
        g.fillPolygon(new double[]{c - 7, c + 7, c}, new double[]{2, 2, 22}, 3);
        g.setFill(Theme.brassGradient());
        g.fillOval(c - 14, c - 14, 28, 28);
        g.setFont(Theme.serifBold(13));
        g.setFill(Theme.INK);
        g.fillText("A→" + (char) ('A' + shift), c, c + 34);
    }

    private void submit() {
        AttemptResult r = controller.submitAnswer(puzzle.id(), answer.getText());
        String msg = switch (r) {
            case INCORRECT -> "The word lock refuses \"" + answer.getText().trim().toUpperCase() + "\".";
            case INVALID -> "Enter a word first.";
            default -> null;
        };
        if (r == AttemptResult.INCORRECT) answer.selectAll();
        reporter.accept(r, msg);
    }

    @Override
    public Node node() { return root; }

    @Override
    public void focus() { answer.requestFocus(); }

    @Override
    public boolean handleKey(KeyEvent e) {
        // Enter submits from anywhere in the puzzle; the text field handles its own Enter.
        if (e.getCode() == javafx.scene.input.KeyCode.ENTER && !answer.isFocused()) {
            submit();
            return true;
        }
        return false;
    }

    @Override
    public void celebrate() {
        answer.setDisable(true);
    }
}
