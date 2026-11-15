package com.nangorblast.core;

/**
 * Base for problems that stop the game from starting or continuing: a broken map file, a broken
 * config file, input that can't be accepted.
 *
 * <p>Checked on purpose, so the caller has to show the player a message (F00.3.7) instead of
 * crashing. Normal gameplay "no" answers (can't move there, bomb capacity full) are not
 * exceptions; those methods return {@code false}.
 */
public abstract class GameException extends Exception {

    private static final long serialVersionUID = 1L;

    protected GameException(String message) {
        super(message);
    }

    protected GameException(String message, Throwable cause) {
        super(message, cause);
    }
}
