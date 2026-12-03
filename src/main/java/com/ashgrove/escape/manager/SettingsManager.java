package com.ashgrove.escape.manager;

import com.ashgrove.escape.model.Settings;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Persists {@link Settings} as key/value rows. Bad values fall back to defaults. */
public final class SettingsManager {
    private static final Logger LOG = Logger.getLogger(SettingsManager.class.getName());

    private final Database db;

    public SettingsManager(Database db) {
        this.db = db;
    }

    public Settings load() {
        Settings s = new Settings();
        Map<String, String> m = new HashMap<>();
        try {
            Connection c = db.connection();
            synchronized (db) {
                try (Statement st = c.createStatement(); ResultSet rs = st.executeQuery("SELECT key, value FROM settings")) {
                    while (rs.next()) m.put(rs.getString(1), rs.getString(2));
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Could not read settings; using defaults", e);
            return s;
        }
        s.setMusicVolume(parseDouble(m.get("musicVolume"), s.musicVolume()));
        s.setSfxVolume(parseDouble(m.get("sfxVolume"), s.sfxVolume()));
        s.setFullscreen(Boolean.parseBoolean(m.getOrDefault("fullscreen", "false")));
        s.setMuted(Boolean.parseBoolean(m.getOrDefault("muted", "false")));
        s.setTutorialSeen(Boolean.parseBoolean(m.getOrDefault("tutorialSeen", "false")));
        return s;
    }

    public boolean save(Settings s) {
        Map<String, String> m = Map.of(
                "musicVolume", Double.toString(s.musicVolume()),
                "sfxVolume", Double.toString(s.sfxVolume()),
                "fullscreen", Boolean.toString(s.fullscreen()),
                "muted", Boolean.toString(s.muted()),
                "tutorialSeen", Boolean.toString(s.tutorialSeen()));
        try {
            Connection c = db.connection();
            synchronized (db) {
                try (PreparedStatement ps = c.prepareStatement("INSERT OR REPLACE INTO settings (key, value) VALUES (?, ?)")) {
                    for (var e : m.entrySet()) {
                        ps.setString(1, e.getKey());
                        ps.setString(2, e.getValue());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Could not save settings", e);
            return false;
        }
    }

    public CompletableFuture<Boolean> saveAsync(Settings s) {
        Settings copy = new Settings();
        copy.setMusicVolume(s.musicVolume());
        copy.setSfxVolume(s.sfxVolume());
        copy.setFullscreen(s.fullscreen());
        copy.setMuted(s.muted());
        copy.setTutorialSeen(s.tutorialSeen());
        return db.async(() -> save(copy));
    }

    private static double parseDouble(String v, double fallback) {
        if (v == null) return fallback;
        try {
            double d = Double.parseDouble(v);
            return Double.isFinite(d) ? d : fallback;
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
