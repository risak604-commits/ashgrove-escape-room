package com.ashgrove.escape.view;

import com.ashgrove.escape.controller.GameController;
import com.ashgrove.escape.manager.AudioManager;
import com.ashgrove.escape.manager.SceneManager;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.model.HighScore;
import com.ashgrove.escape.model.Settings;

import java.util.List;
import java.util.function.Consumer;

/** Screen-flow operations the views may request. Implemented by the application. */
public interface Navigator {
    SceneManager scenes();
    AudioManager audio();
    Settings settings();
    void persistSettings();

    void mainMenu();
    void chooseDifficulty();
    void startGame(Difficulty difficulty);
    void continueGame();

    void showTutorial(Runnable onDone);
    void showSettings();
    void showLeaderboard();
    void showCredits();
    void quit();

    /** Called when the player leaves a room that is not the last one. */
    void roomCompleted(GameController controller);
    void gameWon(GameController controller);
    void gameLost(GameController controller);

    void saveGame(GameController controller, Consumer<Boolean> done);
    void toggleFullscreen();

    /** Records a score off the UI thread; the callback receives the rank achieved (1-based). */
    void recordScore(HighScore score, Consumer<Integer> rank);

    /** Loads the leaderboard off the UI thread. {@code filter} may be null for all. */
    void loadLeaderboard(Difficulty filter, Consumer<List<HighScore>> result);
}
