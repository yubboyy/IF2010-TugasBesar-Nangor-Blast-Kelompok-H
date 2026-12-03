package com.nangorblast.input;

/**
 * One key press, independent of the GUI library. The menu reads these directly so it
 * can reject an invalid choice with a message (F09.1.2.6); gameplay turns them into {@link Command}s.
 *
 * @param character the typed character, only meaningful when {@code type} is CHARACTER
 */
public record KeyInput(Type type, char character) {

    public enum Type {
        CHARACTER,
        ARROW_UP,
        ARROW_DOWN,
        ARROW_LEFT,
        ARROW_RIGHT,
        ENTER,
        ESCAPE,
        /** Deletes the last typed character, in the cheat box (X-05). Nothing else uses it. */
        BACKSPACE,
        /**
         * The input stream ended, for example because the window was closed (CCR-B).
         * The engine should stop the game cleanly when it reads this.
         */
        CLOSED
    }

    public static KeyInput of(char character) {
        return new KeyInput(Type.CHARACTER, character);
    }

    public static KeyInput of(Type type) {
        return new KeyInput(type, '\0');
    }
}
