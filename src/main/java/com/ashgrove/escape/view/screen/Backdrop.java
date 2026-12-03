package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.view.art.Art;
import com.ashgrove.escape.view.art.MenuBackdrop;
import com.ashgrove.escape.view.ui.Theme;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.Pane;

/** Animated candle-lit desk shared by menu-style screens, with a slow Ken Burns drift. */
final class Backdrop extends Pane {
    private final Canvas still = new Canvas(Theme.WIDTH, Theme.HEIGHT);
    private final Canvas live = new Canvas(Theme.WIDTH, Theme.HEIGHT);
    private final AnimationTimer timer;
    private long start;

    Backdrop() {
        MenuBackdrop.paintStatic(still.getGraphicsContext2D(), Theme.WIDTH, Theme.HEIGHT);
        Art.filmGrain(still.getGraphicsContext2D(), Theme.WIDTH, Theme.HEIGHT, 0.4);
        getChildren().addAll(still, live);
        setPrefSize(Theme.WIDTH, Theme.HEIGHT);
        setMouseTransparent(true);
        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (start == 0) start = now;
                double t = (now - start) / 1e9;
                var g = live.getGraphicsContext2D();
                g.clearRect(0, 0, Theme.WIDTH, Theme.HEIGHT);
                MenuBackdrop.paintAmbient(g, Theme.WIDTH, Theme.HEIGHT, t);
                double zoom = 1.04 + 0.03 * Math.sin(t * 0.07);
                still.setScaleX(zoom);
                still.setScaleY(zoom);
                still.setTranslateX(Math.sin(t * 0.05) * 14);
                still.setTranslateY(Math.cos(t * 0.04) * 8);
            }
        };
    }

    void start() { timer.start(); }

    void stop() { timer.stop(); }
}
