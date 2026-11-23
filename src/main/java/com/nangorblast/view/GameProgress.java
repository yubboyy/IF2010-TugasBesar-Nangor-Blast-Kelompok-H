package com.nangorblast.view;

import java.util.Optional;

import com.nangorblast.core.EntityKind;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Sprite;

/**
 * What the player still has to do, read from the sprites of one snapshot, so the HUD and the map
 * agree and the engine does not need extra HUD fields for it. Shared by the CLI and the GUI.
 *
 * @param enemiesLeft Normal Enemies still on the map, Hatchlings included (they are Normal Enemies)
 * @param bossAlive whether the boss is still on the map
 * @param bossVulnerable whether the boss is in its vulnerable window (sprite variant VULNERABLE)
 * @param playerInDanger whether the player stands on a tile Mantis is about to hit
 * @param secondsLeft game time left
 */
public record GameProgress(int enemiesLeft, boolean bossAlive, boolean bossVulnerable, boolean playerInDanger,
        int secondsLeft) {

    /** Under one minute the HUD turns the timer red and the hint line warns, before LOSE (F09.4). */
    public static final int LOW_TIME_SECONDS = 60;

    public static GameProgress of(GameSnapshot snapshot) {
        int enemies = 0;
        boolean boss = false;
        boolean vulnerable = false;
        boolean danger = false;
        for (Sprite sprite : snapshot.sprites()) {
            if (sprite.kind() == EntityKind.NORMAL_ENEMY) {
                enemies++;
            } else if (sprite.kind() == EntityKind.BOSS) {
                boss = true;
                vulnerable |= sprite.variant().equals(Sprite.VULNERABLE);
            } else if (sprite.kind() == EntityKind.PLAYER) {
                danger |= snapshot.warningTiles().contains(sprite.position());
            }
        }
        return new GameProgress(enemies, boss, vulnerable, danger, snapshot.hud().secondsLeft());
    }

    /** F09.4: reaching the exit only wins once every Normal Enemy and the boss are defeated. */
    public boolean isExitOpen() {
        return enemiesLeft == 0 && !bossAlive;
    }

    public boolean isTimeLow() {
        return secondsLeft < LOW_TIME_SECONDS;
    }

    /** The most urgent thing to tell the player right now, if anything. */
    public Optional<String> hint() {
        if (playerInDanger) {
            return Optional.of("Mantis attack incoming - get off the ! tiles!");
        }
        if (bossVulnerable) {
            return Optional.of("Mantis is vulnerable - bomb it now!");
        }
        if (isExitOpen()) {
            return Optional.of("Everyone is down - reach the exit X!");
        }
        if (isTimeLow()) {
            return Optional.of("Less than a minute left!");
        }
        return Optional.empty();
    }
}
