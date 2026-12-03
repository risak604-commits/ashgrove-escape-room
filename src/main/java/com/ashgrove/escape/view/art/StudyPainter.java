package com.ashgrove.escape.view.art;

import com.ashgrove.escape.content.RoomDefinition;
import com.ashgrove.escape.content.StudyRoom;
import com.ashgrove.escape.model.GameState;
import com.ashgrove.escape.view.ui.Theme;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.TextAlignment;

import java.util.Random;

/** Thorne's study: green damask, mahogany, a moonlit window and a banker's lamp. */
final class StudyPainter implements RoomPainter {
    private static final double FLOOR_Y = 470;

    @Override
    public void paint(GraphicsContext g, RoomDefinition room, GameState s) {
        walls(g);
        floor(g);
        window(g, room);
        door(g, room, s.hasFlag("exit." + StudyRoom.ID));
        coatRack(g, room, s.hasFlag("taken.key_bow"));
        safe(g, room, s.hasFlag(StudyRoom.SAFE_OPEN));
        photo(g, room);
        bookshelf(g, room);
        cabinet(g, room, s.hasFlag("study.cabinet_open"));
        desk(g, room, s);
        if (room.hotspot("rusty").isPresent() && !s.hasFlag("taken.rusty_key")) {
            double[] r = room.rect("rusty");
            ItemArt.draw(g, "rusty_key", r[0] + 6, r[1] - 6, 52);
        }
        if (room.hotspot("sticky").isPresent()) {
            double[] r = room.rect("sticky");
            g.save();
            g.translate(r[0] + r[2] / 2, r[1] + r[3] / 2);
            g.rotate(7);
            g.setFill(Color.web("#e8d870"));
            g.fillRect(-22, -16, 44, 32);
            g.restore();
            Art.scribble(g, r[0] + 12, r[1] + 8, r[2] - 24, r[3] - 16, 2, 99);
        }
        Art.glow(g, 395, 360, 380, Color.web("#ffb25a"), 0.18);
        Art.vignette(g, Theme.WIDTH, Theme.HEIGHT, 0.75);
        Art.filmGrain(g, Theme.WIDTH, Theme.HEIGHT, 0.35);
    }

    @Override
    public void paintAmbient(GraphicsContext g, double t, GameState s) {
        double flick = 0.9 + 0.06 * Math.sin(t * 7.3) + 0.04 * Math.sin(t * 17.1);
        Art.glow(g, 398, 372, 260 * flick, Color.web("#ffc06a"), 0.16 * flick);
        // Moonbeam with drifting dust
        g.save();
        g.beginPath();
        g.moveTo(330, 300);
        g.lineTo(470, 300);
        g.lineTo(720, 640);
        g.lineTo(450, 640);
        g.closePath();
        g.clip();
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#bcd4ff", 0.10)), new Stop(1, Color.web("#bcd4ff", 0.0))));
        g.fillRect(320, 290, 420, 360);
        Art.dust(g, t, 330, 290, 400, 360, 40, Color.web("#dfe8ff"), 7);
        g.restore();
    }

    private void walls(GraphicsContext g) {
        g.setFill(Art.vgrad(Color.web("#2f3d2c"), Color.web("#1c261b")));
        g.fillRect(0, 0, Theme.WIDTH, FLOOR_Y);
        // Damask pattern
        g.setStroke(Color.web("#465a3e", 0.35));
        g.setLineWidth(1.2);
        for (double y = 40; y < 330; y += 48) {
            for (double x = ((int) (y / 48) % 2) * 32; x < Theme.WIDTH; x += 64) {
                g.strokeOval(x - 9, y - 14, 18, 28);
                g.strokeLine(x, y - 20, x, y + 20);
                g.strokeArc(x - 16, y - 6, 16, 12, 0, 180, ArcType.OPEN);
                g.strokeArc(x, y - 6, 16, 12, 0, 180, ArcType.OPEN);
            }
        }
        // Crown moulding
        g.setFill(Art.vgrad(Color.web("#4b2c18"), Color.web("#2a170c")));
        g.fillRect(0, 0, Theme.WIDTH, 26);
        g.setFill(Color.web("#6b4124"));
        g.fillRect(0, 26, Theme.WIDTH, 4);
        // Picture rail
        g.fillRect(0, 312, Theme.WIDTH, 6);
        // Wainscot panels
        Art.planks(g, 0, 318, Theme.WIDTH, FLOOR_Y - 318, Color.web("#4a2a16"), 1, false, 11);
        g.setStroke(Color.web("#1a0e06", 0.7));
        g.setLineWidth(2);
        for (double x = 20; x < Theme.WIDTH; x += 150) {
            g.strokeRect(x, 334, 120, FLOOR_Y - 352);
            g.setStroke(Color.web("#7a4a28", 0.5));
            g.strokeRect(x + 3, 337, 114, FLOOR_Y - 358);
            g.setStroke(Color.web("#1a0e06", 0.7));
        }
        g.setFill(Color.web("#2a170c"));
        g.fillRect(0, FLOOR_Y - 14, Theme.WIDTH, 14);
    }

    private void floor(GraphicsContext g) {
        Art.planks(g, 0, FLOOR_Y, Theme.WIDTH, Theme.HEIGHT - FLOOR_Y, Color.web("#5a361c"), 9, false, 21);
        g.setFill(Art.vgrad(Color.web("#000000", 0.55), Color.web("#000000", 0.1)));
        g.fillRect(0, FLOOR_Y, Theme.WIDTH, 50);
        // Persian rug
        double rx = 250, ry = 540, rw = 760, rh = 170;
        g.setFill(Color.web("#000000", 0.4));
        g.fillRect(rx + 6, ry + 8, rw, rh);
        g.setFill(Color.web("#6e1b16"));
        g.fillRect(rx, ry, rw, rh);
        g.setStroke(Color.web("#c8a15a"));
        g.setLineWidth(3);
        g.strokeRect(rx + 10, ry + 10, rw - 20, rh - 20);
        g.setFill(Color.web("#1f2a4a"));
        g.fillRect(rx + 20, ry + 20, rw - 40, rh - 40);
        g.setFill(Color.web("#7a221a"));
        g.fillRect(rx + 34, ry + 32, rw - 68, rh - 64);
        g.setStroke(Color.web("#d9b46a", 0.8));
        g.setLineWidth(1.5);
        double cx = rx + rw / 2, cy = ry + rh / 2;
        for (int i = 0; i < 4; i++) {
            double k = 1 - i * 0.22;
            g.strokeLine(cx - 120 * k, cy, cx, cy - 40 * k);
            g.strokeLine(cx, cy - 40 * k, cx + 120 * k, cy);
            g.strokeLine(cx + 120 * k, cy, cx, cy + 40 * k);
            g.strokeLine(cx, cy + 40 * k, cx - 120 * k, cy);
        }
        for (double x = rx + 60; x < rx + rw - 60; x += 46) {
            g.setFill(Color.web("#d9b46a", 0.6));
            g.fillOval(x, ry + 24, 6, 6);
            g.fillOval(x, ry + rh - 30, 6, 6);
        }
        g.setStroke(Color.web("#e6d3a8", 0.7));
        g.setLineWidth(1);
        for (double x = rx; x < rx + rw; x += 5) {
            g.strokeLine(x, ry + rh, x + 1, ry + rh + 8);
        }
    }

    private void window(GraphicsContext g, RoomDefinition room) {
        double x = 320, y = 80, w = 150, h = 220;
        g.setFill(Art.vgrad(Color.web("#0b1630"), Color.web("#1d2f55")));
        g.fillRect(x, y, w, h);
        Random r = new Random(3);
        for (int i = 0; i < 30; i++) {
            g.setFill(Color.web("#ffffff", 0.3 + r.nextDouble() * 0.6));
            double s = r.nextDouble() * 1.8 + 0.5;
            g.fillOval(x + r.nextDouble() * w, y + r.nextDouble() * h * 0.6, s, s);
        }
        Art.glow(g, x + 100, y + 55, 60, Color.web("#dfe8ff"), 0.45);
        g.setFill(Color.web("#f2f0dc"));
        g.fillOval(x + 86, y + 40, 28, 28);
        g.setFill(Color.web("#0f1c3a"));
        g.fillOval(x + 95, y + 36, 26, 26);
        // rooftops
        g.setFill(Color.web("#070b14"));
        g.fillPolygon(new double[]{x, x + 30, x + 50, x + 50, x + 80, x + 95, x + 120, x + 150, x + 150, x},
                new double[]{y + 190, y + 170, y + 182, y + 160, y + 160, y + 140, y + 165, y + 158, y + h, y + h}, 10);
        // muntins & frame
        g.setStroke(Color.web("#2a170c"));
        g.setLineWidth(6);
        g.strokeRect(x, y, w, h);
        g.setLineWidth(4);
        g.strokeLine(x + w / 2, y, x + w / 2, y + h);
        g.strokeLine(x, y + h / 2, x + w, y + h / 2);
        g.setFill(Color.web("#3d2414"));
        g.fillRect(x - 14, y + h, w + 28, 12);
        // curtains
        for (int side = 0; side < 2; side++) {
            double cx = side == 0 ? x - 30 : x + w - 6;
            g.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.REFLECT,
                    new Stop(0, Color.web("#5c1410")), new Stop(0.5, Color.web("#8a2219")), new Stop(1, Color.web("#3a0c08"))));
            g.fillRect(cx, y - 18, 36, h + 70);
            g.setStroke(Color.web("#2a0604", 0.6));
            g.setLineWidth(2);
            for (double k = 6; k < 36; k += 9) g.strokeLine(cx + k, y - 18, cx + k + (side == 0 ? 4 : -4), y + h + 52);
        }
        Art.brassRect(g, x - 44, y - 26, w + 88, 9, 4);
    }

    private void door(GraphicsContext g, RoomDefinition room, boolean open) {
        double[] r = room.rect("door");
        double x = r[0], y = r[1], w = r[2], h = r[3];
        g.setFill(Color.web("#1a0e06"));
        g.fillRect(x - 12, y - 14, w + 24, h + 14);
        if (open) {
            g.setFill(Art.vgrad(Color.web("#ffcc77", 0.85), Color.web("#5a3a1a")));
            g.fillRect(x, y, w, h);
            g.setFill(Art.hgrad(Color.web("#5a3520"), Color.web("#2a170c")));
            g.fillPolygon(new double[]{x, x + 40, x + 40, x}, new double[]{y, y + 16, y + h - 6, y + h}, 4);
            return;
        }
        Art.planks(g, x, y, w, h, Color.web("#5a3520"), 3, true, 31);
        g.setStroke(Color.web("#1a0e06", 0.8));
        g.setLineWidth(3);
        g.strokeRect(x + 16, y + 20, w - 32, h * 0.38);
        g.strokeRect(x + 16, y + h * 0.5, w - 32, h * 0.42);
        g.setStroke(Color.web("#8a5a30", 0.5));
        g.setLineWidth(1.5);
        g.strokeRect(x + 20, y + 24, w - 40, h * 0.38 - 8);
        g.strokeRect(x + 20, y + h * 0.5 + 4, w - 40, h * 0.42 - 8);
        Art.brassRect(g, x + w - 40, y + h * 0.48, 22, 60, 6);
        Art.brassKnob(g, x + w - 29, y + h * 0.48 + 16, 9);
        g.setFill(Color.BLACK);
        g.fillOval(x + w - 33, y + h * 0.48 + 34, 8, 9);
        g.fillRect(x + w - 31, y + h * 0.48 + 40, 4, 10);
    }

    private void coatRack(GraphicsContext g, RoomDefinition room, boolean emptyPocket) {
        double[] r = room.rect("coat");
        double cx = r[0] + r[2] / 2;
        Art.shadow(g, cx, FLOOR_Y + 8, 40, 8, 0.6);
        g.setFill(Art.hgrad(Color.web("#3a2010"), Color.web("#6b4124")));
        g.fillRect(cx - 4, r[1], 8, FLOOR_Y - r[1]);
        g.fillRect(cx - 30, FLOOR_Y - 6, 60, 8);
        Art.brassKnob(g, cx, r[1], 7);
        // Fedora
        g.setFill(Color.web("#2c2520"));
        g.fillOval(cx - 32, r[1] + 16, 64, 14);
        g.fillRoundRect(cx - 20, r[1] - 4, 40, 26, 14, 14);
        g.setFill(Color.web("#5a1a14"));
        g.fillRect(cx - 20, r[1] + 12, 40, 5);
        // Trench coat
        double top = r[1] + 34;
        g.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#6b5534")), new Stop(0.5, Color.web("#9c8255")), new Stop(1, Color.web("#5a4528"))));
        g.fillPolygon(new double[]{cx - 10, cx + 10, cx + 38, cx + 34, cx - 34, cx - 38},
                new double[]{top, top, top + 40, top + 240, top + 240, top + 40}, 6);
        g.setStroke(Color.web("#3a2a14", 0.8));
        g.setLineWidth(2);
        g.strokeLine(cx, top + 10, cx + 4, top + 238);
        g.strokeLine(cx - 30, top + 120, cx + 30, top + 120);
        g.setFill(Color.web("#3a2a14"));
        for (int i = 0; i < 4; i++) g.fillOval(cx + 8, top + 50 + i * 40, 6, 6);
        // pocket
        g.setStroke(Color.web("#3a2a14"));
        g.strokeRect(cx - 32, top + 140, 22, 28);
        if (!emptyPocket) {
            g.setFill(Color.web("#f0e8d0"));
            g.fillPolygon(new double[]{cx - 30, cx - 18, cx - 22}, new double[]{top + 140, top + 132, top + 146}, 3);
        }
    }

    private void safe(GraphicsContext g, RoomDefinition room, boolean open) {
        double[] r = room.rect("safe");
        double x = r[0], y = r[1], w = r[2], h = r[3];
        // Safe in wall
        g.setFill(Color.web("#0e0d0c"));
        g.fillRect(x + 22, y + 22, w - 44, h - 44);
        g.setFill(Art.vgrad(Color.web("#4a4a48"), Color.web("#252524")));
        g.fillRect(x + 26, y + 26, w - 52, h - 52);
        if (open) {
            g.setFill(Color.web("#050505"));
            g.fillRect(x + 34, y + 34, w - 68, h - 68);
            g.setFill(Color.web("#e8d8b0", 0.25));
            g.fillRect(x + 40, y + h - 58, w - 80, 6);
            // open door hinged left
            g.setFill(Art.hgrad(Color.web("#2a2a29"), Color.web("#5a5a58")));
            g.fillPolygon(new double[]{x + 26, x - 4, x - 4, x + 26}, new double[]{y + 26, y + 36, y + h - 36, y + h - 26}, 4);
            // painting swung aside, leaning
            g.save();
            g.translate(x - 20, y + 4);
            g.scale(0.32, 1);
            Art.giltFrame(g, 0, 0, w, h, 14);
            g.setFill(Color.web("#2a3a4a"));
            g.fillRect(14, 14, w - 28, h - 28);
            g.restore();
            return;
        }
        Art.giltFrame(g, x, y, w, h, 14);
        // Seascape painting
        double px = x + 14, py = y + 14, pw = w - 28, ph = h - 28;
        g.setFill(Art.vgrad(Color.web("#2a3550"), Color.web("#6a5a40")));
        g.fillRect(px, py, pw, ph * 0.6);
        g.setFill(Art.vgrad(Color.web("#1e3a48"), Color.web("#0c1c24")));
        g.fillRect(px, py + ph * 0.6, pw, ph * 0.4);
        g.setStroke(Color.web("#a8c0c8", 0.5));
        g.setLineWidth(1);
        for (int i = 0; i < 6; i++) g.strokeLine(px + 6 + i * 22, py + ph * 0.7 + (i % 2) * 8, px + 20 + i * 22, py + ph * 0.68 + (i % 2) * 8);
        // ship
        double sx = px + pw * 0.45, sy = py + ph * 0.6;
        g.setFill(Color.web("#1a120c"));
        g.fillPolygon(new double[]{sx - 30, sx + 34, sx + 24, sx - 22}, new double[]{sy - 6, sy - 6, sy + 6, sy + 6}, 4);
        g.setStroke(Color.web("#1a120c"));
        g.setLineWidth(2);
        g.strokeLine(sx - 6, sy - 6, sx - 6, sy - 60);
        g.strokeLine(sx + 14, sy - 6, sx + 14, sy - 46);
        g.setFill(Color.web("#d8cba8"));
        g.fillPolygon(new double[]{sx - 5, sx + 12, sx - 5}, new double[]{sy - 58, sy - 30, sy - 12}, 3);
        g.fillPolygon(new double[]{sx + 15, sx + 30, sx + 15}, new double[]{sy - 44, sy - 24, sy - 10}, 3);
        // lighthouse on the horizon (foreshadowing)
        g.setFill(Color.web("#e8e0c8"));
        g.fillRect(px + pw - 26, py + ph * 0.6 - 26, 6, 26);
        Art.glow(g, px + pw - 23, py + ph * 0.6 - 28, 14, Color.web("#fff0a0"), 0.8);
        // painting hangs slightly askew, revealing the safe dial edge
        g.setFill(Color.web("#3a3a38"));
        g.fillOval(x + w - 10, y + h / 2 - 12, 18, 24);
    }

    private void photo(GraphicsContext g, RoomDefinition room) {
        double[] r = room.rect("photo");
        Art.giltFrame(g, r[0], r[1], r[2], r[3], 6);
        g.setFill(Art.vgrad(Color.web("#c8b088"), Color.web("#8a6e48")));
        g.fillRect(r[0] + 6, r[1] + 6, r[2] - 12, r[3] - 12);
        g.setFill(Color.web("#3a2818"));
        g.fillOval(r[0] + 22, r[1] + 14, 12, 12);
        g.fillRect(r[0] + 20, r[1] + 26, 16, 28);
        g.fillOval(r[0] + 50, r[1] + 12, 12, 12);
        g.fillRect(r[0] + 48, r[1] + 24, 16, 30);
        g.setStroke(Color.web("#8a1a10"));
        g.setLineWidth(1.5);
        g.strokeOval(r[0] + 46, r[1] + 9, 20, 18);
    }

    private void bookshelf(GraphicsContext g, RoomDefinition room) {
        double[] r = room.rect("bookshelf");
        double x = r[0], y = r[1], w = r[2], h = r[3];
        Art.shadow(g, x + w / 2, y + h + 40, w * 0.6, 14, 0.5);
        g.setFill(Color.web("#24150c"));
        g.fillRect(x, y, w, h + 50);
        Art.planks(g, x, y, 14, h + 50, Color.web("#5a3520"), 1, true, 41);
        Art.planks(g, x + w - 14, y, 14, h + 50, Color.web("#5a3520"), 1, true, 42);
        g.setFill(Art.vgrad(Color.web("#6b4124"), Color.web("#3a2010")));
        g.fillRect(x - 8, y - 12, w + 16, 16);
        int shelves = 4;
        double sh = h / shelves;
        Random rnd = new Random(77);
        Color[] palette = {Color.web("#2f4a2a"), Color.web("#4a3a24"), Color.web("#24384a"), Color.web("#5a4a30"),
                Color.web("#3a2a1a"), Color.web("#2a3a30"), Color.web("#6a5a3a")};
        String[] numerals = {"III", "VIII", "I", "VI"};
        int redIndex = 0;
        for (int sIdx = 0; sIdx < shelves; sIdx++) {
            double sy = y + sIdx * sh;
            g.setFill(Color.web("#120a05"));
            g.fillRect(x + 14, sy + 4, w - 28, sh - 12);
            double bx = x + 18;
            int count = 0;
            while (bx < x + w - 34) {
                double bw = 14 + rnd.nextDouble() * 12;
                double bh = sh - 22 - rnd.nextDouble() * 22;
                boolean red = sIdx == 1 && (count == 2 || count == 5 || count == 8 || count == 11);
                if (sIdx == 2 && count == 6) {
                    // a leaning book
                    g.save();
                    g.translate(bx, sy + sh - 8);
                    g.rotate(-14);
                    g.setFill(palette[rnd.nextInt(palette.length)]);
                    g.fillRect(0, -bh, bw, bh);
                    g.restore();
                    bx += bw + 14;
                    count++;
                    continue;
                }
                Color c = red ? Color.web("#9a1e16") : palette[rnd.nextInt(palette.length)];
                if (red) bh = sh - 18;
                g.setFill(Art.hgrad(Art.shade(c, 1.25), Art.shade(c, 0.7)));
                g.fillRect(bx, sy + sh - 8 - bh, bw, bh);
                g.setFill(Art.alpha(Theme.BRASS_LIGHT, red ? 0.9 : 0.45));
                g.fillRect(bx + 2, sy + sh - 8 - bh + 8, bw - 4, 2);
                g.fillRect(bx + 2, sy + sh - 8 - 14, bw - 4, 2);
                if (red && redIndex < numerals.length) {
                    g.save();
                    g.translate(bx + bw / 2, sy + sh - 8 - bh / 2);
                    g.rotate(-90);
                    Art.text(g, numerals[redIndex++], 0, 0, Theme.serifBold(13), Theme.BRASS_LIGHT, TextAlignment.CENTER);
                    g.restore();
                }
                bx += bw + 1;
                count++;
            }
            g.setFill(Art.vgrad(Color.web("#6b4124"), Color.web("#3a2010")));
            g.fillRect(x + 10, sy + sh - 8, w - 20, 10);
        }
        // globe on top shelf end
        double gx = x + w - 48, gy = y - 30;
        g.setFill(Color.web("#3a2010"));
        g.fillRect(gx - 3, gy + 12, 6, 18);
        g.setFill(new javafx.scene.paint.RadialGradient(0, 0, gx - 6, gy - 6, 24, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#d8c08a")), new Stop(1, Color.web("#6a5030"))));
        g.fillOval(gx - 18, gy - 18, 36, 36);
        g.setStroke(Theme.BRASS);
        g.setLineWidth(2);
        g.strokeArc(gx - 22, gy - 22, 44, 44, 200, 220, ArcType.OPEN);
        // mantel clock
        double cx = x + 60, cy = y - 34;
        g.setFill(Art.vgrad(Color.web("#5a3520"), Color.web("#2a170c")));
        g.fillRoundRect(cx - 28, cy - 22, 56, 46, 26, 26);
        g.setFill(Color.web("#f0e6c8"));
        g.fillOval(cx - 15, cy - 14, 30, 30);
        g.setStroke(Theme.INK);
        g.setLineWidth(1.5);
        g.strokeLine(cx, cy + 1, cx, cy - 10);
        g.strokeLine(cx, cy + 1, cx + 8, cy + 4);
    }

    private void cabinet(GraphicsContext g, RoomDefinition room, boolean open) {
        double[] r = room.rect("cabinet");
        double x = r[0], y = r[1], w = r[2], h = r[3];
        Art.shadow(g, x + w / 2, y + h + 4, w * 0.6, 12, 0.65);
        Art.planks(g, x, y, w, h, Color.web("#4a2a16"), 2, true, 51);
        g.setFill(Art.vgrad(Color.web("#7a4a28"), Color.web("#3a2010")));
        g.fillRect(x - 8, y - 10, w + 16, 14);
        g.setStroke(Color.web("#1a0e06"));
        g.setLineWidth(2);
        g.strokeRect(x + 10, y + 16, w / 2 - 14, h - 30);
        g.strokeRect(x + w / 2 + 4, y + 16, w / 2 - 14, h - 30);
        if (open) {
            g.setFill(Color.web("#0d0805"));
            g.fillRect(x + 10, y + 16, w - 20, h - 30);
            g.setFill(Art.alpha(Theme.PAPER, 0.3));
            g.fillRect(x + 30, y + h - 40, w - 60, 4);
            return;
        }
        // Nautilus carving
        double cx = x + w / 2, cy = y + h / 2 - 6;
        g.setStroke(Theme.BRASS);
        g.setLineWidth(2);
        double a = 0, rad = 2;
        g.beginPath();
        g.moveTo(cx, cy);
        for (int i = 0; i < 160; i++) {
            a += 0.12;
            rad *= 1.018;
            g.lineTo(cx + Math.cos(a) * rad, cy + Math.sin(a) * rad);
        }
        g.stroke();
        // Brass rollers
        for (int i = 0; i < 8; i++) {
            double bx = x + 22 + i * ((w - 44) / 8.0);
            Art.brassRect(g, bx, y + h - 46, (w - 44) / 8.0 - 4, 22, 3);
            Art.text(g, i < 6 ? new String[]{"1", "1", "2", "3", "5", "8"}[i] : "?", bx + ((w - 44) / 8.0 - 4) / 2,
                    y + h - 35, Theme.monoBold(12), Theme.INK, TextAlignment.CENTER);
        }
    }

    private void desk(GraphicsContext g, RoomDefinition room, GameState s) {
        double top = 400, front = 452, bottom = 610, left = 360, right = 890;
        Art.shadow(g, (left + right) / 2, bottom + 6, (right - left) * 0.55, 18, 0.7);
        // front
        Art.planks(g, left, front, right - left, bottom - front, Color.web("#5a2e18"), 1, false, 61);
        g.setStroke(Color.web("#1a0e06"));
        g.setLineWidth(2);
        double dw = (right - left - 60) / 3;
        for (int i = 0; i < 3; i++) {
            double dx = left + 20 + i * (dw + 10);
            g.strokeRect(dx, front + 18, dw, 50);
            g.strokeRect(dx, front + 80, dw, 60);
            Art.brassRect(g, dx + dw / 2 - 16, front + 38, 32, 8, 4);
            Art.brassRect(g, dx + dw / 2 - 16, front + 106, 32, 8, 4);
        }
        // top surface
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#3a1c0e")), new Stop(1, Color.web("#6e3a1e"))));
        g.fillPolygon(new double[]{left + 22, right - 22, right + 6, left - 6}, new double[]{top, top, front, front}, 4);
        g.setFill(Color.web("#2c4a2a"));
        g.fillPolygon(new double[]{left + 120, right - 140, right - 124, left + 104},
                new double[]{top + 6, top + 6, front - 6, front - 6}, 4);
        g.setFill(Art.vgrad(Color.web("#7a4a28"), Color.web("#4a2a16")));
        g.fillRect(left - 8, front, right - left + 16, 8);

        // banker's lamp
        double lx = 400, ly = 360;
        Art.brassRect(g, lx - 26, front - 26, 52, 10, 5);
        g.setStroke(Theme.BRASS);
        g.setLineWidth(5);
        g.strokeLine(lx, front - 22, lx, ly + 14);
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#3a8a4a")), new Stop(1, Color.web("#0e3a1a"))));
        g.fillArc(lx - 46, ly - 14, 92, 60, 0, 180, ArcType.CHORD);
        g.setFill(Color.web("#fff0b0", 0.9));
        g.fillOval(lx - 40, ly + 10, 80, 8);

        // note
        double[] n = room.rect("note");
        Art.paper(g, n[0], n[1], n[2], n[3], -6, 5);
        Art.scribble(g, n[0] + 10, n[1] + 6, n[2] - 20, n[3] - 12, 4, 6);
        // cipher disk
        double[] c = room.rect("disk");
        double ccx = c[0] + c[2] / 2, ccy = c[1] + c[3] / 2 + 6;
        Art.shadow(g, ccx, ccy + 8, 46, 10, 0.5);
        g.setFill(Theme.brassGradient());
        g.fillOval(ccx - 44, ccy - 20, 88, 40);
        g.setFill(Color.web("#e8d8a8"));
        g.fillOval(ccx - 30, ccy - 13, 60, 26);
        g.setStroke(Theme.BRASS_DARK);
        g.setLineWidth(1);
        for (int i = 0; i < 26; i++) {
            double ang = i * Math.PI * 2 / 26;
            g.strokeLine(ccx + Math.cos(ang) * 30, ccy + Math.sin(ang) * 13, ccx + Math.cos(ang) * 44, ccy + Math.sin(ang) * 20);
        }
        g.setFill(Theme.BLOOD);
        g.fillPolygon(new double[]{ccx - 3, ccx + 3, ccx}, new double[]{ccy - 22, ccy - 22, ccy - 10}, 3);
        // letter on desk once safe is open
        if (s.hasFlag(StudyRoom.SAFE_OPEN)) {
            Art.paper(g, c[0] - 10, c[1] - 18, 60, 36, 8, 9);
            Art.scribble(g, c[0] - 2, c[1] - 14, 44, 28, 3, 10);
        }
        // diary
        double[] d = room.rect("diary");
        boolean open = s.hasFlag("study.diary_open");
        if (open) {
            Art.paper(g, d[0] + 4, d[1] + 8, d[2] / 2 - 4, d[3] - 10, -3, 12);
            Art.paper(g, d[0] + d[2] / 2, d[1] + 8, d[2] / 2 - 4, d[3] - 10, 3, 13);
            Art.scribble(g, d[0] + 10, d[1] + 12, d[2] / 2 - 16, d[3] - 18, 4, 14);
        } else {
            Art.shadow(g, d[0] + d[2] / 2, d[1] + d[3] - 2, d[2] / 2, 8, 0.5);
            g.setFill(Art.vgrad(Color.web("#6a2a1a"), Color.web("#3a140c")));
            g.fillRoundRect(d[0] + 10, d[1] + 8, d[2] - 20, d[3] - 14, 6, 6);
            g.setFill(Color.web("#e8d8b0"));
            g.fillRect(d[0] + 12, d[1] + d[3] - 12, d[2] - 24, 4);
            Art.brassRect(g, d[0] + d[2] - 30, d[1] + 16, 20, 16, 3);
        }
        // inkwell, pipe & magnifying glass
        g.setFill(Color.web("#101418"));
        g.fillRoundRect(822, 404, 28, 26, 8, 8);
        Art.brassRect(g, 828, 398, 16, 8, 3);
        g.setStroke(Color.web("#f0e8d0"));
        g.setLineWidth(1.5);
        g.strokeLine(838, 398, 860, 360);
        g.setStroke(Theme.BRASS);
        g.setLineWidth(3);
        g.strokeOval(500, 438, 30, 14);
        g.setStroke(Color.web("#3a2010"));
        g.setLineWidth(5);
        g.strokeLine(530, 445, 556, 450);
    }
}
