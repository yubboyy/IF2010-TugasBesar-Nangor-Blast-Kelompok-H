package com.nangorblast.enemy;

import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.testing.InMemoryWorld;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PatrolEnemyTest {

    private static final double STEP_SECONDS = 1.0 / GameConstants.NORMAL_ENEMY_SPEED_TILES_PER_SECOND;

    private final InMemoryWorld world = new InMemoryWorld();

    @Test
    void newPatrolEnemy_hasNormalEnemyStats() {
        PatrolEnemy enemy = new PatrolEnemy(new Position(2, 2), List.of(new Position(4, 2)), world);

        assertEquals(EntityKind.NORMAL_ENEMY, enemy.kind());
        assertEquals(1, enemy.getHealth());
        assertEquals(100, enemy.getScoreValue());
        assertEquals(new Position(2, 2), enemy.getPosition());
    }

    @Test
    void tick_lessThanOneStepTime_staysOnSpawn() {
        PatrolEnemy enemy = add(new PatrolEnemy(new Position(2, 2), List.of(new Position(4, 2)), world));

        enemy.tick(STEP_SECONDS * 0.9);

        assertEquals(new Position(2, 2), enemy.getPosition());
    }

    @Test
    void tick_zeroDeltaWhilePaused_neverMoves() {
        PatrolEnemy enemy = add(new PatrolEnemy(new Position(2, 2), List.of(new Position(4, 2)), world));

        for (int i = 0; i < 100; i++) {
            enemy.tick(0);
        }

        assertEquals(new Position(2, 2), enemy.getPosition());
    }

    @Test
    void tick_walksRouteInOrderAndLoopsBack() {
        List<Position> route = List.of(new Position(4, 2), new Position(2, 2));
        PatrolEnemy enemy = add(new PatrolEnemy(new Position(2, 2), route, world));

        steps(enemy, 2);
        assertEquals(new Position(4, 2), enemy.getPosition());
        steps(enemy, 2);
        assertEquals(new Position(2, 2), enemy.getPosition());
        steps(enemy, 1);

        assertEquals(new Position(3, 2), enemy.getPosition());
    }

    @Test
    void tick_spawnInMiddleOfBackAndForthRoute_continuesFromSpawn() {
        List<Position> route = List.of(new Position(1, 3), new Position(2, 3), new Position(3, 3), new Position(2, 3));
        PatrolEnemy enemy = add(new PatrolEnemy(new Position(2, 3), route, world));

        steps(enemy, 1);
        assertEquals(new Position(3, 3), enemy.getPosition());
        steps(enemy, 2);

        assertEquals(new Position(1, 3), enemy.getPosition());
    }

    @Test
    void tick_blockOnRoute_walksAroundIt() {
        world.add(new TestBlock(new Position(3, 2)));
        PatrolEnemy enemy = add(new PatrolEnemy(new Position(2, 2), List.of(new Position(4, 2)), world));

        for (int i = 0; i < 4; i++) {
            steps(enemy, 1);
            assertNotEquals(new Position(3, 2), enemy.getPosition());
        }

        assertEquals(new Position(4, 2), enemy.getPosition());
    }

    @Test
    void tick_wallOnBothSidesAndBlockAhead_waitsInPlace() {
        world.addWall(new Position(2, 1));
        world.addWall(new Position(2, 3));
        world.addWall(new Position(1, 2));
        world.add(new TestBlock(new Position(3, 2)));
        PatrolEnemy enemy = add(new PatrolEnemy(new Position(2, 2), List.of(new Position(4, 2)), world));

        steps(enemy, 3);

        assertEquals(new Position(2, 2), enemy.getPosition());
    }

    @Test
    void tick_otherEnemyInTheWay_doesNotStepOntoIt() {
        add(new PatrolEnemy(new Position(3, 2), List.of(new Position(3, 2)), world));
        PatrolEnemy walker = add(new PatrolEnemy(new Position(2, 2), List.of(new Position(4, 2)), world));

        steps(walker, 1);

        assertNotEquals(new Position(3, 2), walker.getPosition());
    }

    @Test
    void newPatrolEnemy_emptyRoute_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new PatrolEnemy(new Position(2, 2), List.of(), world));
    }

    private <T extends NormalEnemy> T add(T enemy) {
        world.add(enemy);
        return enemy;
    }

    private static void steps(NormalEnemy enemy, int count) {
        for (int i = 0; i < count; i++) {
            enemy.tick(STEP_SECONDS);
        }
    }
}
