package com.ashgrove.escape.view.ui;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

/** Short feedback messages that slide in above the inventory and fade away. */
public final class Toast {
    public enum Tone { INFO, GOOD, BAD, WARN }

    private final VBox box = new VBox(8);

    public Toast(Pane host, double centerX, double bottomY) {
        box.setAlignment(Pos.BOTTOM_CENTER);
        box.setMouseTransparent(true);
        box.setPrefWidth(760);
        box.setLayoutX(centerX - 380);
        box.layoutYProperty().bind(box.heightProperty().multiply(-1).add(bottomY));
        host.getChildren().add(box);
    }

    public VBox node() { return box; }

    public void show(String text, Tone tone) {
        if (text == null || text.isBlank()) return;
        Label l = new Label(text);
        l.setWrapText(true);
        l.setMaxWidth(740);
        l.setFont(Theme.serif(18));
        l.setPadding(new Insets(10, 18, 10, 18));
        Color edge = switch (tone) {
            case GOOD -> Color.web("#8fc46a");
            case BAD -> Color.web("#e0705a");
            case WARN -> Color.web("#f0b54a");
            case INFO -> Theme.BRASS;
        };
        l.setTextFill(Theme.PAPER_LIGHT);
        l.setBackground(Theme.fill(Color.web("#140c07", 0.9), 8));
        l.setBorder(Theme.border(edge, 1.8, 8));
        l.setEffect(new DropShadow(14, Color.BLACK));
        l.setOpacity(0);
        l.setTranslateY(14);
        if (box.getChildren().size() >= 3) box.getChildren().remove(0);
        box.getChildren().add(l);

        FadeTransition in = new FadeTransition(Duration.millis(220), l);
        in.setToValue(1);
        TranslateTransition up = new TranslateTransition(Duration.millis(220), l);
        up.setToY(0);
        in.play();
        up.play();
        double seconds = Math.min(7, 2.6 + text.length() / 28.0);
        FadeTransition out = new FadeTransition(Duration.millis(500), l);
        out.setToValue(0);
        SequentialTransition seq = new SequentialTransition(new PauseTransition(Duration.seconds(seconds)), out);
        seq.setOnFinished(e -> box.getChildren().remove(l));
        seq.play();
    }
}
