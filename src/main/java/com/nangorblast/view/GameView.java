package com.nangorblast.view;

import com.nangorblast.core.GameState;
import com.nangorblast.engine.GameSnapshot;

import java.util.List;
import java.util.Optional;

/**
 * Everything the game shows to the player. The 3D window (view.gui, B01) implements it, and the
 * engine depends only on this interface (MVC, DIP), so the view can change without touching the game.
 *
 * <p>Implementations only draw. They never change the model.
 */
public interface GameView {

    /** Main menu (F09.1). {@code errorMessage} is shown after an invalid choice. */
    void showMenu(List<String> options, Optional<String> errorMessage);

    /**
     * The level menu after Start Game (X-05): like the main menu, with more room between the buttons.
     * A view without its own level menu shows the main menu layout.
     */
    default void showLevelMenu(List<String> levels, Optional<String> errorMessage) {
        showMenu(levels, errorMessage);
    }

    /** Goal of the game and the controls (F09.1.1). */
    void showHowToPlay(List<String> lines);

    /** One frame of the map and HUD while PLAYING (F09.3.5). */
    void render(GameSnapshot snapshot);

    /** Pause options: resume, restart, back to menu (F09.5). */
    void showPause(List<String> options);

    /** WIN or LOSE with the final score (F09.4, F08.1.6). */
    void showGameOver(GameState result, int finalScore);

    /**
     * WIN or LOSE with the final score, marked when a cheat was used in this game (X-05). A view without
     * the mark shows the plain end screen.
     */
    default void showGameOver(GameState result, int finalScore, boolean cheated) {
        showGameOver(result, finalScore);
    }

    /** Closes the window. Called once on exit. */
    void close();
}
