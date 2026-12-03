package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

import java.util.List;

/** Typewriter-revealed story pages on aged paper: intro, chapter transitions and the ending. */
public final class StoryScreen implements Screen {
    private final StackPane root = new StackPane();
    private final Backdrop backdrop = new Backdrop();
    private final StackPane card;
    private final Label body = new Label();
    private final Text pageIndicator = new Text();
    private final Text prompt = new Text();
    private final List<String> pages;
    private final AudioManager audio;
    private final Runnable onDone;
    private final boolean typewriterFont;
    private Timeline typing;
    private int page = -1;
    private boolean done;

    public StoryScreen(String kicker, String title, List<String> pages, boolean typewriterFont,
                       AudioManager audio, Runnable onDone) {
        this.pages = pages;
        this.audio = audio;
        this.onDone = onDone;
        this.typewriterFont = typewriterFont;
        Rectangle shade = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.45));
        card = com.ashgrove.escape.view.ui.Ui.paperPanel(860, 500);

        Text k = new Text(kicker.toUpperCase());
        k.setFont(Theme.serifBold(15));
        k.setFill(Theme.BLOOD);
        Text t = Ui.title(title, 40, Theme.INK);
        t.setEffect(null);
        body.setWrapText(true);
        body.setMaxWidth(760);
        body.setMinHeight(250);
        body.setAlignment(Pos.TOP_LEFT);
        body.setLineSpacing(6);
        body.setTextFill(Theme.INK);
        pageIndicator.setFont(Theme.serif(14));
        pageIndicator.setFill(Theme.INK_SOFT);
        prompt.setFont(Theme.serifItalic(16));
        prompt.setFill(Theme.INK_SOFT);
        prompt.setText("Click or press Space to continue · Esc to skip");
        VBox col = new VBox(12, k, t, Ui.divider(Theme.BRASS_DARK, 14), body, pageIndicator, prompt);
        col.setAlignment(Pos.TOP_CENTER);
        card.getChildren().add(col);
        root.getChildren().addAll(backdrop, shade, card);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
        root.setCursor(Cursor.HAND);
        root.setOnMouseClicked(e -> advance());

        FadeTransition blink = new FadeTransition(Duration.seconds(1.1), prompt);
        blink.setFromValue(1);
        blink.setToValue(0.35);
        blink.setAutoReverse(true);
        blink.setCycleCount(Animation.INDEFINITE);
        blink.play();
    }

    @Override
    public Parent root() { return root; }

    @Override
    public void onShow() {
        backdrop.start();
        showPage(0);
    }

    @Override
    public void onHide() {
        backdrop.stop();
        if (typing != null) typing.stop();
    }

    private void showPage(int i) {
        page = i;
        String text = pages.get(i);
        boolean telegram = typewriterFont && i == 0;
        body.setFont(telegram ? Theme.monoBold(21) : Theme.serif(23));
        body.setTextAlignment(telegram ? TextAlignment.LEFT : TextAlignment.JUSTIFY);
        body.setText("");
        pageIndicator.setText((i + 1) + " / " + pages.size());
        card.setTranslateX(40);
        card.setOpacity(0.2);
        TranslateTransition slide = new TranslateTransition(Duration.millis(380), card);
        slide.setToX(0);
        FadeTransition fade = new FadeTransition(Duration.millis(380), card);
        fade.setToValue(1);
        slide.play();
        fade.play();
        audio.play(Sfx.PAGE);
        if (typing != null) typing.stop();
        int[] shown = {0};
        typing = new Timeline(new KeyFrame(Duration.millis(telegram ? 34 : 22), e -> {
            if (shown[0] >= text.length()) {
                typing.stop();
                return;
            }
            shown[0] = Math.min(text.length(), shown[0] + 1);
            body.setText(text.substring(0, shown[0]));
            char c = text.charAt(shown[0] - 1);
            if (c != ' ' && shown[0] % 3 == 0) audio.play(Sfx.TYPE);
        }));
        typing.setCycleCount(Animation.INDEFINITE);
        typing.play();
    }

    private void advance() {
        if (done) return;
        String full = pages.get(page);
        if (!body.getText().equals(full)) {
            typing.stop();
            body.setText(full);
            return;
        }
        if (page + 1 < pages.size()) {
            showPage(page + 1);
        } else {
            finish();
        }
    }

    private void finish() {
        if (done) return;
        done = true;
        if (typing != null) typing.stop();
        audio.play(Sfx.CLICK);
        onDone.run();
    }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER || e.getCode() == KeyCode.RIGHT) {
            advance();
            return true;
        }
        if (e.getCode() == KeyCode.ESCAPE) {
            finish();
            return true;
        }
        return false;
    }
}
