package com.ashgrove.escape.dev;

import com.ashgrove.escape.app.EscapeRoomApp;
import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.SceneManager;
import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Labeled;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.robot.Robot;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Developer tool (not a unit test): drives the real application with the JavaFX Robot and saves
 * screenshots, so the UI can be play-tested headlessly under Xvfb.
 * Usage: ScreenshotTour <outputDir> <script>   where script is "study" or "full".
 */
public final class ScreenshotTour {
    private static EscapeRoomApp app;
    private static Stage stage;
    private static Robot robot;
    private static File out;
    private static int shotNo;

    public static void main(String[] args) throws Exception {
        out = new File(args.length > 0 ? args[0] : "shots");
        out.mkdirs();
        String script = args.length > 1 ? args[1] : "study";
        CompletableFuture<Void> started = new CompletableFuture<>();
        Platform.startup(() -> {
            try {
                stage = new Stage();
                app = new EscapeRoomApp();
                app.start(stage);
                robot = new Robot();
                stage.toFront();
                stage.requestFocus();
                started.complete(null);
            } catch (Exception e) {
                started.completeExceptionally(e);
            }
        });
        started.get(30, TimeUnit.SECONDS);
        try {
            Tour t = new Tour();
            t.run(script);
            System.out.println("TOUR COMPLETE");
        } catch (Throwable e) {
            e.printStackTrace();
            shot("zz-failure");
            System.out.println("TOUR FAILED: " + e);
        } finally {
            Platform.runLater(() -> {
                app.stop();
                Platform.exit();
            });
            Thread.sleep(800);
            System.exit(0);
        }
    }

    static <T> T fx(Callable<T> c) throws Exception {
        if (Platform.isFxApplicationThread()) return c.call();
        CompletableFuture<T> f = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                f.complete(c.call());
            } catch (Throwable e) {
                f.completeExceptionally(e);
            }
        });
        return f.get(20, TimeUnit.SECONDS);
    }

    static void sleep(double s) throws InterruptedException {
        Thread.sleep((long) (s * 1000));
    }

    static void shot(String name) throws Exception {
        WritableImage img = fx(() -> stage.getScene().snapshot(null));
        int w = (int) img.getWidth(), h = (int) img.getHeight();
        BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        PixelReader pr = img.getPixelReader();
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) bi.setRGB(x, y, pr.getArgb(x, y));
        File f = new File(out, String.format("%02d-%s.png", ++shotNo, name));
        ImageIO.write(bi, "png", f);
        String state = fx(() -> scenes().current().getClass().getSimpleName() + " overlays=" + scenes().hasOverlay()
                + " focused=" + stage.isFocused() + " owner=" + stage.getScene().getFocusOwner());
        System.out.println("shot " + f.getName() + "  [" + state + "]");
    }

    static SceneManager scenes() throws Exception {
        return fx(() -> app.scenes());
    }

    static GameController game() throws Exception {
        Field f = EscapeRoomApp.class.getDeclaredField("currentGame");
        f.setAccessible(true);
        return fx(() -> (GameController) f.get(app));
    }

    /** Converts design coordinates (1280×720) to screen coordinates via the current screen root. */
    static Point2D design(double x, double y) throws Exception {
        return fx(() -> scenes().current().root().localToScreen(x, y));
    }

    static void move(Point2D p) throws Exception {
        // Xvfb has no window manager, so there is no title bar even though JavaFX reserves one.
        double dx = fx(() -> stage.getScene().getX()), dy = fx(() -> stage.getScene().getY());
        fx(() -> {
            robot.mouseMove(p.getX() - dx, p.getY() - dy);
            return null;
        });
        sleep(0.12);
    }

    static void clickAt(double dx, double dy) throws Exception {
        move(design(dx, dy));
        click(MouseButton.PRIMARY);
    }

    static void click(MouseButton b) throws Exception {
        fx(() -> {
            robot.mouseClick(b);
            return null;
        });
        sleep(0.35);
    }

    static void key(KeyCode... codes) throws Exception {
        for (KeyCode k : codes) {
            fx(() -> {
                robot.keyPress(k);
                robot.keyRelease(k);
                return null;
            });
            sleep(0.08);
        }
        sleep(0.25);
    }

    static void type(String s) throws Exception {
        for (char c : s.toUpperCase().toCharArray()) {
            key(c == ' ' ? KeyCode.SPACE : KeyCode.getKeyCode(String.valueOf(c)));
        }
    }

    /** Clicks the centre of the topmost visible node showing exactly this text. */
    static void clickText(String text) throws Exception {
        Point2D p = fx(() -> {
            List<Node> found = new ArrayList<>();
            find(stage.getScene().getRoot(), text, found);
            if (found.isEmpty()) throw new IllegalStateException("no node with text: " + text);
            Node n = found.get(found.size() - 1);
            Node target = n instanceof Text && n.getParent() != null ? n.getParent() : n;
            Bounds b = target.localToScreen(target.getBoundsInLocal());
            return new Point2D(b.getCenterX(), b.getCenterY());
        });
        move(p);
        click(MouseButton.PRIMARY);
    }

    private static void find(Node n, String text, List<Node> acc) {
        if (!n.isVisible()) return;
        if (n instanceof Text t && text.equals(t.getText())) acc.add(n);
        if (n instanceof Labeled l && text.equals(l.getText())) acc.add(n);
        if (n instanceof Parent p) for (Node c : p.getChildrenUnmodifiable()) find(c, text, acc);
    }

    /** Clicks at local coordinates inside the first visible node of the given type and size. */
    static void clickIn(Class<?> type, double w, double h, double lx, double ly) throws Exception {
        Point2D p = fx(() -> {
            Node n = findNode(stage.getScene().getRoot(), type, w, h);
            if (n == null) throw new IllegalStateException("no " + type.getSimpleName() + " " + w + "x" + h);
            return n.localToScreen(lx, ly);
        });
        move(p);
        click(MouseButton.PRIMARY);
    }

    private static Node findNode(Node n, Class<?> type, double w, double h) {
        if (!n.isVisible()) return null;
        Node found = null;
        if (type.isInstance(n)) {
            Bounds b = n.getLayoutBounds();
            if (Math.abs(b.getWidth() - w) < 2 && Math.abs(b.getHeight() - h) < 2) found = n;
        }
        if (n instanceof Parent p) {
            for (Node c : p.getChildrenUnmodifiable()) {
                Node r = findNode(c, type, w, h);
                if (r != null) found = r;
            }
        }
        return found;
    }

    /** Clicks the i-th child of the last visible FlowPane (puzzle palettes). */
    static void clickPalette(int i) throws Exception {
        Point2D p = fx(() -> {
            List<Node> flows = new ArrayList<>();
            collect(stage.getScene().getRoot(), javafx.scene.layout.FlowPane.class, flows);
            Node c = ((Parent) flows.get(flows.size() - 1)).getChildrenUnmodifiable().get(i);
            Bounds b = c.localToScreen(c.getBoundsInLocal());
            return new Point2D(b.getCenterX(), b.getCenterY());
        });
        move(p);
        click(MouseButton.PRIMARY);
    }

    private static void collect(Node n, Class<?> type, List<Node> acc) {
        if (!n.isVisible()) return;
        if (type.isInstance(n)) acc.add(n);
        if (n instanceof Parent p) for (Node c : p.getChildrenUnmodifiable()) collect(c, type, acc);
    }

    static void clickHotspot(String id) throws Exception {
        var h = fx(() -> game().currentRoom().hotspot(id).orElseThrow());
        clickAt(h.centerX(), h.centerY());
    }

    static void clickSlotOf(String itemId, MouseButton b) throws Exception {
        int slot = fx(() -> game().state().inventory().slotOf(itemId));
        if (slot < 0) throw new IllegalStateException("not in inventory: " + itemId);
        // Slots: bar starts x=80 (+18 padding), 200px caption column + 14 spacing, then 62px slots with 8px gaps.
        double x = 80 + 18 + 200 + 14 + slot * 70 + 31, y = 640 + 38;
        move(design(x, y));
        click(b);
    }

    /** Breadth-first sliding-puzzle solver; returns tile indices to click. */
    static List<Integer> solve(int[] start) {
        String goal = "123456780";
        StringBuilder sb = new StringBuilder();
        for (int v : start) sb.append(v);
        java.util.Map<String, String> parent = new java.util.HashMap<>();
        java.util.Map<String, Integer> via = new java.util.HashMap<>();
        java.util.ArrayDeque<String> q = new java.util.ArrayDeque<>();
        parent.put(sb.toString(), null);
        q.add(sb.toString());
        while (!q.isEmpty()) {
            String cur = q.poll();
            if (cur.equals(goal)) break;
            int g = cur.indexOf('0');
            int r = g / 3, col = g % 3;
            int[][] nb = {{r - 1, col}, {r + 1, col}, {r, col - 1}, {r, col + 1}};
            for (int[] n : nb) {
                if (n[0] < 0 || n[0] > 2 || n[1] < 0 || n[1] > 2) continue;
                int idx = n[0] * 3 + n[1];
                char[] ch = cur.toCharArray();
                ch[g] = ch[idx];
                ch[idx] = '0';
                String ns = new String(ch);
                if (!parent.containsKey(ns)) {
                    parent.put(ns, cur);
                    via.put(ns, idx);
                    q.add(ns);
                }
            }
        }
        java.util.LinkedList<Integer> path = new java.util.LinkedList<>();
        for (String st = goal; parent.get(st) != null; st = parent.get(st)) path.addFirst(via.get(st));
        return path;
    }

    static void expect(boolean cond, String what) {
        if (!cond) throw new AssertionError("expected: " + what);
        System.out.println("  ok: " + what);
    }

    private static final class Tour {
        void run(String script) throws Exception {
            sleep(3);
            System.out.println(fx(() -> "stage " + stage.getX() + "," + stage.getY() + " " + stage.getWidth() + "x" + stage.getHeight()
                    + " scene@" + stage.getScene().getX() + "," + stage.getScene().getY()
                    + " " + stage.getScene().getWidth() + "x" + stage.getScene().getHeight()));
            Point2D probe = design(640, 360);
            move(probe);
            System.out.println("probe design(640,360)->" + probe + " robot at " + fx(() -> robot.getMousePosition()));
            shot("main-menu");
            clickText("Settings");
            sleep(0.6);
            shot("settings");
            key(KeyCode.ESCAPE);
            sleep(0.5);
            clickText("New Case");
            sleep(1.2);
            shot("difficulty");
            key(script.equals("hard") ? KeyCode.DIGIT3 : KeyCode.DIGIT1);
            sleep(2.5);
            shot("intro-telegram");
            key(KeyCode.ESCAPE);
            sleep(1.5);
            shot("chapter-card");
            key(KeyCode.ESCAPE);
            sleep(1.5);
            shot("tutorial");
            key(KeyCode.ESCAPE);
            sleep(0.8);
            if (script.equals("hard")) {
                expect(fx(() -> game().visibleHotspots().stream().anyMatch(h -> h.redHerring())), "red herrings planted");
                clickHotspot("sticky");
                sleep(0.6);
                shot("hard-red-herring");
                key(KeyCode.ESCAPE);
                sleep(0.5);
                shot("hard-study");
                return;
            }
            study();
            if (script.equals("full")) {
                lab();
                tomb();
                ending();
            }
            if (script.equals("lose")) lose();
        }

        void lab() throws Exception {
            key(KeyCode.ESCAPE);
            sleep(1.5);
            move(design(520, 260));
            sleep(0.4);
            shot("lab-dark-lantern");
            clickHotspot("vault");
            sleep(0.3);
            shot("lab-vault-no-power");
            clickHotspot("schematic");
            sleep(0.5);
            shot("lab-schematic");
            key(KeyCode.ESCAPE);
            clickHotspot("panel");
            sleep(0.6);
            // Wrong wiring first: straight across.
            Class<?> canvas = javafx.scene.canvas.Canvas.class;
            for (int i = 0; i < 4; i++) {
                clickIn(canvas, 640, 330, 110, 60 + i * 70);
                clickIn(canvas, 640, 330, 530, 60 + i * 70);
            }
            clickText("Throw the Switch");
            sleep(0.3);
            shot("lab-wiring-wrong");
            int[] solution = {2, 1, 0, 3};
            for (int i = 0; i < 4; i++) {
                clickIn(canvas, 640, 330, 110, 60 + i * 70);
                clickIn(canvas, 640, 330, 530, 60 + solution[i] * 70);
            }
            clickText("Throw the Switch");
            sleep(0.8);
            shot("lab-wiring-solved");
            sleep(5.5);
            expect(fx(() -> game().state().hasFlag("lab.power")), "power restored through the wiring UI");
            shot("lab-powered");
            clickHotspot("lamp");
            sleep(1.0);
            clickHotspot("specimen");
            sleep(0.8);
            shot("lab-tiles-start");
            int[] tiles = fx(() -> ((com.ashgrove.escape.puzzle.SlidingTilePuzzle) game().puzzle("lab_tiles").orElseThrow()).tiles());
            List<Integer> moves = solve(tiles);
            System.out.println("  sliding solution: " + moves.size() + " moves");
            for (int m : moves) {
                clickIn(javafx.scene.layout.Pane.class, 330, 330, (m % 3) * 110 + 55, (m / 3) * 110 + 55);
                sleep(0.05);
            }
            sleep(0.6);
            shot("lab-tiles-solved");
            sleep(2.0);
            expect(fx(() -> game().state().isSolved("lab_tiles")), "sliding tiles solved by clicking");
            sleep(1.0);
            // Drag-and-drop combine: UV bulb onto the lamp housing.
            int from = fx(() -> game().state().inventory().slotOf("uv_bulb"));
            int to = fx(() -> game().state().inventory().slotOf("lamp_housing"));
            Point2D a = design(80 + 18 + 200 + 14 + from * 70 + 31, 678);
            Point2D b = design(80 + 18 + 200 + 14 + to * 70 + 31, 678);
            double dx = fx(() -> stage.getScene().getX()), dy = fx(() -> stage.getScene().getY());
            fx(() -> { robot.mouseMove(a.getX() - dx, a.getY() - dy); robot.mousePress(MouseButton.PRIMARY); return null; });
            for (int k = 1; k <= 12; k++) {
                double t = k / 12.0;
                fx(() -> { robot.mouseMove(a.getX() - dx + (b.getX() - a.getX()) * t, a.getY() - dy - 6 * Math.sin(t * Math.PI)); return null; });
                sleep(0.05);
            }
            fx(() -> { robot.mouseRelease(MouseButton.PRIMARY); return null; });
            sleep(0.8);
            boolean dnd = fx(() -> game().state().inventory().contains("uv_lamp"));
            System.out.println("  drag-and-drop combine " + (dnd ? "worked" : "did not register under Xvfb; using inspect"));
            if (!dnd) {
                clickSlotOf("uv_bulb", MouseButton.SECONDARY);
                sleep(0.6);
                clickText("Lamp Housing");
                sleep(0.6);
            }
            expect(fx(() -> game().state().inventory().contains("uv_lamp")), "UV lamp assembled");
            shot("lab-uv-lamp");
            clickSlotOf("uv_lamp", MouseButton.PRIMARY);
            var board = fx(() -> game().currentRoom().hotspot("chalkboard").orElseThrow());
            move(design(board.centerX(), board.centerY()));
            sleep(0.4);
            shot("lab-use-item-hover");
            click(MouseButton.PRIMARY);
            sleep(0.8);
            shot("lab-uv-revealed");
            key(KeyCode.ESCAPE);
            clickHotspot("poster");
            sleep(0.5);
            key(KeyCode.ESCAPE);
            // Save, quit to the menu, and continue.
            key(KeyCode.ESCAPE);
            sleep(0.5);
            clickText("Save & Main Menu");
            sleep(2.5);
            shot("menu-with-continue");
            clickText("Continue");
            sleep(2.0);
            expect(fx(() -> game() != null && game().currentRoom().id().equals("lab")
                    && game().state().hasFlag("lab.uv")), "continue restored the laboratory");
            clickHotspot("vault");
            sleep(0.6);
            type("792606");
            key(KeyCode.ENTER);
            sleep(2.6);
            expect(fx(() -> game().state().isSolved("lab_vault")), "vault opened");
            sleep(1.0);
            shot("lab-vault-open");
            clickHotspot("tunnel");
            sleep(2.6);
            shot("chapter-3-card");
            key(KeyCode.ESCAPE);
            sleep(1.5);
        }

        void tomb() throws Exception {
            shot("tomb");
            clickHotspot("sphinx");
            sleep(0.6);
            type("globe");
            key(KeyCode.ENTER);
            sleep(0.3);
            shot("tomb-riddle-wrong");
            type("a map");
            key(KeyCode.ENTER);
            sleep(2.6);
            expect(fx(() -> game().state().isSolved("tomb_riddle")), "riddle answered");
            clickHotspot("mural");
            sleep(0.5);
            shot("tomb-mural");
            key(KeyCode.ESCAPE);
            clickHotspot("lintel");
            sleep(0.4);
            key(KeyCode.ESCAPE);
            clickHotspot("glyphs");
            sleep(0.6);
            clickPalette(3);
            clickPalette(2);
            shot("tomb-glyphs");
            clickText("Press the Glyphs");
            sleep(2.6);
            expect(fx(() -> game().state().isSolved("tomb_glyphs")), "glyph sequence solved");
            sleep(1.0);
            clickSlotOf("scarab_amulet", MouseButton.SECONDARY);
            sleep(0.6);
            clickText("Golden Wings");
            sleep(0.8);
            expect(fx(() -> game().state().inventory().contains("winged_scarab")), "winged scarab assembled");
            for (String id : new String[]{"papyrus", "plaque", "jar_falcon", "jar_human", "jar_jackal", "jar_baboon"}) {
                clickHotspot(id);
                sleep(0.5);
                if (id.equals("jar_jackal")) shot("tomb-jar");
                key(KeyCode.ESCAPE);
            }
            clickHotspot("sarcophagus");
            sleep(0.4);
            shot("tomb-sarcophagus-locked");
            clickSlotOf("winged_scarab", MouseButton.PRIMARY);
            clickHotspot("sarcophagus");
            sleep(0.8);
            clickHotspot("sarcophagus");
            sleep(0.6);
            type("4729");
            key(KeyCode.ENTER);
            sleep(2.6);
            expect(fx(() -> game().state().isSolved("tomb_seal")), "canopic seal opened");
            sleep(1.0);
            shot("tomb-open");
            key(KeyCode.J);
            sleep(0.5);
            shot("journal-tomb");
            key(KeyCode.ESCAPE);
            clickHotspot("chamber");
            sleep(3.0);
        }

        void ending() throws Exception {
            shot("epilogue");
            key(KeyCode.ESCAPE);
            sleep(3.5);
            shot("result-win");
            clickText("Sign the Ledger");
            sleep(1.0);
            shot("result-signed");
            clickText("Leaderboard");
            sleep(1.5);
            shot("leaderboard");
            clickText("Back");
            sleep(1.5);
            clickText("Credits");
            sleep(6);
            shot("credits");
        }

        void lose() throws Exception {
            GameController c = game();
            long before = fx(() -> c.state().timer().remainingMillis());
            sleep(1.0);
            expect(fx(() -> c.state().timer().remainingMillis()) == before, "timer is paused on the chapter card");
            key(KeyCode.ESCAPE);
            sleep(1.5);
            fx(() -> {
                for (int i = 0; i < 20_000 && c.state().timer().remainingMillis() > 62_000; i++) c.tick(250);
                return null;
            });
            sleep(3.0);
            shot("final-minute-warning");
            fx(() -> {
                for (int i = 0; i < 20_000 && !c.state().isLost(); i++) c.tick(250);
                return null;
            });
            sleep(3.5);
            shot("result-lose");
        }

        void study() throws Exception {
            var safe = fx(() -> game().currentRoom().hotspot("safe").orElseThrow());
            move(design(safe.centerX(), safe.centerY()));
            sleep(0.8);
            shot("study-hover-safe");
            clickHotspot("note");
            sleep(0.6);
            shot("study-clue-note");
            key(KeyCode.ESCAPE);
            clickHotspot("bookshelf");
            sleep(0.5);
            key(KeyCode.ESCAPE);
            clickHotspot("diary");
            sleep(0.4);
            shot("study-diary-locked");
            clickHotspot("safe");
            sleep(0.6);
            key(KeyCode.DIGIT1, KeyCode.DIGIT9, KeyCode.DIGIT3, KeyCode.DIGIT1);
            key(KeyCode.ENTER);
            sleep(0.3);
            shot("study-safe-wrong");
            key(KeyCode.LEFT, KeyCode.LEFT, KeyCode.LEFT);
            key(KeyCode.DIGIT3, KeyCode.DIGIT8, KeyCode.DIGIT1, KeyCode.DIGIT6);
            key(KeyCode.ENTER);
            sleep(0.9);
            shot("study-safe-solved");
            sleep(2.0);
            expect(fx(() -> game().state().isSolved("study_safe")), "safe solved through the UI");
            sleep(1.0);
            shot("study-after-safe");
            clickHotspot("diary");
            sleep(0.6);
            type("lighthouse");
            sleep(0.2);
            for (int i = 0; i < 3; i++) clickText("Turn ▶");
            shot("study-cipher");
            key(KeyCode.ENTER);
            sleep(2.4);
            expect(fx(() -> game().state().isSolved("study_cipher")), "cipher solved through the UI");
            clickHotspot("cabinet");
            sleep(0.6);
            clickText("13");
            clickText("21");
            shot("study-sequence");
            clickText("Set the Rollers");
            sleep(2.4);
            expect(fx(() -> game().state().isSolved("study_spiral")), "sequence solved through the UI");
            clickHotspot("coat");
            sleep(0.3);
            shot("study-pickup");
            sleep(1.2);
            clickSlotOf("key_bow", MouseButton.SECONDARY);
            sleep(0.8);
            shot("study-inspect");
            clickText("Key Blade");
            sleep(0.8);
            expect(fx(() -> game().state().inventory().contains("brass_key")), "keys combined through inspect");
            key(KeyCode.H);
            sleep(0.5);
            shot("study-hint-all-solved");
            key(KeyCode.J);
            sleep(0.6);
            shot("study-journal");
            key(KeyCode.ESCAPE);
            key(KeyCode.ESCAPE);
            sleep(0.5);
            shot("pause");
            key(KeyCode.ESCAPE);
            sleep(0.4);
            clickSlotOf("brass_key", MouseButton.PRIMARY);
            clickHotspot("door");
            sleep(0.6);
            shot("study-door");
            sleep(2.4);
            shot("chapter-2-card");
            expect(fx(() -> game().currentRoom().id().equals("lab")), "moved on to the laboratory");
        }
    }
}
