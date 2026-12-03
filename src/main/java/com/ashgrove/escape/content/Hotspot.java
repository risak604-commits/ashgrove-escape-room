package com.ashgrove.escape.content;

import java.util.Objects;

/**
 * A clickable region of a room in design coordinates (1280×720).
 *
 * @param visibleIf  flag required for the hotspot to exist (null = always)
 * @param hiddenIf   flag that removes the hotspot (null = never)
 * @param redHerring only present on difficulties with red herrings
 */
public record Hotspot(String id, String name, double x, double y, double w, double h,
                      HotspotAction action, String visibleIf, String hiddenIf, boolean redHerring) {

    public Hotspot {
        Objects.requireNonNull(id);
        Objects.requireNonNull(name);
        Objects.requireNonNull(action);
        if (w <= 0 || h <= 0) throw new IllegalArgumentException("hotspot " + id + " has no area");
    }

    public static Hotspot of(String id, String name, double x, double y, double w, double h, HotspotAction a) {
        return new Hotspot(id, name, x, y, w, h, a, null, null, false);
    }

    public Hotspot visibleIf(String flag) {
        return new Hotspot(id, name, x, y, w, h, action, flag, hiddenIf, redHerring);
    }

    public Hotspot hiddenIf(String flag) {
        return new Hotspot(id, name, x, y, w, h, action, visibleIf, flag, redHerring);
    }

    public Hotspot herring() {
        return new Hotspot(id, name, x, y, w, h, action, visibleIf, hiddenIf, true);
    }

    public double centerX() { return x + w / 2; }
    public double centerY() { return y + h / 2; }
}
