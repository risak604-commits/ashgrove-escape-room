package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.view.Navigator;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

/** Music and effects volumes, mute and fullscreen. Changes apply immediately. */
public final class SettingsOverlay implements Screen {
    private final StackPane root = new StackPane();
    private final Navigator nav;
    private final Runnable onClose;

    public SettingsOverlay(Navigator nav, Runnable onClose) {
        this.nav = nav;
        this.onClose = onClose;
        Rectangle dim = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.65));
        StackPane panel = Ui.darkPanel(620, 480);

        Text title = Ui.title("Settings", 40, Theme.BRASS_LIGHT);
        Slider music = slider(nav.settings().musicVolume());
        Label musicPct = pct(music.getValue());
        music.valueProperty().addListener((o, a, b) -> {
            nav.settings().setMusicVolume(b.doubleValue());
            nav.audio().setMusicVolume(b.doubleValue());
            musicPct.setText(Math.round(b.doubleValue() * 100) + "%");
        });
        Slider sfx = slider(nav.settings().sfxVolume());
        Label sfxPct = pct(sfx.getValue());
        sfx.valueProperty().addListener((o, a, b) -> {
            nav.settings().setSfxVolume(b.doubleValue());
            nav.audio().setSfxVolume(b.doubleValue());
            sfxPct.setText(Math.round(b.doubleValue() * 100) + "%");
        });
        sfx.setOnMouseReleased(e -> nav.audio().play(Sfx.PICKUP));

        CheckBox mute = Ui.checkBox("Mute all sound  (M)", nav.settings().muted(), nav.audio());
        mute.selectedProperty().addListener((o, a, b) -> {
            nav.settings().setMuted(b);
            nav.audio().setMuted(b);
        });
        CheckBox full = Ui.checkBox("Fullscreen  (F11)", nav.scenes().isFullscreen(), nav.audio());
        full.selectedProperty().addListener((o, a, b) -> {
            if (b != nav.scenes().isFullscreen()) nav.toggleFullscreen();
        });

        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(18);
        grid.setAlignment(Pos.CENTER);
        grid.addRow(0, Ui.label("Music", 20, Theme.PAPER_LIGHT), music, musicPct);
        grid.addRow(1, Ui.label("Sound effects", 20, Theme.PAPER_LIGHT), sfx, sfxPct);
        grid.add(mute, 0, 2, 3, 1);
        grid.add(full, 0, 3, 3, 1);

        String audioNote = nav.audio().isEnabled() ? "" : "No audio device was found; the game will play silently.";
        Label note = Ui.italic(audioNote, 14, Theme.BRASS);
        VBox col = new VBox(18, title, Ui.divider(Theme.BRASS, 14), grid, note,
                Ui.button("Done", 200, nav.audio(), this::close));
        col.setAlignment(Pos.CENTER);
        panel.getChildren().add(col);
        root.getChildren().addAll(dim, panel);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
    }

    private static Slider slider(double v) {
        Slider s = new Slider(0, 1, v);
        s.setPrefWidth(280);
        s.setBlockIncrement(0.05);
        return s;
    }

    private static Label pct(double v) {
        Label l = Ui.label(Math.round(v * 100) + "%", 18, Theme.BRASS_LIGHT);
        l.setMinWidth(56);
        return l;
    }

    private void close() {
        nav.persistSettings();
        onClose.run();
    }

    @Override
    public Parent root() { return root; }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) {
            close();
            return true;
        }
        return false;
    }
}
