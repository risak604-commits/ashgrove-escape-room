package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.audio.MusicTrack;
import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.content.Story;
import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.ScoreManager;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.model.GameTimer;
import com.ashgrove.escape.model.HighScore;
import com.ashgrove.escape.model.ScoreBreakdown;
import com.ashgrove.escape.view.Navigator;
import com.ashgrove.escape.view.ui.StarRow;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.time.LocalDate;

/** Win ("Case Closed") or lose ("The Trail Goes Cold") summary with score breakdown. */
public final class ResultScreen implements Screen {
    private final StackPane root = new StackPane();
    private final Backdrop backdrop = new Backdrop();
    private final Navigator nav;
    private final boolean won;
    private final ScoreBreakdown score;
    private final StarRow stars = new StarRow(64);
    private final Label total = new Label("0");
    private final StackPane stamp;
    private final Difficulty difficulty;
    private final long remaining;
    private TextField name;
    private Button record;

    public ResultScreen(Navigator nav, GameController controller, boolean won) {
        this.nav = nav;
        this.won = won;
        this.score = controller.score();
        this.difficulty = controller.difficulty();
        this.remaining = controller.state().timer().remainingMillis();
        Rectangle shade = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.5));
        StackPane card = Ui.paperPanel(820, 640);

        Text headline = Ui.title(won ? "Case Closed" : "The Trail Goes Cold", 48, won ? Theme.INK : Theme.BLOOD);
        headline.setEffect(null);
        Label sub = Ui.italic(won ? "You found Inspector Thorne. Vesper is on the run, but not for long."
                : Story.LOSE, 17, Theme.INK_SOFT);
        sub.setMaxWidth(700);
        sub.setAlignment(Pos.CENTER);

        int solved = controller.state().solvedPuzzles().size();
        int all = controller.content().totalPuzzles();
        GridPane grid = new GridPane();
        grid.setHgap(40);
        grid.setVgap(6);
        grid.setAlignment(Pos.CENTER);
        row(grid, 0, "Puzzles solved (" + solved + " / " + all + ")", "+" + score.puzzlePoints());
        row(grid, 1, won ? "Time remaining (" + GameTimer.format(controller.state().timer().remainingMillis()) + ")"
                : "Time bonus (escape required)", "+" + score.timeBonus());
        row(grid, 2, "Difficulty: " + controller.difficulty().label(), "×" + score.multiplier());
        row(grid, 3, "Hints used (" + controller.state().hintsUsed() + ")", "−" + score.hintPenalty());
        row(grid, 4, "Mistakes (" + controller.state().mistakes() + ")", "−" + score.mistakePenalty());

        total.setFont(Theme.display(44));
        total.setTextFill(Theme.INK);
        HBox totalRow = new HBox(16, Ui.label("Final score", 22, Theme.INK_SOFT), total);
        totalRow.setAlignment(Pos.CENTER);

        VBox col = new VBox(10, headline, sub, Ui.divider(Theme.BRASS_DARK, 14));
        col.setAlignment(Pos.TOP_CENTER);
        if (won) col.getChildren().add(stars);
        col.getChildren().addAll(grid, totalRow);

        HBox buttons = new HBox(14);
        buttons.setAlignment(Pos.CENTER);
        if (won) {
            name = Ui.textField("your name", 260);
            name.setText("Apprentice");
            name.setOnAction(e -> {
                e.consume();
                recordScore();
            });
            record = Ui.button("Sign the Ledger", 220, nav.audio(), this::recordScore);
            HBox entry = new HBox(12, name, record);
            entry.setAlignment(Pos.CENTER);
            col.getChildren().add(entry);
            buttons.getChildren().addAll(Ui.button("Leaderboard", 200, nav.audio(), nav::showLeaderboard),
                    Ui.button("Credits", 160, nav.audio(), nav::showCredits),
                    Ui.button("Main Menu", 180, nav.audio(), nav::mainMenu));
        } else {
            buttons.getChildren().addAll(
                    Ui.button("Try Again", 200, nav.audio(), () -> nav.startGame(controller.difficulty())),
                    Ui.button("Main Menu", 200, nav.audio(), nav::mainMenu));
        }
        col.getChildren().addAll(Ui.spacer(4), buttons);
        card.getChildren().add(col);

        Text stampText = new Text(won ? "SOLVED" : "UNSOLVED");
        stampText.setFont(Theme.display(30));
        stampText.setFill(Color.web("#a8281c", 0.85));
        stamp = new StackPane(stampText);
        stamp.setPadding(new Insets(2, 16, 2, 16));
        stamp.setBorder(Theme.border(Color.web("#a8281c", 0.85), 5, 8));
        stamp.setMaxSize(StackPane.USE_PREF_SIZE, StackPane.USE_PREF_SIZE);
        stamp.setRotate(-16);
        stamp.setTranslateX(375);
        stamp.setTranslateY(-300);
        stamp.setOpacity(0);
        stamp.setMouseTransparent(true);

        root.getChildren().addAll(backdrop, shade, card, stamp);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
    }

    private static void row(GridPane g, int r, String label, String value) {
        Label l = Ui.label(label, 19, Theme.INK);
        Label v = Ui.label(value, 19, Theme.INK);
        v.setFont(Theme.monoBold(19));
        g.addRow(r, l, v);
    }

    private void recordScore() {
        if (record.isDisabled()) return;
        record.setDisable(true);
        name.setDisable(true);
        String who = ScoreManager.sanitizeName(name.getText());
        nav.recordScore(new HighScore(who, score.total(), score.stars(), difficulty, remaining,
                LocalDate.now()), rank -> {
            record.setText(rank > 0 ? "Ranked #" + rank : "Not saved");
            nav.audio().play(rank > 0 ? Sfx.SUCCESS : Sfx.ERROR);
        });
    }

    @Override
    public Parent root() { return root; }

    @Override
    public void onShow() {
        backdrop.start();
        nav.audio().playMusic(won ? MusicTrack.ENDING : MusicTrack.MENU);
        nav.audio().play(won ? Sfx.WIN : Sfx.LOSE);
        if (won) stars.reveal(score.stars(), () -> nav.audio().play(Sfx.UNLOCK));
        int target = score.total();
        int[] cur = {0};
        Timeline count = new Timeline(new KeyFrame(Duration.millis(16), e -> {
            cur[0] = Math.min(target, cur[0] + Math.max(1, target / 70));
            total.setText(Integer.toString(cur[0]));
        }));
        count.setCycleCount(Animation.INDEFINITE);
        count.setDelay(Duration.millis(400));
        count.play();
        Timeline stop = new Timeline(new KeyFrame(Duration.seconds(2.2), e -> {
            count.stop();
            total.setText(Integer.toString(target));
        }));
        stop.play();
        stamp.setScaleX(2.5);
        stamp.setScaleY(2.5);
        FadeTransition f = new FadeTransition(Duration.millis(240), stamp);
        f.setToValue(1);
        ScaleTransition s = new ScaleTransition(Duration.millis(260), stamp);
        s.setToX(1);
        s.setToY(1);
        ParallelTransition p = new ParallelTransition(f, s);
        p.setDelay(Duration.millis(won ? 2000 : 800));
        p.play();
        if (name != null) name.requestFocus();
    }

    @Override
    public void onHide() { backdrop.stop(); }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) {
            nav.mainMenu();
            return true;
        }
        return false;
    }
}
