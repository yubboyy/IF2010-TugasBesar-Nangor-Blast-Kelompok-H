package com.nangorblast.engine;

import com.nangorblast.core.GameConstants;
import com.nangorblast.enemy.ChaseEnemy;
import com.nangorblast.enemy.EnemyStats;
import com.nangorblast.enemy.NormalEnemy;
import com.nangorblast.enemy.boss.Boss;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.loading.MapSetupLoader;
import com.nangorblast.rules.Difficulty;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The levels of X-05 on the real White Glacier map. */
class GameSessionLevelTest {

    private static MapSetup load() {
        try {
            return new MapSetupLoader().load(Path.of("config", "white_glacier.properties"));
        } catch (Exception broken) {
            throw new IllegalStateException(broken);
        }
    }

    @Test
    void easy_hasMantisButNoNormalEnemies() {
        GameSession session = GameSession.start(load(), new Random(7), Difficulty.EASY);

        assertEquals(0, session.world().entitiesOf(NormalEnemy.class).size());
        assertEquals(1, session.world().entitiesOf(Boss.class).size());
    }

    @Test
    void medium_hasTheFiveEnemiesWithWeakerStats() {
        GameSession session = GameSession.start(load(), new Random(7), Difficulty.MEDIUM);
        EnemyStats medium = Difficulty.MEDIUM.normalEnemies().orElseThrow();

        assertEquals(5, session.world().entitiesOf(NormalEnemy.class).size());
        for (NormalEnemy enemy : session.world().entitiesOf(NormalEnemy.class)) {
            assertEquals(medium.speedTilesPerSecond(), enemy.getSpeedTilesPerSecond(), 1e-9);
        }
        for (ChaseEnemy enemy : session.world().entitiesOf(ChaseEnemy.class)) {
            assertEquals(medium.chaseRangeTiles(), enemy.getChaseRangeTiles());
        }
    }

    @Test
    void startWithoutALevel_isHard_theSpecGame() {
        GameSession session = GameSession.start(load(), new Random(7));

        assertEquals(Difficulty.HARD, session.difficulty());
        for (NormalEnemy enemy : session.world().entitiesOf(NormalEnemy.class)) {
            assertEquals(EnemyStats.STANDARD.speedTilesPerSecond(), enemy.getSpeedTilesPerSecond(), 1e-9);
        }
    }

    @Test
    void easy_startsWithFullLives_andAWeakMantis() {
        GameSession session = GameSession.start(load(), new Random(7), Difficulty.EASY);
        Boss mantis = session.world().entitiesOf(Boss.class).get(0);

        assertEquals(GameConstants.PLAYER_MAX_LIVES, session.player().getLives());
        assertEquals(Difficulty.EASY.boss(), mantis.getStats());
        assertEquals(Difficulty.EASY.boss().maxHealth(), mantis.getHealth());
    }

    @Test
    void impossible_startsWithOneLife_fastEnemies_andATougherMantis() {
        GameSession session = GameSession.start(load(), new Random(7), Difficulty.IMPOSSIBLE);

        assertEquals(1, session.player().getLives());
        assertEquals(Difficulty.IMPOSSIBLE.boss().maxHealth(),
                session.world().entitiesOf(Boss.class).get(0).getHealth());
        for (NormalEnemy enemy : session.world().entitiesOf(NormalEnemy.class)) {
            assertEquals(3.5, enemy.getSpeedTilesPerSecond(), 1e-9);
        }
    }
}
