package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.content.Story;
import com.ashgrove.escape.view.Navigator;
import com.ashgrove.escape.view.ui.Theme;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

/** Slowly scrolling credits; click or Esc returns to the menu. */
public final class CreditsScreen implements Screen {
    private final StackPane root = new StackPane();
    private final Backdrop backdrop = new Backdrop();
    private final VBox lines = new VBox(10);
    private final Navigator nav;
    private TranslateTransition scroll;

    public CreditsScreen(Navigator nav) {
        this.nav = nav;
        Rectangle shade = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.72));
        for (int i = 0; i < Story.CREDITS.size(); i++) {
            String s = Story.CREDITS.get(i);
            Text t = new Text(s);
            boolean heading = i == 0 || (i > 0 && Story.CREDITS.get(i - 1).isEmpty() && i + 1 < Story.CREDITS.size()
                    && !Story.CREDITS.get(i + 1).isEmpty());
            t.setFont(i == 0 ? Theme.display(54) : i == 1 ? Theme.serifItalic(30) : heading ? Theme.serifBold(16) : Theme.serif(24));
            t.setFill(heading && i > 1 ? Theme.BRASS : Theme.PAPER_LIGHT);
            lines.getChildren().add(t);
        }
        lines.setAlignment(Pos.TOP_CENTER);
        Pane holder = new Pane(lines);
        lines.setPrefWidth(Theme.WIDTH);
        root.getChildren().addAll(backdrop, shade, holder);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
        root.setCursor(Cursor.HAND);
        root.setOnMouseClicked(e -> nav.mainMenu());
    }

    @Override
    public Parent root() { return root; }

    @Override
    public void onShow() {
        backdrop.start();
        lines.setTranslateY(Theme.HEIGHT);
        scroll = new TranslateTransition(Duration.seconds(26), lines);
        scroll.setToY(-lines.prefHeight(Theme.WIDTH) - 40);
        scroll.setOnFinished(e -> nav.mainMenu());
        scroll.play();
    }

    @Override
    public void onHide() {
        backdrop.stop();
        if (scroll != null) scroll.stop();
    }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE || e.getCode() == KeyCode.SPACE || e.getCode() == KeyCode.ENTER) {
            nav.mainMenu();
            return true;
        }
        return false;
    }
}
