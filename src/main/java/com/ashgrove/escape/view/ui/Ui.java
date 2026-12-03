package com.ashgrove.escape.view.ui;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.manager.AudioManager;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;

/** Factory for consistently styled widgets. Everything is styled through the Java API. */
public final class Ui {
    private Ui() {
    }

    /** A dark-wood button with a brass border, hover glow and press feedback. */
    public static Button button(String text, double width, AudioManager audio, Runnable action) {
        Button b = new Button(text);
        b.setFont(Theme.serifBold(19));
        b.setTextFill(Theme.BRASS_LIGHT);
        b.setPrefWidth(width);
        b.setMinHeight(44);
        b.setPadding(new Insets(8, 18, 8, 18));
        b.setCursor(Cursor.HAND);
        b.setFocusTraversable(true);
        styleButton(b, false);
        b.setOnMouseEntered(e -> {
            if (b.isDisabled()) return;
            styleButton(b, true);
            if (audio != null) audio.play(Sfx.HOVER);
        });
        b.setOnMouseExited(e -> styleButton(b, false));
        b.focusedProperty().addListener((o, was, is) -> styleButton(b, is));
        b.setOnMousePressed(e -> pulse(b, 0.96));
        b.setOnMouseReleased(e -> pulse(b, 1.0));
        b.disabledProperty().addListener((o, was, is) -> b.setOpacity(is ? 0.45 : 1));
        b.setOnAction(e -> {
            if (audio != null) audio.play(Sfx.CLICK);
            action.run();
        });
        return b;
    }

    public static Button smallButton(String text, AudioManager audio, Runnable action) {
        Button b = button(text, -1, audio, action);
        b.setFont(Theme.serifBold(15));
        b.setMinHeight(34);
        b.setPadding(new Insets(4, 12, 4, 12));
        return b;
    }

    private static void styleButton(Button b, boolean hot) {
        b.setBackground(Theme.fill(Theme.woodButton(hot), 6));
        b.setBorder(Theme.border(hot ? Theme.BRASS_LIGHT : Theme.BRASS, hot ? 2.2 : 1.6, 6));
        b.setEffect(hot ? new DropShadow(18, Theme.CANDLE.deriveColor(0, 1, 1, 0.55)) : new DropShadow(6, Color.BLACK));
        b.setTextFill(hot ? Color.web("#fff2c8") : Theme.BRASS_LIGHT);
    }

    private static void pulse(Node n, double to) {
        ScaleTransition st = new ScaleTransition(Duration.millis(80), n);
        st.setToX(to);
        st.setToY(to);
        st.play();
    }

    /** An aged-paper card with a brass rim. */
    public static StackPane paperPanel(double width, double height) {
        StackPane p = new StackPane();
        p.setPrefSize(width, height);
        p.setMaxSize(width, height);
        p.setBackground(Theme.fill(Theme.paperGradient(), 10));
        p.setBorder(Theme.border(Theme.BRASS_DARK, 3, 10));
        InnerShadow inner = new InnerShadow(40, Color.web("#7a5a2a", 0.55));
        DropShadow drop = new DropShadow(40, Color.BLACK);
        inner.setInput(drop);
        p.setEffect(inner);
        p.setPadding(new Insets(26));
        return p;
    }

    /** A dark translucent card for HUD-style panels. */
    public static StackPane darkPanel(double width, double height) {
        StackPane p = new StackPane();
        if (width > 0) {
            p.setPrefWidth(width);
            p.setMaxWidth(width);
        }
        if (height > 0) {
            p.setPrefHeight(height);
            p.setMaxHeight(height);
        }
        p.setBackground(Theme.fill(Theme.vertical(Color.web("#2a1a10", 0.94), Color.web("#120b06", 0.96)), 12));
        p.setBorder(Theme.border(Theme.BRASS, 2, 12));
        p.setEffect(new DropShadow(30, Color.BLACK));
        p.setPadding(new Insets(24));
        return p;
    }

    public static Text title(String text, double size, Color color) {
        Text t = new Text(text);
        t.setFont(Theme.display(size));
        t.setFill(color);
        t.setTextAlignment(TextAlignment.CENTER);
        DropShadow ds = new DropShadow(8, Color.web("#000000", 0.6));
        ds.setOffsetY(2);
        t.setEffect(ds);
        return t;
    }

    public static Label label(String text, double size, Color color) {
        Label l = new Label(text);
        l.setFont(Theme.serif(size));
        l.setTextFill(color);
        l.setWrapText(true);
        return l;
    }

    public static Label italic(String text, double size, Color color) {
        Label l = label(text, size, color);
        l.setFont(Theme.serifItalic(size));
        return l;
    }

    public static TextField textField(String prompt, double width) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setFont(Theme.monoBold(24));
        tf.setPrefWidth(width);
        tf.setMaxWidth(width);
        tf.setAlignment(Pos.CENTER);
        tf.setBackground(Theme.fill(Color.web("#f8efd6"), 4));
        tf.setBorder(Theme.border(Theme.BRASS_DARK, 2, 4));
        tf.setPadding(new Insets(8));
        return tf;
    }

    public static CheckBox checkBox(String text, boolean selected, AudioManager audio) {
        CheckBox c = new CheckBox(text);
        c.setFont(Theme.serif(18));
        c.setTextFill(Theme.PAPER_LIGHT);
        c.setSelected(selected);
        c.setCursor(Cursor.HAND);
        c.selectedProperty().addListener((o, a, b) -> {
            if (audio != null) audio.play(Sfx.CLICK);
        });
        return c;
    }

    public static Region spacer(double h) {
        Region r = new Region();
        r.setMinHeight(h);
        r.setPrefHeight(h);
        return r;
    }

    public static VBox column(double spacing, Node... children) {
        VBox v = new VBox(spacing, children);
        v.setAlignment(Pos.CENTER);
        return v;
    }

    /** Ornamental divider: ——— ✦ ——— drawn with text so it scales with fonts. */
    public static Text divider(Color color, double size) {
        Text t = new Text("———  ❖  ———");
        t.setFont(Theme.serif(size));
        t.setFill(color);
        return t;
    }
}
