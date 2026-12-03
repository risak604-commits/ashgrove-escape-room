package com.ashgrove.escape.model;

/** User preferences. Volumes are 0..1. */
public final class Settings {
    private double musicVolume = 0.55;
    private double sfxVolume = 0.8;
    private boolean fullscreen;
    private boolean muted;
    private boolean tutorialSeen;

    public double musicVolume() { return musicVolume; }
    public void setMusicVolume(double v) { musicVolume = clamp(v); }
    public double sfxVolume() { return sfxVolume; }
    public void setSfxVolume(double v) { sfxVolume = clamp(v); }
    public boolean fullscreen() { return fullscreen; }
    public void setFullscreen(boolean f) { fullscreen = f; }
    public boolean muted() { return muted; }
    public void setMuted(boolean m) { muted = m; }
    public boolean tutorialSeen() { return tutorialSeen; }
    public void setTutorialSeen(boolean t) { tutorialSeen = t; }

    private static double clamp(double v) {
        if (Double.isNaN(v)) return 0;
        return Math.max(0, Math.min(1, v));
    }
}
