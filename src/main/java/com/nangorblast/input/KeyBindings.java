package com.nangorblast.input;

import java.util.Optional;

/**
 * Turns a key into a game {@link Command} (controls in README and how-to-play.txt).
 *
 * <pre>
 *   W A S D / arrows  move           B  place bomb       P  pause
 *   N  Normal Bomb     E  Pumped Bomb  R  Remote Bomb     Q  detonate Remote Bombs
 * </pre>
 * Letters are case-insensitive. Keys without a meaning return empty; the caller ignores them.
 */
public final class KeyBindings {

    private KeyBindings() {
    }

    public static Optional<Command> toCommand(KeyInput key) {
        return switch (key.type()) {
            case ARROW_UP -> Optional.of(Command.MOVE_UP);
            case ARROW_DOWN -> Optional.of(Command.MOVE_DOWN);
            case ARROW_LEFT -> Optional.of(Command.MOVE_LEFT);
            case ARROW_RIGHT -> Optional.of(Command.MOVE_RIGHT);
            case CHARACTER -> fromCharacter(key.character());
            case ENTER, ESCAPE, BACKSPACE, CLOSED -> Optional.empty();
        };
    }

    private static Optional<Command> fromCharacter(char c) {
        return switch (Character.toLowerCase(c)) {
            case 'w' -> Optional.of(Command.MOVE_UP);
            case 's' -> Optional.of(Command.MOVE_DOWN);
            case 'a' -> Optional.of(Command.MOVE_LEFT);
            case 'd' -> Optional.of(Command.MOVE_RIGHT);
            case 'b' -> Optional.of(Command.PLACE_BOMB);
            case 'n' -> Optional.of(Command.SELECT_NORMAL_BOMB);
            case 'e' -> Optional.of(Command.SELECT_PUMPED_BOMB);
            case 'r' -> Optional.of(Command.SELECT_REMOTE_BOMB);
            case 'q' -> Optional.of(Command.DETONATE);
            case 'p' -> Optional.of(Command.PAUSE);
            default -> Optional.empty();
        };
    }
}
