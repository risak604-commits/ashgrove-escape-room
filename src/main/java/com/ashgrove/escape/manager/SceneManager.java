package com.ashgrove.escape.manager;

import com.ashgrove.escape.view.screen.Screen;
import com.ashgrove.escape.view.ui.Theme;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Predicate;

/**
 * Owns the window. Content is laid out on a fixed 1280×720 design surface that is uniformly scaled
 * and letterboxed to the window, so every screen looks right at any size and in fullscreen.
 */
public final class SceneManager {
    private final Stage stage;
    private final Scene scene;
    private final Pane design = new Pane();
    private final StackPane screenLayer = new StackPane();
    private final Pane overlayLayer = new Pane();
    private final Deque<Screen> overlays = new ArrayDeque<>();
    private final Scale scale = new Scale(1, 1, 0, 0);
    private Screen current;
    private Predicate<KeyEvent> globalKeys = e -> false;

    public SceneManager(Stage stage) {
        this.stage = stage;
        design.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
        design.setMinSize(Theme.WIDTH, Theme.HEIGHT);
        design.setMaxSize(Theme.WIDTH, Theme.HEIGHT);
        design.setClip(new Rectangle(Theme.WIDTH, Theme.HEIGHT));
        screenLayer.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
        overlayLayer.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
        overlayLayer.setPickOnBounds(false);
        design.getChildren().addAll(screenLayer, overlayLayer);
        design.getTransforms().add(scale);

        StackPane outer = new StackPane(new Group(design));
        outer.setBackground(Theme.fill(Color.BLACK, 0));
        scene = new Scene(outer, Theme.WIDTH, Theme.HEIGHT, Color.BLACK);
        outer.widthProperty().addListener((o, a, b) -> rescale());
        outer.heightProperty().addListener((o, a, b) -> rescale());

        scene.addEventHandler(KeyEvent.KEY_PRESSED, this::dispatchKey);
        stage.setScene(scene);
        stage.setFullScreenExitHint("");
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setMinWidth(640);
        stage.setMinHeight(400);
    }

    private void rescale() {
        double w = scene.getWidth(), h = scene.getHeight();
        if (w <= 0 || h <= 0) return;
        double s = Math.min(w / Theme.WIDTH, h / Theme.HEIGHT);
        scale.setX(s);
        scale.setY(s);
    }

    public Scene scene() { return scene; }
    public Stage stage() { return stage; }

    /** Keys handled before screens see them (fullscreen, mute). */
    public void setGlobalKeys(Predicate<KeyEvent> handler) { this.globalKeys = handler; }

    private void dispatchKey(KeyEvent e) {
        boolean typing = scene.getFocusOwner() instanceof TextInputControl;
        if (typing && e.getCode() != KeyCode.ESCAPE && e.getCode() != KeyCode.ENTER && e.getCode() != KeyCode.F11) {
            return;
        }
        if (globalKeys.test(e)) {
            e.consume();
            return;
        }
        Screen target = overlays.isEmpty() ? current : overlays.peek();
        if (target != null && target.handleKey(e)) e.consume();
    }

    /** Cross-fades to a new screen. All overlays are closed. */
    public void show(Screen next) {
        closeAllOverlays();
        Screen prev = current;
        current = next;
        Parent node = next.root();
        node.setOpacity(0);
        screenLayer.getChildren().add(node);
        if (prev != null) {
            prev.onHide();
            Node old = prev.root();
            FadeTransition out = new FadeTransition(Duration.millis(280), old);
            out.setToValue(0);
            out.setOnFinished(e -> screenLayer.getChildren().remove(old));
            out.play();
        }
        FadeTransition in = new FadeTransition(Duration.millis(450), node);
        in.setToValue(1);
        in.play();
        node.requestFocus();
        next.onShow();
    }

    public Screen current() { return current; }

    /** Shows an overlay above the current screen with a zoom-in. */
    public void push(Screen overlay) {
        overlays.push(overlay);
        Parent node = overlay.root();
        overlayLayer.getChildren().add(node);
        node.setOpacity(0);
        node.setScaleX(0.94);
        node.setScaleY(0.94);
        FadeTransition f = new FadeTransition(Duration.millis(180), node);
        f.setToValue(1);
        ScaleTransition s = new ScaleTransition(Duration.millis(220), node);
        s.setToX(1);
        s.setToY(1);
        new ParallelTransition(f, s).play();
        node.requestFocus();
        overlay.onShow();
    }

    /** Closes the given overlay if it is open. */
    public void pop(Screen overlay) {
        if (!overlays.remove(overlay)) return;
        overlay.onHide();
        Node node = overlay.root();
        FadeTransition f = new FadeTransition(Duration.millis(150), node);
        f.setToValue(0);
        f.setOnFinished(e -> overlayLayer.getChildren().remove(node));
        f.play();
        Screen top = overlays.isEmpty() ? current : overlays.peek();
        if (top != null) top.root().requestFocus();
    }

    public void closeAllOverlays() {
        while (!overlays.isEmpty()) {
            Screen o = overlays.pop();
            o.onHide();
            overlayLayer.getChildren().remove(o.root());
        }
    }

    public boolean hasOverlay() { return !overlays.isEmpty(); }

    public boolean isOpen(Class<? extends Screen> type) {
        return overlays.stream().anyMatch(type::isInstance);
    }

    public void setFullscreen(boolean on) {
        stage.setFullScreen(on);
    }

    public boolean isFullscreen() { return stage.isFullScreen(); }
}
