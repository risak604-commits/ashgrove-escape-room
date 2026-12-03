package com.ashgrove.escape.view.screen;

import com.ashgrove.escape.audio.MusicTrack;
import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.content.Hotspot;
import com.ashgrove.escape.content.ItemCatalog;
import com.ashgrove.escape.content.LaboratoryRoom;
import com.ashgrove.escape.content.Reward;
import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.controller.GameListener;
import com.ashgrove.escape.controller.HintResult;
import com.ashgrove.escape.controller.InteractionResult;
import com.ashgrove.escape.model.Clue;
import com.ashgrove.escape.model.GameTimer;
import com.ashgrove.escape.model.ScoreBreakdown;
import com.ashgrove.escape.puzzle.Puzzle;
import com.ashgrove.escape.puzzle.PuzzleType;
import com.ashgrove.escape.view.Navigator;
import com.ashgrove.escape.view.art.Art;
import com.ashgrove.escape.view.art.ItemArt;
import com.ashgrove.escape.view.art.RoomPainter;
import com.ashgrove.escape.view.puzzle.PuzzleOverlay;
import com.ashgrove.escape.view.puzzle.PuzzleViewFactory;
import com.ashgrove.escape.view.ui.Theme;
import com.ashgrove.escape.view.ui.Toast;
import com.ashgrove.escape.view.ui.Ui;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.List;
import java.util.Optional;

/** One room: painted scene, clickable hotspots, HUD, satchel, timer loop and all feedback. */
public final class GameScreen implements Screen, GameListener {
    private final Navigator nav;
    private final GameController controller;
    private final RoomPainter painter;
    private final boolean tutorialFirst;

    private final Pane root = new Pane();
    private final Canvas sceneCanvas = new Canvas(Theme.WIDTH, Theme.HEIGHT);
    private final Canvas ambientCanvas = new Canvas(Theme.WIDTH, Theme.HEIGHT);
    private final Canvas darkCanvas = new Canvas(Theme.WIDTH, Theme.HEIGHT);
    private final Pane hotspotLayer = new Pane();
    private final Pane fxLayer = new Pane();
    private final InventoryBar inventory;
    private final Toast toast;

    private final Text timerText = new Text();
    private final StackPane timerPlaque = new StackPane();
    private final Label scoreLabel = new Label();
    private final Label progressLabel = new Label();
    private final Button hintButton;
    private final Button journalButton;

    private AnimationTimer loop;
    private long lastNanos;
    private double elapsed;
    private double mouseX = Theme.WIDTH / 2, mouseY = Theme.HEIGHT / 2;
    private String selectedItem;
    private PuzzleOverlay openPuzzle;
    private PauseOverlay pauseOverlay;
    private boolean leaving;
    private boolean darknessFading;

    public GameScreen(Navigator nav, GameController controller, boolean tutorialFirst) {
        this.nav = nav;
        this.controller = controller;
        this.tutorialFirst = tutorialFirst;
        this.painter = RoomPainter.forRoom(controller.currentRoom().id());

        root.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
        root.setBackground(Theme.fill(Color.BLACK, 0));
        ambientCanvas.setMouseTransparent(true);
        darkCanvas.setMouseTransparent(true);
        fxLayer.setMouseTransparent(true);
        hotspotLayer.setPrefSize(Theme.WIDTH, Theme.HEIGHT);
        hotspotLayer.setPickOnBounds(false);

        inventory = new InventoryBar(new InventoryBar.Actions() {
            @Override public void select(String itemId) { selectItem(itemId); }
            @Override public void inspect(String itemId) { inspectItem(itemId); }
            @Override public void combine(String a, String b) { combineItems(a, b); }
            @Override public void move(int from, int to) { controller.moveItem(from, to); }
        });

        hintButton = Ui.smallButton("Hint", nav.audio(), this::requestHint);
        journalButton = Ui.smallButton("Journal  [J]", nav.audio(), this::openJournal);
        Button pause = Ui.smallButton("❚❚  Menu", nav.audio(), this::openPause);
        HBox hud = buildHud(pause);

        root.getChildren().addAll(sceneCanvas, ambientCanvas, hotspotLayer, darkCanvas, fxLayer, hud, inventory.node());
        toast = new Toast(root, Theme.WIDTH / 2, 628);

        root.addEventFilter(MouseEvent.MOUSE_MOVED, e -> {
            mouseX = e.getX();
            mouseY = e.getY();
        });
        root.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> {
            mouseX = e.getX();
            mouseY = e.getY();
        });
        root.setOnMouseClicked(e -> {
            if (e.getTarget() == root || e.getTarget() == sceneCanvas) {
                if (selectedItem != null) selectItem(null);
            }
        });

        darkCanvas.setOpacity(painter.isDark(controller.state()) ? 1 : 0);
        repaint();
        refreshHud();
    }

    // ------------------------------------------------------------------ layout

    private HBox buildHud(Button pause) {
        Label chapter = new Label(controller.currentRoom().chapter().toUpperCase());
        chapter.setFont(Theme.serifBold(12));
        chapter.setTextFill(Theme.BRASS);
        Label title = new Label(controller.currentRoom().title());
        title.setFont(Theme.display(22));
        title.setTextFill(Theme.PAPER_LIGHT);
        progressLabel.setFont(Theme.serif(14));
        progressLabel.setTextFill(Theme.BRASS_LIGHT);
        javafx.scene.layout.VBox left = new javafx.scene.layout.VBox(0, chapter, title, progressLabel);
        left.setPrefWidth(400);

        timerText.setFont(Theme.monoBold(34));
        timerText.setFill(Theme.INK);
        timerPlaque.getChildren().add(timerText);
        timerPlaque.setPadding(new Insets(2, 22, 2, 22));
        timerPlaque.setBackground(Theme.fill(Theme.brassGradient(), 10));
        timerPlaque.setBorder(Theme.border(Theme.BRASS_DARK, 2, 10));
        timerPlaque.setEffect(new DropShadow(12, Color.BLACK));

        scoreLabel.setFont(Theme.serifBold(18));
        scoreLabel.setTextFill(Theme.PAPER_LIGHT);
        scoreLabel.setMinWidth(130);
        Region g1 = new Region();
        Region g2 = new Region();
        HBox.setHgrow(g1, Priority.ALWAYS);
        HBox.setHgrow(g2, Priority.ALWAYS);
        HBox right = new HBox(10, scoreLabel, hintButton, journalButton, pause);
        right.setAlignment(Pos.CENTER_RIGHT);
        HBox hud = new HBox(10, left, g1, timerPlaque, g2, right);
        hud.setAlignment(Pos.CENTER);
        hud.setPadding(new Insets(6, 18, 6, 18));
        hud.setPrefWidth(Theme.WIDTH);
        hud.setPrefHeight(64);
        hud.setBackground(Theme.fill(Theme.vertical(Color.web("#0d0704", 0.92), Color.web("#0d0704", 0.55)), 0));
        hud.setBorder(new javafx.scene.layout.Border(new javafx.scene.layout.BorderStroke(
                Color.TRANSPARENT, Color.TRANSPARENT, Theme.BRASS_DARK, Color.TRANSPARENT,
                javafx.scene.layout.BorderStrokeStyle.NONE, javafx.scene.layout.BorderStrokeStyle.NONE,
                javafx.scene.layout.BorderStrokeStyle.SOLID, javafx.scene.layout.BorderStrokeStyle.NONE,
                javafx.scene.layout.CornerRadii.EMPTY, new javafx.scene.layout.BorderWidths(1.5), Insets.EMPTY)));
        return hud;
    }

    private void repaint() {
        GraphicsContext g = sceneCanvas.getGraphicsContext2D();
        g.clearRect(0, 0, Theme.WIDTH, Theme.HEIGHT);
        painter.paint(g, controller.currentRoom(), controller.state());
        rebuildHotspots();
    }

    private void rebuildHotspots() {
        hotspotLayer.getChildren().clear();
        for (Hotspot h : controller.visibleHotspots()) {
            hotspotLayer.getChildren().add(hotspotNode(h));
        }
    }

    private Pane hotspotNode(Hotspot h) {
        Pane p = new Pane();
        p.setLayoutX(h.x());
        p.setLayoutY(h.y());
        p.setPrefSize(h.w(), h.h());
        p.setBackground(Theme.fill(Color.web("#ffffff", 0.001), 10));
        p.setCursor(Cursor.HAND);
        Rectangle glow = new Rectangle(h.w(), h.h());
        glow.setArcWidth(18);
        glow.setArcHeight(18);
        glow.setFill(Color.web("#ffd27a", 0.08));
        glow.setStroke(Theme.BRASS_LIGHT);
        glow.setStrokeWidth(2);
        glow.getStrokeDashArray().setAll(10.0, 6.0);
        glow.setEffect(new DropShadow(22, Theme.CANDLE));
        glow.setOpacity(0);
        glow.setMouseTransparent(true);
        Label tag = new Label(h.name());
        tag.setFont(Theme.serifBold(15));
        tag.setTextFill(Theme.PAPER_LIGHT);
        tag.setPadding(new Insets(3, 10, 3, 10));
        tag.setBackground(Theme.fill(Color.web("#120a05", 0.88), 6));
        tag.setBorder(Theme.border(Theme.BRASS, 1.2, 6));
        tag.setOpacity(0);
        tag.setMouseTransparent(true);
        tag.setLayoutY(h.y() > 110 ? -32 : h.h() + 6);
        tag.widthProperty().addListener((o, a, b) -> tag.setLayoutX((h.w() - b.doubleValue()) / 2));
        p.getChildren().addAll(glow, tag);

        Runnable on = () -> {
            fade(glow, 1);
            fade(tag, 1);
            if (selectedItem != null) tag.setText("Use " + ItemCatalog.get(selectedItem).name() + " on " + h.name());
        };
        Runnable off = () -> {
            fade(glow, 0);
            fade(tag, 0);
            tag.setText(h.name());
        };
        p.setOnMouseEntered(e -> {
            on.run();
            nav.audio().play(Sfx.HOVER);
        });
        p.setOnMouseExited(e -> off.run());
        p.setOnMouseClicked(e -> {
            e.consume();
            interact(h, selectedItem);
        });
        p.setOnDragOver(e -> {
            if (e.getDragboard().hasString() && e.getDragboard().getString().startsWith(InventoryBar.DRAG_PREFIX)) {
                e.acceptTransferModes(TransferMode.MOVE);
            }
            e.consume();
        });
        p.setOnDragEntered(e -> on.run());
        p.setOnDragExited(e -> off.run());
        p.setOnDragDropped(e -> {
            String[] parts = e.getDragboard().getString().split(":");
            if (parts.length == 3) interact(h, parts[1]);
            e.setDropCompleted(true);
            e.consume();
        });
        return p;
    }

    private static void fade(javafx.scene.Node n, double to) {
        FadeTransition f = new FadeTransition(Duration.millis(140), n);
        f.setToValue(to);
        f.play();
    }

    // ------------------------------------------------------------------ interaction

    private void interact(Hotspot h, String usingItem) {
        if (leaving || controller.state().isOver()) return;
        InteractionResult r = controller.interact(h.id(), usingItem);
        if (usingItem != null && r.kind() != InteractionResult.Kind.FAILED) selectItem(null);
        switch (r.kind()) {
            case NOTHING -> { }
            case MESSAGE -> {
                nav.audio().play(Sfx.CLICK);
                toast.show(r.message(), Toast.Tone.INFO);
            }
            case LOCKED -> {
                nav.audio().play(Sfx.DIAL);
                toast.show(r.message(), Toast.Tone.WARN);
                shakeHotspot(h);
            }
            case FAILED -> {
                nav.audio().play(Sfx.ERROR);
                toast.show(r.message(), Toast.Tone.BAD);
            }
            case CLUE -> showClue(r.clueId(), h, r.message());
            case PICKED_UP -> {
                nav.audio().play(Sfx.PICKUP);
                toast.show(r.message(), Toast.Tone.GOOD);
                flyToSatchel(r.itemId(), h.centerX(), h.centerY());
            }
            case OPEN_PUZZLE -> openPuzzle(r.puzzleId());
            case UNLOCKED -> {
                nav.audio().play(Sfx.UNLOCK);
                toast.show(r.message(), Toast.Tone.GOOD);
                flash(h);
            }
            case ITEM_USED -> {
                nav.audio().play(Sfx.SUCCESS);
                toast.show(r.message(), Toast.Tone.GOOD);
                flash(h);
                showClue(r.clueId(), h, "");
            }
            case COMBINED -> {
                nav.audio().play(Sfx.COMBINE);
                toast.show(r.message(), Toast.Tone.GOOD);
            }
            case EXIT -> leaveRoom(r.message());
        }
    }

    private void showClue(String clueId, Hotspot origin, String note) {
        Optional<Clue> clue = controller.clue(clueId);
        if (clue.isEmpty()) return;
        nav.audio().play(Sfx.PAGE);
        boolean typewriter = clueId.equals("study_letter") || clueId.equals("lab_poster") || clueId.equals("lab_schematic");
        String footer = note != null && !note.isBlank() ? note : "Recorded in your journal.";
        NoteOverlay[] ref = new NoteOverlay[1];
        ref[0] = new NoteOverlay(origin != null ? origin.name() : "Clue", clue.get().title(), clue.get().text(), footer,
                typewriter, origin != null ? origin.centerX() : Theme.WIDTH / 2,
                origin != null ? origin.centerY() : Theme.HEIGHT / 2,
                () -> nav.scenes().pop(ref[0]));
        nav.scenes().push(ref[0]);
    }

    private void openPuzzle(String puzzleId) {
        Puzzle p = controller.puzzle(puzzleId).orElseThrow();
        nav.audio().play(Sfx.PAGE);
        PuzzleOverlay[] ref = new PuzzleOverlay[1];
        ref[0] = new PuzzleOverlay(p, PuzzleViewFactory.create(p, controller, nav.audio()), nav.audio(),
                this::requestHint, controller.state().hintsRemaining(), solved -> {
                    nav.scenes().pop(ref[0]);
                    openPuzzle = null;
                });
        openPuzzle = ref[0];
        nav.scenes().push(ref[0]);
    }

    private void selectItem(String itemId) {
        if (itemId != null && !controller.state().inventory().contains(itemId)) itemId = null;
        selectedItem = itemId;
        inventory.refresh(controller.state().inventory().slots(), selectedItem);
        hotspotLayer.setCursor(itemId == null ? Cursor.DEFAULT : Cursor.CROSSHAIR);
        if (itemId != null) nav.audio().play(Sfx.CLICK);
    }

    private void inspectItem(String itemId) {
        nav.audio().play(Sfx.PAGE);
        List<String> others = controller.state().inventory().items().stream().filter(i -> !i.equals(itemId)).toList();
        InspectOverlay[] ref = new InspectOverlay[1];
        ref[0] = new InspectOverlay(itemId, others, nav.audio(), other -> {
            nav.scenes().pop(ref[0]);
            combineItems(itemId, other);
        }, () -> nav.scenes().pop(ref[0]));
        nav.scenes().push(ref[0]);
    }

    private void combineItems(String a, String b) {
        InteractionResult r = controller.combine(a, b);
        selectItem(null);
        if (r.kind() == InteractionResult.Kind.COMBINED) {
            nav.audio().play(Sfx.COMBINE);
            toast.show(r.message(), Toast.Tone.GOOD);
            int slot = controller.state().inventory().slotOf(r.itemId());
            sparkleAt(inventory.slotCenter(slot, root));
        } else if (r.kind() == InteractionResult.Kind.FAILED) {
            nav.audio().play(Sfx.ERROR);
            toast.show(r.message() + " (mistake)", Toast.Tone.BAD);
        }
    }

    private void requestHint() {
        String target = openPuzzle != null ? openPuzzle.puzzleId() : null;
        HintResult h = controller.requestHint(target);
        switch (h.status()) {
            case GIVEN, REPEATED -> {
                nav.audio().play(Sfx.HINT);
                String prefix = h.status() == HintResult.Status.REPEATED ? "(no further hints for this puzzle) " : "";
                if (openPuzzle != null && h.puzzleId() != null && h.puzzleId().equals(openPuzzle.puzzleId())) {
                    openPuzzle.showHint(prefix + h.text(), h.remaining());
                } else {
                    showNote("Inspector's Hint", h.puzzleTitle(), h.text(),
                            h.remaining() + (h.remaining() == 1 ? " hint" : " hints") + " left");
                }
            }
            case NONE_LEFT -> {
                nav.audio().play(Sfx.ERROR);
                String msg = "You have no hints left. Trust your own eyes now.";
                if (openPuzzle != null) openPuzzle.showHint(msg, 0);
                else toast.show(msg, Toast.Tone.BAD);
            }
            case NOTHING_TO_HINT -> {
                nav.audio().play(Sfx.HINT);
                toast.show(h.text(), Toast.Tone.INFO);
            }
        }
        refreshHud();
    }

    private void showNote(String kicker, String title, String body, String footer) {
        NoteOverlay[] ref = new NoteOverlay[1];
        ref[0] = new NoteOverlay(kicker, title, body, footer, false, Theme.WIDTH - 200, 30,
                () -> nav.scenes().pop(ref[0]));
        nav.scenes().push(ref[0]);
    }

    private void openJournal() {
        if (nav.scenes().isOpen(JournalOverlay.class)) return;
        nav.audio().play(Sfx.PAGE);
        JournalOverlay[] ref = new JournalOverlay[1];
        ref[0] = new JournalOverlay(controller, nav.audio(), () -> nav.scenes().pop(ref[0]));
        nav.scenes().push(ref[0]);
        journalButton.setEffect(null);
    }

    private void openPause() {
        if (pauseOverlay != null || controller.state().isOver() || leaving) return;
        controller.pauseTimer();
        nav.audio().play(Sfx.PAGE);
        pauseOverlay = new PauseOverlay(nav, controller, this::closePause);
        nav.scenes().push(pauseOverlay);
    }

    private void closePause() {
        if (pauseOverlay == null) return;
        nav.scenes().pop(pauseOverlay);
        pauseOverlay = null;
        controller.resumeTimer();
    }

    /** Pauses if the window is minimised. */
    public void pauseForBackground() {
        if (!leaving && !controller.state().isOver()) openPause();
    }

    private void leaveRoom(String message) {
        leaving = true;
        nav.audio().play(Sfx.DOOR);
        if (message != null && !message.isBlank()) toast.show(message, Toast.Tone.GOOD);
        Rectangle black = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.BLACK);
        black.setOpacity(0);
        root.getChildren().add(black);
        FadeTransition f = new FadeTransition(Duration.millis(1400), black);
        f.setDelay(Duration.millis(500));
        f.setToValue(1);
        f.setOnFinished(e -> {
            if (controller.state().isWon()) nav.gameWon(controller);
            else nav.roomCompleted(controller);
        });
        f.play();
    }

    // ------------------------------------------------------------------ effects

    private void flyToSatchel(String itemId, double x, double y) {
        int slot = controller.state().inventory().slotOf(itemId);
        Point2D target = inventory.slotCenter(slot, root);
        Canvas icon = new Canvas(80, 80);
        ItemArt.draw(icon.getGraphicsContext2D(), itemId, 0, 0, 80);
        icon.setLayoutX(x - 40);
        icon.setLayoutY(y - 40);
        icon.setEffect(new DropShadow(24, Theme.CANDLE));
        fxLayer.getChildren().add(icon);
        TranslateTransition move = new TranslateTransition(Duration.millis(700), icon);
        move.setToX(target.getX() - x);
        move.setToY(target.getY() - y);
        move.setInterpolator(Interpolator.EASE_IN);
        ScaleTransition shrink = new ScaleTransition(Duration.millis(700), icon);
        shrink.setFromX(1.4);
        shrink.setFromY(1.4);
        shrink.setToX(0.6);
        shrink.setToY(0.6);
        ParallelTransition pt = new ParallelTransition(move, shrink);
        pt.setOnFinished(e -> {
            fxLayer.getChildren().remove(icon);
            sparkleAt(target);
        });
        pt.play();
    }

    private void sparkleAt(Point2D p) {
        Canvas c = new Canvas(120, 120);
        Art.glow(c.getGraphicsContext2D(), 60, 60, 60, Theme.CANDLE, 0.9);
        c.setLayoutX(p.getX() - 60);
        c.setLayoutY(p.getY() - 60);
        fxLayer.getChildren().add(c);
        ScaleTransition s = new ScaleTransition(Duration.millis(450), c);
        s.setFromX(0.3);
        s.setFromY(0.3);
        s.setToX(1.4);
        s.setToY(1.4);
        FadeTransition f = new FadeTransition(Duration.millis(450), c);
        f.setToValue(0);
        ParallelTransition pt = new ParallelTransition(s, f);
        pt.setOnFinished(e -> fxLayer.getChildren().remove(c));
        pt.play();
    }

    private void flash(Hotspot h) {
        Canvas c = new Canvas(h.w() + 120, h.h() + 120);
        Art.glow(c.getGraphicsContext2D(), c.getWidth() / 2, c.getHeight() / 2,
                Math.max(h.w(), h.h()) * 0.8, Theme.CANDLE, 0.8);
        c.setLayoutX(h.x() - 60);
        c.setLayoutY(h.y() - 60);
        fxLayer.getChildren().add(c);
        FadeTransition f = new FadeTransition(Duration.millis(1100), c);
        f.setFromValue(1);
        f.setToValue(0);
        f.setOnFinished(e -> fxLayer.getChildren().remove(c));
        f.play();
    }

    private void shakeHotspot(Hotspot h) {
        hotspotLayer.getChildren().stream()
                .filter(n -> n.getLayoutX() == h.x() && n.getLayoutY() == h.y())
                .findFirst().ifPresent(n -> {
                    TranslateTransition t = new TranslateTransition(Duration.millis(50), n);
                    t.setByX(6);
                    t.setCycleCount(4);
                    t.setAutoReverse(true);
                    t.play();
                });
    }

    // ------------------------------------------------------------------ frame loop

    private void frame(long now) {
        if (lastNanos == 0) lastNanos = now;
        long deltaMs = (now - lastNanos) / 1_000_000;
        lastNanos = now;
        elapsed += deltaMs / 1000.0;
        controller.tick(deltaMs);

        long rem = controller.state().timer().remainingMillis();
        String txt = GameTimer.format(rem);
        if (!txt.equals(timerText.getText())) timerText.setText(txt);
        if (controller.state().timer().inWarningZone()) {
            double pulse = 0.5 + 0.5 * Math.sin(elapsed * 6.5);
            timerPlaque.setBackground(Theme.fill(Theme.vertical(Color.web("#e05a3a").interpolate(Color.web("#ff9a6a"), pulse),
                    Color.web("#7a1a0c")), 10));
            timerText.setFill(Color.WHITE);
            timerPlaque.setScaleX(1 + 0.05 * pulse);
            timerPlaque.setScaleY(1 + 0.05 * pulse);
        }

        GraphicsContext g = ambientCanvas.getGraphicsContext2D();
        g.clearRect(0, 0, Theme.WIDTH, Theme.HEIGHT);
        painter.paintAmbient(g, elapsed, controller.state());
        if (controller.difficulty().sparkles()) drawSparkles(g);

        if (darkCanvas.getOpacity() > 0) drawDarkness();
    }

    private void drawSparkles(GraphicsContext g) {
        for (Hotspot h : controller.visibleHotspots()) {
            if (controller.isVisited(h.id())) continue;
            double phase = (h.x() * 0.013 + h.y() * 0.007);
            double tw = Math.max(0, Math.sin(elapsed * 2.2 + phase * 6));
            double sx = h.x() + h.w() * 0.78, sy = h.y() + h.h() * 0.22;
            Art.glow(g, sx, sy, 16 + 10 * tw, Color.web("#fff3c0"), 0.7 * tw);
            g.setStroke(Color.web("#fffbe8", tw));
            g.setLineWidth(1.5);
            double r = 4 + 7 * tw;
            g.strokeLine(sx - r, sy, sx + r, sy);
            g.strokeLine(sx, sy - r, sx, sy + r);
        }
    }

    private void drawDarkness() {
        GraphicsContext g = darkCanvas.getGraphicsContext2D();
        g.clearRect(0, 0, Theme.WIDTH, Theme.HEIGHT);
        double flick = 1 + 0.03 * Math.sin(elapsed * 11) + 0.02 * Math.sin(elapsed * 23);
        double r = 210 * flick;
        g.setFill(new RadialGradient(0, 0, mouseX, mouseY, r, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#000000", 0.0)), new Stop(0.55, Color.web("#050302", 0.35)),
                new Stop(1, Color.web("#050302", 0.93))));
        g.fillRect(0, 0, Theme.WIDTH, Theme.HEIGHT);
        g.setFill(new RadialGradient(0, 0, mouseX, mouseY, r * 0.8, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ffc070", 0.10)), new Stop(1, Color.web("#ffc070", 0))));
        g.fillOval(mouseX - r, mouseY - r, r * 2, r * 2);
    }

    private void refreshHud() {
        ScoreBreakdown s = controller.score();
        scoreLabel.setText("Score  " + s.total());
        int solved = controller.solvedInRoom(), total = controller.puzzlesInRoom();
        StringBuilder pips = new StringBuilder();
        for (int i = 0; i < total; i++) pips.append(i < solved ? "◆ " : "◇ ");
        progressLabel.setText(pips + " " + solved + " / " + total + " puzzles");
        hintButton.setText("Hint (" + controller.state().hintsRemaining() + ")  [H]");
        hintButton.setDisable(false);
        inventory.refresh(controller.state().inventory().slots(), selectedItem);
    }

    // ------------------------------------------------------------------ GameListener

    @Override
    public void puzzleSolved(Puzzle p, Reward reward) {
        refreshHud();
        repaint();
        boolean overlayPuzzle = p.type() != PuzzleType.ITEM_COMBINATION;
        Runnable announce = () -> toast.show(reward.message(), Toast.Tone.GOOD);
        if (overlayPuzzle) {
            javafx.animation.PauseTransition wait = new javafx.animation.PauseTransition(Duration.millis(2000));
            wait.setOnFinished(e -> announce.run());
            wait.play();
        }
        if (reward.flags().contains(LaboratoryRoom.POWER) && darkCanvas.getOpacity() > 0 && !darknessFading) {
            darknessFading = true;
            FadeTransition f = new FadeTransition(Duration.millis(2200), darkCanvas);
            f.setDelay(Duration.millis(1800));
            f.setToValue(0);
            f.play();
        }
        for (String item : reward.items()) {
            Optional<Hotspot> origin = controller.currentRoom().hotspots().stream()
                    .filter(h -> h.action() instanceof com.ashgrove.escape.content.HotspotAction.OpenPuzzle op
                            && op.puzzleId().equals(p.id())).findFirst();
            origin.ifPresent(h -> {
                javafx.animation.PauseTransition wait = new javafx.animation.PauseTransition(Duration.millis(2100));
                wait.setOnFinished(e -> flyToSatchel(item, h.centerX(), h.centerY()));
                wait.play();
            });
        }
    }

    @Override
    public void mistakeMade() { refreshHud(); }

    @Override
    public void inventoryChanged() {
        if (selectedItem != null && !controller.state().inventory().contains(selectedItem)) selectedItem = null;
        refreshHud();
    }

    @Override
    public void journalChanged(String clueId) {
        journalButton.setEffect(new DropShadow(22, Theme.CANDLE));
    }

    @Override
    public void flagsChanged() {
        repaint();
        refreshHud();
    }

    @Override
    public void finalMinuteStarted() {
        nav.audio().play(Sfx.WARNING);
        toast.show("One minute left! The lantern is burning low...", Toast.Tone.WARN);
    }

    @Override
    public void warningSecond(long remainingMillis) {
        nav.audio().play(Sfx.TICK);
    }

    @Override
    public void timeExpired() {
        leaving = true;
        nav.audio().play(Sfx.LOSE);
        nav.scenes().closeAllOverlays();
        Rectangle black = new Rectangle(Theme.WIDTH, Theme.HEIGHT, Color.BLACK);
        black.setOpacity(0);
        root.getChildren().add(black);
        FadeTransition f = new FadeTransition(Duration.millis(1800), black);
        f.setToValue(1);
        f.setOnFinished(e -> nav.gameLost(controller));
        f.play();
    }

    // ------------------------------------------------------------------ Screen

    @Override
    public Parent root() { return root; }

    @Override
    public void onShow() {
        controller.addListener(this);
        nav.audio().playMusic(MusicTrack.byId(controller.currentRoom().musicId()));
        loop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                frame(now);
            }
        };
        loop.start();
        if (tutorialFirst) {
            nav.showTutorial(this::beginRoom);
        } else {
            beginRoom();
        }
    }

    private void beginRoom() {
        controller.startTimer();
        toast.show("Explore the room. Hover over objects and click anything that catches your eye.", Toast.Tone.INFO);
    }

    @Override
    public void onHide() {
        controller.removeListener(this);
        if (loop != null) loop.stop();
    }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (leaving) return false;
        KeyCode k = e.getCode();
        if (k == KeyCode.ESCAPE) {
            if (selectedItem != null) selectItem(null);
            else openPause();
            return true;
        }
        if (k == KeyCode.P) { openPause(); return true; }
        if (k == KeyCode.J) { openJournal(); return true; }
        if (k == KeyCode.H) { requestHint(); return true; }
        if (k == KeyCode.E || k == KeyCode.I) {
            if (selectedItem != null) inspectItem(selectedItem);
            else toast.show("Select an item first (keys 1-8), then press E to inspect it.", Toast.Tone.INFO);
            return true;
        }
        if (k.isDigitKey()) {
            String t = e.getText();
            if (t != null && t.length() == 1 && t.charAt(0) >= '1' && t.charAt(0) <= '8') {
                int slot = t.charAt(0) - '1';
                String id = controller.state().inventory().get(slot).orElse(null);
                selectItem(id != null && id.equals(selectedItem) ? null : id);
                return true;
            }
        }
        return false;
    }
}
