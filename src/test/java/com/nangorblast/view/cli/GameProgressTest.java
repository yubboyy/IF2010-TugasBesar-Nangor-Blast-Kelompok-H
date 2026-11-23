package com.nangorblast.view.cli;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.engine.Sprite;
import com.nangorblast.view.GameProgress;

/** What the HUD derives from the sprites, since C-01's Hud carries only the player's numbers. */
class GameProgressTest {

    @Test
    void of_startOfGame_fiveEnemiesAndAGuardedBoss() {
        GameProgress progress = GameProgress.of(TestSnapshots.whiteGlacierAtStart());

        assertEquals(5, progress.enemiesLeft());
        assertTrue(progress.bossAlive());
        assertFalse(progress.bossVulnerable());
        assertFalse(progress.isExitOpen());
        assertEquals(Optional.empty(), progress.hint());
    }

    @Test
    void of_hatchlingsCountAsEnemies() {
        GameProgress progress = GameProgress.of(TestSnapshots.snapshot(List.of(
                new Sprite(EntityKind.NORMAL_ENEMY, at(2, 1), Sprite.HATCHLING),
                new Sprite(EntityKind.BOSS, at(9, 7), "")), Set.of(), Set.of(), TestSnapshots.startHud()));

        assertEquals(1, progress.enemiesLeft());
    }

    @Test
    void isExitOpen_onlyWhenNoEnemyAndNoBossRemain() {
        GameProgress bossLeft = progress(new Sprite(EntityKind.BOSS, at(9, 7), ""));
        GameProgress allDown = progress(new Sprite(EntityKind.PLAYER, at(1, 1), ""));

        assertFalse(bossLeft.isExitOpen());
        assertTrue(allDown.isExitOpen());
        assertEquals(Optional.of("Everyone is down - reach the exit X!"), allDown.hint());
    }

    @Test
    void hint_playerOnWarningTile_comesFirst() {
        GameProgress progress = GameProgress.of(TestSnapshots.snapshot(List.of(
                new Sprite(EntityKind.PLAYER, at(8, 7), ""),
                new Sprite(EntityKind.BOSS, at(9, 7), Sprite.VULNERABLE)), Set.of(), Set.of(at(8, 7)),
                TestSnapshots.startHud()));

        assertTrue(progress.playerInDanger());
        assertEquals(Optional.of("Mantis attack incoming - get off the ! tiles!"), progress.hint());
    }

    @Test
    void hint_vulnerableBoss_saysBombItNow() {
        GameProgress progress = progress(new Sprite(EntityKind.BOSS, at(9, 7), Sprite.VULNERABLE));

        assertEquals(Optional.of("Mantis is vulnerable - bomb it now!"), progress.hint());
    }

    @Test
    void hint_underOneMinute_warnsAboutTime() {
        GameProgress progress = GameProgress.of(TestSnapshots.snapshot(List.of(
                new Sprite(EntityKind.BOSS, at(9, 7), "")), Set.of(), Set.of(),
                TestSnapshots.hudWith(59, BombType.NORMAL, false)));

        assertTrue(progress.isTimeLow());
        assertEquals(Optional.of("Less than a minute left!"), progress.hint());
    }

    private static GameProgress progress(Sprite... sprites) {
        return GameProgress.of(TestSnapshots.snapshot(List.of(sprites), Set.of(), Set.of(), TestSnapshots.startHud()));
    }
}
