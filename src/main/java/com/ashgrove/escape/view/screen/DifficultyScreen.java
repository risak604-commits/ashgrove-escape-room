package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.view.Navigator;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

/** Three manila case files, one per difficulty. Keys 1-3 pick directly. */
public final class DifficultyScreen implements Screen {
    private final StackPane root = new StackPane();
    private final Backdrop backdrop = new Backdrop();
    private final Navigator nav;

    public DifficultyScreen(Navigator nav) {
        this.nav = nav;
        Rectangle shade = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.5));
        Text title = Ui.title("Choose Your Case File", 46, Theme.BRASS_LIGHT);
        HBox files = new HBox(34);
        files.setAlignment(Pos.CENTER);
        int i = 1;
        for (Difficulty d : Difficulty.values()) files.getChildren().add(folder(d, i++));
        VBox col = new VBox(36, title, files, Ui.button("Back", 200, nav.audio(), nav::mainMenu));
        col.setAlignment(Pos.CENTER);
        root.getChildren().addAll(backdrop, shade, col);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
    }

    private StackPane folder(Difficulty d, int key) {
        StackPane f = new StackPane();
        f.setPrefSize(300, 380);
        f.setMaxSize(300, 380);
        f.setBackground(Theme.fill(Theme.vertical(Color.web("#d9b878"), Color.web("#b08a4a")), 8));
        f.setBorder(Theme.border(Color.web("#7a5a2a"), 2, 8));
        f.setEffect(new DropShadow(24, Color.BLACK));
        f.setPadding(new Insets(24));
        f.setCursor(Cursor.HAND);
        Text label = new Text("CASE No. " + (1930 + key));
        label.setFont(Theme.mono(15));
        label.setFill(Theme.INK_SOFT);
        Text name = Ui.title(d.label(), 44, Theme.INK);
        name.setEffect(null);
        Label stamp = new Label(d == Difficulty.HARD ? "MOST DANGEROUS" : d == Difficulty.MEDIUM ? "CONFIDENTIAL" : "ROUTINE");
        stamp.setFont(Theme.display(18));
        stamp.setTextFill(Color.web("#a8281c"));
        stamp.setBorder(Theme.border(Color.web("#a8281c"), 3, 4));
        stamp.setPadding(new Insets(2, 10, 2, 10));
        stamp.setRotate(-8);
        Label details = Ui.label(d.minutes() + " minutes\n" + d.hints() + (d.hints() == 1 ? " hint" : " hints")
                + "\nScore ×" + d.multiplier()
                + (d.redHerrings() ? "\nRed herrings planted" : "")
                + (d.sparkles() ? "\nUnexplored objects glint" : ""), 19, Theme.INK);
        details.setTextAlignment(TextAlignment.CENTER);
        Text press = new Text("Press " + key);
        press.setFont(Theme.serifItalic(14));
        press.setFill(Theme.INK_SOFT);
        VBox col = new VBox(14, label, name, stamp, details, press);
        col.setAlignment(Pos.TOP_CENTER);
        f.getChildren().add(col);
        f.setOnMouseEntered(e -> {
            nav.audio().play(Sfx.HOVER);
            lift(f, -14, 1.04);
            f.setEffect(new DropShadow(36, Theme.CANDLE));
        });
        f.setOnMouseExited(e -> {
            lift(f, 0, 1);
            f.setEffect(new DropShadow(24, Color.BLACK));
        });
        f.setOnMouseClicked(e -> pick(d));
        return f;
    }

    private static void lift(StackPane f, double y, double s) {
        TranslateTransition t = new TranslateTransition(Duration.millis(160), f);
        t.setToY(y);
        t.play();
        ScaleTransition sc = new ScaleTransition(Duration.millis(160), f);
        sc.setToX(s);
        sc.setToY(s);
        sc.play();
    }

    private void pick(Difficulty d) {
        nav.audio().play(Sfx.PAGE);
        nav.startGame(d);
    }

    @Override
    public Parent root() { return root; }

    @Override
    public void onShow() { backdrop.start(); }

    @Override
    public void onHide() { backdrop.stop(); }

    @Override
    public boolean handleKey(KeyEvent e) {
        switch (e.getCode()) {
            case DIGIT1, NUMPAD1 -> pick(Difficulty.EASY);
            case DIGIT2, NUMPAD2 -> pick(Difficulty.MEDIUM);
            case DIGIT3, NUMPAD3 -> pick(Difficulty.HARD);
            case ESCAPE -> nav.mainMenu();
            default -> { return false; }
        }
        return e.getCode() != KeyCode.UNDEFINED;
    }
}
