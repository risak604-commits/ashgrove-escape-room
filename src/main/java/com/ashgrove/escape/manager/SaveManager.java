package com.ashgrove.escape.manager;

import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.model.GameSnapshot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Single-slot save game stored in SQLite. Corrupt rows are reported, never thrown at the UI. */
public final class SaveManager {
    private static final Logger LOG = Logger.getLogger(SaveManager.class.getName());
    static final int VERSION = 1;
    private static final int SLOT = 1;

    /** Result of loading: either a snapshot or a reason it could not be read. */
    public record LoadResult(Optional<GameSnapshot> snapshot, String error) {
        public static LoadResult none() { return new LoadResult(Optional.empty(), null); }
        public static LoadResult ok(GameSnapshot s) { return new LoadResult(Optional.of(s), null); }
        public static LoadResult corrupt(String why) { return new LoadResult(Optional.empty(), why); }
        public boolean isCorrupt() { return error != null; }
    }

    private final Database db;

    public SaveManager(Database db) {
        this.db = db;
    }

    public boolean save(GameSnapshot s) {
        String sql = "INSERT OR REPLACE INTO save_game (slot, version, difficulty, room_index, remaining_ms, "
                + "hints_used, mistakes, solved, inventory, journal, flags, seed, saved_at) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try {
            Connection c = db.connection();
            synchronized (db) {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, SLOT);
                    ps.setInt(2, VERSION);
                    ps.setString(3, s.difficulty().name());
                    ps.setInt(4, s.roomIndex());
                    ps.setLong(5, s.remainingMillis());
                    ps.setInt(6, s.hintsUsed());
                    ps.setInt(7, s.mistakes());
                    ps.setString(8, String.join(";", s.solvedPuzzles()));
                    ps.setString(9, String.join(";", s.inventorySlots()));
                    ps.setString(10, String.join(";", s.journal()));
                    ps.setString(11, String.join(";", s.flags()));
                    ps.setLong(12, s.seed());
                    ps.setString(13, LocalDateTime.now().toString());
                    ps.executeUpdate();
                }
            }
            return true;
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Save failed", e);
            return false;
        }
    }

    public LoadResult load() {
        try {
            Connection c = db.connection();
            synchronized (db) {
                try (PreparedStatement ps = c.prepareStatement("SELECT * FROM save_game WHERE slot = ?")) {
                    ps.setInt(1, SLOT);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) return LoadResult.none();
                        return parse(rs);
                    }
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Load failed", e);
            return LoadResult.corrupt("The save file could not be read.");
        }
    }

    private LoadResult parse(ResultSet rs) {
        try {
            if (rs.getInt("version") != VERSION) return LoadResult.corrupt("The save is from a different version.");
            Difficulty d = Difficulty.parse(rs.getString("difficulty"));
            if (d == null) return LoadResult.corrupt("Unknown difficulty in save.");
            List<String> inventory = split(rs.getString("inventory"), true);
            GameSnapshot s = new GameSnapshot(d, rs.getInt("room_index"), rs.getLong("remaining_ms"),
                    rs.getInt("hints_used"), rs.getInt("mistakes"),
                    new LinkedHashSet<>(split(rs.getString("solved"), false)), inventory,
                    split(rs.getString("journal"), false), new LinkedHashSet<>(split(rs.getString("flags"), false)),
                    rs.getLong("seed"));
            return LoadResult.ok(s);
        } catch (SQLException | RuntimeException e) {
            LOG.log(Level.WARNING, "Corrupt save row", e);
            return LoadResult.corrupt("The save data is damaged.");
        }
    }

    private static List<String> split(String s, boolean keepEmpty) {
        if (s == null) throw new IllegalStateException("null column");
        if (s.isEmpty()) return keepEmpty ? List.of("") : List.of();
        List<String> parts = new ArrayList<>(Arrays.asList(s.split(";", -1)));
        if (!keepEmpty) parts.removeIf(String::isEmpty);
        return parts;
    }

    public boolean hasSave() {
        try {
            Connection c = db.connection();
            synchronized (db) {
                try (Statement st = c.createStatement();
                     ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM save_game")) {
                    return rs.next() && rs.getInt(1) > 0;
                }
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public void delete() {
        try {
            Connection c = db.connection();
            synchronized (db) {
                try (Statement st = c.createStatement()) {
                    st.executeUpdate("DELETE FROM save_game");
                }
            }
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Delete save failed", e);
        }
    }

    public CompletableFuture<Boolean> saveAsync(GameSnapshot s) { return db.async(() -> save(s)); }
    public CompletableFuture<LoadResult> loadAsync() { return db.async(this::load); }
    public CompletableFuture<Boolean> hasSaveAsync() { return db.async(this::hasSave); }
    public CompletableFuture<Void> deleteAsync() { return db.async(() -> { delete(); return null; }); }
}
