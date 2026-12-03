package com.nangorblast.engine;

import com.nangorblast.core.BombType;

import java.util.Objects;

/**
 * Numbers shown next to the map (F09.3.5, F02.3.3).
 *
 * @param selectedBomb the bomb type that the next placement will use
 * @param level the level being played, for example "Hard" (X-05); empty when unknown
 * @param bossHealth Mantis' health left, 0 once beaten
 * @param bossMaxHealth Mantis' health at the start of this level; 0 when the HUD should not show it
 */
public record Hud(
        int lives,
        int score,
        int secondsLeft,
        BombType selectedBomb,
        int bombCapacity,
        int blastRange,
        boolean remoteUnlocked,
        String level,
        int bossHealth,
        int bossMaxHealth) {

    public Hud {
        Objects.requireNonNull(selectedBomb, "selectedBomb");
        Objects.requireNonNull(level, "level");
    }

    /** A HUD without the level and Mantis' health, as before X-05. */
    public Hud(int lives, int score, int secondsLeft, BombType selectedBomb, int bombCapacity, int blastRange,
            boolean remoteUnlocked) {
        this(lives, score, secondsLeft, selectedBomb, bombCapacity, blastRange, remoteUnlocked, "", 0, 0);
    }
}
