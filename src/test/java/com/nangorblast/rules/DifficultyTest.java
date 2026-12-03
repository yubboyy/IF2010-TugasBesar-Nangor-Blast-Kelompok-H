package com.nangorblast.rules;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.InvalidInputException;
import com.nangorblast.enemy.EnemyStats;
import com.nangorblast.input.KeyInput;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The three levels of X-05 and the level menu keys. */
class DifficultyTest {

    @Test
    void hard_isExactlyTheSpecEnemy() {
        EnemyStats stats = Difficulty.HARD.normalEnemies().orElseThrow();

        assertEquals(GameConstants.NORMAL_ENEMY_SPEED_TILES_PER_SECOND, stats.speedTilesPerSecond(), 1e-9);
        assertEquals(GameConstants.CHASE_DETECTION_RANGE_TILES, stats.chaseRangeTiles());
    }

    @Test
    void medium_isSlowerAndSeesLessThanHard() {
        EnemyStats medium = Difficulty.MEDIUM.normalEnemies().orElseThrow();

        assertTrue(medium.speedTilesPerSecond() < EnemyStats.STANDARD.speedTilesPerSecond());
        assertTrue(medium.chaseRangeTiles() < EnemyStats.STANDARD.chaseRangeTiles());
    }

    @Test
    void easy_hasNoNormalEnemies() {
        assertTrue(Difficulty.EASY.normalEnemies().isEmpty());
    }

    @Test
    void labels_listTheLevelsInMenuOrder() {
        assertEquals(List.of("Easy - Mantis only", "Medium - slower enemies", "Hard - full challenge"),
                Difficulty.labels());
    }

    @Test
    void choose_numberKeysPickTheLevel() throws InvalidInputException {
        assertEquals(Difficulty.EASY, Difficulty.choose(KeyInput.of('1')));
        assertEquals(Difficulty.MEDIUM, Difficulty.choose(KeyInput.of('2')));
        assertEquals(Difficulty.HARD, Difficulty.choose(KeyInput.of('3')));
    }

    @Test
    void choose_otherKeysAreRejectedWithAMessage() {
        InvalidInputException four = assertThrows(InvalidInputException.class,
                () -> Difficulty.choose(KeyInput.of('4')));
        assertTrue(four.getMessage().contains("1-3"));
        assertThrows(InvalidInputException.class, () -> Difficulty.choose(KeyInput.of('x')));
        assertThrows(InvalidInputException.class, () -> Difficulty.choose(KeyInput.of(KeyInput.Type.ENTER)));
    }

    @Test
    void enemyStats_rejectsImpossibleValues() {
        assertThrows(IllegalArgumentException.class, () -> new EnemyStats(0, 3));
        assertThrows(IllegalArgumentException.class, () -> new EnemyStats(2.5, -1));
    }
}
