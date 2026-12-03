package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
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

/** A clue, hint or note on aged paper that zooms out from where it was found. */
public final class NoteOverlay implements Screen {
    private final StackPane root = new StackPane();
    private final StackPane card;
    private final Runnable onClose;
    private final double originX;
    private final double originY;

    public NoteOverlay(String kicker, String title, String body, String footer, boolean typewriter,
                       double originX, double originY, Runnable onClose) {
        this.onClose = onClose;
        this.originX = originX;
        this.originY = originY;
        Rectangle dim = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.55));
        card = Ui.paperPanel(700, 460);
        card.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        card.setPrefHeight(javafx.scene.layout.Region.USE_COMPUTED_SIZE);
        card.setMinHeight(300);

        Text k = new Text(kicker.toUpperCase());
        k.setFont(Theme.serifBold(13));
        k.setFill(Theme.BLOOD);
        Text t = Ui.title(title, 30, Theme.INK);
        t.setEffect(null);
        Label b = new Label(body);
        b.setWrapText(true);
        b.setMaxWidth(620);
        b.setFont(typewriter ? Theme.mono(19) : Theme.serif(20));
        b.setTextFill(Theme.INK);
        b.setLineSpacing(4);
        VBox col = new VBox(10, k, t, Ui.divider(Theme.BRASS_DARK, 14), b);
        col.setAlignment(Pos.TOP_CENTER);
        if (footer != null && !footer.isBlank()) {
            Label f = Ui.italic(footer, 16, Theme.SUCCESS);
            f.setTextAlignment(TextAlignment.CENTER);
            col.getChildren().add(f);
        }
        Label close = Ui.italic("Click anywhere or press Esc to put it down", 14, Theme.INK_SOFT);
        col.getChildren().addAll(Ui.spacer(6), close);
        card.getChildren().add(col);
        root.getChildren().addAll(dim, card);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
        root.setCursor(Cursor.HAND);
        root.setOnMouseClicked(e -> onClose.run());
    }

    @Override
    public Parent root() { return root; }

    @Override
    public void onShow() {
        // Zoom out from the object that was examined.
        card.setScaleX(0.15);
        card.setScaleY(0.15);
        card.setTranslateX(originX - Theme.WIDTH / 2);
        card.setTranslateY(originY - Theme.HEIGHT / 2);
        ScaleTransition s = new ScaleTransition(Duration.millis(340), card);
        s.setToX(1);
        s.setToY(1);
        TranslateTransition tr = new TranslateTransition(Duration.millis(340), card);
        tr.setToX(0);
        tr.setToY(0);
        FadeTransition f = new FadeTransition(Duration.millis(200), card);
        f.setFromValue(0.3);
        f.setToValue(1);
        new ParallelTransition(s, tr, f).play();
    }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE || e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER) {
            onClose.run();
            return true;
        }
        return true;
    }
}
