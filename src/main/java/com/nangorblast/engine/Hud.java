package com.nangorblast.engine;

import com.nangorblast.core.BombType;

import java.util.Objects;

/**
 * Numbers shown next to the map (F09.3.5, F02.3.3).
 *
 * @param selectedBomb the bomb type that the next placement will use
 */
public record Hud(
        int lives,
        int score,
        int secondsLeft,
        BombType selectedBomb,
        int bombCapacity,
        int blastRange,
        boolean remoteUnlocked) {

    public Hud {
        Objects.requireNonNull(selectedBomb, "selectedBomb");
    }
}
