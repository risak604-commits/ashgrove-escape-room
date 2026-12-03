package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.content.ItemCatalog;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.model.Item;
import com.ashgrove.escape.view.art.Art;
import com.ashgrove.escape.view.art.ItemArt;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.List;
import java.util.function.Consumer;

/** Zoomed inspection of an inventory item, with the option to combine it with another. */
public final class InspectOverlay implements Screen {
    private final StackPane root = new StackPane();
    private final Canvas art = new Canvas(280, 280);
    private final Runnable onClose;
    private TranslateTransition bob;
    private RotateTransition sway;

    public InspectOverlay(String itemId, List<String> others, AudioManager audio,
                          Consumer<String> onCombine, Runnable onClose) {
        this.onClose = onClose;
        Item item = ItemCatalog.get(itemId);
        Rectangle dim = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.7));
        dim.setOnMouseClicked(e -> onClose.run());

        GraphicsContext g = art.getGraphicsContext2D();
        Art.glow(g, 140, 140, 140, Theme.CANDLE, 0.35);
        ItemArt.draw(g, itemId, 20, 20, 240);

        Text name = Ui.title(item.name(), 36, Theme.BRASS_LIGHT);
        Label desc = Ui.label(item.description(), 19, Theme.PAPER_LIGHT);
        desc.setMaxWidth(440);
        VBox info = new VBox(14, name, Ui.divider(Theme.BRASS, 14), desc);
        info.setAlignment(Pos.CENTER_LEFT);
        if (!others.isEmpty()) {
            Label combineLabel = Ui.italic("Combine with:", 16, Theme.BRASS);
            FlowPane buttons = new FlowPane(8, 8);
            buttons.setPrefWrapLength(440);
            for (String o : others) {
                Button b = Ui.smallButton(ItemCatalog.get(o).name(), audio, () -> onCombine.accept(o));
                buttons.getChildren().add(b);
            }
            info.getChildren().addAll(Ui.spacer(8), combineLabel, buttons);
        }
        info.getChildren().addAll(Ui.spacer(10), Ui.smallButton("Put Away  [Esc]", audio, onClose));

        HBox body = new HBox(40, art, info);
        body.setAlignment(Pos.CENTER);
        StackPane panel = Ui.darkPanel(900, 440);
        panel.getChildren().add(body);
        root.getChildren().addAll(dim, panel);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
    }

    @Override
    public Parent root() { return root; }

    @Override
    public void onShow() {
        art.setScaleX(0.3);
        art.setScaleY(0.3);
        ScaleTransition zoom = new ScaleTransition(Duration.millis(380), art);
        zoom.setToX(1);
        zoom.setToY(1);
        zoom.setInterpolator(Interpolator.EASE_OUT);
        zoom.play();
        bob = new TranslateTransition(Duration.seconds(2.4), art);
        bob.setFromY(-6);
        bob.setToY(6);
        bob.setAutoReverse(true);
        bob.setCycleCount(Animation.INDEFINITE);
        bob.setInterpolator(Interpolator.EASE_BOTH);
        bob.play();
        sway = new RotateTransition(Duration.seconds(3.1), art);
        sway.setFromAngle(-4);
        sway.setToAngle(4);
        sway.setAutoReverse(true);
        sway.setCycleCount(Animation.INDEFINITE);
        sway.setInterpolator(Interpolator.EASE_BOTH);
        sway.play();
    }

    @Override
    public void onHide() {
        if (bob != null) bob.stop();
        if (sway != null) sway.stop();
    }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE || e.getCode() == KeyCode.E || e.getCode() == KeyCode.I) {
            onClose.run();
            return true;
        }
        return true;
    }
}
