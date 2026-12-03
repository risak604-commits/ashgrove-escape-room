package com.ashgrove.escape.view.art;

import com.ashgrove.escape.content.LaboratoryRoom;
import com.ashgrove.escape.content.RoomDefinition;
import com.ashgrove.escape.model.GameState;
import com.ashgrove.escape.view.ui.Theme;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.TextAlignment;

import java.util.Random;

/** Dr. Vesper's laboratory: grimy tiles, brass pipes, a vault and glassware. */
final class LabPainter implements RoomPainter {
    private static final double FLOOR_Y = 470;

    @Override
    public boolean isDark(GameState s) {
        return !s.hasFlag(LaboratoryRoom.POWER);
    }

    @Override
    public void paint(GraphicsContext g, RoomDefinition room, GameState s) {
        boolean power = s.hasFlag(LaboratoryRoom.POWER);
        walls(g);
        floor(g);
        pipes(g);
        panel(g, room, power);
        schematic(g, room);
        chalkboard(g, room, s.hasFlag(LaboratoryRoom.UV_REVEALED));
        poster(g, room);
        vault(g, room, s.hasFlag(LaboratoryRoom.VAULT_OPEN));
        tesla(g);
        bench(g, room, s);
        specimen(g, room, s.hasFlag("lab.cabinet_open"), power);
        if (room.hotspot("oldcode").isPresent()) {
            double[] r = room.rect("oldcode");
            Art.paper(g, r[0] + 6, r[1] + 4, r[2] - 12, r[3] - 8, -9, 61);
            Art.scribble(g, r[0] + 14, r[1] + 10, r[2] - 28, r[3] - 20, 3, 62);
            g.setStroke(Theme.BLOOD);
            g.setLineWidth(2.5);
            g.strokeLine(r[0] + 12, r[1] + r[3] - 14, r[0] + r[2] - 12, r[1] + 14);
        }
        for (double lx : new double[]{300, 640, 980}) hangingLamp(g, lx, power);
        if (!power) {
            g.setFill(Art.alpha(Color.web("#05080c"), 0.35));
            g.fillRect(0, 0, Theme.WIDTH, Theme.HEIGHT);
        }
        Art.vignette(g, Theme.WIDTH, Theme.HEIGHT, 0.8);
        Art.filmGrain(g, Theme.WIDTH, Theme.HEIGHT, 0.35);
    }

    @Override
    public void paintAmbient(GraphicsContext g, double t, GameState s) {
        boolean power = s.hasFlag(LaboratoryRoom.POWER);
        if (power) {
            for (double lx : new double[]{300, 640, 980}) {
                double f = 0.92 + 0.05 * Math.sin(t * 9 + lx) + 0.03 * Math.sin(t * 31 + lx);
                Art.glow(g, lx, 112, 320 * f, Color.web("#fff0c0"), 0.13 * f);
            }
            // Tesla coil sparks
            Random r = new Random((long) (t * 12));
            g.setStroke(Color.web("#c8b0ff", 0.85));
            g.setLineWidth(1.4);
            for (int k = 0; k < 3; k++) {
                double x = 255, y = 440;
                g.beginPath();
                g.moveTo(x, y);
                for (int i = 0; i < 6; i++) {
                    x += (r.nextDouble() - 0.5) * 34;
                    y -= 6 + r.nextDouble() * 10;
                    g.lineTo(x, y);
                }
                g.stroke();
            }
            Art.glow(g, 255, 430, 50, Color.web("#b090ff"), 0.35 + 0.2 * Math.sin(t * 20));
        }
        if (s.hasFlag(LaboratoryRoom.UV_REVEALED)) {
            Art.glow(g, 590, 195, 200, Color.web("#b050ff"), 0.10 + 0.04 * Math.sin(t * 2));
        }
        // bubbling flasks
        for (int i = 0; i < 6; i++) {
            double phase = (t * 0.7 + i * 0.37) % 1;
            double bx = 612 + (i % 3) * 6, by = 418 - phase * 34;
            g.setFill(Color.web("#9fffb0", 0.6 * (1 - phase)));
            g.fillOval(bx, by, 4, 4);
        }
        Art.dust(g, t, 0, 60, Theme.WIDTH, 560, 30, Color.web("#d8e4ff"), 9);
    }

    private void walls(GraphicsContext g) {
        g.setFill(Art.vgrad(Color.web("#4a5a52"), Color.web("#2e3a34")));
        g.fillRect(0, 0, Theme.WIDTH, FLOOR_Y);
        Random r = new Random(5);
        double ts = 34;
        for (double y = 84; y < FLOOR_Y - 120; y += ts) {
            for (double x = 0; x < Theme.WIDTH; x += ts) {
                Color c = Color.web("#9fb5a8").deriveColor(0, 1, 0.75 + r.nextDouble() * 0.25, 1);
                g.setFill(Art.alpha(c, 0.55));
                g.fillRect(x + 1, y + 1, ts - 2, ts - 2);
                if (r.nextDouble() < 0.06) {
                    g.setFill(Color.web("#2a2010", 0.35));
                    g.fillOval(x + r.nextDouble() * ts, y + r.nextDouble() * ts, 10 + r.nextDouble() * 20, 6 + r.nextDouble() * 12);
                }
                if (r.nextDouble() < 0.03) {
                    g.setStroke(Color.web("#1a1a1a", 0.6));
                    g.setLineWidth(1);
                    g.strokeLine(x + 4, y + 4, x + ts - 6, y + ts - 3);
                }
            }
        }
        // grime streaks
        for (int i = 0; i < 16; i++) {
            double x = r.nextDouble() * Theme.WIDTH;
            g.setFill(Art.vgrad(Color.web("#3a2a14", 0.3), Color.web("#3a2a14", 0)));
            g.fillRect(x, 84, 6 + r.nextDouble() * 10, 80 + r.nextDouble() * 160);
        }
        // lower wall: dark painted band
        g.setFill(Art.vgrad(Color.web("#2a3a3a"), Color.web("#1a2424")));
        g.fillRect(0, FLOOR_Y - 120, Theme.WIDTH, 120);
        g.setFill(Color.web("#5a6a62"));
        g.fillRect(0, FLOOR_Y - 122, Theme.WIDTH, 4);
    }

    private void floor(GraphicsContext g) {
        double s = 48;
        for (double y = FLOOR_Y; y < Theme.HEIGHT; y += s) {
            for (double x = 0; x < Theme.WIDTH; x += s) {
                boolean dark = ((int) (x / s) + (int) ((y - FLOOR_Y) / s)) % 2 == 0;
                g.setFill(dark ? Color.web("#22201c") : Color.web("#8a8270"));
                g.fillRect(x, y, s, s);
            }
        }
        g.setFill(Art.vgrad(Color.web("#000000", 0.6), Color.web("#000000", 0.15)));
        g.fillRect(0, FLOOR_Y, Theme.WIDTH, Theme.HEIGHT - FLOOR_Y);
        Random r = new Random(8);
        for (int i = 0; i < 10; i++) {
            Art.shadow(g, r.nextDouble() * Theme.WIDTH, FLOOR_Y + 40 + r.nextDouble() * 200, 30 + r.nextDouble() * 60,
                    10 + r.nextDouble() * 20, 0.35);
        }
    }

    private void pipes(GraphicsContext g) {
        for (double y : new double[]{62, 76}) {
            g.setFill(Art.vgrad(Color.web("#e0b860"), Color.web("#6a4a1a")));
            g.fillRect(0, y, Theme.WIDTH, 10);
        }
        for (double x = 40; x < Theme.WIDTH; x += 210) {
            Art.brassRect(g, x, 58, 14, 32, 3);
        }
        g.setFill(Art.hgrad(Color.web("#e0b860"), Color.web("#6a4a1a")));
        g.fillRect(990, 76, 12, FLOOR_Y - 76);
        Art.brassKnob(g, 996, 300, 12);
        // pressure gauge on pipe
        g.setFill(Color.web("#f0e8d0"));
        g.fillOval(978, 104, 36, 36);
        g.setStroke(Theme.BRASS_DARK);
        g.setLineWidth(3);
        g.strokeOval(978, 104, 36, 36);
        g.setStroke(Theme.BLOOD);
        g.setLineWidth(2);
        g.strokeLine(996, 122, 1006, 112);
    }

    private void hangingLamp(GraphicsContext g, double x, boolean on) {
        g.setStroke(Color.web("#1a1a1a"));
        g.setLineWidth(2);
        g.strokeLine(x, 86, x, 96);
        g.setFill(Art.vgrad(Color.web("#3a4a40"), Color.web("#1a2420")));
        g.fillArc(x - 34, 92, 68, 40, 0, 180, ArcType.CHORD);
        g.setFill(on ? Color.web("#fff6d0") : Color.web("#4a4a40"));
        g.fillOval(x - 10, 104, 20, 18);
        if (on) Art.glow(g, x, 118, 90, Color.web("#fff0c0"), 0.35);
    }

    private void panel(GraphicsContext g, RoomDefinition room, boolean power) {
        double[] r = room.rect("panel");
        double x = r[0], y = r[1], w = r[2], h = r[3];
        Art.shadow(g, x + w / 2, y + h + 6, w * 0.6, 10, 0.5);
        g.setFill(Art.hgrad(Color.web("#5a5e5a"), Color.web("#2a2e2a")));
        g.fillRoundRect(x, y, w, h, 10, 10);
        g.setStroke(Color.web("#1a1c1a"));
        g.setLineWidth(3);
        g.strokeRoundRect(x, y, w, h, 10, 10);
        for (double[] rv : new double[][]{{x + 8, y + 8}, {x + w - 16, y + 8}, {x + 8, y + h - 16}, {x + w - 16, y + h - 16}}) {
            Art.brassKnob(g, rv[0] + 4, rv[1] + 4, 4);
        }
        // gauges
        for (int i = 0; i < 2; i++) {
            double gx = x + 22 + i * 64, gy = y + 26;
            g.setFill(power ? Color.web("#fff6d8") : Color.web("#c8c0a8"));
            g.fillOval(gx, gy, 52, 52);
            g.setStroke(Theme.BRASS);
            g.setLineWidth(4);
            g.strokeOval(gx, gy, 52, 52);
            g.setStroke(Color.web("#1a1a1a"));
            g.setLineWidth(2);
            double a = power ? -0.6 + i * 0.4 : 2.6;
            g.strokeLine(gx + 26, gy + 26, gx + 26 + Math.cos(a) * 20, gy + 26 - Math.sin(a) * 20);
        }
        // terminal sockets
        String[] labels = {"I", "II", "III", "IV"};
        for (int i = 0; i < 4; i++) {
            double ty = y + 104 + i * 30;
            Art.brassKnob(g, x + w - 34, ty, 8);
            Art.text(g, labels[i], x + w - 58, ty, Theme.serifBold(13), Theme.PAPER, TextAlignment.CENTER);
            Color[] cols = {Color.web("#c83a2a"), Color.web("#3a6ad0"), Color.web("#e0c040"), Color.web("#3a9a4a")};
            g.setFill(cols[i]);
            g.fillOval(x + 18, ty - 7, 14, 14);
            if (power) {
                g.setStroke(cols[i]);
                g.setLineWidth(4);
                int[] map = {2, 1, 0, 3};
                double ey = y + 104 + map[i] * 30;
                g.strokeLine(x + 32, ty, x + w - 44, ey);
            } else {
                g.setStroke(cols[i]);
                g.setLineWidth(4);
                g.strokeLine(x + 30, ty, x + 46, ty + 18);
            }
        }
        // status lamp
        g.setFill(power ? Color.web("#7aff7a") : Color.web("#5a1a1a"));
        g.fillOval(x + w / 2 - 8, y + h - 28, 16, 16);
        if (power) Art.glow(g, x + w / 2, y + h - 20, 30, Color.web("#7aff7a"), 0.7);
    }

    private void schematic(GraphicsContext g, RoomDefinition room) {
        double[] r = room.rect("schematic");
        Art.paper(g, r[0] + 6, r[1] + 6, r[2] - 12, r[3] - 12, 3, 31);
        g.setStroke(Color.web("#2a4a8a", 0.8));
        g.setLineWidth(1.4);
        for (int i = 0; i < 4; i++) {
            double yy = r[1] + 34 + i * 22;
            g.strokeLine(r[0] + 22, yy, r[0] + 60, yy);
            g.strokeOval(r[0] + 60, yy - 5, 10, 10);
        }
        // burnt corner, kept on the paper
        g.save();
        g.beginPath();
        g.rect(r[0] + 6, r[1] + 6, r[2] - 12, r[3] - 12);
        g.clip();
        g.setFill(new RadialGradient(0, 0, r[0] + r[2] - 6, r[1] + r[3] - 6, 54, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#0a0604")), new Stop(0.55, Color.web("#3a1a08", 0.9)), new Stop(1, Color.TRANSPARENT)));
        g.fillOval(r[0] + r[2] - 60, r[1] + r[3] - 60, 108, 108);
        g.restore();
        Art.brassKnob(g, r[0] + r[2] / 2, r[1] + 10, 5);
    }

    private void chalkboard(GraphicsContext g, RoomDefinition room, boolean uv) {
        double[] r = room.rect("chalkboard");
        double x = r[0], y = r[1], w = r[2], h = r[3];
        Art.planks(g, x - 10, y - 10, w + 20, h + 20, Color.web("#5a3a20"), 1, false, 41);
        g.setFill(Art.vgrad(Color.web("#1e2a24"), Color.web("#121a16")));
        g.fillRect(x, y, w, h);
        Random rnd = new Random(12);
        g.setStroke(Color.web("#e8e8e0", 0.18));
        g.setLineWidth(8);
        for (int i = 0; i < 5; i++) {
            double sy = y + 20 + rnd.nextDouble() * (h - 40);
            g.strokeLine(x + 20 + rnd.nextDouble() * 60, sy, x + w - 30 - rnd.nextDouble() * 80, sy + rnd.nextDouble() * 20 - 10);
        }
        g.setFill(Color.web("#e8e8e0", 0.55));
        g.setFont(Theme.serifItalic(17));
        g.setTextAlign(TextAlignment.LEFT);
        g.fillText("Au + Hg  →  ?", x + 24, y + 40);
        g.fillText("t½ = 3.8 d", x + 230, y + 70);
        g.fillText("∴  √(πr²)", x + 40, y + 160);
        g.setFill(Color.web("#d8d8d0"));
        g.fillRect(x + 30, y + h + 2, 30, 6);
        g.fillRect(x + 70, y + h + 1, 18, 7);
        if (uv) {
            g.setFill(Color.web("#d090ff"));
            g.setFont(Theme.display(28));
            g.setTextAlign(TextAlignment.CENTER);
            g.fillText("GOLD · IRON · CARBON", x + w / 2, y + h / 2 + 10);
            g.setFont(Theme.serifItalic(16));
            g.fillText("two digits each", x + w / 2, y + h / 2 + 40);
        }
    }

    private void poster(GraphicsContext g, RoomDefinition room) {
        double[] r = room.rect("poster");
        Art.paper(g, r[0], r[1], r[2], r[3], -1.5, 51);
        Art.text(g, "TABLE OF ELEMENTS", r[0] + r[2] / 2, r[1] + 18, Theme.serifBold(11), Theme.INK, TextAlignment.CENTER);
        String[] sym = {"H", "He", "Li", "C", "N", "O", "Na", "Mg", "Al", "Fe", "Cu", "Zn", "Ag", "Sn", "Au", "Hg"};
        Color[] cols = {Color.web("#c8a878"), Color.web("#a8b888"), Color.web("#b8a0a0"), Color.web("#a0b0c8")};
        int k = 0;
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 4; col++) {
                double bx = r[0] + 14 + col * 36, by = r[1] + 34 + row * 42;
                g.setFill(cols[(row + col) % 4]);
                g.fillRect(bx, by, 32, 36);
                g.setStroke(Color.web("#5a4a30"));
                g.setLineWidth(0.8);
                g.strokeRect(bx, by, 32, 36);
                String s = sym[k++];
                Art.text(g, s, bx + 16, by + 20, Theme.serifBold(13), Theme.INK, TextAlignment.CENTER);
                if (s.equals("Au") || s.equals("Fe") || s.equals("C")) {
                    g.setStroke(Color.web("#3a3a3a", 0.8));
                    g.setLineWidth(1.6);
                    g.strokeOval(bx - 3, by - 3, 38, 42);
                }
            }
        }
    }

    private void vault(GraphicsContext g, RoomDefinition room, boolean open) {
        double[] r = room.rect("vault");
        double cx = r[0] + r[2] / 2, cy = r[1] + r[3] / 2 + 10, rad = Math.min(r[2], r[3]) / 2 - 4;
        g.setFill(Color.web("#1a1c1c"));
        g.fillOval(cx - rad - 12, cy - rad - 12, (rad + 12) * 2, (rad + 12) * 2);
        if (open) {
            // stairway into the dark
            g.setFill(Color.web("#050403"));
            g.fillOval(cx - rad, cy - rad, rad * 2, rad * 2);
            for (int i = 0; i < 7; i++) {
                double sy = cy + rad * 0.15 + i * 13, sw = rad * (1.4 - i * 0.12);
                g.setFill(Color.web("#3a3026").deriveColor(0, 1, 1 - i * 0.11, 1));
                g.fillRect(cx - sw / 2 + i * 6, sy, sw, 7);
            }
            Art.glow(g, cx + 20, cy + rad * 0.6, rad, Color.web("#ff9a40"), 0.25);
            // swung door
            g.setFill(Art.hgrad(Color.web("#8a8e8a"), Color.web("#3a3e3e")));
            g.fillOval(cx + rad - 10, cy - rad, rad * 0.32, rad * 2);
            return;
        }
        g.setFill(new RadialGradient(0, 0, cx - rad * 0.3, cy - rad * 0.3, rad * 1.5, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#9aa09a")), new Stop(0.6, Color.web("#5a605a")), new Stop(1, Color.web("#2a2e2a"))));
        g.fillOval(cx - rad, cy - rad, rad * 2, rad * 2);
        g.setStroke(Color.web("#2a2e2a"));
        g.setLineWidth(3);
        g.strokeOval(cx - rad * 0.82, cy - rad * 0.82, rad * 1.64, rad * 1.64);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            Art.brassKnob(g, cx + Math.cos(a) * rad * 0.9, cy + Math.sin(a) * rad * 0.9, 6);
        }
        // wheel handle
        g.setStroke(Theme.brassGradient());
        g.setLineWidth(8);
        g.strokeOval(cx - 46, cy - 46, 92, 92);
        for (int i = 0; i < 3; i++) {
            double a = i * Math.PI / 3;
            g.strokeLine(cx - Math.cos(a) * 46, cy - Math.sin(a) * 46, cx + Math.cos(a) * 46, cy + Math.sin(a) * 46);
        }
        Art.brassKnob(g, cx, cy, 14);
        // six dials
        for (int i = 0; i < 6; i++) {
            double dx = cx - 75 + i * 30, dy = cy + rad * 0.62;
            g.setFill(Color.web("#e8dcc0"));
            g.fillRoundRect(dx - 11, dy - 12, 22, 24, 4, 4);
            Art.text(g, "0", dx, dy, Theme.monoBold(14), Theme.INK, TextAlignment.CENTER);
        }
    }

    private void tesla(GraphicsContext g) {
        double x = 255;
        Art.shadow(g, x, 625, 40, 10, 0.6);
        g.setFill(Art.hgrad(Color.web("#3a2a1a"), Color.web("#6a4a2a")));
        g.fillRect(x - 30, 590, 60, 34);
        g.setFill(Art.hgrad(Color.web("#a05a2a"), Color.web("#e09050")));
        g.fillRect(x - 12, 470, 24, 122);
        g.setStroke(Color.web("#6a3a1a"));
        g.setLineWidth(1);
        for (double y = 474; y < 590; y += 4) g.strokeLine(x - 12, y, x + 12, y);
        g.setFill(new RadialGradient(0, 0, x - 8, 440, 34, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f0f0f0")), new Stop(1, Color.web("#6a6a6a"))));
        g.fillOval(x - 28, 428, 56, 44);
    }

    private void bench(GraphicsContext g, RoomDefinition room, GameState s) {
        double x = 300, y = 428, w = 500, h = 140;
        Art.shadow(g, x + w / 2, y + h + 10, w * 0.55, 14, 0.7);
        g.setFill(Color.web("#2a1a0e"));
        g.fillRect(x + 20, y + 20, 18, h);
        g.fillRect(x + w - 38, y + 20, 18, h);
        Art.planks(g, x, y, w, 22, Color.web("#6a4424"), 1, false, 71);
        g.setFill(Art.vgrad(Color.web("#3a2414"), Color.web("#1a0e06")));
        g.fillRect(x + 10, y + 22, w - 20, 50);
        Art.brassRect(g, x + w / 2 - 20, y + 42, 40, 8, 4);
        // glassware
        flask(g, 620, 428, Color.web("#40d070"));
        flask(g, 700, 428, Color.web("#d04070"));
        beaker(g, 480, 428, Color.web("#4070d0"));
        // test tube rack
        g.setFill(Color.web("#5a3a1a"));
        g.fillRect(740, 400, 50, 8);
        g.fillRect(740, 420, 50, 8);
        Color[] tubes = {Color.web("#e0c040"), Color.web("#40c0e0"), Color.web("#c060e0"), Color.web("#e06040")};
        for (int i = 0; i < 4; i++) {
            g.setFill(Color.web("#ffffff", 0.35));
            g.fillRoundRect(744 + i * 12, 380, 8, 46, 6, 6);
            g.setFill(tubes[i]);
            g.fillRoundRect(744 + i * 12, 404, 8, 22, 6, 6);
        }
        // burner
        g.setFill(Theme.brassGradient());
        g.fillRect(596, 402, 10, 26);
        // lamp housing on the bench until taken
        if (!s.hasFlag("taken.lamp_housing")) {
            double[] r = room.rect("lamp");
            ItemArt.draw(g, "lamp_housing", r[0] + 10, r[1] - 18, 74);
        }
        if (room.hotspot("phosphor").isPresent() && !s.hasFlag("taken.phosphor")) {
            double[] r = room.rect("phosphor");
            ItemArt.draw(g, "phosphor", r[0] - 4, r[1] - 8, 66);
        }
    }

    private static void flask(GraphicsContext g, double cx, double base, Color liquid) {
        g.setFill(Color.web("#ffffff", 0.18));
        g.fillOval(cx - 24, base - 44, 48, 44);
        g.fillRect(cx - 6, base - 78, 12, 36);
        g.setFill(Art.alpha(liquid, 0.75));
        g.fillOval(cx - 22, base - 30, 44, 30);
        g.setStroke(Color.web("#ffffff", 0.5));
        g.setLineWidth(1.5);
        g.strokeOval(cx - 24, base - 44, 48, 44);
        g.strokeLine(cx - 6, base - 78, cx - 6, base - 42);
        g.strokeLine(cx + 6, base - 78, cx + 6, base - 42);
    }

    private static void beaker(GraphicsContext g, double cx, double base, Color liquid) {
        g.setFill(Color.web("#ffffff", 0.18));
        g.fillRect(cx - 20, base - 50, 40, 50);
        g.setFill(Art.alpha(liquid, 0.7));
        g.fillRect(cx - 18, base - 26, 36, 26);
        g.setStroke(Color.web("#ffffff", 0.5));
        g.setLineWidth(1.5);
        g.strokeRect(cx - 20, base - 50, 40, 50);
    }

    private void specimen(GraphicsContext g, RoomDefinition room, boolean open, boolean power) {
        double[] r = room.rect("specimen");
        double x = r[0], y = r[1], w = r[2], h = r[3];
        Art.shadow(g, x + w / 2, y + h + 6, w * 0.6, 10, 0.6);
        Art.planks(g, x, y, w, h, Color.web("#4a2c18"), 2, true, 81);
        g.setFill(Color.web("#0e1210", 0.9));
        g.fillRect(x + 12, y + 14, w - 24, h * 0.55);
        // jars with specimens
        Random rnd = new Random(4);
        for (int row = 0; row < 2; row++) {
            for (int i = 0; i < 3; i++) {
                double jx = x + 22 + i * 42, jy = y + 24 + row * 70;
                g.setFill(Color.web("#a8c890", 0.35));
                g.fillRoundRect(jx, jy, 32, 56, 8, 8);
                g.setFill(Color.web("#e0d8b0", 0.6));
                g.fillOval(jx + 8 + rnd.nextDouble() * 6, jy + 18 + rnd.nextDouble() * 10, 12, 16);
                g.setFill(Color.web("#3a3a3a"));
                g.fillRect(jx - 2, jy - 4, 36, 6);
            }
        }
        g.setStroke(Color.web("#ffffff", 0.15));
        g.setLineWidth(2);
        g.strokeLine(x + 20, y + 20, x + 60, y + h * 0.5);
        // tile lock panel
        double px = x + 30, py = y + h * 0.62, ps = 96;
        g.setFill(Theme.brassGradient());
        g.fillRect(px - 6, py - 6, ps + 12, ps + 12);
        if (open) {
            g.setFill(Color.web("#0a0806"));
            g.fillRect(px, py, ps, ps);
            g.setFill(Color.web("#7a3a9a", 0.4));
            g.fillOval(px + 30, py + 30, 36, 36);
        } else {
            for (int i = 0; i < 9; i++) {
                if (i == 4) continue;
                double tx = px + (i % 3) * 32, ty = py + (i / 3) * 32;
                g.setFill(Art.vgrad(Color.web("#3a4a6a"), Color.web("#1a2030")));
                g.fillRect(tx + 1, ty + 1, 30, 30);
            }
            g.setFill(power ? Color.web("#7aff7a") : Color.web("#5a1a1a"));
            g.fillOval(px + ps + 12, py, 10, 10);
        }
    }
}
