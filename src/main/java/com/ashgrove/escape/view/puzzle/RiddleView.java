package com.ashgrove.escape.view.puzzle;

import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.puzzle.AttemptResult;
import com.ashgrove.escape.puzzle.RiddlePuzzle;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.effect.InnerShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/** A riddle carved in stone with a spoken (typed) answer. */
final class RiddleView extends PuzzleView {
    private final RiddlePuzzle puzzle;
    private final TextField answer;
    private final VBox root;
    private final StackPane tablet;

    RiddleView(GameController controller, AudioManager audio, RiddlePuzzle puzzle) {
        super(controller, audio);
        this.puzzle = puzzle;
        Text riddle = new Text(puzzle.riddle());
        riddle.setFont(Theme.serifItalic(26));
        riddle.setFill(Color.web("#2a1a0c"));
        riddle.setTextAlignment(TextAlignment.CENTER);
        riddle.setLineSpacing(6);
        tablet = new StackPane(riddle);
        tablet.setPadding(new Insets(26, 50, 26, 50));
        tablet.setBackground(Theme.fill(Theme.vertical(Color.web("#b8a07a"), Color.web("#857050")), 16));
        tablet.setBorder(Theme.border(Color.web("#5a4a32"), 3, 16));
        tablet.setEffect(new InnerShadow(24, Color.web("#2a1a0c", 0.8)));
        answer = Ui.textField("your answer", 320);
        answer.setOnAction(e -> {
            e.consume();
            submit();
        });
        root = new VBox(20, tablet, answer, Ui.button("Speak", 200, audio, this::submit));
        root.setAlignment(Pos.CENTER);
    }

    private void submit() {
        AttemptResult r = controller.submitAnswer(puzzle.id(), answer.getText());
        String msg = switch (r) {
            case INCORRECT -> "The Sphinx's eyes glow red. \"" + answer.getText().trim() + "\" is not the answer.";
            case INVALID -> "The Sphinx waits for you to speak.";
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
    public boolean handleKey(javafx.scene.input.KeyEvent e) {
        if (e.getCode() == javafx.scene.input.KeyCode.ENTER && !answer.isFocused()) {
            submit();
            return true;
        }
        return false;
    }

    @Override
    public void celebrate() {
        answer.setDisable(true);
        tablet.setBackground(Theme.fill(Theme.vertical(Color.web("#e0c890"), Color.web("#a88a50")), 16));
    }
}
