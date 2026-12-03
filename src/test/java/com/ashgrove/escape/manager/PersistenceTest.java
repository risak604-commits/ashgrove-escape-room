package com.ashgrove.escape.manager;

import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.controller.InvalidSaveException;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.model.GameSnapshot;
import com.ashgrove.escape.model.HighScore;
import com.ashgrove.escape.model.Settings;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PersistenceTest {
    @TempDir
    Path dir;

    @Test
    void saveAndRestoreRoundTrip() throws Exception {
        try (Database db = Database.open(dir.resolve("game.db"))) {
            SaveManager sm = new SaveManager(db);
            assertFalse(sm.hasSave());
            GameController c = GameController.newGame(Difficulty.HARD, 99);
            c.startTimer();
            c.tick(200);
            c.interact("coat", null);
            c.interact("note", null);
            c.submitAnswer("study_safe", "3816");
            c.requestHint("study_cipher");
            c.submitAnswer("study_cipher", "wrong");
            assertTrue(sm.save(c.snapshot()));
            assertTrue(sm.hasSave());

            SaveManager.LoadResult r = sm.load();
            assertFalse(r.isCorrupt());
            GameController restored = GameController.restore(r.snapshot().orElseThrow());
            assertEquals(Difficulty.HARD, restored.difficulty());
            assertEquals(c.state().timer().remainingMillis(), restored.state().timer().remainingMillis());
            assertEquals(c.state().inventory().slots(), restored.state().inventory().slots());
            assertEquals(c.state().journal().entries(), restored.state().journal().entries());
            assertTrue(restored.state().isSolved("study_safe"));
            assertEquals(1, restored.state().hintsUsed());
            assertEquals(1, restored.state().hintLevel("study_cipher"), "hint progress survives saving");
            assertEquals(1, restored.state().mistakes());
            assertTrue(restored.puzzle("study_safe").orElseThrow().isSolved());
        }
    }

    @Test
    void corruptRowsAreReportedNotThrown() throws Exception {
        try (Database db = Database.open(dir.resolve("game.db"))) {
            SaveManager sm = new SaveManager(db);
            sm.save(GameController.newGame(Difficulty.EASY, 5).snapshot());
            try (Statement st = db.connection().createStatement()) {
                st.executeUpdate("UPDATE save_game SET difficulty = 'IMPOSSIBLE'");
            }
            assertTrue(sm.load().isCorrupt());
            try (Statement st = db.connection().createStatement()) {
                st.executeUpdate("UPDATE save_game SET difficulty = 'EASY', solved = 'no_such_puzzle'");
            }
            GameSnapshot s = sm.load().snapshot().orElseThrow();
            assertThrows(InvalidSaveException.class, () -> GameController.restore(s));
            try (Statement st = db.connection().createStatement()) {
                st.executeUpdate("UPDATE save_game SET solved = '', remaining_ms = -5");
            }
            GameSnapshot s2 = sm.load().snapshot().orElseThrow();
            assertThrows(InvalidSaveException.class, () -> GameController.restore(s2));
            try (Statement st = db.connection().createStatement()) {
                st.executeUpdate("UPDATE save_game SET remaining_ms = 1000, inventory = 'a;b'");
            }
            GameSnapshot s3 = sm.load().snapshot().orElseThrow();
            assertThrows(InvalidSaveException.class, () -> GameController.restore(s3));
        }
    }

    @Test
    void skippingAheadInASaveIsRejected() throws Exception {
        GameController c = GameController.newGame(Difficulty.EASY, 5);
        GameSnapshot s = c.snapshot();
        GameSnapshot jumped = new GameSnapshot(s.difficulty(), 2, s.remainingMillis(), 0, 0, s.solvedPuzzles(),
                s.inventorySlots(), s.journal(), s.flags(), s.seed());
        assertThrows(InvalidSaveException.class, () -> GameController.restore(jumped));
    }

    @Test
    void corruptDatabaseFileIsQuarantinedAndRecreated() throws Exception {
        Path file = dir.resolve("game.db");
        Files.writeString(file, "this is definitely not an SQLite database ".repeat(200));
        try (Database db = Database.open(file)) {
            assertTrue(db.isAvailable());
            assertTrue(db.recoveredFromCorruption());
            assertTrue(new SaveManager(db).save(GameController.newGame(Difficulty.EASY, 1).snapshot()));
        }
        try (var files = Files.list(dir)) {
            assertTrue(files.anyMatch(p -> p.getFileName().toString().startsWith("game.db.corrupt-")));
        }
    }

    @Test
    void leaderboardOrdersAndFilters() {
        try (Database db = Database.open(dir.resolve("game.db"))) {
            ScoreManager sm = new ScoreManager(db);
            sm.add(new HighScore("Ada", 9000, 3, Difficulty.HARD, 100_000, LocalDate.now()));
            sm.add(new HighScore("Bram", 4000, 2, Difficulty.EASY, 50_000, LocalDate.now()));
            sm.add(new HighScore("  \u0007Cleo with a very long name indeed  ", 6000, 2, Difficulty.HARD, 1000, null));
            List<HighScore> all = sm.top(10, null);
            assertEquals(List.of("Ada", "Cleo with a very", "Bram"), all.stream().map(HighScore::name).toList());
            assertEquals(2, sm.top(10, Difficulty.HARD).size());
            assertEquals(2, sm.rankOf(6000));
            assertEquals("Apprentice", ScoreManager.sanitizeName("   "));
        }
    }

    @Test
    void settingsPersistAndBadValuesFallBack() throws Exception {
        try (Database db = Database.open(dir.resolve("game.db"))) {
            SettingsManager sm = new SettingsManager(db);
            Settings s = sm.load();
            s.setMusicVolume(0.2);
            s.setSfxVolume(0.9);
            s.setMuted(true);
            s.setTutorialSeen(true);
            assertTrue(sm.save(s));
            Settings back = sm.load();
            assertEquals(0.2, back.musicVolume(), 1e-9);
            assertTrue(back.muted());
            assertTrue(back.tutorialSeen());
            try (Statement st = db.connection().createStatement()) {
                st.executeUpdate("UPDATE settings SET value = 'loud' WHERE key = 'musicVolume'");
            }
            assertEquals(new Settings().musicVolume(), sm.load().musicVolume(), 1e-9);
        }
    }

    @Test
    void asyncOperationsComplete() throws Exception {
        try (Database db = Database.open(dir.resolve("game.db"))) {
            SaveManager sm = new SaveManager(db);
            assertTrue(sm.saveAsync(GameController.newGame(Difficulty.EASY, 3).snapshot()).get());
            assertTrue(sm.hasSaveAsync().get());
            sm.deleteAsync().get();
            assertFalse(sm.hasSave());
        }
    }
}
