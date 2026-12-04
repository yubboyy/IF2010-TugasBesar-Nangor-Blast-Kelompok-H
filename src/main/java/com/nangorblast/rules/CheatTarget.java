package com.nangorblast.rules;

import com.nangorblast.core.WorldMutator;
import com.nangorblast.player.Player;

import java.util.List;

/**
 * What a {@link Cheat} may change in a running game. The engine's game session implements it, so this
 * package never depends on the engine (no package cycle) and the cheats are tested against a small fake.
 *
 * <p>Called under the world lock, like every other change to the game.
 */
public interface CheatTarget {

    WorldMutator world();

    Player player();

    /**
     * The players a cheat helps: in co-op (B04) both, but never one already out of lives, so a cheat
     * cannot bring a player back into the game. A one-player target only has {@link #player()}.
     */
    default List<Player> playersInGame() {
        return player().isOutOfLives() ? List.of() : List.of(player());
    }

    /** Adds time to the clock, never past the full game length (F09.3). */
    void addSeconds(int seconds);
}
