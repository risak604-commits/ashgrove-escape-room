package com.ashgrove.escape.view.ui;

import javafx.geometry.Insets;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

import java.util.List;

/** Vintage detective palette and typography, resolved against the fonts installed on this machine. */
public final class Theme {
    public static final double WIDTH = 1280;
    public static final double HEIGHT = 720;

    public static final Color INK = Color.web("#2b1d12");
    public static final Color INK_SOFT = Color.web("#4a3524");
    public static final Color PAPER = Color.web("#ead9b0");
    public static final Color PAPER_LIGHT = Color.web("#f4e8c8");
    public static final Color PAPER_DARK = Color.web("#c9b07a");
    public static final Color WOOD_DARK = Color.web("#24150c");
    public static final Color WOOD = Color.web("#3d2414");
    public static final Color WOOD_LIGHT = Color.web("#6b4124");
    public static final Color BRASS = Color.web("#c19a4b");
    public static final Color BRASS_LIGHT = Color.web("#ecd08a");
    public static final Color BRASS_DARK = Color.web("#7a5a22");
    public static final Color CANDLE = Color.web("#ffc56b");
    public static final Color BLOOD = Color.web("#9c2a1c");
    public static final Color SUCCESS = Color.web("#4f7a3a");
    public static final Color NIGHT = Color.web("#0d0a08");

    private static String serif;
    private static String mono;
    private static String display;

    private Theme() {
    }

    private static void resolve() {
        if (serif != null) return;
        List<String> families = Font.getFamilies();
        serif = pick(families, "Georgia", "Palatino Linotype", "Book Antiqua", "Palatino", "Baskerville",
                "Libre Baskerville", "DejaVu Serif", "Liberation Serif", "Times New Roman", "Serif");
        mono = pick(families, "Courier New", "Courier Prime", "American Typewriter", "Courier 10 Pitch",
                "Liberation Mono", "DejaVu Sans Mono", "Monospaced");
        display = pick(families, "Playfair Display", "Baskerville Old Face", "Didot", "Bodoni MT", "Georgia",
                "DejaVu Serif", serif);
    }

    private static String pick(List<String> families, String... preferred) {
        for (String p : preferred) {
            for (String f : families) {
                if (f.equalsIgnoreCase(p)) return f;
            }
        }
        return preferred[preferred.length - 1];
    }

    public static Font serif(double size) { resolve(); return Font.font(serif, FontWeight.NORMAL, size); }
    public static Font serifBold(double size) { resolve(); return Font.font(serif, FontWeight.BOLD, size); }
    public static Font serifItalic(double size) { resolve(); return Font.font(serif, FontWeight.NORMAL, FontPosture.ITALIC, size); }
    public static Font mono(double size) { resolve(); return Font.font(mono, FontWeight.NORMAL, size); }
    public static Font monoBold(double size) { resolve(); return Font.font(mono, FontWeight.BOLD, size); }
    public static Font display(double size) { resolve(); return Font.font(display, FontWeight.BOLD, size); }

    public static Background fill(Paint p, double radius) {
        return new Background(new BackgroundFill(p, new CornerRadii(radius), Insets.EMPTY));
    }

    public static Border border(Paint p, double width, double radius) {
        return new Border(new BorderStroke(p, BorderStrokeStyle.SOLID, new CornerRadii(radius), new BorderWidths(width)));
    }

    public static LinearGradient vertical(Color top, Color bottom) {
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE, new Stop(0, top), new Stop(1, bottom));
    }

    public static LinearGradient brassGradient() {
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, BRASS_LIGHT), new Stop(0.45, BRASS), new Stop(1, BRASS_DARK));
    }

    public static LinearGradient woodButton(boolean hover) {
        return hover
                ? vertical(Color.web("#7a4a28"), Color.web("#3d2414"))
                : vertical(Color.web("#5a3520"), Color.web("#2a180d"));
    }

    public static LinearGradient paperGradient() {
        return new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, PAPER_LIGHT), new Stop(0.6, PAPER), new Stop(1, PAPER_DARK));
    }
}
