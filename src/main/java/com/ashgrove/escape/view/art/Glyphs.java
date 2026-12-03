package com.ashgrove.escape.view.art;

import com.ashgrove.escape.view.ui.Theme;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;

/** Egyptian-style glyphs for Ra's journey, drawn into a size×size box. */
public final class Glyphs {
    private Glyphs() {
    }

    public static void draw(GraphicsContext g, String glyph, double x, double y, double size, Color ink) {
        g.save();
        g.translate(x, y);
        g.scale(size / 100.0, size / 100.0);
        g.setStroke(ink);
        g.setFill(ink);
        g.setLineWidth(5);
        switch (glyph) {
            case "SUNRISE" -> {
                g.strokeLine(10, 70, 90, 70);
                g.strokeArc(26, 38, 48, 64, 0, 180, ArcType.OPEN);
                for (int i = 0; i < 5; i++) {
                    double a = Math.PI * (0.15 + i * 0.175);
                    g.strokeLine(50 + Math.cos(a) * 32, 70 - Math.sin(a) * 38, 50 + Math.cos(a) * 44, 70 - Math.sin(a) * 52);
                }
            }
            case "NOON" -> {
                g.fillOval(30, 30, 40, 40);
                for (int i = 0; i < 8; i++) {
                    double a = i * Math.PI / 4;
                    g.strokeLine(50 + Math.cos(a) * 28, 50 + Math.sin(a) * 28, 50 + Math.cos(a) * 44, 50 + Math.sin(a) * 44);
                }
                g.setFill(Color.web("#000000", 0.35));
                g.fillOval(44, 44, 12, 12);
            }
            case "SUNSET" -> {
                g.strokeLine(10, 40, 90, 40);
                g.strokeArc(26, 14, 48, 54, 180, 180, ArcType.OPEN);
                for (int i = 0; i < 4; i++) g.strokeLine(26 + i * 16, 74, 26 + i * 16, 90);
            }
            case "NIGHT" -> {
                int n = 24;
                double[] xs = new double[n * 2], ys = new double[n * 2];
                for (int i = 0; i < n; i++) {
                    double a = Math.toRadians(70 + 220.0 * i / (n - 1));
                    xs[i] = 52 + Math.cos(a) * 32;
                    ys[i] = 50 - Math.sin(a) * 32;
                    double b = Math.toRadians(70 + 220.0 * (n - 1 - i) / (n - 1));
                    xs[n + i] = 64 + Math.cos(b) * 26;
                    ys[n + i] = 46 - Math.sin(b) * 26;
                }
                g.fillPolygon(xs, ys, n * 2);
                star(g, 72, 26, 8);
                star(g, 80, 60, 6);
                star(g, 60, 84, 5);
            }
            default -> {
                g.setFont(Theme.monoBold(48));
                g.fillText("?", 36, 66);
            }
        }
        g.restore();
    }

    private static void star(GraphicsContext g, double cx, double cy, double r) {
        double[] xs = new double[10], ys = new double[10];
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double rr = i % 2 == 0 ? r : r * 0.45;
            xs[i] = cx + Math.cos(a) * rr;
            ys[i] = cy + Math.sin(a) * rr;
        }
        g.fillPolygon(xs, ys, 10);
    }

    public static String label(String glyph) {
        return switch (glyph) {
            case "SUNRISE" -> "Sunrise";
            case "NOON" -> "Noon";
            case "SUNSET" -> "Sunset";
            case "NIGHT" -> "Night";
            default -> glyph;
        };
    }
}
