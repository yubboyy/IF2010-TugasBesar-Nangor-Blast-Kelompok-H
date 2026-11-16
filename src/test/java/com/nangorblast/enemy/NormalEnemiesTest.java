package com.nangorblast.enemy;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.map.EnemyBehaviour;
import com.nangorblast.map.NormalEnemySetup;
import com.nangorblast.map.PatrolRoute;
import com.nangorblast.testing.InMemoryWorld;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NormalEnemiesTest {

    private static final double STEP_SECONDS = 1.0 / GameConstants.NORMAL_ENEMY_SPEED_TILES_PER_SECOND;

    private final InMemoryWorld world = new InMemoryWorld();

    @Test
    void create_patrolSetup_makesPatrolEnemyOnSpawn() {
        NormalEnemy enemy = NormalEnemies.create(setup(EnemyBehaviour.PATROL), world);

        assertTrue(enemy instanceof PatrolEnemy);
        assertEquals(new Position(10, 5), enemy.getPosition());
    }

    @Test
    void create_chaseSetup_makesChaseEnemy() {
        NormalEnemy enemy = NormalEnemies.create(setup(EnemyBehaviour.CHASE), world);

        assertTrue(enemy instanceof ChaseEnemy);
    }

    @Test
    void create_backAndForthRoute_walksItTileByTileFromTheSpawn() {
        NormalEnemy enemy = NormalEnemies.create(setup(EnemyBehaviour.PATROL), world);
        world.add(enemy);

        enemy.tick(STEP_SECONDS);
        assertEquals(new Position(11, 5), enemy.getPosition());
        enemy.tick(STEP_SECONDS);
        assertEquals(new Position(12, 5), enemy.getPosition());
        enemy.tick(STEP_SECONDS);

        assertEquals(new Position(11, 5), enemy.getPosition());
    }

    /** Corridor (9,5) to (12,5) and back, spawn in the middle, like config/ for White Glacier. */
    private static NormalEnemySetup setup(EnemyBehaviour behaviour) {
        PatrolRoute route = new PatrolRoute(List.of(new Position(9, 5), new Position(12, 5)));
        return new NormalEnemySetup(new Position(10, 5), behaviour, route);
    }
}
