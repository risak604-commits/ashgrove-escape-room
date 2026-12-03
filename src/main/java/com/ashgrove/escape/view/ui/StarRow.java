package com.ashgrove.escape.view.ui;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/** Three brass stars; earned stars pop in one after another. */
public final class StarRow extends HBox {
    private final List<Polygon> stars = new ArrayList<>();

    public StarRow(double size) {
        super(size * 0.35);
        setAlignment(javafx.geometry.Pos.CENTER);
        for (int i = 0; i < 3; i++) {
            Polygon p = star(size);
            p.setFill(Color.web("#3a2a1a"));
            p.setStroke(Theme.BRASS_DARK);
            p.setStrokeWidth(2);
            stars.add(p);
            getChildren().add(p);
        }
    }

    /** Animates {@code earned} stars; {@code onEach} runs as each star lands (for sound). */
    public void reveal(int earned, Runnable onEach) {
        Timeline tl = new Timeline();
        for (int i = 0; i < Math.min(3, earned); i++) {
            Polygon p = stars.get(i);
            double t0 = 0.5 + i * 0.45;
            tl.getKeyFrames().addAll(
                    new KeyFrame(Duration.seconds(t0), e -> {
                        p.setFill(Theme.brassGradient());
                        p.setStroke(Theme.BRASS_LIGHT);
                        p.setEffect(new DropShadow(22, Theme.CANDLE));
                        if (onEach != null) onEach.run();
                    }, new KeyValue(p.scaleXProperty(), 0.2), new KeyValue(p.scaleYProperty(), 0.2)),
                    new KeyFrame(Duration.seconds(t0 + 0.18),
                            new KeyValue(p.scaleXProperty(), 1.35), new KeyValue(p.scaleYProperty(), 1.35)),
                    new KeyFrame(Duration.seconds(t0 + 0.32),
                            new KeyValue(p.scaleXProperty(), 1.0), new KeyValue(p.scaleYProperty(), 1.0)));
        }
        tl.play();
    }

    public static Polygon star(double size) {
        Polygon p = new Polygon();
        double r1 = size / 2, r2 = size / 4.6;
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            double r = i % 2 == 0 ? r1 : r2;
            p.getPoints().addAll(r1 + Math.cos(a) * r, r1 + Math.sin(a) * r);
        }
        return p;
    }
}
