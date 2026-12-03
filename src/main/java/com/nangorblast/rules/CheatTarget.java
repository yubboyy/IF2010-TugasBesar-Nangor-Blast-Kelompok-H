package com.nangorblast.rules;

import com.nangorblast.core.WorldMutator;
import com.nangorblast.player.Player;

/**
 * What a {@link Cheat} may change in a running game. The engine's game session implements it, so this
 * package never depends on the engine (no package cycle) and the cheats are tested against a small fake.
 *
 * <p>Called under the world lock, like every other change to the game.
 */
public interface CheatTarget {

    WorldMutator world();

    Player player();

    /** Adds time to the clock, never past the full game length (F09.3). */
    void addSeconds(int seconds);
}
