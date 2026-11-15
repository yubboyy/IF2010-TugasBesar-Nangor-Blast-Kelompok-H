package com.nangorblast.view.cli;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.nangorblast.input.InputSource;
import com.nangorblast.input.KeyInput;

/**
 * Reads keys from the CLI terminal and turns them into library-free {@link KeyInput}s, so the
 * input code never sees Lanterna (the GUI will have its own InputSource). Keys arrive one at a time
 * without Enter, because Lanterna puts the terminal in raw mode.
 */
public final class LanternaInputSource implements InputSource {

    private static final Logger log = LoggerFactory.getLogger(LanternaInputSource.class);
    private static final KeyInput CLOSED = KeyInput.of(KeyInput.Type.CLOSED);

    private final TerminalSession terminal;
    // Only the input thread polls, but volatile keeps the "closed" answer visible if that changes.
    private volatile boolean closed;

    public LanternaInputSource(TerminalSession terminal) {
        this.terminal = Objects.requireNonNull(terminal, "terminal");
    }

    /**
     * The next key the game understands, or empty when none is waiting. Keys the game has no use for
     * (F-keys, Ctrl/Alt combinations) are skipped, so they never reach the menu as invalid choices.
     * Once the terminal is closed or unreadable, every call returns {@link KeyInput.Type#CLOSED}.
     */
    @Override
    public Optional<KeyInput> poll() {
        if (closed) {
            return Optional.of(CLOSED);
        }
        try {
            Optional<KeyStroke> stroke = terminal.pollKey();
            while (stroke.isPresent()) {
                if (stroke.get().getKeyType() == KeyType.EOF) {
                    return markClosed("the terminal window was closed");
                }
                Optional<KeyInput> key = toKeyInput(stroke.get());
                if (key.isPresent()) {
                    return key;
                }
                stroke = terminal.pollKey();
            }
            return Optional.empty();
        } catch (IOException readFailed) {
            log.error("Could not read from the terminal; treating it as closed", readFailed);
            return markClosed("reading failed");
        }
    }

    static Optional<KeyInput> toKeyInput(KeyStroke stroke) {
        if (stroke.isCtrlDown() || stroke.isAltDown()) {
            return Optional.empty(); // Ctrl+W must not walk the player up
        }
        return switch (stroke.getKeyType()) {
            case Character -> Optional.of(KeyInput.of(stroke.getCharacter()));
            case ArrowUp -> Optional.of(KeyInput.of(KeyInput.Type.ARROW_UP));
            case ArrowDown -> Optional.of(KeyInput.of(KeyInput.Type.ARROW_DOWN));
            case ArrowLeft -> Optional.of(KeyInput.of(KeyInput.Type.ARROW_LEFT));
            case ArrowRight -> Optional.of(KeyInput.of(KeyInput.Type.ARROW_RIGHT));
            case Enter -> Optional.of(KeyInput.of(KeyInput.Type.ENTER));
            case Escape -> Optional.of(KeyInput.of(KeyInput.Type.ESCAPE));
            default -> Optional.empty();
        };
    }

    private Optional<KeyInput> markClosed(String reason) {
        closed = true;
        log.info("Input closed: {}", reason);
        return Optional.of(CLOSED);
    }
}
