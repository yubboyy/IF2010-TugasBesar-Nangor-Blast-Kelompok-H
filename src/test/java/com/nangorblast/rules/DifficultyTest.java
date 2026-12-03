package com.nangorblast.rules;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.InvalidInputException;
import com.nangorblast.enemy.EnemyStats;
import com.nangorblast.enemy.boss.BossStats;
import com.nangorblast.input.KeyInput;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The four levels of X-05 and the level menu keys. */
class DifficultyTest {

    @Test
    void hard_isExactlyTheSpecGame() {
        EnemyStats stats = Difficulty.HARD.normalEnemies().orElseThrow();

        assertEquals(GameConstants.NORMAL_ENEMY_SPEED_TILES_PER_SECOND, stats.speedTilesPerSecond(), 1e-9);
        assertEquals(GameConstants.CHASE_DETECTION_RANGE_TILES, stats.chaseRangeTiles());
        assertEquals(BossStats.STANDARD, Difficulty.HARD.boss());
        assertEquals(GameConstants.PLAYER_START_LIVES, Difficulty.HARD.startLives());
    }

    @Test
    void easy_hasNoEnemiesNoHatchlings_aWeakMantis_andFullLives() {
        Difficulty easy = Difficulty.EASY;

        assertTrue(easy.normalEnemies().isEmpty());
        assertFalse(easy.boss().summonsHatchlings());
        assertEquals(2, easy.boss().maxHealth(), "two bombs of any type beat Mantis");
        assertTrue(easy.boss().warningSeconds() > BossStats.STANDARD.warningSeconds());
        assertTrue(easy.boss().vulnerableSeconds() > BossStats.STANDARD.vulnerableSeconds());
        assertEquals(GameConstants.PLAYER_MAX_LIVES, easy.startLives());
    }

    @Test
    void medium_hasWeakerEnemies_andNoHatchlings() {
        EnemyStats medium = Difficulty.MEDIUM.normalEnemies().orElseThrow();

        assertTrue(medium.speedTilesPerSecond() < EnemyStats.STANDARD.speedTilesPerSecond());
        assertTrue(medium.chaseRangeTiles() < EnemyStats.STANDARD.chaseRangeTiles());
        assertFalse(Difficulty.MEDIUM.boss().summonsHatchlings());
    }

    @Test
    void impossible_isHarderThanHardEverywhere() {
        EnemyStats impossible = Difficulty.IMPOSSIBLE.normalEnemies().orElseThrow();
        BossStats boss = Difficulty.IMPOSSIBLE.boss();

        assertTrue(impossible.speedTilesPerSecond() > EnemyStats.STANDARD.speedTilesPerSecond());
        assertTrue(impossible.chaseRangeTiles() > EnemyStats.STANDARD.chaseRangeTiles());
        assertTrue(boss.summonsHatchlings());
        assertTrue(boss.maxHealth() > BossStats.STANDARD.maxHealth());
        assertTrue(boss.warningSeconds() < BossStats.STANDARD.warningSeconds());
        assertTrue(boss.vulnerableSeconds() < BossStats.STANDARD.vulnerableSeconds());
        assertTrue(Difficulty.IMPOSSIBLE.startLives() < Difficulty.HARD.startLives());
    }

    @Test
    void labels_listTheLevelsInMenuOrder() {
        assertEquals(List.of("Easy", "Medium", "Hard", "Impossible"), Difficulty.labels());
    }

    @Test
    void choose_numberKeysPickTheLevel() throws InvalidInputException {
        assertEquals(Difficulty.EASY, Difficulty.choose(KeyInput.of('1')));
        assertEquals(Difficulty.MEDIUM, Difficulty.choose(KeyInput.of('2')));
        assertEquals(Difficulty.HARD, Difficulty.choose(KeyInput.of('3')));
        assertEquals(Difficulty.IMPOSSIBLE, Difficulty.choose(KeyInput.of('4')));
    }

    @Test
    void choose_otherKeysAreRejectedWithAMessage() {
        InvalidInputException five = assertThrows(InvalidInputException.class,
                () -> Difficulty.choose(KeyInput.of('5')));
        assertTrue(five.getMessage().contains("1-4"));
        assertThrows(InvalidInputException.class, () -> Difficulty.choose(KeyInput.of('x')));
        assertThrows(InvalidInputException.class, () -> Difficulty.choose(KeyInput.of(KeyInput.Type.ENTER)));
    }

    @Test
    void stats_rejectImpossibleValues() {
        assertThrows(IllegalArgumentException.class, () -> new EnemyStats(0, 3));
        assertThrows(IllegalArgumentException.class, () -> new EnemyStats(2.5, -1));
        assertThrows(IllegalArgumentException.class, () -> new BossStats(0, 1, 4, true));
        assertThrows(IllegalArgumentException.class, () -> new BossStats(8, 0, 4, true));
        assertThrows(IllegalArgumentException.class,
                () -> new BossStats(8, 1, GameConstants.BOSS_COOLDOWN_SECONDS + 1, true));
    }
}
