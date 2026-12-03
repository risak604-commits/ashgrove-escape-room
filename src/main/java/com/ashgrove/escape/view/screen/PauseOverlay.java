package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.model.GameTimer;
import com.ashgrove.escape.view.Navigator;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

/** Pause menu. The game clock is stopped while this is open. */
public final class PauseOverlay implements Screen {
    private final StackPane root = new StackPane();
    private final Runnable onResume;
    private final Label status;

    public PauseOverlay(Navigator nav, GameController controller, Runnable onResume) {
        this.onResume = onResume;
        Rectangle dim = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.7));
        StackPane panel = Ui.darkPanel(440, 560);
        Text title = Ui.title("Paused", 44, Theme.BRASS_LIGHT);
        Label info = Ui.italic(controller.difficulty().label() + " · "
                + GameTimer.format(controller.state().timer().remainingMillis()) + " left · "
                + controller.state().hintsRemaining() + " hints", 16, Theme.PAPER);
        status = Ui.italic(" ", 15, Theme.BRASS);
        VBox col = new VBox(12, title, info, Ui.divider(Theme.BRASS, 14),
                Ui.button("Resume", 280, nav.audio(), onResume),
                Ui.button("Save Game", 280, nav.audio(), () -> {
                    status.setText("Saving...");
                    nav.saveGame(controller, ok -> status.setText(ok ? "Game saved." : "Could not save the game."));
                }),
                Ui.button("Settings", 280, nav.audio(), () -> nav.scenes().push(new SettingsOverlayHolder(nav).overlay)),
                Ui.button("How to Play", 280, nav.audio(), () -> nav.showTutorial(null)),
                Ui.button("Save & Main Menu", 280, nav.audio(), () -> nav.saveGame(controller, ok -> nav.mainMenu())),
                status);
        col.setAlignment(Pos.CENTER);
        panel.getChildren().add(col);
        root.getChildren().addAll(dim, panel);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
    }

    /** Lets the settings overlay close itself without a forward reference. */
    private static final class SettingsOverlayHolder {
        private final SettingsOverlay overlay;

        SettingsOverlayHolder(Navigator nav) {
            SettingsOverlay[] ref = new SettingsOverlay[1];
            ref[0] = new SettingsOverlay(nav, () -> nav.scenes().pop(ref[0]));
            overlay = ref[0];
        }
    }

    @Override
    public Parent root() { return root; }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE || e.getCode() == KeyCode.P) {
            onResume.run();
            return true;
        }
        return false;
    }
}
