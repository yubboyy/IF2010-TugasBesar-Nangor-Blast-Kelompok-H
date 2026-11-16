package com.nangorblast.rules;

import com.nangorblast.core.GameState;
import com.nangorblast.core.WorldView;

import java.util.Optional;

/**
 * Decides whether the game just ended (F09.4). The engine calls this after every logic cycle while
 * PLAYING and switches to the returned state.
 */
public interface WinLoseChecker {

    /** @return WIN or LOSE if the game is over now, otherwise empty */
    Optional<GameState> check(WorldView world);
}
