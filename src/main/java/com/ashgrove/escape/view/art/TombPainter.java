package com.ashgrove.escape.view.art;

import com.ashgrove.escape.content.RoomDefinition;
import com.ashgrove.escape.content.TombRoom;
import com.ashgrove.escape.model.GameState;
import com.ashgrove.escape.view.ui.Theme;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.text.TextAlignment;

import java.util.List;
import java.util.Random;

/** The tomb of Queen Nefer-Ankh: sandstone, torchlight, gold and lapis. */
final class TombPainter implements RoomPainter {
    private static final double FLOOR_Y = 440;
    private static final double[][] TORCHES = {{318, 300}, {976, 240}};

    @Override
    public void paint(GraphicsContext g, RoomDefinition room, GameState s) {
        walls(g);
        floor(g);
        for (double[] t : TORCHES) torchBracket(g, t[0], t[1]);
        mural(g, room);
        glyphWall(g, room, s.hasFlag("tomb.glyphs"));
        lintel(g, room);
        plaque(g, room);
        papyrus(g, room);
        sphinx(g, room, s.hasFlag("tomb.sphinx"));
        hands(g, room);
        jars(g, room);
        sarcophagus(g, room, s);
        if (room.hotspot("graffiti").isPresent()) {
            double[] r = room.rect("graffiti");
            g.setStroke(Color.web("#2a1a0c", 0.7));
            g.setLineWidth(1.4);
            Art.scribble(g, r[0] + 10, r[1] + 8, r[2] - 20, r[3] - 16, 3, 77);
        }
        if (room.hotspot("shard").isPresent() && !s.hasFlag("taken.clay_shard")) {
            double[] r = room.rect("shard");
            ItemArt.draw(g, "clay_shard", r[0], r[1] - 12, 56);
        }
        Art.vignette(g, Theme.WIDTH, Theme.HEIGHT, 0.85);
        Art.filmGrain(g, Theme.WIDTH, Theme.HEIGHT, 0.4);
    }

    @Override
    public void paintAmbient(GraphicsContext g, double t, GameState s) {
        for (int i = 0; i < TORCHES.length; i++) {
            double[] tc = TORCHES[i];
            double f = 0.85 + 0.1 * Math.sin(t * 8 + i * 2) + 0.05 * Math.sin(t * 21 + i);
            Art.glow(g, tc[0], tc[1] - 40, 360 * f, Color.web("#ff9a40"), 0.16 * f);
            Art.flame(g, tc[0], tc[1] - 22, 10, t, i * 7L);
        }
        // sphinx eyes glimmer
        double e = 0.4 + 0.4 * Math.max(0, Math.sin(t * 1.3));
        Art.glow(g, 232, 238, 16, Color.web("#ffd060"), e * (s.hasFlag("tomb.sphinx") ? 0.2 : 0.8));
        if (s.hasFlag(TombRoom.SEAL_OPEN)) {
            Art.glow(g, 995, 470, 240, Color.web("#ffe0a0"), 0.18 + 0.05 * Math.sin(t * 2));
        }
        Art.dust(g, t, 0, 60, Theme.WIDTH, 580, 50, Color.web("#ffd8a0"), 13);
    }

    private void walls(GraphicsContext g) {
        g.setFill(Art.vgrad(Color.web("#6a5232"), Color.web("#3a2a18")));
        g.fillRect(0, 0, Theme.WIDTH, FLOOR_Y);
        Random r = new Random(19);
        double bh = 44;
        for (double y = 0; y < FLOOR_Y; y += bh) {
            double offset = ((int) (y / bh) % 2) * 60;
            for (double x = -offset; x < Theme.WIDTH; x += 120) {
                Color c = Color.web("#8a6e44").deriveColor(r.nextDouble() * 6 - 3, 1, 0.7 + r.nextDouble() * 0.3, 1);
                g.setFill(Art.vgrad(Art.shade(c, 1.08), Art.shade(c, 0.85)));
                g.fillRect(x + 2, y + 2, 116, bh - 4);
                if (r.nextDouble() < 0.25) {
                    g.setFill(Color.web("#2a1a0a", 0.25));
                    g.fillOval(x + r.nextDouble() * 100, y + r.nextDouble() * 30, 8 + r.nextDouble() * 18, 4 + r.nextDouble() * 6);
                }
            }
        }
        g.setFill(Color.web("#000000", 0.25));
        g.fillRect(0, 0, Theme.WIDTH, FLOOR_Y);
    }

    private void floor(GraphicsContext g) {
        g.setFill(Art.vgrad(Color.web("#4a3a24"), Color.web("#2a1e12")));
        g.fillRect(0, FLOOR_Y, Theme.WIDTH, Theme.HEIGHT - FLOOR_Y);
        g.setStroke(Color.web("#1a1008", 0.7));
        g.setLineWidth(2);
        for (double y = FLOOR_Y + 40; y < Theme.HEIGHT; y += 60) g.strokeLine(0, y, Theme.WIDTH, y);
        Random r = new Random(23);
        for (double y = FLOOR_Y; y < Theme.HEIGHT; y += 60) {
            for (double x = r.nextDouble() * 80; x < Theme.WIDTH; x += 140 + r.nextDouble() * 60) {
                g.strokeLine(x, y, x - 8, y + 40);
            }
        }
        // sand drifts
        for (int i = 0; i < 6; i++) {
            Art.shadow(g, r.nextDouble() * Theme.WIDTH, FLOOR_Y + 20 + r.nextDouble() * 200, 80, 14, 0.0);
            g.setFill(Color.web("#c8a060", 0.12));
            g.fillOval(r.nextDouble() * Theme.WIDTH, FLOOR_Y + 60 + r.nextDouble() * 200, 200, 30);
        }
        g.setFill(Art.vgrad(Color.web("#000000", 0.55), Color.web("#000000", 0)));
        g.fillRect(0, FLOOR_Y, Theme.WIDTH, 40);
    }

    private void torchBracket(GraphicsContext g, double x, double y) {
        g.setFill(Color.web("#2a1a0a"));
        g.fillPolygon(new double[]{x - 10, x + 10, x + 5, x - 5}, new double[]{y - 22, y - 22, y + 30, y + 30}, 4);
        Art.brassRect(g, x - 14, y - 26, 28, 8, 3);
    }

    private void mural(GraphicsContext g, RoomDefinition room) {
        double[] r = room.rect("mural");
        double x = r[0], y = r[1], w = r[2], h = r[3];
        g.setFill(Art.vgrad(Color.web("#d8c08a"), Color.web("#b89a62")));
        g.fillRect(x, y, w, h);
        g.setStroke(Color.web("#2a5a8a"));
        g.setLineWidth(5);
        g.strokeRect(x + 3, y + 3, w - 6, h - 6);
        g.setStroke(Color.web("#a8281c"));
        g.setLineWidth(2);
        g.strokeRect(x + 10, y + 10, w - 20, h - 20);
        // river / sky band
        g.setFill(Color.web("#2a5a8a", 0.5));
        g.fillRect(x + 14, y + h - 46, w - 28, 10);
        List<String> stages = TombRoom.RA_GLYPHS;
        double cell = (w - 28) / 4;
        for (int i = 0; i < 4; i++) {
            double cx = x + 14 + i * cell;
            Glyphs.draw(g, stages.get(i), cx + 8, y + 26, cell - 22, Color.web("#7a3a10"));
            // barque
            g.setFill(Color.web("#3a2410"));
            g.fillPolygon(new double[]{cx + 8, cx + cell - 14, cx + cell - 20, cx + 14},
                    new double[]{y + h - 52, y + h - 52, y + h - 44, y + h - 44}, 4);
            if (i < 3) Art.text(g, "→", cx + cell - 4, y + 60, Theme.serifBold(18), Color.web("#2a1a0a"), TextAlignment.CENTER);
            Art.text(g, new String[]{"Sunrise", "Noon", "Sunset", "Night"}[i], cx + cell / 2 - 4, y + h - 22,
                    Theme.serifItalic(12), Color.web("#2a1a0a"), TextAlignment.CENTER);
        }
    }

    private void glyphWall(GraphicsContext g, RoomDefinition room, boolean solved) {
        double[] r = room.rect("glyphs");
        double x = r[0], y = r[1], w = r[2], h = r[3];
        g.setFill(Art.vgrad(Color.web("#a88a5a"), Color.web("#7a6038")));
        g.fillRect(x, y, w, h);
        g.setStroke(Color.web("#3a2a14"));
        g.setLineWidth(3);
        g.strokeRect(x, y, w, h);
        List<String> seq = List.of("SUNRISE", "NIGHT", "SUNSET", "NOON", "SUNRISE", "NIGHT", "SUNSET");
        double cell = (w - 20) / 7;
        for (int i = 0; i < 7; i++) {
            double cx = x + 10 + i * cell;
            g.setFill(Color.web("#000000", 0.25));
            g.fillRoundRect(cx + 2, y + h / 2 - cell / 2 + 2, cell - 4, cell, 6, 6);
            if (i < 5 || solved) {
                Glyphs.draw(g, seq.get(i), cx + 4, y + h / 2 - cell / 2 + 6, cell - 8,
                        solved && i >= 5 ? Color.web("#f0c060") : Color.web("#3a2410"));
            } else {
                Art.text(g, "?", cx + cell / 2, y + h / 2 + 4, Theme.display(26), Color.web("#2a1a0a", 0.6), TextAlignment.CENTER);
            }
        }
        // carved border marks
        Random rnd = new Random(3);
        g.setStroke(Color.web("#3a2a14", 0.6));
        g.setLineWidth(1.5);
        for (double bx = x + 8; bx < x + w - 8; bx += 14) {
            double mark = rnd.nextDouble();
            if (mark < 0.33) g.strokeLine(bx, y + 10, bx, y + 22);
            else if (mark < 0.66) g.strokeOval(bx - 4, y + 10, 8, 10);
            else g.strokeArc(bx - 5, y + 10, 10, 12, 0, 180, ArcType.OPEN);
        }
    }

    private void lintel(GraphicsContext g, RoomDefinition room) {
        double[] r = room.rect("lintel");
        g.setFill(Art.vgrad(Color.web("#8a6e44"), Color.web("#5a4426")));
        g.fillRect(r[0], r[1], r[2], r[3]);
        g.setStroke(Color.web("#2a1a0a", 0.7));
        g.setLineWidth(1.6);
        Random rnd = new Random(31);
        for (double bx = r[0] + 10; bx < r[0] + r[2] - 10; bx += 16) {
            double cy = r[1] + r[3] / 2;
            switch (rnd.nextInt(4)) {
                case 0 -> g.strokeOval(bx - 5, cy - 8, 10, 16);
                case 1 -> {
                    g.strokeLine(bx, cy - 9, bx, cy + 9);
                    g.strokeLine(bx - 5, cy - 3, bx + 5, cy - 3);
                }
                case 2 -> g.strokeArc(bx - 6, cy - 8, 12, 16, 180, 180, ArcType.OPEN);
                default -> g.strokePolygon(new double[]{bx - 6, bx + 6, bx}, new double[]{cy + 7, cy + 7, cy - 8}, 3);
            }
        }
    }

    private void plaque(GraphicsContext g, RoomDefinition room) {
        double[] r = room.rect("plaque");
        g.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#c89a5a")), new Stop(0.5, Color.web("#8a5a2a")), new Stop(1, Color.web("#5a3a1a"))));
        g.fillRoundRect(r[0], r[1], r[2], r[3], 10, 10);
        g.setStroke(Color.web("#3a2410"));
        g.setLineWidth(2);
        g.strokeRoundRect(r[0] + 6, r[1] + 6, r[2] - 12, r[3] - 12, 8, 8);
        g.setStroke(Color.web("#2a1a0a", 0.75));
        Art.scribble(g, r[0] + 20, r[1] + 14, r[2] - 40, r[3] - 28, 4, 44);
        for (double[] c : new double[][]{{r[0] + 10, r[1] + 10}, {r[0] + r[2] - 10, r[1] + 10},
                {r[0] + 10, r[1] + r[3] - 10}, {r[0] + r[2] - 10, r[1] + r[3] - 10}}) {
            Art.brassKnob(g, c[0], c[1], 4);
        }
    }

    private void papyrus(GraphicsContext g, RoomDefinition room) {
        double[] r = room.rect("papyrus");
        // pedestal
        g.setFill(Art.vgrad(Color.web("#7a6038"), Color.web("#3a2a18")));
        g.fillRect(r[0] + 30, r[1] + r[3] - 4, r[2] - 60, FLOOR_Y + 40 - (r[1] + r[3]));
        g.setFill(Art.vgrad(Color.web("#e0c88a"), Color.web("#b89a5a")));
        g.fillRect(r[0] + 12, r[1] + 10, r[2] - 24, r[3] - 20);
        for (double ex : new double[]{r[0] + 6, r[0] + r[2] - 18}) {
            g.setFill(Art.hgrad(Color.web("#a88a4a"), Color.web("#e0c88a")));
            g.fillRoundRect(ex, r[1] + 4, 12, r[3] - 8, 8, 8);
        }
        g.setStroke(Color.web("#3a2410", 0.6));
        Art.scribble(g, r[0] + 22, r[1] + 16, r[2] - 44, r[3] - 32, 4, 55);
    }

    private void sphinx(GraphicsContext g, RoomDefinition room, boolean answered) {
        double[] r = room.rect("sphinx");
        double x = r[0], y = r[1], w = r[2], h = r[3];
        Art.shadow(g, x + w / 2, y + h + 4, w * 0.6, 14, 0.7);
        // plinth
        g.setFill(Art.vgrad(Color.web("#8a7048"), Color.web("#4a3a22")));
        g.fillRect(x + 6, y + h - 120, w - 12, 116);
        g.setStroke(Color.web("#2a1a0a", 0.6));
        g.setLineWidth(2);
        g.strokeRect(x + 16, y + h - 108, w - 32, 92);
        if (answered) {
            g.setFill(Color.web("#0a0604"));
            g.fillRect(x + w / 2 - 40, y + h - 90, 80, 56);
            Art.glow(g, x + w / 2, y + h - 62, 50, Theme.CANDLE, 0.4);
        }
        // body (lying lion)
        LinearGradient stone = new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#d8b878")), new Stop(1, Color.web("#8a6a3a")));
        g.setFill(stone);
        g.fillRoundRect(x + 20, y + h - 190, w - 40, 76, 40, 40);
        g.fillRect(x + w - 70, y + h - 140, 60, 26);
        // front paws
        g.fillRoundRect(x + 10, y + h - 136, 110, 22, 16, 16);
        // chest & head
        g.fillRoundRect(x + 110, y + 90, 110, 140, 30, 30);
        double hx = x + 165, hy = y + 70;
        // nemes headdress
        g.setFill(Color.web("#c8a050"));
        g.fillPolygon(new double[]{hx - 62, hx + 62, hx + 50, hx - 50}, new double[]{hy + 20, hy + 20, hy + 120, hy + 120}, 4);
        g.setStroke(Color.web("#2a4a8a"));
        g.setLineWidth(5);
        for (int i = 0; i < 6; i++) {
            double yy = hy + 32 + i * 15;
            g.strokeLine(hx - 58 + i * 1.5, yy, hx - 40, yy);
            g.strokeLine(hx + 40, yy, hx + 58 - i * 1.5, yy);
        }
        // face
        g.setFill(new RadialGradient(0, 0, hx - 10, hy + 30, 60, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#e8c890")), new Stop(1, Color.web("#9a7444"))));
        g.fillRoundRect(hx - 38, hy, 76, 96, 30, 30);
        g.setFill(Color.web("#c8a050"));
        g.fillArc(hx - 44, hy - 18, 88, 50, 0, 180, ArcType.CHORD);
        g.setStroke(Color.web("#2a4a8a"));
        g.setLineWidth(4);
        g.strokeArc(hx - 44, hy - 18, 88, 50, 0, 180, ArcType.OPEN);
        // eyes
        g.setFill(Color.web("#1a1008"));
        g.fillOval(hx - 26, hy + 34, 18, 8);
        g.fillOval(hx + 8, hy + 34, 18, 8);
        g.setStroke(Color.web("#1a1008"));
        g.setLineWidth(2);
        g.strokeLine(hx - 28, hy + 32, hx - 4, hy + 30);
        g.strokeLine(hx + 4, hy + 30, hx + 28, hy + 32);
        // nose & mouth
        g.strokeLine(hx, hy + 44, hx - 4, hy + 62);
        g.strokeLine(hx - 4, hy + 62, hx + 4, hy + 62);
        g.strokeArc(hx - 12, hy + 66, 24, 10, 200, 140, ArcType.OPEN);
        // beard
        g.setFill(Color.web("#2a4a8a"));
        g.fillRoundRect(hx - 8, hy + 94, 16, 34, 6, 6);
        // cracks
        g.setStroke(Color.web("#3a2a14", 0.6));
        g.setLineWidth(1.2);
        g.strokeLine(hx + 20, hy + 10, hx + 32, hy + 52);
        g.strokeLine(x + 60, y + h - 186, x + 80, y + h - 150);
    }

    private void hands(GraphicsContext g, RoomDefinition room) {
        double[] r = room.rect("hands");
        g.setFill(Art.vgrad(Color.web("#7a6038"), Color.web("#4a3a22")));
        g.fillRoundRect(r[0], r[1], r[2], r[3], 8, 8);
        g.setStroke(Color.web("#1a1008", 0.8));
        g.setLineWidth(2);
        double cx = r[0] + r[2] / 2, cy = r[1] + r[3] / 2;
        // two open hands glyph
        for (int s = -1; s <= 1; s += 2) {
            double hx = cx + s * 22;
            g.strokeRoundRect(hx - 10, cy - 6, 20, 18, 6, 6);
            for (int f = 0; f < 4; f++) g.strokeLine(hx - 7 + f * 5, cy - 6, hx - 7 + f * 5, cy - 16);
        }
        g.strokeOval(cx - 6, cy - 4, 12, 12);
    }

    private void jars(GraphicsContext g, RoomDefinition room) {
        String[] ids = {"jar_falcon", "jar_human", "jar_jackal", "jar_baboon"};
        int[] notches = {9, 4, 2, 7};
        for (int i = 0; i < ids.length; i++) {
            double[] r = room.rect(ids[i]);
            double cx = r[0] + r[2] / 2, base = r[1] + r[3];
            Art.shadow(g, cx, base, 36, 8, 0.7);
            // body
            g.setFill(new RadialGradient(0, 0, cx - 10, base - 50, 50, false, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#f0e4c8")), new Stop(1, Color.web("#a8946a"))));
            g.fillRoundRect(cx - 26, base - 78, 52, 76, 30, 30);
            g.setStroke(Color.web("#5a4a2a"));
            g.setLineWidth(1.2);
            g.strokeLine(cx - 18, base - 40, cx + 18, base - 40);
            g.strokeLine(cx - 18, base - 30, cx + 18, base - 30);
            // rim with notches
            g.setFill(Color.web("#c8b48a"));
            g.fillRect(cx - 24, base - 84, 48, 8);
            g.setStroke(Color.web("#2a1a0a"));
            g.setLineWidth(1.6);
            for (int n = 0; n < notches[i]; n++) {
                double nx = cx - 20 + n * (40.0 / Math.max(1, notches[i] - 1));
                g.strokeLine(nx, base - 84, nx, base - 78);
            }
            head(g, ids[i], cx, base - 84);
        }
    }

    private void head(GraphicsContext g, String id, double cx, double neck) {
        switch (id) {
            case "jar_falcon" -> {
                g.setFill(Color.web("#6a5030"));
                g.fillOval(cx - 16, neck - 30, 32, 32);
                g.setFill(Color.web("#3a2a14"));
                g.fillPolygon(new double[]{cx + 12, cx + 26, cx + 12}, new double[]{neck - 20, neck - 12, neck - 6}, 3);
                g.setFill(Color.web("#f0e0a0"));
                g.fillOval(cx + 2, neck - 22, 6, 6);
            }
            case "jar_human" -> {
                g.setFill(Color.web("#2a4a8a"));
                g.fillPolygon(new double[]{cx - 20, cx + 20, cx + 16, cx - 16}, new double[]{neck - 28, neck - 28, neck, neck}, 4);
                g.setFill(Color.web("#d8a870"));
                g.fillOval(cx - 12, neck - 30, 24, 28);
                g.setFill(Color.web("#1a1008"));
                g.fillOval(cx - 7, neck - 20, 4, 3);
                g.fillOval(cx + 3, neck - 20, 4, 3);
            }
            case "jar_jackal" -> {
                g.setFill(Color.web("#1e1a18"));
                g.fillOval(cx - 14, neck - 26, 28, 26);
                g.fillPolygon(new double[]{cx - 12, cx - 6, cx - 2}, new double[]{neck - 20, neck - 48, neck - 22}, 3);
                g.fillPolygon(new double[]{cx + 2, cx + 6, cx + 12}, new double[]{neck - 22, neck - 48, neck - 20}, 3);
                g.fillPolygon(new double[]{cx + 8, cx + 28, cx + 8}, new double[]{neck - 16, neck - 8, neck - 4}, 3);
                g.setFill(Color.web("#e0c060"));
                g.fillOval(cx + 2, neck - 18, 4, 3);
            }
            default -> {
                g.setFill(Color.web("#8a7a60"));
                g.fillOval(cx - 18, neck - 32, 36, 34);
                g.setFill(Color.web("#c8b090"));
                g.fillOval(cx - 10, neck - 18, 20, 14);
                g.setFill(Color.web("#1a1008"));
                g.fillOval(cx - 8, neck - 24, 5, 4);
                g.fillOval(cx + 3, neck - 24, 5, 4);
            }
        }
    }

    private void sarcophagus(GraphicsContext g, RoomDefinition room, GameState s) {
        double[] r = room.rect(s.hasFlag(TombRoom.SEAL_OPEN) ? "chamber" : "sarcophagus");
        double x = r[0], y = r[1], w = r[2], h = r[3];
        Art.shadow(g, x + w / 2, y + h, w * 0.55, 16, 0.8);
        // dais
        g.setFill(Art.vgrad(Color.web("#6a5232"), Color.web("#3a2a18")));
        g.fillRect(x, y + h - 50, w, 50);
        g.setStroke(Color.web("#1a1008", 0.6));
        g.setLineWidth(2);
        g.strokeRect(x + 6, y + h - 44, w - 12, 38);
        boolean open = s.hasFlag(TombRoom.SEAL_OPEN);
        double bx = x + 30, by = y + 40, bw = w - 60, bh = h - 96;
        // box
        g.setFill(Art.vgrad(Color.web("#2a3a6a"), Color.web("#141c38")));
        g.fillRoundRect(bx, by + 20, bw, bh - 20, 30, 30);
        if (open) {
            g.setFill(Color.web("#050302"));
            g.fillRoundRect(bx + 14, by + 26, bw - 28, bh - 34, 24, 24);
            // the figure inside: Thorne, bound but alive
            g.setFill(Color.web("#3a3028"));
            g.fillOval(bx + 60, by + 40, 34, 30);
            g.fillRoundRect(bx + 90, by + 44, bw - 190, 26, 12, 12);
            g.setStroke(Color.web("#a08860"));
            g.setLineWidth(2);
            for (int i = 0; i < 4; i++) g.strokeLine(bx + 120 + i * 50, by + 42, bx + 128 + i * 50, by + 72);
            // lid slid aside
            g.save();
            g.translate(bx + bw * 0.28, by - 30);
            g.rotate(-3);
            g.scale(0.82, 1);
            lid(g, 0, 0, bw, 52, s);
            g.restore();
            return;
        }
        lid(g, bx - 6, by, bw + 12, bh * 0.55, s);
    }

    private void lid(GraphicsContext g, double x, double y, double w, double h, GameState s) {
        g.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#f0d070")), new Stop(0.5, Color.web("#c89a3a")), new Stop(1, Color.web("#7a5a1a"))));
        g.fillRoundRect(x, y, w, h, 40, 40);
        // lapis stripes
        g.setFill(Color.web("#2a4a8a"));
        for (double sx = x + 120; sx < x + w - 30; sx += 34) g.fillRect(sx, y + 6, 12, h - 12);
        // face mask on the left
        g.setFill(new RadialGradient(0, 0, x + 50, y + h / 2, 60, false, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#ffe8a0")), new Stop(1, Color.web("#b08030"))));
        g.fillOval(x + 14, y + 4, 86, h - 8);
        g.setFill(Color.web("#1a1008"));
        g.fillOval(x + 40, y + h / 2 - 14, 10, 6);
        g.fillOval(x + 40, y + h / 2 + 8, 10, 6);
        // scarab socket and dials
        double cx = x + w * 0.6, cy = y + h / 2;
        g.setFill(Color.web("#1a1008"));
        g.fillOval(cx - 26, cy - 22, 52, 44);
        if (s.hasFlag(TombRoom.SCARAB_PLACED)) {
            ItemArt.draw(g, "winged_scarab", cx - 40, cy - 40, 80);
        }
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 4 + i * Math.PI / 2;
            double dx = cx + Math.cos(a) * 64, dy = cy + Math.sin(a) * (h * 0.36);
            g.setFill(Color.web("#d8c08a"));
            g.fillOval(dx - 12, dy - 12, 24, 24);
            g.setStroke(Color.web("#3a2410"));
            g.setLineWidth(1.5);
            g.strokeOval(dx - 12, dy - 12, 24, 24);
            g.strokeLine(dx, dy, dx, dy - 9);
        }
    }
}
