package com.nangorblast.view.cli;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.Screen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;

/**
 * The one Lanterna screen of the CLI, shared by {@link CliGameView} (drawing) and
 * {@link LanternaInputSource} (keys). Close it on exit so the terminal is usable again.
 *
 * <p>Concurrency: Lanterna's Screen is not thread-safe, and the render thread draws while the input
 * thread reads keys. Every method therefore runs under this object's monitor. Each call holds it
 * only for one frame or one key, and never waits for another lock while holding it; the engine
 * builds the snapshot under the world lock and releases it before drawing, so the two locks are
 * never held in opposite orders and cannot deadlock.
 */
public final class TerminalSession implements AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(TerminalSession.class);
    private static final String WINDOW_TITLE = "Nangor Blast";

    private final Screen screen;
    private final LanternaPalette palette = new LanternaPalette();
    private boolean closed; // guarded by this

    /** Starts drawing on {@code screen}; tests pass a screen on Lanterna's virtual terminal. */
    public TerminalSession(Screen screen) throws IOException {
        this.screen = Objects.requireNonNull(screen, "screen");
        screen.startScreen();
        screen.setCursorPosition(null); // no blinking cursor over the map
    }

    /**
     * Opens the terminal the game was started in. Lanterna 3.1 cannot drive the Windows console
     * directly (PowerShell, cmd), so there it opens its own terminal window instead; the game looks
     * and plays the same (D-01, S-02).
     */
    public static TerminalSession open() throws IOException {
        DefaultTerminalFactory factory = new DefaultTerminalFactory()
                .setInitialTerminalSize(new TerminalSize(Layout.WIDTH, Layout.HEIGHT))
                .setTerminalEmulatorTitle(WINDOW_TITLE);
        Screen screen;
        try {
            screen = factory.createScreen();
        } catch (IOException noTextTerminal) {
            log.warn("No usable text terminal ({}); opening Lanterna's terminal window", noTextTerminal.getMessage());
            screen = factory.setPreferTerminalEmulator(true).createScreen();
        }
        log.info("Terminal session opened ({})", screen.getTerminalSize());
        return new TerminalSession(screen);
    }

    /** The terminal size in columns and rows, after any pending window resize. */
    public synchronized TerminalSize size() {
        if (!closed) {
            screen.doResizeIfNecessary();
        }
        return screen.getTerminalSize();
    }

    /**
     * Shows a frame, centred when the terminal is bigger than the canvas. Lanterna's refresh only
     * sends the cells that changed since the last frame, so nothing flickers.
     */
    synchronized void draw(TextCanvas canvas) {
        if (closed) {
            return;
        }
        if (screen.doResizeIfNecessary() != null) {
            screen.clear(); // the old frame may sit at a different place after a resize
        }
        TerminalSize size = screen.getTerminalSize();
        int left = Math.max(0, (size.getColumns() - canvas.width()) / 2);
        int top = Math.max(0, (size.getRows() - canvas.height()) / 2);
        for (int row = 0; row < canvas.height(); row++) {
            for (int column = 0; column < canvas.width(); column++) {
                screen.setCharacter(left + column, top + row,
                        palette.toCharacter(canvas.symbolAt(column, row), canvas.styleAt(column, row)));
            }
        }
        try {
            screen.refresh();
        } catch (IOException writeFailed) {
            throw new UncheckedIOException("Could not draw to the terminal", writeFailed);
        }
    }

    /** The next key press, or empty right away when there is none. Never blocks. */
    synchronized Optional<KeyStroke> pollKey() throws IOException {
        if (closed) {
            return Optional.empty();
        }
        return Optional.ofNullable(screen.pollInput());
    }

    /** Gives the terminal back to the shell (Lanterna leaves raw mode). Safe to call twice. */
    @Override
    public synchronized void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            screen.stopScreen();
            log.info("Terminal session closed");
        } catch (IOException restoreFailed) {
            log.warn("Could not restore the terminal cleanly", restoreFailed);
        }
    }
}
