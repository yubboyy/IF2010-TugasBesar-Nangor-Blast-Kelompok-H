package com.nangorblast.input;

import java.util.Objects;

/**
 * A {@link Command} together with the player who gave it (B04 Local Multiplayer). Player 0 is Deeper,
 * the only player in a one-player game; player 1 is the second player of a co-op game.
 *
 * @param player  0 for the first player, 1 for the second
 * @param command what that player wants to do
 */
public record PlayerCommand(int player, Command command) {

    public static final int FIRST = 0;
    public static final int SECOND = 1;

    public PlayerCommand {
        if (player < FIRST || player > SECOND) {
            throw new IllegalArgumentException("player must be 0 or 1, was " + player);
        }
        Objects.requireNonNull(command, "command");
    }

    /** A command of the first player, the only one in a one-player game. */
    public static PlayerCommand first(Command command) {
        return new PlayerCommand(FIRST, command);
    }
}
