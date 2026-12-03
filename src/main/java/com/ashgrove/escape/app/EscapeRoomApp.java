package com.ashgrove.escape.app;

import com.ashgrove.escape.audio.MusicTrack;
import com.ashgrove.escape.content.RoomDefinition;
import com.ashgrove.escape.content.Story;
import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.controller.InvalidSaveException;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.manager.Database;
import com.ashgrove.escape.manager.SaveManager;
import com.ashgrove.escape.manager.SceneManager;
import com.ashgrove.escape.manager.ScoreManager;
import com.ashgrove.escape.manager.SettingsManager;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.model.HighScore;
import com.ashgrove.escape.model.Settings;
import com.ashgrove.escape.view.Navigator;
import com.ashgrove.escape.view.art.Art;
import com.ashgrove.escape.view.screen.CreditsScreen;
import com.ashgrove.escape.view.screen.DifficultyScreen;
import com.ashgrove.escape.view.screen.GameScreen;
import com.ashgrove.escape.view.screen.LeaderboardScreen;
import com.ashgrove.escape.view.screen.MainMenuScreen;
import com.ashgrove.escape.view.screen.NoteOverlay;
import com.ashgrove.escape.view.screen.ResultScreen;
import com.ashgrove.escape.view.screen.SettingsOverlay;
import com.ashgrove.escape.view.screen.StoryScreen;
import com.ashgrove.escape.view.screen.TutorialOverlay;
import com.ashgrove.escape.view.ui.Theme;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.security.SecureRandom;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Wires managers and screens together and implements the screen flow. */
public final class EscapeRoomApp extends Application implements Navigator {
    private static final Logger LOG = Logger.getLogger(EscapeRoomApp.class.getName());

    private Database db;
    private SaveManager saves;
    private ScoreManager scores;
    private SettingsManager settingsManager;
    private Settings settings;
    private AudioManager audio;
    private SceneManager scenes;
    private GameController currentGame;

    @Override
    public void start(Stage stage) {
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> LOG.log(Level.SEVERE, "Uncaught on " + t.getName(), e));
        try {
            db = Database.open(Database.defaultPath());
        } catch (RuntimeException | LinkageError e) {
            LOG.log(Level.SEVERE, "Falling back to in-memory storage", e);
            db = Database.inMemory();
        }
        saves = new SaveManager(db);
        scores = new ScoreManager(db);
        settingsManager = new SettingsManager(db);
        settings = settingsManager.load();

        audio = new AudioManager();
        audio.setMusicVolume(settings.musicVolume());
        audio.setSfxVolume(settings.sfxVolume());
        audio.setMuted(settings.muted());

        scenes = new SceneManager(stage);
        scenes.setGlobalKeys(e -> {
            if (e.getCode() == KeyCode.F11) {
                toggleFullscreen();
                return true;
            }
            if (e.getCode() == KeyCode.M && !e.isShortcutDown()) {
                settings.setMuted(!settings.muted());
                audio.setMuted(settings.muted());
                persistSettings();
                return true;
            }
            return false;
        });
        stage.setTitle("Digital Escape Room - " + Story.TITLE);
        stage.getIcons().add(icon());
        stage.iconifiedProperty().addListener((o, was, is) -> {
            if (is && scenes.current() instanceof GameScreen gs) gs.pauseForBackground();
        });
        stage.setOnCloseRequest(e -> autosaveOnExit());
        stage.setWidth(1280);
        stage.setHeight(760);
        stage.show();
        if (settings.fullscreen()) scenes.setFullscreen(true);
        mainMenu();
        if (db.recoveredFromCorruption()) {
            info("Notice", "Records Restored",
                    "The save database was damaged, so it was set aside and a fresh one was created. "
                            + "Your previous progress could not be recovered.");
        }
        if (!db.isAvailable()) {
            info("Notice", "Saving Unavailable",
                    "The game could not create its save file. You can still play, but progress and scores won't be kept.");
        }
    }

    private javafx.scene.image.Image icon() {
        Canvas c = new Canvas(64, 64);
        GraphicsContext g = c.getGraphicsContext2D();
        g.setFill(Color.web("#24150c"));
        g.fillRoundRect(0, 0, 64, 64, 14, 14);
        g.setStroke(Theme.brassGradient());
        g.setLineWidth(6);
        g.strokeOval(10, 8, 32, 32);
        g.setLineWidth(8);
        g.strokeLine(37, 36, 54, 54);
        Art.glow(g, 26, 24, 14, Theme.CANDLE, 0.6);
        SnapshotParameters sp = new SnapshotParameters();
        sp.setFill(Color.TRANSPARENT);
        return c.snapshot(sp, null);
    }

    private void autosaveOnExit() {
        GameController g = currentGame;
        if (g != null && !g.state().isOver()) {
            try {
                saves.saveAsync(g.snapshot()).get(2, TimeUnit.SECONDS);
            } catch (Exception ex) {
                LOG.log(Level.WARNING, "Autosave on exit failed", ex);
            }
        }
    }

    @Override
    public void stop() {
        if (audio != null) audio.close();
        if (db != null) db.close();
    }

    private void info(String kicker, String title, String body) {
        NoteOverlay[] ref = new NoteOverlay[1];
        ref[0] = new NoteOverlay(kicker, title, body, "", false, Theme.WIDTH / 2, Theme.HEIGHT / 2,
                () -> scenes.pop(ref[0]));
        scenes.push(ref[0]);
    }

    // ------------------------------------------------------------------ Navigator

    @Override public SceneManager scenes() { return scenes; }
    @Override public AudioManager audio() { return audio; }
    @Override public Settings settings() { return settings; }

    @Override
    public void persistSettings() {
        settingsManager.saveAsync(settings);
    }

    @Override
    public void mainMenu() {
        currentGame = null;
        saves.hasSaveAsync()
                .exceptionally(ex -> false)
                .thenAccept(has -> Platform.runLater(() -> scenes.show(new MainMenuScreen(this, has))));
    }

    @Override
    public void chooseDifficulty() {
        scenes.show(new DifficultyScreen(this));
    }

    @Override
    public void startGame(Difficulty difficulty) {
        GameController c = GameController.newGame(difficulty, new SecureRandom().nextLong());
        currentGame = c;
        saves.deleteAsync();
        audio.playMusic(MusicTrack.MENU);
        scenes.show(new StoryScreen("Prologue", Story.TITLE, Story.INTRO, true, audio,
                () -> enterRoom(c, !settings.tutorialSeen())));
    }

    private void enterRoom(GameController c, boolean tutorialFirst) {
        RoomDefinition room = c.currentRoom();
        audio.playMusic(MusicTrack.byId(room.musicId()));
        scenes.show(new StoryScreen(room.chapter(), room.title(), room.arrivalText(), false, audio, () -> {
            scenes.show(new GameScreen(this, c, tutorialFirst));
            saveGame(c, ok -> { });
        }));
    }

    @Override
    public void continueGame() {
        saves.loadAsync().exceptionally(ex -> SaveManager.LoadResult.corrupt("The save could not be read."))
                .thenAccept(result -> Platform.runLater(() -> {
                    if (result.isCorrupt() || result.snapshot().isEmpty()) {
                        saves.deleteAsync();
                        info("Notice", "Save Damaged", (result.error() == null ? "No saved game was found." : result.error())
                                + " It has been discarded. Please start a new case.");
                        return;
                    }
                    try {
                        GameController c = GameController.restore(result.snapshot().get());
                        currentGame = c;
                        scenes.show(new GameScreen(this, c, false));
                    } catch (InvalidSaveException | RuntimeException ex) {
                        LOG.log(Level.WARNING, "Rejected save", ex);
                        saves.deleteAsync();
                        info("Notice", "Save Damaged",
                                "The saved game is inconsistent (" + ex.getMessage() + ") and has been discarded.");
                    }
                }));
    }

    @Override
    public void showTutorial(Runnable onDone) {
        TutorialOverlay[] ref = new TutorialOverlay[1];
        ref[0] = new TutorialOverlay(audio, () -> {
            scenes.pop(ref[0]);
            if (!settings.tutorialSeen()) {
                settings.setTutorialSeen(true);
                persistSettings();
            }
            if (onDone != null) onDone.run();
        });
        scenes.push(ref[0]);
    }

    @Override
    public void showSettings() {
        SettingsOverlay[] ref = new SettingsOverlay[1];
        ref[0] = new SettingsOverlay(this, () -> scenes.pop(ref[0]));
        scenes.push(ref[0]);
    }

    @Override
    public void showLeaderboard() {
        scenes.show(new LeaderboardScreen(this));
    }

    @Override
    public void showCredits() {
        scenes.show(new CreditsScreen(this));
    }

    @Override
    public void quit() {
        autosaveOnExit();
        Platform.exit();
    }

    @Override
    public void roomCompleted(GameController c) {
        if (c.enterNextRoom()) {
            enterRoom(c, false);
        } else {
            LOG.warning("roomCompleted called but the next room could not be entered");
            mainMenu();
        }
    }

    @Override
    public void gameWon(GameController c) {
        currentGame = null;
        saves.deleteAsync();
        audio.playMusic(MusicTrack.ENDING);
        scenes.show(new StoryScreen("Epilogue", "The Sarcophagus", Story.ENDING, false, audio,
                () -> scenes.show(new ResultScreen(this, c, true))));
    }

    @Override
    public void gameLost(GameController c) {
        currentGame = null;
        saves.deleteAsync();
        scenes.show(new ResultScreen(this, c, false));
    }

    @Override
    public void saveGame(GameController c, Consumer<Boolean> done) {
        if (c == null || c.state().isOver()) {
            done.accept(false);
            return;
        }
        saves.saveAsync(c.snapshot())
                .exceptionally(ex -> false)
                .thenAccept(ok -> Platform.runLater(() -> done.accept(ok)));
    }

    @Override
    public void toggleFullscreen() {
        boolean on = !scenes.isFullscreen();
        scenes.setFullscreen(on);
        settings.setFullscreen(on);
        persistSettings();
    }

    @Override
    public void recordScore(HighScore score, Consumer<Integer> rank) {
        db.async(() -> scores.add(score) ? scores.rankOf(score.score()) : -1)
                .exceptionally(ex -> -1)
                .thenAccept(r -> Platform.runLater(() -> rank.accept(r)));
    }

    @Override
    public void loadLeaderboard(Difficulty filter, Consumer<List<HighScore>> result) {
        scores.topAsync(10, filter)
                .exceptionally(ex -> List.of())
                .thenAccept(list -> Platform.runLater(() -> result.accept(list)));
    }
}
