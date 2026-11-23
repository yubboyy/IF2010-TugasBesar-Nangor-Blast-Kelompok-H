package com.nangorblast.view.cli;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.googlecode.lanterna.TerminalSize;
import com.nangorblast.core.GameState;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.map.maker.MapMakerView;
import com.nangorblast.view.GameView;

/**
 * The terminal implementation of {@link GameView} (C-03). Each call builds one whole 80 x 24 frame
 * from what it is given and shows it with a single refresh.
 *
 * <p>MVC: this is the View. It only reads the immutable {@link GameSnapshot} it is handed and never
 * calls the model, so the GUI (B01) can be another GameView over the same game. It also hosts the
 * Map Maker (B03) through {@link MapMakerView}.
 */
public final class CliGameView implements GameView, MapMakerView {

    public static final String DEFAULT_LEVEL_NAME = "White Glacier";

    private final TerminalSession terminal;
    private final String levelName;
    // Set by the render thread and read when the pause menu is shown. Snapshots are immutable, so a
    // volatile reference is enough to hand the latest one between threads.
    private volatile GameSnapshot lastFrame;

    public CliGameView(TerminalSession terminal) {
        this(terminal, DEFAULT_LEVEL_NAME);
    }

    public CliGameView(TerminalSession terminal, String levelName) {
        this.terminal = Objects.requireNonNull(terminal, "terminal");
        this.levelName = Objects.requireNonNull(levelName, "levelName");
    }

    @Override
    public void showMenu(List<String> options, Optional<String> errorMessage) {
        show(new MenuScreen(options, errorMessage));
    }

    @Override
    public void showHowToPlay(List<String> lines) {
        show(new HowToPlayScreen(lines));
    }

    @Override
    public void render(GameSnapshot snapshot) {
        lastFrame = snapshot;
        show(new GameScreen(snapshot, levelName));
    }

    @Override
    public void showPause(List<String> options) {
        Optional<CliScreen> frozenGame = Optional.ofNullable(lastFrame).map(frame -> new GameScreen(frame, levelName));
        show(new PauseScreen(options, frozenGame));
    }

    @Override
    public void showGameOver(GameState result, int finalScore) {
        show(new GameOverScreen(result, finalScore));
    }

    @Override
    public void showMapMaker(MapMakerFrame frame) {
        show(new MapMakerScreen(frame));
    }

    /** Gives the terminal back to the shell (leaves Lanterna's raw mode). Safe to call more than once. */
    @Override
    public void close() {
        terminal.close();
    }

    private void show(CliScreen screen) {
        TerminalSize size = terminal.size();
        if (size.getColumns() < Layout.WIDTH || size.getRows() < Layout.HEIGHT) {
            TextCanvas small = new TextCanvas(Math.max(1, size.getColumns()), Math.max(1, size.getRows()));
            new TooSmallScreen().paint(small);
            terminal.draw(small);
            return;
        }
        TextCanvas canvas = new TextCanvas(Layout.WIDTH, Layout.HEIGHT);
        screen.paint(canvas);
        terminal.draw(canvas);
    }
}
