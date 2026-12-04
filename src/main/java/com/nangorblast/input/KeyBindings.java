package com.nangorblast.input;

import java.util.Optional;

/**
 * Turns a key into a game {@link Command} (controls in README and how-to-play.txt).
 *
 * <pre>
 *   One player:   W A S D / arrows  move     B  place bomb      P  pause
 *                 N  Normal Bomb   E  Pumped Bomb   R  Remote Bomb   Q  detonate Remote Bombs
 *
 *   Two players (B04 Local Multiplayer), each with their own keys so both can play at once:
 *     Player 1:   W A S D  move    B  bomb    N / E / R  bomb type    Q  detonate
 *     Player 2:   arrows   move    L  bomb    J / K / I  bomb type    O  detonate
 *     Both:       P  pause
 * </pre>
 * Letters are case-insensitive. Keys without a meaning return empty; the caller ignores them.
 * M is not used: the window keeps it for sound on and off.
 */
public final class KeyBindings {

    private KeyBindings() {
    }

    /** The one-player keys: everything belongs to Deeper. */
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

    /**
     * The key as a command of one player. With one player this is {@link #toCommand} for player 0; with two
     * players the arrows and J K I L O belong to player 2, everything else to player 1.
     */
    public static Optional<PlayerCommand> toPlayerCommand(KeyInput key, int playerCount) {
        if (playerCount < 2) {
            return toCommand(key).map(PlayerCommand::first);
        }
        return switch (key.type()) {
            case ARROW_UP, ARROW_DOWN, ARROW_LEFT, ARROW_RIGHT ->
                    toCommand(key).map(command -> new PlayerCommand(PlayerCommand.SECOND, command));
            case CHARACTER -> secondPlayerCharacter(key.character())
                    .map(command -> new PlayerCommand(PlayerCommand.SECOND, command))
                    .or(() -> fromCharacter(key.character()).map(PlayerCommand::first));
            case ENTER, ESCAPE, BACKSPACE, CLOSED -> Optional.empty();
        };
    }

    /** True for the keys of player 2 in a two-player game (the arrows and J K I L O). */
    public static boolean isSecondPlayerKey(KeyInput key) {
        return switch (key.type()) {
            case ARROW_UP, ARROW_DOWN, ARROW_LEFT, ARROW_RIGHT -> true;
            case CHARACTER -> secondPlayerCharacter(key.character()).isPresent();
            case ENTER, ESCAPE, BACKSPACE, CLOSED -> false;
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

    private static Optional<Command> secondPlayerCharacter(char c) {
        return switch (Character.toLowerCase(c)) {
            case 'l' -> Optional.of(Command.PLACE_BOMB);
            case 'j' -> Optional.of(Command.SELECT_NORMAL_BOMB);
            case 'k' -> Optional.of(Command.SELECT_PUMPED_BOMB);
            case 'i' -> Optional.of(Command.SELECT_REMOTE_BOMB);
            case 'o' -> Optional.of(Command.DETONATE);
            default -> Optional.empty();
        };
    }
}
