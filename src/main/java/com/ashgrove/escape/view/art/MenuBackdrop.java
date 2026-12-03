package com.ashgrove.escape.view.art;

import com.ashgrove.escape.view.ui.Theme;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

import java.util.Random;

/** The detective's desk by candlelight, used behind menus and story pages. */
public final class MenuBackdrop {
    private MenuBackdrop() {
    }

    public static void paintStatic(GraphicsContext g, double w, double h) {
        Art.planks(g, 0, 0, w, h, Color.web("#3a2012"), 8, false, 1931);
        // scattered case papers
        Random r = new Random(14);
        for (int i = 0; i < 7; i++) {
            double px = r.nextDouble() * w * 0.9, py = r.nextDouble() * h * 0.8;
            Art.paper(g, px, py, 150 + r.nextDouble() * 80, 190 + r.nextDouble() * 60, r.nextDouble() * 40 - 20, i);
            Art.scribble(g, px + 18, py + 30, 120, 140, 9, i * 3L);
        }
        // photograph pinned with red string
        Art.paper(g, 980, 80, 170, 130, 6, 77);
        g.setFill(Art.vgrad(Color.web("#a89070"), Color.web("#5a4a38")));
        g.fillRect(995, 95, 140, 100);
        g.setStroke(Color.web("#a8281c"));
        g.setLineWidth(2);
        g.strokeLine(1065, 140, 1180, 420);
        g.strokeLine(1065, 140, 860, 610);
        // magnifying glass
        double mx = 1060, my = 540;
        Art.shadow(g, mx + 10, my + 14, 90, 70, 0.6);
        g.setFill(new RadialGradient(0, 0, mx - 20, my - 20, 90, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ffffff", 0.22)), new Stop(1, Color.web("#9ab8c8", 0.08))));
        g.fillOval(mx - 70, my - 70, 140, 140);
        g.setStroke(Theme.brassGradient());
        g.setLineWidth(10);
        g.strokeOval(mx - 70, my - 70, 140, 140);
        g.setStroke(Color.web("#2a160a"));
        g.setLineWidth(18);
        g.strokeLine(mx + 52, my + 52, mx + 130, my + 140);
        // candle
        g.setFill(Art.hgrad(Color.web("#e8dcc0"), Color.web("#b8a888")));
        g.fillRect(150, 460, 46, 140);
        Art.brassRect(g, 110, 590, 126, 18, 9);
        g.setFill(Color.web("#2a1a0a"));
        g.fillRect(171, 448, 4, 14);
        // pocket watch
        double wx = 240, wy = 210;
        Art.shadow(g, wx + 8, wy + 10, 70, 60, 0.6);
        g.setFill(Theme.brassGradient());
        g.fillOval(wx - 62, wy - 62, 124, 124);
        g.setFill(Color.web("#f4ead0"));
        g.fillOval(wx - 50, wy - 50, 100, 100);
        g.setStroke(Theme.INK);
        g.setLineWidth(2);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            g.strokeLine(wx + Math.cos(a) * 40, wy + Math.sin(a) * 40, wx + Math.cos(a) * 46, wy + Math.sin(a) * 46);
        }
        g.setLineWidth(3);
        g.strokeLine(wx, wy, wx + 22, wy - 18);
        g.strokeLine(wx, wy, wx - 6, wy - 34);
        Art.brassKnob(g, wx, wy - 70, 10);
    }

    public static void paintAmbient(GraphicsContext g, double w, double h, double t) {
        Art.flame(g, 173, 450, 9, t, 1);
        double flick = 0.92 + 0.08 * Math.sin(t * 9) + 0.04 * Math.sin(t * 23);
        g.setFill(new RadialGradient(0, 0, 173, 420, 900 * flick, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ffb050", 0.12)), new Stop(0.35, Color.TRANSPARENT),
                new Stop(1, Color.web("#000000", 0.82))));
        g.fillRect(0, 0, w, h);
        Art.dust(g, t, 0, 0, w, h, 60, Color.web("#ffe0b0"), 3);
        // second hand of the pocket watch
        double a = -Math.PI / 2 + (t % 60) / 60 * Math.PI * 2;
        g.setStroke(Theme.BLOOD);
        g.setLineWidth(1.5);
        g.strokeLine(240, 210, 240 + Math.cos(a) * 42, 210 + Math.sin(a) * 42);
    }
}
