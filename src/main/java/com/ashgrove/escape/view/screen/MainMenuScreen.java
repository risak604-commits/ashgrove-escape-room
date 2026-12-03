package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.audio.MusicTrack;
import com.ashgrove.escape.content.Story;
import com.ashgrove.escape.view.Navigator;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import javafx.util.Duration;

/** Title screen. "Continue" is enabled once the save check (off the UI thread) finds a save. */
public final class MainMenuScreen implements Screen {
    private final StackPane root = new StackPane();
    private final Backdrop backdrop = new Backdrop();
    private final Button continueButton;
    private final VBox menu;
    private final StackPane titleCard;
    private final Navigator nav;

    public MainMenuScreen(Navigator nav, boolean hasSave) {
        this.nav = nav;
        Text kicker = new Text("A DETECTIVE MYSTERY IN THREE ROOMS");
        kicker.setFont(Theme.serifBold(14));
        kicker.setFill(Theme.BLOOD);
        Text t1 = Ui.title("Digital Escape Room", 54, Theme.INK);
        t1.setEffect(null);
        Text t2 = new Text(Story.TITLE);
        t2.setFont(Theme.serifItalic(30));
        t2.setFill(Theme.INK_SOFT);
        VBox titleBox = new VBox(6, kicker, t1, Ui.divider(Theme.BRASS_DARK, 16), t2);
        titleBox.setAlignment(Pos.CENTER);
        titleCard = Ui.paperPanel(600, 230);
        titleCard.getChildren().add(titleBox);
        titleCard.setRotate(-1.5);

        continueButton = Ui.button("Continue", 300, nav.audio(), nav::continueGame);
        continueButton.setDisable(!hasSave);
        menu = new VBox(10,
                continueButton,
                Ui.button("New Case", 300, nav.audio(), nav::chooseDifficulty),
                Ui.button("How to Play", 300, nav.audio(), () -> nav.showTutorial(null)),
                Ui.button("Leaderboard", 300, nav.audio(), nav::showLeaderboard),
                Ui.button("Settings", 300, nav.audio(), nav::showSettings),
                Ui.button("Credits", 300, nav.audio(), nav::showCredits),
                Ui.button("Quit", 300, nav.audio(), nav::quit));
        menu.setAlignment(Pos.CENTER);

        VBox column = new VBox(34, titleCard, menu);
        column.setAlignment(Pos.CENTER);
        column.setPadding(new Insets(20));
        Text version = new Text("v1.0 · F11 fullscreen · M mute");
        version.setFont(Theme.serif(13));
        version.setFill(Color.web("#e8d8b0", 0.6));
        StackPane.setAlignment(version, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(version, new Insets(0, 16, 10, 0));
        root.getChildren().addAll(backdrop, column, version);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
    }

    @Override
    public Parent root() { return root; }

    @Override
    public void onShow() {
        backdrop.start();
        nav.audio().playMusic(MusicTrack.MENU);
        titleCard.setTranslateY(-40);
        titleCard.setOpacity(0);
        TranslateTransition drop = new TranslateTransition(Duration.millis(900), titleCard);
        drop.setToY(0);
        FadeTransition fade = new FadeTransition(Duration.millis(900), titleCard);
        fade.setToValue(1);
        new ParallelTransition(drop, fade).play();
        for (int i = 0; i < menu.getChildren().size(); i++) {
            var n = menu.getChildren().get(i);
            n.setOpacity(0);
            n.setTranslateX(-30);
            FadeTransition f = new FadeTransition(Duration.millis(350), n);
            f.setDelay(Duration.millis(500 + i * 70));
            f.setToValue(n instanceof Button b && b.isDisabled() ? 0.45 : 1);
            TranslateTransition tr = new TranslateTransition(Duration.millis(350), n);
            tr.setDelay(Duration.millis(500 + i * 70));
            tr.setToX(0);
            f.play();
            tr.play();
        }
    }

    @Override
    public void onHide() { backdrop.stop(); }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ENTER && !continueButton.isDisabled()) {
            continueButton.fire();
            return true;
        }
        return false;
    }
}
