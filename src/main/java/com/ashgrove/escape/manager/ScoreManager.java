package com.ashgrove.escape.manager;

import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.model.HighScore;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Local leaderboard. */
public final class ScoreManager {
    private static final Logger LOG = Logger.getLogger(ScoreManager.class.getName());
    public static final int MAX_NAME = 16;

    private final Database db;

    public ScoreManager(Database db) {
        this.db = db;
    }

    public static String sanitizeName(String raw) {
        if (raw == null) return "Apprentice";
        StringBuilder b = new StringBuilder();
        for (char c : raw.trim().toCharArray()) {
            if (!Character.isISOControl(c)) b.append(c);
        }
        String s = b.toString().trim();
        if (s.length() > MAX_NAME) s = s.substring(0, MAX_NAME).trim();
        return s.isEmpty() ? "Apprentice" : s;
    }

    public boolean add(HighScore h) {
        String sql = "INSERT INTO high_score (name, score, stars, difficulty, remaining_ms, played_on) VALUES (?,?,?,?,?,?)";
        try {
            Connection c = db.connection();
            synchronized (db) {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, sanitizeName(h.name()));
                    ps.setInt(2, Math.max(0, h.score()));
                    ps.setInt(3, Math.max(0, Math.min(3, h.stars())));
                    ps.setString(4, h.difficulty().name());
                    ps.setLong(5, Math.max(0, h.remainingMillis()));
                    ps.setString(6, (h.date() == null ? LocalDate.now() : h.date()).toString());
                    ps.executeUpdate();
                }
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Could not record score", e);
            return false;
        }
    }

    /** Top scores, best first. {@code filter} may be null for all difficulties. */
    public List<HighScore> top(int limit, Difficulty filter) {
        String sql = "SELECT name, score, stars, difficulty, remaining_ms, played_on FROM high_score "
                + (filter != null ? "WHERE difficulty = ? " : "")
                + "ORDER BY score DESC, remaining_ms DESC, id ASC LIMIT ?";
        List<HighScore> out = new ArrayList<>();
        try {
            Connection c = db.connection();
            synchronized (db) {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    int i = 1;
                    if (filter != null) ps.setString(i++, filter.name());
                    ps.setInt(i, Math.max(1, limit));
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            Difficulty d = Difficulty.parse(rs.getString("difficulty"));
                            if (d == null) continue;
                            LocalDate date;
                            try {
                                date = LocalDate.parse(rs.getString("played_on"));
                            } catch (DateTimeParseException | NullPointerException e) {
                                date = null;
                            }
                            out.add(new HighScore(rs.getString("name"), rs.getInt("score"), rs.getInt("stars"), d,
                                    rs.getLong("remaining_ms"), date));
                        }
                    }
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Could not read leaderboard", e);
        }
        return out;
    }

    /** 1-based rank the score would take among all scores. */
    public int rankOf(int score) {
        try {
            Connection c = db.connection();
            synchronized (db) {
                try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM high_score WHERE score > ?")) {
                    ps.setInt(1, score);
                    try (ResultSet rs = ps.executeQuery()) {
                        return rs.next() ? rs.getInt(1) + 1 : 1;
                    }
                }
            }
        } catch (SQLException e) {
            return 1;
        }
    }

    public CompletableFuture<Boolean> addAsync(HighScore h) { return db.async(() -> add(h)); }
    public CompletableFuture<List<HighScore>> topAsync(int limit, Difficulty filter) { return db.async(() -> top(limit, filter)); }
}
