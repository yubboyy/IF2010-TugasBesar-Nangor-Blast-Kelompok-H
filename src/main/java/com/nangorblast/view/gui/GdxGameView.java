package com.nangorblast.view.gui;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import com.nangorblast.core.GameState;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.map.maker.MapMakerView;
import com.nangorblast.view.GameView;

/**
 * The GUI implementation of {@link GameView} and {@link MapMakerView} (G-01, MVC): the engine and
 * the Map Maker only know those interfaces.
 *
 * <p>Concurrency: nothing is drawn here. Every method puts an immutable {@link GuiScreen} into an
 * {@link AtomicReference}, and the LibGDX thread draws whatever is in it at the next frame, so game
 * threads never wait for the graphics and no lock is shared with them.
 */
final class GdxGameView implements GameView, MapMakerView {

    private final AtomicReference<GuiScreen> screen;
    private final String levelName;
    private final Runnable closeAction;
    private volatile GuiScreen.Game lastFrame; // written by nb-render, read by the menu thread for Pause

    GdxGameView(AtomicReference<GuiScreen> screen, String levelName, Runnable closeAction) {
        this.screen = Objects.requireNonNull(screen, "screen");
        this.levelName = Objects.requireNonNull(levelName, "levelName");
        this.closeAction = Objects.requireNonNull(closeAction, "closeAction");
    }

    @Override
    public void showMenu(List<String> options, Optional<String> errorMessage) {
        screen.set(new GuiScreen.Menu(options, errorMessage));
    }

    @Override
    public void showLevelMenu(List<String> levels, Optional<String> errorMessage) {
        screen.set(new GuiScreen.Menu(levels, errorMessage, true));
    }

    @Override
    public void showHowToPlay(List<String> lines) {
        screen.set(new GuiScreen.HowToPlay(lines));
    }

    @Override
    public void render(GameSnapshot snapshot) {
        GuiScreen.Game frame = new GuiScreen.Game(snapshot, levelName);
        lastFrame = frame;
        screen.set(frame);
    }

    @Override
    public void showPause(List<String> options) {
        screen.set(new GuiScreen.Pause(options, Optional.ofNullable(lastFrame)));
    }

    @Override
    public void showGameOver(GameState result, int finalScore) {
        showGameOver(result, finalScore, false);
    }

    @Override
    public void showGameOver(GameState result, int finalScore, boolean cheated) {
        screen.set(new GuiScreen.GameOver(result, finalScore, cheated));
    }

    @Override
    public void showMapMaker(MapMakerFrame frame) {
        screen.set(new GuiScreen.Maker(frame));
    }

    @Override
    public void close() {
        closeAction.run();
    }
}
