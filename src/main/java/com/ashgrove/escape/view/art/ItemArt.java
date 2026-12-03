package com.ashgrove.escape.view.art;

import com.ashgrove.escape.view.ui.Theme;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;

/** Hand-painted icons for every inventory item, drawn into a size×size box. */
public final class ItemArt {
    private ItemArt() {
    }

    public static void draw(GraphicsContext g, String itemId, double x, double y, double size) {
        g.save();
        g.translate(x, y);
        g.scale(size / 100.0, size / 100.0);
        switch (itemId) {
            case "key_bow" -> keyBow(g);
            case "key_blade" -> keyBlade(g);
            case "brass_key" -> { keyBow(g); keyBlade(g); }
            case "lighthouse_map" -> map(g);
            case "rusty_key" -> rustyKey(g);
            case "lamp_housing" -> lampHousing(g, false);
            case "uv_bulb" -> bulb(g);
            case "uv_lamp" -> lampHousing(g, true);
            case "phosphor" -> phosphor(g);
            case "golden_wings" -> wings(g);
            case "scarab_amulet" -> scarab(g, 50, 52, 1);
            case "winged_scarab" -> { wings(g); scarab(g, 50, 50, 0.8); }
            case "clay_shard" -> shard(g);
            default -> unknown(g);
        }
        g.restore();
    }

    private static void keyBow(GraphicsContext g) {
        g.setFill(Theme.brassGradient());
        g.fillOval(10, 30, 40, 40);
        g.setFill(Color.web("#1a120c"));
        g.fillOval(20, 40, 20, 20);
        g.setStroke(Theme.BRASS_DARK);
        g.setLineWidth(2);
        g.strokeOval(10, 30, 40, 40);
        g.setFill(Theme.brassGradient());
        g.fillRect(48, 44, 12, 12);
        g.setFill(Theme.BRASS_LIGHT);
        g.fillOval(14, 33, 10, 6);
    }

    private static void keyBlade(GraphicsContext g) {
        g.setFill(Theme.brassGradient());
        g.fillRect(58, 45, 34, 10);
        g.fillRect(76, 55, 6, 12);
        g.fillRect(86, 55, 6, 16);
        g.setStroke(Theme.BRASS_DARK);
        g.setLineWidth(1.5);
        g.strokeRect(58, 45, 34, 10);
    }

    private static void rustyKey(GraphicsContext g) {
        g.setFill(Color.web("#7a4a2a"));
        g.fillOval(10, 34, 32, 32);
        g.setFill(Color.web("#1a120c"));
        g.fillOval(19, 43, 14, 14);
        g.setFill(Color.web("#6a3a1a"));
        g.fillRect(40, 46, 48, 8);
        g.fillRect(74, 54, 6, 10);
        g.setFill(Color.web("#a8622a", 0.7));
        g.fillOval(52, 44, 10, 6);
        g.fillOval(20, 36, 8, 6);
    }

    private static void map(GraphicsContext g) {
        g.setFill(Color.web("#000000", 0.3));
        g.fillRect(14, 18, 76, 70);
        g.setFill(Color.web("#e8d6a8"));
        g.fillPolygon(new double[]{10, 36, 62, 88, 88, 62, 36, 10}, new double[]{14, 18, 14, 18, 84, 80, 84, 80}, 8);
        g.setStroke(Color.web("#8a6a3a", 0.6));
        g.setLineWidth(1);
        g.strokeLine(36, 18, 36, 84);
        g.strokeLine(62, 14, 62, 80);
        g.setStroke(Color.web("#4a6a8a"));
        g.setLineWidth(2);
        g.beginPath();
        g.moveTo(14, 60);
        g.bezierCurveTo(30, 40, 50, 70, 84, 30);
        g.stroke();
        g.setStroke(Theme.BLOOD);
        g.setLineWidth(3);
        g.strokeLine(66, 30, 76, 40);
        g.strokeLine(76, 30, 66, 40);
    }

    private static void lampHousing(GraphicsContext g, boolean lit) {
        if (lit) {
            g.setFill(new RadialGradient(0, 0, 50, 34, 44, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#c060ff", 0.7)), new Stop(1, Color.web("#c060ff", 0))));
            g.fillOval(6, -10, 88, 88);
        }
        g.setFill(Theme.brassGradient());
        g.fillRect(36, 50, 28, 34);
        g.fillOval(28, 80, 44, 12);
        g.setFill(Color.web("#3a1a5a"));
        g.fillArc(24, 20, 52, 50, 0, 180, ArcType.CHORD);
        g.setFill(lit ? Color.web("#d090ff") : Color.web("#6a4a8a"));
        g.fillOval(30, 38, 40, 10);
        g.setStroke(Theme.BRASS_DARK);
        g.setLineWidth(2);
        g.strokeArc(24, 20, 52, 50, 0, 180, ArcType.CHORD);
    }

    private static void bulb(GraphicsContext g) {
        g.setFill(new RadialGradient(0, 0, 42, 36, 34, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#a070d0")), new Stop(1, Color.web("#2a0a4a"))));
        g.fillOval(26, 14, 48, 52);
        g.setFill(Theme.brassGradient());
        g.fillRect(38, 62, 24, 22);
        g.setStroke(Theme.BRASS_DARK);
        g.setLineWidth(1.5);
        for (int i = 0; i < 4; i++) g.strokeLine(38, 66 + i * 5, 62, 68 + i * 5);
        g.setFill(Color.web("#ffffff", 0.4));
        g.fillOval(34, 22, 10, 14);
    }

    private static void phosphor(GraphicsContext g) {
        g.setFill(new RadialGradient(0, 0, 50, 56, 40, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#b0ff80", 0.6)), new Stop(1, Color.web("#b0ff80", 0))));
        g.fillOval(10, 16, 80, 80);
        g.setFill(Color.web("#d8e8d0", 0.5));
        g.fillRoundRect(28, 28, 44, 58, 10, 10);
        g.setFill(Color.web("#90e060", 0.8));
        g.fillRoundRect(30, 52, 40, 32, 8, 8);
        g.setFill(Color.web("#5a3a1a"));
        g.fillRect(32, 20, 36, 10);
    }

    private static void wings(GraphicsContext g) {
        for (int side = -1; side <= 1; side += 2) {
            for (int f = 0; f < 5; f++) {
                g.setFill(f % 2 == 0 ? Theme.brassGradient() : Color.web("#b08030"));
                double len = 40 - f * 5;
                double yy = 40 + f * 7;
                double x0 = 50 + side * 8;
                g.fillPolygon(new double[]{x0, x0 + side * len, x0 + side * (len - 6)},
                        new double[]{yy, yy - 10 + f * 2, yy + 6}, 3);
            }
        }
        g.setFill(Color.web("#1a120c"));
        g.fillOval(44, 44, 12, 12);
    }

    private static void scarab(GraphicsContext g, double cx, double cy, double k) {
        g.save();
        g.translate(cx, cy);
        g.scale(k, k);
        g.setFill(new RadialGradient(0, 0, -6, -10, 30, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#5a7ad8")), new Stop(1, Color.web("#14205a"))));
        g.fillOval(-18, -22, 36, 44);
        g.setStroke(Theme.BRASS_LIGHT);
        g.setLineWidth(2);
        g.strokeLine(0, -14, 0, 20);
        g.strokeOval(-18, -22, 36, 44);
        g.setFill(Theme.brassGradient());
        g.fillOval(-10, -32, 20, 14);
        g.setStroke(Theme.BRASS);
        for (int i = -1; i <= 1; i++) {
            g.strokeLine(-18, i * 10, -28, i * 12 + 4);
            g.strokeLine(18, i * 10, 28, i * 12 + 4);
        }
        g.restore();
    }

    private static void shard(GraphicsContext g) {
        g.setFill(Color.web("#a8643a"));
        g.fillPolygon(new double[]{20, 70, 86, 54, 26}, new double[]{30, 18, 56, 84, 70}, 5);
        g.setStroke(Color.web("#5a2a14"));
        g.setLineWidth(1.5);
        g.strokeLine(34, 40, 62, 36);
        g.strokeLine(38, 52, 70, 54);
        g.strokeLine(40, 64, 58, 70);
    }

    private static void unknown(GraphicsContext g) {
        g.setFill(Color.web("#7a6a5a"));
        g.fillOval(25, 25, 50, 50);
    }
}
