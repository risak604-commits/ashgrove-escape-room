package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.view.art.Art;
import com.ashgrove.escape.view.art.ItemArt;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/** Four illustrated "How to Play" pages. */
public final class TutorialOverlay implements Screen {
    private static final String[][] PAGES = {
            {"Investigate", "Move the mouse over the room. Anything you can examine glows with a brass outline and shows "
                    + "its name. Click to read notes, pick up items, or open locks and mechanisms."},
            {"Your Satchel", "Collected items go into your 8-slot satchel. Drag one item onto another to combine them. "
                    + "Drag an item onto an object in the room to use it there, or click the item and then click the object. "
                    + "Right-click (or double-click) an item to inspect it up close."},
            {"Journal, Hints & Time", "Every clue you read is copied into your Journal (J). Stuck? A Hint (H) costs points, "
                    + "and you only get a few. The clock in the middle keeps running. In the final minute it turns red. "
                    + "Solve all four puzzles in a room to move on."},
            {"Scoring & Keys", "You score points for each puzzle and for time left. Hints and mistakes cost points. "
                    + "Finish to earn up to three stars and a place in the ledger.\n\n"
                    + "Esc pause/close · J journal · H hint · 1-8 select item · E inspect · F11 fullscreen · M mute"}
    };

    private final StackPane root = new StackPane();
    private final Canvas art = new Canvas(360, 240);
    private final Text heading = Ui.title("", 34, Theme.INK);
    private final Label body = Ui.label("", 20, Theme.INK);
    private final Text counter = new Text();
    private final Button back;
    private final Button next;
    private final AudioManager audio;
    private final Runnable onDone;
    private int page;

    public TutorialOverlay(AudioManager audio, Runnable onDone) {
        this.audio = audio;
        this.onDone = onDone;
        heading.setEffect(null);
        Rectangle dim = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.7));
        StackPane panel = Ui.paperPanel(980, 520);
        body.setMaxWidth(500);
        body.setLineSpacing(4);
        counter.setFont(Theme.serif(14));
        counter.setFill(Theme.INK_SOFT);
        Text kicker = new Text("HOW TO PLAY");
        kicker.setFont(Theme.serifBold(14));
        kicker.setFill(Theme.BLOOD);
        VBox text = new VBox(12, kicker, heading, Ui.divider(Theme.BRASS_DARK, 13), body);
        text.setAlignment(Pos.CENTER_LEFT);
        HBox content = new HBox(36, art, text);
        content.setAlignment(Pos.CENTER);
        back = Ui.smallButton("◀  Back", audio, () -> show(page - 1));
        next = Ui.smallButton("Next  ▶", audio, this::nextOrDone);
        HBox nav = new HBox(20, back, counter, next);
        nav.setAlignment(Pos.CENTER);
        VBox col = new VBox(30, content, nav);
        col.setAlignment(Pos.CENTER);
        panel.getChildren().add(col);
        root.getChildren().addAll(dim, panel);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
        show(0);
    }

    private void nextOrDone() {
        if (page == PAGES.length - 1) onDone.run();
        else show(page + 1);
    }

    private void show(int p) {
        if (p < 0 || p >= PAGES.length) return;
        page = p;
        heading.setText(PAGES[p][0]);
        body.setText(PAGES[p][1]);
        counter.setText((p + 1) + " / " + PAGES.length);
        back.setDisable(p == 0);
        next.setText(p == PAGES.length - 1 ? "Begin  ✓" : "Next  ▶");
        audio.play(Sfx.PAGE);
        illustrate(p);
    }

    private void illustrate(int p) {
        GraphicsContext g = art.getGraphicsContext2D();
        g.setFill(Art.vgrad(Color.web("#2f3d2c"), Color.web("#1a2418")));
        g.fillRoundRect(0, 0, 360, 240, 16, 16);
        switch (p) {
            case 0 -> {
                Art.paper(g, 120, 80, 120, 80, -5, 3);
                Art.scribble(g, 132, 92, 96, 56, 4, 4);
                g.setStroke(Theme.BRASS_LIGHT);
                g.setLineWidth(2.5);
                g.setLineDashes(10, 6);
                g.strokeRoundRect(104, 66, 152, 108, 14, 14);
                g.setLineDashes((double[]) null);
                Art.glow(g, 180, 120, 120, Theme.CANDLE, 0.25);
                g.setFill(Color.web("#120a05", 0.9));
                g.fillRoundRect(124, 30, 112, 26, 6, 6);
                Art.text(g, "Note on the Desk", 180, 43, Theme.serifBold(13), Theme.PAPER_LIGHT, TextAlignment.CENTER);
                cursor(g, 230, 150);
            }
            case 1 -> {
                for (int i = 0; i < 4; i++) {
                    g.setFill(Color.web("#2a180e"));
                    g.fillRoundRect(40 + i * 72, 150, 62, 62, 8, 8);
                    g.setStroke(Theme.BRASS_DARK);
                    g.strokeRoundRect(40 + i * 72, 150, 62, 62, 8, 8);
                }
                ItemArt.draw(g, "key_bow", 44, 154, 54);
                ItemArt.draw(g, "key_blade", 116, 154, 54);
                ItemArt.draw(g, "brass_key", 150, 40, 90);
                g.setStroke(Theme.BRASS_LIGHT);
                g.setLineWidth(3);
                g.strokeLine(72, 150, 140, 120);
                g.strokeLine(145, 150, 175, 125);
                Art.text(g, "+", 108, 182, Theme.display(26), Theme.BRASS_LIGHT, TextAlignment.CENTER);
            }
            case 2 -> {
                Art.brassRect(g, 110, 30, 140, 56, 12);
                Art.text(g, "14:32", 180, 58, Theme.monoBold(34), Theme.INK, TextAlignment.CENTER);
                g.setFill(Color.web("#5a2418"));
                g.fillRoundRect(60, 110, 110, 100, 8, 8);
                Art.paper(g, 70, 118, 90, 84, 0, 5);
                Art.scribble(g, 78, 126, 72, 68, 5, 6);
                Art.glow(g, 260, 160, 50, Theme.CANDLE, 0.5);
                Art.text(g, "?", 260, 160, Theme.display(54), Theme.BRASS_LIGHT, TextAlignment.CENTER);
            }
            default -> {
                for (int i = 0; i < 3; i++) {
                    double x = 80 + i * 100;
                    double[] xs = new double[10], ys = new double[10];
                    for (int k = 0; k < 10; k++) {
                        double a = -Math.PI / 2 + k * Math.PI / 5;
                        double r = k % 2 == 0 ? 36 : 15;
                        xs[k] = x + Math.cos(a) * r;
                        ys[k] = 90 + Math.sin(a) * r;
                    }
                    g.setFill(Theme.brassGradient());
                    g.fillPolygon(xs, ys, 10);
                }
                String[] keys = {"Esc", "J", "H", "1-8", "E", "F11"};
                for (int i = 0; i < keys.length; i++) {
                    double x = 30 + i * 52;
                    g.setFill(Color.web("#f0e6c8"));
                    g.fillRoundRect(x, 160, 44, 40, 8, 8);
                    g.setStroke(Theme.BRASS_DARK);
                    g.strokeRoundRect(x, 160, 44, 40, 8, 8);
                    Art.text(g, keys[i], x + 22, 180, Theme.serifBold(13), Theme.INK, TextAlignment.CENTER);
                }
            }
        }
    }

    private static void cursor(GraphicsContext g, double x, double y) {
        g.setFill(Color.WHITE);
        g.setStroke(Color.BLACK);
        g.setLineWidth(1.5);
        double[] xs = {x, x, x + 7, x + 12, x + 15, x + 10, x + 18};
        double[] ys = {y, y + 26, y + 20, y + 30, y + 28, y + 18, y + 18};
        g.fillPolygon(xs, ys, 7);
        g.strokePolygon(xs, ys, 7);
    }

    @Override
    public Parent root() { return root; }

    @Override
    public boolean handleKey(KeyEvent e) {
        switch (e.getCode()) {
            case RIGHT, ENTER, SPACE -> nextOrDone();
            case LEFT -> show(page - 1);
            case ESCAPE -> onDone.run();
            default -> { return false; }
        }
        return e.getCode() != KeyCode.UNDEFINED;
    }
}
