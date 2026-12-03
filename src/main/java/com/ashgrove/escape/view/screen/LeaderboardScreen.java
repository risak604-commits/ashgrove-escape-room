package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.model.GameTimer;
import com.ashgrove.escape.model.HighScore;
import com.ashgrove.escape.view.Navigator;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import java.time.format.DateTimeFormatter;
import java.util.List;

/** The local ledger of best escapes, filterable by difficulty. */
public final class LeaderboardScreen implements Screen {
    private final StackPane root = new StackPane();
    private final Backdrop backdrop = new Backdrop();
    private final GridPane table = new GridPane();
    private final Label status = Ui.italic("", 16, Theme.INK_SOFT);
    private final Navigator nav;
    private final HBox tabs = new HBox(10);

    public LeaderboardScreen(Navigator nav) {
        this.nav = nav;
        Rectangle shade = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.5));
        StackPane card = Ui.paperPanel(900, 620);
        Text title = Ui.title("The Ledger of Escapes", 42, Theme.INK);
        title.setEffect(null);
        tabs.setAlignment(Pos.CENTER);
        tabs.getChildren().add(tab("All", null));
        for (Difficulty d : Difficulty.values()) tabs.getChildren().add(tab(d.label(), d));

        table.setHgap(26);
        table.setVgap(6);
        table.setAlignment(Pos.TOP_CENTER);
        double[] widths = {50, 220, 110, 110, 100, 90, 110};
        for (double w : widths) {
            ColumnConstraints cc = new ColumnConstraints(w);
            cc.setHalignment(HPos.LEFT);
            table.getColumnConstraints().add(cc);
        }
        VBox col = new VBox(14, title, Ui.divider(Theme.BRASS_DARK, 14), tabs, table, status,
                Ui.button("Back", 200, nav.audio(), nav::mainMenu));
        col.setAlignment(Pos.TOP_CENTER);
        card.getChildren().add(col);
        root.getChildren().addAll(backdrop, shade, card);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
    }

    private Button tab(String label, Difficulty d) {
        return Ui.smallButton(label, nav.audio(), () -> load(d));
    }

    private void load(Difficulty filter) {
        status.setText("Opening the ledger...");
        nav.loadLeaderboard(filter, this::show);
    }

    private void show(List<HighScore> scores) {
        table.getChildren().clear();
        String[] heads = {"#", "Name", "Difficulty", "Score", "Stars", "Time left", "Date"};
        for (int c = 0; c < heads.length; c++) {
            Label h = Ui.label(heads[c], 16, Theme.BLOOD);
            h.setFont(Theme.serifBold(16));
            table.add(h, c, 0);
        }
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMM yyyy");
        int r = 1;
        for (HighScore s : scores) {
            table.add(cell(Integer.toString(r)), 0, r);
            table.add(cell(s.name()), 1, r);
            table.add(cell(s.difficulty().label()), 2, r);
            Label sc = cell(Integer.toString(s.score()));
            sc.setFont(Theme.monoBold(18));
            table.add(sc, 3, r);
            Label st = cell("★".repeat(s.stars()) + "☆".repeat(3 - s.stars()));
            st.setTextFill(Theme.BRASS_DARK);
            table.add(st, 4, r);
            table.add(cell(GameTimer.format(s.remainingMillis())), 5, r);
            table.add(cell(s.date() == null ? "" : s.date().format(fmt)), 6, r);
            r++;
        }
        status.setText(scores.isEmpty() ? "No escapes recorded yet. Be the first to sign the ledger." : "");
        table.setPadding(new Insets(4));
    }

    private static Label cell(String s) {
        Label l = Ui.label(s, 18, Theme.INK);
        l.setWrapText(false);
        return l;
    }

    @Override
    public Parent root() { return root; }

    @Override
    public void onShow() {
        backdrop.start();
        load(null);
    }

    @Override
    public void onHide() { backdrop.stop(); }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (e.getCode() == KeyCode.ESCAPE) {
            nav.mainMenu();
            return true;
        }
        return false;
    }
}
