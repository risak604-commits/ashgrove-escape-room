package com.ashgrove.escape.view.art;

import com.ashgrove.escape.view.ui.Theme;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.Random;

/** Shared painting helpers for the vintage look: wood, paper, brass, light and grain. */
public final class Art {
    private static WritableImage grain;

    private Art() {
    }

    public static Color shade(Color c, double brightness) {
        return c.deriveColor(0, 1, brightness, 1);
    }

    public static Color alpha(Color c, double a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(1, a)));
    }

    public static LinearGradient vgrad(Color top, Color bottom) {
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE, new Stop(0, top), new Stop(1, bottom));
    }

    public static LinearGradient hgrad(Color left, Color right) {
        return new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE, new Stop(0, left), new Stop(1, right));
    }

    /** Wooden planks with grain. Horizontal planks run left-right. */
    public static void planks(GraphicsContext g, double x, double y, double w, double h, Color base,
                              int count, boolean vertical, long seed) {
        Random r = new Random(seed);
        double size = (vertical ? w : h) / count;
        for (int i = 0; i < count; i++) {
            Color c = shade(base, 0.85 + r.nextDouble() * 0.3);
            double px = vertical ? x + i * size : x;
            double py = vertical ? y : y + i * size;
            double pw = vertical ? size : w;
            double ph = vertical ? h : size;
            g.setFill(vertical ? hgrad(shade(c, 1.1), shade(c, 0.85)) : vgrad(shade(c, 1.12), shade(c, 0.82)));
            g.fillRect(px, py, pw, ph);
            grain(g, px, py, pw, ph, c, vertical, r);
            g.setStroke(alpha(Color.BLACK, 0.55));
            g.setLineWidth(1.6);
            if (vertical) g.strokeLine(px, py, px, py + ph);
            else g.strokeLine(px, py, px + pw, py);
            if (!vertical) {
                double joint = px + r.nextDouble() * pw;
                g.setStroke(alpha(Color.BLACK, 0.35));
                g.strokeLine(joint, py, joint, py + ph);
            }
        }
    }

    public static void grain(GraphicsContext g, double x, double y, double w, double h, Color c, boolean vertical, Random r) {
        g.save();
        g.beginPath();
        g.rect(x, y, w, h);
        g.clip();
        int lines = (int) Math.max(4, (vertical ? w : h) / 3.2);
        for (int k = 0; k < lines; k++) {
            g.setStroke(alpha(r.nextBoolean() ? shade(c, 0.55) : shade(c, 1.35), 0.12 + r.nextDouble() * 0.18));
            g.setLineWidth(0.6 + r.nextDouble() * 1.2);
            double off = r.nextDouble() * (vertical ? w : h);
            double amp = 1 + r.nextDouble() * 3;
            double freq = 0.004 + r.nextDouble() * 0.02;
            g.beginPath();
            int steps = 24;
            for (int s = 0; s <= steps; s++) {
                double t = (vertical ? h : w) * s / steps;
                double wobble = Math.sin(t * freq * 6.28 + k) * amp;
                double gx = vertical ? x + off + wobble : x + t;
                double gy = vertical ? y + t : y + off + wobble;
                if (s == 0) g.moveTo(gx, gy);
                else g.lineTo(gx, gy);
            }
            g.stroke();
        }
        // knots
        if (r.nextDouble() < 0.5) {
            double kx = x + r.nextDouble() * w, ky = y + r.nextDouble() * h;
            g.setStroke(alpha(shade(c, 0.45), 0.4));
            for (int i = 1; i < 4; i++) g.strokeOval(kx - i * 3, ky - i * 1.5, i * 6, i * 3);
        }
        g.restore();
    }

    /** A sheet of aged paper, optionally rotated about its centre. */
    public static void paper(GraphicsContext g, double x, double y, double w, double h, double angleDeg, long seed) {
        g.save();
        g.translate(x + w / 2, y + h / 2);
        g.rotate(angleDeg);
        g.setFill(alpha(Color.BLACK, 0.35));
        g.fillRect(-w / 2 + 3, -h / 2 + 4, w, h);
        g.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f3e6c4")), new Stop(0.7, Color.web("#e2cc98")), new Stop(1, Color.web("#c8a96c"))));
        g.fillRect(-w / 2, -h / 2, w, h);
        Random r = new Random(seed);
        for (int i = 0; i < 4; i++) {
            double sx = -w / 2 + r.nextDouble() * w, sy = -h / 2 + r.nextDouble() * h, sr = 4 + r.nextDouble() * w * 0.2;
            g.setFill(new RadialGradient(0, 0, sx, sy, sr, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#9a7a40", 0.18)), new Stop(1, Color.web("#9a7a40", 0))));
            g.fillOval(sx - sr, sy - sr, sr * 2, sr * 2);
        }
        g.setStroke(Color.web("#8a6a3a", 0.6));
        g.setLineWidth(1);
        g.strokeRect(-w / 2, -h / 2, w, h);
        g.restore();
    }

    /** Faint scribbled lines to suggest handwriting on a sheet. */
    public static void scribble(GraphicsContext g, double x, double y, double w, double h, int lines, long seed) {
        Random r = new Random(seed);
        g.setStroke(Color.web("#3a2a1a", 0.6));
        g.setLineWidth(1);
        double gap = h / (lines + 1);
        for (int i = 1; i <= lines; i++) {
            double ly = y + i * gap;
            double len = w * (0.55 + r.nextDouble() * 0.4);
            g.beginPath();
            g.moveTo(x, ly);
            for (double t = 0; t < len; t += 4) g.lineTo(x + t, ly + Math.sin(t * 0.7 + i) * 1.2);
            g.stroke();
        }
    }

    public static void glow(GraphicsContext g, double cx, double cy, double radius, Color c, double strength) {
        g.setFill(new RadialGradient(0, 0, cx, cy, radius, false, CycleMethod.NO_CYCLE,
                new Stop(0, alpha(c, strength)), new Stop(0.45, alpha(c, strength * 0.4)), new Stop(1, alpha(c, 0))));
        g.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
    }

    public static void vignette(GraphicsContext g, double w, double h, double strength) {
        g.setFill(new RadialGradient(0, 0, w / 2, h / 2, Math.max(w, h) * 0.72, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.TRANSPARENT), new Stop(0.6, alpha(Color.BLACK, strength * 0.25)),
                new Stop(1, alpha(Color.BLACK, strength))));
        g.fillRect(0, 0, w, h);
    }

    public static void shadow(GraphicsContext g, double cx, double cy, double rx, double ry, double strength) {
        g.setFill(new RadialGradient(0, 0, cx, cy, Math.max(rx, ry), false, CycleMethod.NO_CYCLE,
                new Stop(0, alpha(Color.BLACK, strength)), new Stop(1, Color.TRANSPARENT)));
        g.save();
        g.translate(cx, cy);
        g.scale(1, ry / rx);
        g.translate(-cx, -cy);
        g.fillOval(cx - rx, cy - rx, rx * 2, rx * 2);
        g.restore();
    }

    public static void brassRect(GraphicsContext g, double x, double y, double w, double h, double arc) {
        g.setFill(Theme.brassGradient());
        g.fillRoundRect(x, y, w, h, arc, arc);
        g.setStroke(Theme.BRASS_DARK);
        g.setLineWidth(1.2);
        g.strokeRoundRect(x, y, w, h, arc, arc);
        g.setStroke(alpha(Theme.BRASS_LIGHT, 0.7));
        g.strokeLine(x + arc / 2, y + 1.5, x + w - arc / 2, y + 1.5);
    }

    public static void brassKnob(GraphicsContext g, double cx, double cy, double r) {
        g.setFill(new RadialGradient(0, 0, cx - r * 0.35, cy - r * 0.35, r * 1.4, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#fff0b8")), new Stop(0.35, Theme.BRASS), new Stop(1, Theme.BRASS_DARK)));
        g.fillOval(cx - r, cy - r, r * 2, r * 2);
        g.setStroke(alpha(Color.BLACK, 0.5));
        g.setLineWidth(1);
        g.strokeOval(cx - r, cy - r, r * 2, r * 2);
    }

    /** Ornate gilt frame. */
    public static void giltFrame(GraphicsContext g, double x, double y, double w, double h, double t) {
        g.setFill(Theme.brassGradient());
        g.fillRect(x, y, w, h);
        g.setStroke(Theme.BRASS_DARK);
        g.setLineWidth(1.5);
        g.strokeRect(x + 2, y + 2, w - 4, h - 4);
        g.strokeRect(x + t - 3, y + t - 3, w - 2 * t + 6, h - 2 * t + 6);
        g.setFill(alpha(Theme.BRASS_LIGHT, 0.5));
        for (double i = x + 8; i < x + w - 8; i += 10) {
            g.fillOval(i, y + t / 2 - 1.5, 3, 3);
            g.fillOval(i, y + h - t / 2 - 1.5, 3, 3);
        }
    }

    public static void text(GraphicsContext g, String s, double x, double y, Font f, Color c, TextAlignment align) {
        g.setFont(f);
        g.setFill(c);
        g.setTextAlign(align);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(s, x, y);
    }

    /** Film-grain overlay, generated once. */
    public static void filmGrain(GraphicsContext g, double w, double h, double strength) {
        if (grain == null) {
            int gw = 320, gh = 180;
            grain = new WritableImage(gw, gh);
            PixelWriter pw = grain.getPixelWriter();
            Random r = new Random(42);
            for (int yy = 0; yy < gh; yy++) {
                for (int xx = 0; xx < gw; xx++) {
                    double v = r.nextDouble();
                    pw.setColor(xx, yy, v > 0.5 ? Color.color(1, 0.95, 0.85, (v - 0.5) * 0.5)
                            : Color.color(0, 0, 0, (0.5 - v) * 0.6));
                }
            }
        }
        g.save();
        g.setGlobalAlpha(strength);
        for (double yy = 0; yy < h; yy += grain.getHeight() * 2) {
            for (double xx = 0; xx < w; xx += grain.getWidth() * 2) {
                g.drawImage(grain, xx, yy, grain.getWidth() * 2, grain.getHeight() * 2);
            }
        }
        g.restore();
    }

    /** Small drifting dust motes for ambient layers. */
    public static void dust(GraphicsContext g, double t, double x, double y, double w, double h, int count, Color c, long seed) {
        Random r = new Random(seed);
        for (int i = 0; i < count; i++) {
            double px = x + ((r.nextDouble() * w + t * (4 + r.nextDouble() * 8)) % w);
            double py = y + ((r.nextDouble() * h + t * (2 + r.nextDouble() * 5)) % h);
            double tw = 0.5 + 0.5 * Math.sin(t * (0.8 + r.nextDouble() * 2) + i);
            double s = 1 + r.nextDouble() * 1.8;
            g.setFill(alpha(c, 0.15 + 0.45 * tw));
            g.fillOval(px, py, s, s);
        }
    }

    public static void flame(GraphicsContext g, double cx, double baseY, double size, double t, long seed) {
        double flick = 0.85 + 0.15 * Math.sin(t * 13 + seed) + 0.08 * Math.sin(t * 29 + seed * 3);
        double h = size * 2.2 * flick;
        double w = size * (0.9 + 0.1 * Math.sin(t * 17 + seed));
        double sway = Math.sin(t * 5 + seed) * size * 0.12;
        glow(g, cx, baseY - h * 0.4, size * 7 * flick, Theme.CANDLE, 0.22);
        g.setFill(new RadialGradient(0, 0, cx, baseY - h * 0.25, h * 0.7, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#fffbe0")), new Stop(0.4, Color.web("#ffd066")),
                new Stop(0.85, Color.web("#e8661c", 0.85)), new Stop(1, Color.web("#a02a0a", 0))));
        g.beginPath();
        g.moveTo(cx - w / 2, baseY);
        g.bezierCurveTo(cx - w * 0.7, baseY - h * 0.45, cx + sway - w * 0.2, baseY - h * 0.75, cx + sway, baseY - h);
        g.bezierCurveTo(cx + sway + w * 0.2, baseY - h * 0.75, cx + w * 0.7, baseY - h * 0.45, cx + w / 2, baseY);
        g.closePath();
        g.fill();
    }

    public static void arcStroke(GraphicsContext g, double cx, double cy, double r, double start, double extent) {
        g.strokeArc(cx - r, cy - r, r * 2, r * 2, start, extent, ArcType.OPEN);
    }
}
