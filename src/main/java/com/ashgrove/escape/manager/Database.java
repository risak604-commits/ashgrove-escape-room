package com.ashgrove.escape.manager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * SQLite connection with schema migration and corruption recovery. A damaged database file is
 * moved aside and recreated so the game always starts. All queries can be run off the UI thread
 * through {@link #async(Supplier)}.
 */
public final class Database implements AutoCloseable {
    private static final Logger LOG = Logger.getLogger(Database.class.getName());
    private static final int SCHEMA_VERSION = 1;

    private final Path path;
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "db-worker");
        t.setDaemon(true);
        return t;
    });
    private Connection connection;
    private boolean recoveredFromCorruption;

    private Database(Path path) {
        this.path = path;
    }

    /** Opens (or creates) the database at {@code path}, recovering from corruption if needed. */
    public static Database open(Path path) {
        Database db = new Database(path);
        db.connect();
        return db;
    }

    /** A database that lives only in memory; used if the data folder is not writable. */
    public static Database inMemory() {
        Database db = new Database(null);
        db.connect();
        return db;
    }

    public static Path defaultPath() {
        String override = System.getProperty("escape.dataDir");
        Path dir = override != null ? Path.of(override) : Path.of(System.getProperty("user.home"), ".ashgrove-escape");
        return dir.resolve("game.db");
    }

    public boolean isAvailable() { return connection != null; }
    public boolean recoveredFromCorruption() { return recoveredFromCorruption; }
    public Path path() { return path; }

    synchronized Connection connection() throws SQLException {
        if (connection == null) throw new SQLException("database unavailable");
        return connection;
    }

    public <T> CompletableFuture<T> async(Supplier<T> work) {
        return CompletableFuture.supplyAsync(work, executor);
    }

    private void connect() {
        try {
            connection = openConnection();
            migrate();
            checkIntegrity();
        } catch (SQLException | IOException e) {
            LOG.log(Level.WARNING, "Database unusable, recreating: " + e.getMessage());
            closeQuietly();
            quarantine();
            try {
                connection = openConnection();
                migrate();
                recoveredFromCorruption = true;
            } catch (SQLException | IOException e2) {
                LOG.log(Level.SEVERE, "Could not create database; progress will not be saved", e2);
                closeQuietly();
            }
        }
    }

    private Connection openConnection() throws SQLException, IOException {
        if (path == null) return DriverManager.getConnection("jdbc:sqlite::memory:");
        if (path.getParent() != null) Files.createDirectories(path.getParent());
        return DriverManager.getConnection("jdbc:sqlite:" + path.toAbsolutePath());
    }

    private void migrate() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS save_game ("
                    + "slot INTEGER PRIMARY KEY, version INTEGER NOT NULL, difficulty TEXT NOT NULL, "
                    + "room_index INTEGER NOT NULL, remaining_ms INTEGER NOT NULL, hints_used INTEGER NOT NULL, "
                    + "mistakes INTEGER NOT NULL, solved TEXT NOT NULL, inventory TEXT NOT NULL, "
                    + "journal TEXT NOT NULL, flags TEXT NOT NULL, seed INTEGER NOT NULL, saved_at TEXT NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS high_score ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, score INTEGER NOT NULL, "
                    + "stars INTEGER NOT NULL, difficulty TEXT NOT NULL, remaining_ms INTEGER NOT NULL, "
                    + "played_on TEXT NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS settings (key TEXT PRIMARY KEY, value TEXT NOT NULL)");
            st.executeUpdate("PRAGMA user_version = " + SCHEMA_VERSION);
        }
    }

    private void checkIntegrity() throws SQLException {
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery("PRAGMA quick_check")) {
            if (!rs.next() || !"ok".equalsIgnoreCase(rs.getString(1))) {
                throw new SQLException("integrity check failed");
            }
        }
    }

    private void quarantine() {
        if (path == null || !Files.exists(path)) return;
        Path target = path.resolveSibling(path.getFileName() + ".corrupt-" + System.currentTimeMillis());
        try {
            Files.move(path, target, StandardCopyOption.REPLACE_EXISTING);
            LOG.warning("Moved damaged database to " + target);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(path);
            } catch (IOException ignored) {
                LOG.log(Level.SEVERE, "Cannot remove damaged database " + path, ignored);
            }
        }
    }

    private void closeQuietly() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                LOG.log(Level.FINE, "close failed", e);
            }
            connection = null;
        }
    }

    @Override
    public void close() {
        executor.shutdown();
        try {
            executor.awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        synchronized (this) {
            closeQuietly();
        }
    }
}
