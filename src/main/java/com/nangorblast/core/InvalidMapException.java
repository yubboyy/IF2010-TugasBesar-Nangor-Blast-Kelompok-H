package com.nangorblast.core;

/**
 * The map file can't be read or fails validation (F00.3). The message says what is wrong,
 * e.g. "Map has 4 'E' spawns, expected 5 (F00.3.2)". Thrown by the map package (Nagita).
 */
public class InvalidMapException extends GameException {

    private static final long serialVersionUID = 1L;

    public InvalidMapException(String message) {
        super(message);
    }

    public InvalidMapException(String message, Throwable cause) {
        super(message, cause);
    }
}
