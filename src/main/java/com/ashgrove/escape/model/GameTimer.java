package com.ashgrove.escape.model;

/**
 * Countdown timer driven by explicit ticks so it is deterministic and testable.
 * Large frame gaps are clamped so stalls (window drags, GC, sleep) never steal time.
 */
public final class GameTimer {
    public static final long MAX_TICK_MILLIS = 250;
    public static final long WARNING_MILLIS = 60_000;

    /** What happened during a tick. */
    public enum Event { NONE, SECOND_ELAPSED_IN_WARNING, ENTERED_WARNING, EXPIRED }

    private long remainingMillis;
    private boolean running;
    private boolean warned;

    public GameTimer(long totalMillis) {
        if (totalMillis <= 0) throw new IllegalArgumentException("totalMillis must be positive");
        this.remainingMillis = totalMillis;
        this.warned = totalMillis <= WARNING_MILLIS;
    }

    public void start() { if (remainingMillis > 0) running = true; }
    public void pause() { running = false; }
    public void resume() { start(); }
    public boolean isRunning() { return running; }
    public boolean isExpired() { return remainingMillis <= 0; }
    public long remainingMillis() { return remainingMillis; }
    public boolean inWarningZone() { return remainingMillis > 0 && remainingMillis <= WARNING_MILLIS; }

    public Event tick(long deltaMillis) {
        if (!running || deltaMillis <= 0 || remainingMillis <= 0) return Event.NONE;
        long d = Math.min(deltaMillis, MAX_TICK_MILLIS);
        long before = remainingMillis;
        remainingMillis = Math.max(0, remainingMillis - d);
        if (remainingMillis == 0) {
            running = false;
            return Event.EXPIRED;
        }
        if (!warned && remainingMillis <= WARNING_MILLIS) {
            warned = true;
            return Event.ENTERED_WARNING;
        }
        if (remainingMillis <= WARNING_MILLIS && (before - 1) / 1000 != (remainingMillis - 1) / 1000) {
            return Event.SECOND_ELAPSED_IN_WARNING;
        }
        return Event.NONE;
    }

    /** Formats remaining time as M:SS, rounding up so 0:00 only shows at expiry. */
    public String format() {
        return format(remainingMillis);
    }

    public static String format(long millis) {
        long secs = (Math.max(0, millis) + 999) / 1000;
        return String.format("%d:%02d", secs / 60, secs % 60);
    }
}
