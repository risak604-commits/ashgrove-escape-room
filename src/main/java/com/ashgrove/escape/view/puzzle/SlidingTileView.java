package com.ashgrove.escape.view.puzzle;

import com.ashgrove.escape.audio.Sfx;
import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.puzzle.AttemptResult;
import com.ashgrove.escape.puzzle.SlidingTilePuzzle;
import com.ashgrove.escape.view.art.Art;
import com.ashgrove.escape.view.ui.Theme;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.util.Duration;

/** 3×3 sliding picture puzzle showing the Ravenscar lighthouse. */
final class SlidingTileView extends PuzzleView {
    private static final double BOARD = 330;

    private final SlidingTilePuzzle puzzle;
    private final Pane board = new Pane();
    private final ImageView[] tileViews;
    private final Text moves = new Text();
    private final HBox root;
    private final WritableImage picture;
    private boolean animating;

    SlidingTileView(GameController controller, AudioManager audio, SlidingTilePuzzle puzzle) {
        super(controller, audio);
        this.puzzle = puzzle;
        int n = puzzle.size();
        double cell = BOARD / n;
        picture = paintPicture();
        tileViews = new ImageView[n * n];
        for (int v = 1; v < n * n; v++) {
            ImageView iv = new ImageView(picture);
            int r = (v - 1) / n, c = (v - 1) % n;
            iv.setViewport(new Rectangle2D(c * cell, r * cell, cell, cell));
            iv.setFitWidth(cell - 3);
            iv.setFitHeight(cell - 3);
            iv.setCursor(Cursor.HAND);
            final int value = v;
            iv.setOnMouseClicked(e -> clickTile(value));
            tileViews[v] = iv;
            board.getChildren().add(iv);
        }
        board.setPrefSize(BOARD, BOARD);
        board.setMinSize(BOARD, BOARD);
        board.setMaxSize(BOARD, BOARD);
        board.setBackground(Theme.fill(Color.web("#120a05"), 4));
        board.setClip(new Rectangle(BOARD, BOARD));
        StackPane frame = new StackPane(board);
        frame.setBackground(Theme.fill(Theme.brassGradient(), 8));
        frame.setMaxSize(BOARD + 16, BOARD + 16);
        frame.setPrefSize(BOARD + 16, BOARD + 16);

        ImageView target = new ImageView(picture);
        target.setFitWidth(150);
        target.setFitHeight(150);
        Text targetLabel = new Text("Picture on the lid:");
        targetLabel.setFont(Theme.serifItalic(15));
        targetLabel.setFill(Theme.INK_SOFT);
        moves.setFont(Theme.serif(16));
        moves.setFill(Theme.INK);
        Text help = new Text("Click a tile next to the gap,\nor use the arrow keys.");
        help.setFont(Theme.serifItalic(15));
        help.setFill(Theme.INK_SOFT);
        VBox side = new VBox(10, targetLabel, target, moves, help);
        side.setAlignment(Pos.CENTER_LEFT);
        root = new HBox(30, frame, side);
        root.setAlignment(Pos.CENTER);
        layoutTiles(false);
    }

    private WritableImage paintPicture() {
        Canvas c = new Canvas(BOARD, BOARD);
        GraphicsContext g = c.getGraphicsContext2D();
        g.setFill(Art.vgrad(Color.web("#0b1530"), Color.web("#3a3050")));
        g.fillRect(0, 0, BOARD, BOARD);
        Art.glow(g, 250, 70, 50, Color.web("#f0f0d0"), 0.6);
        g.setFill(Color.web("#f0eed8"));
        g.fillOval(236, 56, 28, 28);
        // beam
        g.setFill(Color.web("#fff6b0", 0.35));
        g.fillPolygon(new double[]{150, 0, 0}, new double[]{98, 40, 150}, 3);
        g.fillPolygon(new double[]{170, BOARD, BOARD}, new double[]{98, 60, 140}, 3);
        // sea
        g.setFill(Art.vgrad(Color.web("#14304a"), Color.web("#061420")));
        g.fillRect(0, 230, BOARD, 100);
        g.setStroke(Color.web("#8ab0c8", 0.5));
        for (int i = 0; i < 12; i++) g.strokeLine(10 + i * 28, 250 + (i % 3) * 18, 30 + i * 28, 248 + (i % 3) * 18);
        // cliff
        g.setFill(Color.web("#1a1410"));
        g.fillPolygon(new double[]{60, 110, 220, 260, 260, 40}, new double[]{240, 200, 196, 232, 330, 330}, 6);
        // tower with stripes
        for (int k = 0; k < 6; k++) {
            g.setFill(k % 2 == 0 ? Color.web("#e8e0c8") : Color.web("#a8281c"));
            double y0 = 110 + k * 15;
            double topW = 28 + k * 2.2, botW = 30 + (k + 1) * 2.2;
            g.fillPolygon(new double[]{160 - topW / 2, 160 + topW / 2, 160 + botW / 2, 160 - botW / 2},
                    new double[]{y0, y0, y0 + 15, y0 + 15}, 4);
        }
        g.setFill(Color.web("#2a2a2a"));
        g.fillRect(144, 86, 32, 24);
        Art.glow(g, 160, 98, 40, Color.web("#fff6b0"), 1);
        g.setFill(Color.web("#fff6b0"));
        g.fillRect(150, 90, 20, 14);
        g.setFill(Color.web("#1a1a1a"));
        g.fillPolygon(new double[]{140, 180, 160}, new double[]{88, 88, 72}, 3);
        // numbers in corners help orientation
        for (int v = 1; v < 9; v++) {
            int r = (v - 1) / 3, cc = (v - 1) % 3;
            g.setFill(Color.web("#000000", 0.45));
            g.fillOval(cc * 110 + 6, r * 110 + 6, 20, 20);
            g.setFill(Color.web("#ecd08a"));
            g.setFont(Theme.serifBold(12));
            g.fillText(Integer.toString(v), cc * 110 + 12, r * 110 + 20);
        }
        SnapshotParameters sp = new SnapshotParameters();
        sp.setFill(Color.BLACK);
        return c.snapshot(sp, null);
    }

    private void layoutTiles(boolean animate) {
        int n = puzzle.size();
        double cell = BOARD / n;
        for (int idx = 0; idx < n * n; idx++) {
            int v = puzzle.tileAt(idx);
            if (v == 0) continue;
            ImageView iv = tileViews[v];
            double x = (idx % n) * cell + 1.5, y = (idx / n) * cell + 1.5;
            if (animate && (iv.getLayoutX() != x || iv.getLayoutY() != y)) {
                double dx = iv.getLayoutX() - x, dy = iv.getLayoutY() - y;
                iv.setLayoutX(x);
                iv.setLayoutY(y);
                iv.setTranslateX(dx);
                iv.setTranslateY(dy);
                TranslateTransition tt = new TranslateTransition(Duration.millis(110), iv);
                tt.setToX(0);
                tt.setToY(0);
                animating = true;
                tt.setOnFinished(e -> animating = false);
                tt.play();
            } else {
                iv.setLayoutX(x);
                iv.setLayoutY(y);
            }
        }
        moves.setText("Moves: " + puzzle.moves());
    }

    private void clickTile(int value) {
        if (animating || puzzle.isSolved()) return;
        int[] tiles = puzzle.tiles();
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i] == value) {
                slide(i);
                return;
            }
        }
    }

    private void slide(int index) {
        if (controller.slideTile(puzzle.id(), index)) {
            audio.play(Sfx.SLIDE);
            layoutTiles(true);
            if (puzzle.isSolved()) reporter.accept(AttemptResult.CORRECT, null);
        }
    }

    @Override
    public Node node() { return root; }

    @Override
    public boolean handleKey(KeyEvent e) {
        if (animating || puzzle.isSolved()) return false;
        int n = puzzle.size();
        int gap = puzzle.gapIndex();
        int r = gap / n, c = gap % n;
        // Arrow moves the tile that sits opposite the arrow into the gap.
        int target = switch (e.getCode()) {
            case UP -> r < n - 1 ? gap + n : -1;
            case DOWN -> r > 0 ? gap - n : -1;
            case LEFT -> c < n - 1 ? gap + 1 : -1;
            case RIGHT -> c > 0 ? gap - 1 : -1;
            default -> -2;
        };
        if (target == -2) return false;
        if (target >= 0) slide(target);
        return e.getCode() != KeyCode.UNDEFINED;
    }

    @Override
    public void celebrate() {
        ImageView last = new ImageView(picture);
        double cell = BOARD / puzzle.size();
        last.setViewport(new Rectangle2D(BOARD - cell, BOARD - cell, cell, cell));
        last.setFitWidth(cell - 3);
        last.setFitHeight(cell - 3);
        last.setLayoutX(BOARD - cell + 1.5);
        last.setLayoutY(BOARD - cell + 1.5);
        last.setOpacity(0);
        board.getChildren().add(last);
        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(Duration.millis(500), last);
        ft.setToValue(1);
        ft.play();
    }
}
