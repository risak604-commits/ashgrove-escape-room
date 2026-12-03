package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.content.RoomDefinition;
import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.model.Clue;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Ui;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Leather-bound casebook: clue list on the left page, the selected entry on the right. */
public final class JournalOverlay implements Screen {
    private final StackPane root = new StackPane();
    private final VBox list = new VBox(4);
    private final Label entryTitle = new Label();
    private final Label entryBody = new Label();
    private final List<Label> rows = new ArrayList<>();
    private final List<String> ids = new ArrayList<>();
    private final HBox tabs = new HBox(8);
    private int chapter;
    private final GameController controller;
    private final AudioManager audio;
    private final Runnable onClose;
    private int selected = -1;

    public JournalOverlay(GameController controller, AudioManager audio, Runnable onClose) {
        this.controller = controller;
        this.audio = audio;
        this.onClose = onClose;
        Rectangle dim = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.web("#000000", 0.6));
        dim.setOnMouseClicked(e -> onClose.run());

        StackPane cover = new StackPane();
        cover.setMaxSize(1040, 600);
        cover.setPrefSize(1040, 600);
        cover.setBackground(Theme.fill(Theme.vertical(Color.web("#5a2418"), Color.web("#2e0f08")), 16));
        cover.setBorder(Theme.border(Theme.BRASS_DARK, 3, 16));
        cover.setEffect(new DropShadow(50, Color.BLACK));
        cover.setPadding(new Insets(18));

        VBox left = page();
        VBox right = page();
        Text heading = Ui.title("Casebook", 34, Theme.INK);
        heading.setEffect(null);
        RoomDefinition room = controller.currentRoom();
        Label progress = Ui.italic(room.chapter() + " · " + room.title() + " · puzzles solved "
                + controller.solvedInRoom() + " of " + controller.puzzlesInRoom(), 15, Theme.INK_SOFT);
        tabs.setAlignment(Pos.CENTER_LEFT);
        left.getChildren().addAll(heading, progress, tabs, Ui.divider(Theme.BRASS_DARK, 13), list);

        entryTitle.setFont(Theme.display(26));
        entryTitle.setTextFill(Theme.INK);
        entryTitle.setWrapText(true);
        entryBody.setFont(Theme.serif(19));
        entryBody.setTextFill(Theme.INK);
        entryBody.setWrapText(true);
        entryBody.setLineSpacing(4);
        entryBody.setMaxWidth(440);
        entryBody.setPrefHeight(400);
        entryBody.setAlignment(Pos.TOP_LEFT);
        Label keys = Ui.italic("↑ ↓ browse · ← → chapters · J or Esc to close", 14, Theme.INK_SOFT);
        right.getChildren().addAll(entryTitle, Ui.divider(Theme.BRASS_DARK, 13), entryBody, keys);

        Region spine = new Region();
        spine.setPrefWidth(8);
        spine.setBackground(Theme.fill(Theme.vertical(Color.web("#2a0c06"), Color.web("#120402")), 0));
        HBox pages = new HBox(0, left, spine, right);
        pages.setAlignment(Pos.CENTER);
        cover.getChildren().add(pages);
        root.getChildren().addAll(dim, cover);
        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);

        populate();
    }

    private VBox page() {
        VBox p = new VBox(10);
        p.setPrefSize(496, 560);
        p.setPadding(new Insets(24, 28, 24, 28));
        p.setBackground(Theme.fill(Theme.paperGradient(), 4));
        return p;
    }

    private void populate() {
        chapter = controller.state().roomIndex();
        for (int i = 0; i <= controller.state().roomIndex(); i++) {
            final int room = i;
            Button t = Ui.smallButton(controller.content().room(i).chapter(), audio, () -> showChapter(room));
            tabs.getChildren().add(t);
        }
        showChapter(chapter);
    }

    private void showChapter(int room) {
        chapter = room;
        list.getChildren().clear();
        rows.clear();
        ids.clear();
        selected = -1;
        for (int i = 0; i < tabs.getChildren().size(); i++) {
            tabs.getChildren().get(i).setOpacity(i == room ? 1 : 0.6);
        }
        RoomDefinition def = controller.content().room(room);
        Label sep = new Label(def.title().toUpperCase());
        sep.setFont(Theme.serifBold(12));
        sep.setTextFill(Theme.BLOOD);
        sep.setPadding(new Insets(2, 0, 2, 0));
        list.getChildren().add(sep);
        for (String id : controller.state().journal().entries()) {
            if (!def.clues().containsKey(id)) continue;
            Optional<Clue> c = controller.clue(id);
            if (c.isEmpty()) continue;
            Label row = new Label("\u2022  " + c.get().title());
            row.setFont(Theme.serif(18));
            row.setTextFill(Theme.INK);
            row.setCursor(Cursor.HAND);
            row.setMaxWidth(Double.MAX_VALUE);
            row.setPadding(new Insets(3, 8, 3, 8));
            final int idx = rows.size();
            row.setOnMouseClicked(e -> select(idx));
            rows.add(row);
            ids.add(id);
            list.getChildren().add(row);
        }
        if (rows.isEmpty()) {
            list.getChildren().add(Ui.italic("No clues yet. Examine anything that catches your eye.", 17, Theme.INK_SOFT));
            entryTitle.setText("Empty pages");
            entryBody.setText("Thorne always said: look twice, touch everything, believe nothing until it's proven.");
            return;
        }
        select(rows.size() - 1);
    }

    private void select(int idx) {
        if (idx < 0 || idx >= rows.size()) return;
        if (selected >= 0) rows.get(selected).setBackground(null);
        selected = idx;
        rows.get(idx).setBackground(Theme.fill(Color.web("#c19a4b", 0.35), 4));
        Clue c = controller.clue(ids.get(idx)).orElseThrow();
        entryTitle.setText(c.title());
        entryBody.setText(c.text());
        audio.play(Sfx.PAGE);
    }

    @Override
    public Parent root() { return root; }

    @Override
    public boolean handleKey(KeyEvent e) {
        switch (e.getCode()) {
            case ESCAPE, J -> onClose.run();
            case UP -> select(selected - 1);
            case DOWN -> select(selected + 1);
            case LEFT -> { if (chapter > 0) showChapter(chapter - 1); }
            case RIGHT -> { if (chapter < tabs.getChildren().size() - 1) showChapter(chapter + 1); }
            default -> { }
        }
        return e.getCode() != KeyCode.UNDEFINED;
    }
}
