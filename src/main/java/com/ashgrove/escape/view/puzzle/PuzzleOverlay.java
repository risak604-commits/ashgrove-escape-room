package com.ashgrove.escape.view.puzzle;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.puzzle.AttemptResult;
import com.ashgrove.escape.puzzle.Puzzle;
import com.ashgrove.escape.view.screen.Screen;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.function.Consumer;

/** Hosts a puzzle view on a paper panel with feedback, hints and a "SOLVED" stamp. */
public final class PuzzleOverlay implements Screen {
    private final StackPane root = new StackPane();
    private final StackPane panel;
    private final Puzzle puzzle;
    private final PuzzleView view;
    private final AudioManager audio;
    private final Label feedback;
    private final Button hintButton;
    private final StackPane stamp;
    private final Consumer<Boolean> onClose;
    private boolean closing;

    public PuzzleOverlay(Puzzle puzzle, PuzzleView view, AudioManager audio, Runnable onHint,
                         int hintsLeft, Consumer<Boolean> onClose) {
        this.puzzle = puzzle;
        this.view = view;
        this.audio = audio;
        this.onClose = onClose;

        Rectangle dim = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.62));
        panel = Ui.paperPanel(940, 620);

        Text type = new Text(puzzle.type().label().toUpperCase());
        type.setFont(Theme.serifBold(14));
        type.setFill(Theme.BLOOD);
        Text title = Ui.title(puzzle.title(), 34, Theme.INK);
        title.setEffect(null);
        Label prompt = Ui.italic(puzzle.prompt(), 18, Theme.INK_SOFT);
        prompt.setMaxWidth(820);
        prompt.setTextAlignment(TextAlignment.CENTER);
        prompt.setAlignment(Pos.CENTER);
        VBox header = new VBox(2, type, title, Ui.divider(Theme.BRASS_DARK, 14), prompt);
        header.setAlignment(Pos.CENTER);

        feedback = Ui.label(" ", 17, Theme.INK);
        feedback.setMaxWidth(820);
        feedback.setMinHeight(48);
        feedback.setTextAlignment(TextAlignment.CENTER);
        feedback.setAlignment(Pos.CENTER);

        hintButton = Ui.smallButton("Hint (" + hintsLeft + ")  [H]", audio, onHint);
        Button close = Ui.smallButton("Close  [Esc]", audio, () -> close(false));
        Region grow = new Region();
        HBox.setHgrow(grow, Priority.ALWAYS);
        HBox footer = new HBox(12, hintButton, grow, close);
        footer.setAlignment(Pos.CENTER);

        BorderPane layout = new BorderPane();
        layout.setTop(header);
        StackPane center = new StackPane(view.node());
        center.setPadding(new Insets(14, 0, 6, 0));
        layout.setCenter(center);
        VBox bottom = new VBox(6, feedback, footer);
        bottom.setAlignment(Pos.CENTER);
        layout.setBottom(bottom);
        panel.getChildren().add(layout);

        Text stampText = new Text("SOLVED");
        stampText.setFont(Theme.display(64));
        stampText.setFill(Color.web("#a8281c", 0.9));
        stamp = new StackPane(stampText);
        stamp.setPadding(new Insets(4, 24, 4, 24));
        stamp.setBorder(Theme.border(Color.web("#a8281c", 0.9), 6, 10));
        stamp.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        stamp.setRotate(-14);
        stamp.setOpacity(0);
        stamp.setMouseTransparent(true);

        root.getChildren().addAll(dim, panel, stamp);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
        view.setReporter(this::report);
    }

    public String puzzleId() { return puzzle.id(); }

    public void showHint(String text, int remaining) {
        feedback.setTextFill(Color.web("#5a3a0a"));
        feedback.setText("✎ " + text);
        hintButton.setText("Hint (" + remaining + ")  [H]");
    }

    private void report(AttemptResult r, String message) {
        switch (r) {
            case CORRECT -> solved();
            case INCORRECT -> {
                audio.play(Sfx.ERROR);
                feedback.setTextFill(Theme.BLOOD);
                feedback.setText(message == null ? "That isn't right." : message);
                shake();
            }
            case INVALID -> {
                audio.play(Sfx.CLICK);
                feedback.setTextFill(Color.web("#8a5a10"));
                feedback.setText(message == null ? "Not complete yet." : message);
            }
            case ALREADY_SOLVED -> close(true);
        }
    }

    private void solved() {
        audio.play(Sfx.UNLOCK);
        view.celebrate();
        feedback.setTextFill(Theme.SUCCESS);
        feedback.setText("It works!");
        panel.setEffect(new DropShadow(60, Color.web("#ffd070")));
        stamp.setScaleX(2.4);
        stamp.setScaleY(2.4);
        FadeTransition f = new FadeTransition(Duration.millis(220), stamp);
        f.setToValue(1);
        ScaleTransition s = new ScaleTransition(Duration.millis(260), stamp);
        s.setToX(1);
        s.setToY(1);
        RotateTransition rt = new RotateTransition(Duration.millis(260), stamp);
        rt.setToAngle(-10);
        ParallelTransition p = new ParallelTransition(f, s, rt);
        p.setDelay(Duration.millis(350));
        p.play();
        PauseTransition wait = new PauseTransition(Duration.millis(1900));
        wait.setOnFinished(e -> close(true));
        wait.play();
    }

    private void shake() {
        TranslateTransition t = new TranslateTransition(Duration.millis(55), panel);
        t.setFromX(0);
        t.setByX(12);
        t.setCycleCount(6);
        t.setAutoReverse(true);
        t.setOnFinished(e -> panel.setTranslateX(0));
        t.play();
    }

    private void close(boolean solved) {
        if (closing) return;
        closing = true;
        onClose.accept(solved);
    }

    @Override
    public Parent root() { return root; }

    @Override
    public void onShow() { view.focus(); }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) {
            close(puzzle.isSolved());
            return true;
        }
        if (view.handleKey(e)) return true;
        if (e.getCode() == KeyCode.H) {
            hintButton.fire();
            return true;
        }
        return false;
    }
}
