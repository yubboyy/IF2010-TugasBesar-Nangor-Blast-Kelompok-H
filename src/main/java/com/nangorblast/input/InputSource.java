package com.nangorblast.input;

import java.util.Optional;

/**
 * Where key presses come from: Lanterna for the CLI, libGDX for the GUI (B01).
 * The engine only knows this interface, so the GUI can be added without touching game logic.
 */
public interface InputSource {

    /** The next key press, or empty if none is waiting. Never blocks. */
    Optional<KeyInput> poll();
}
