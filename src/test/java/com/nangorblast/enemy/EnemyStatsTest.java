package com.nangorblast.enemy;

import com.nangorblast.core.Position;
import com.nangorblast.map.EnemyBehaviour;
import com.nangorblast.map.NormalEnemySetup;
import com.nangorblast.map.PatrolRoute;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

/** Enemies built with the weaker stats of the Medium level (X-05). */
class EnemyStatsTest {

    private static final EnemyStats WEAK = new EnemyStats(1.5, 2);
    private static final List<Position> ROUTE = List.of(new Position(2, 5), new Position(4, 5));

    private final InMemoryWorld world = new InMemoryWorld();

    @Test
    void chaseEnemy_withRangeTwo_ignoresAPlayerThreeTilesAway() {
        ChaseEnemy enemy = add(new ChaseEnemy(new Position(2, 5), ROUTE, WEAK, world));
        world.add(new Player(new Position(2, 2)));  // distance 3: a spec enemy would chase

        enemy.tick(1.0 / WEAK.speedTilesPerSecond());

        assertEquals(ChaseEnemy.Mode.PATROL, enemy.getMode());
    }

    @Test
    void chaseEnemy_withRangeTwo_chasesAPlayerTwoTilesAway() {
        ChaseEnemy enemy = add(new ChaseEnemy(new Position(2, 5), ROUTE, WEAK, world));
        world.add(new Player(new Position(2, 3)));

        enemy.tick(1.0 / WEAK.speedTilesPerSecond());

        assertEquals(ChaseEnemy.Mode.CHASE, enemy.getMode());
    }

    @Test
    void slowerEnemy_waitsLongerBeforeItsFirstStep() {
        PatrolEnemy slow = add(new PatrolEnemy(new Position(2, 5), ROUTE, WEAK, world));
        double standardStep = 1.0 / EnemyStats.STANDARD.speedTilesPerSecond();

        slow.tick(standardStep);
        assertEquals(new Position(2, 5), slow.getPosition(), "a spec enemy would have moved by now");

        slow.tick(1.0 / WEAK.speedTilesPerSecond() - standardStep);
        assertEquals(new Position(3, 5), slow.getPosition());
    }

    @Test
    void oldConstructors_keepTheSpecValues() {
        ChaseEnemy enemy = new ChaseEnemy(new Position(2, 5), ROUTE, world);

        assertEquals(EnemyStats.STANDARD.chaseRangeTiles(), enemy.getChaseRangeTiles());
        assertEquals(EnemyStats.STANDARD.speedTilesPerSecond(), enemy.getSpeedTilesPerSecond(), 1e-9);
    }

    @Test
    void normalEnemies_passesTheStatsOn() {
        NormalEnemySetup setup = new NormalEnemySetup(new Position(2, 5), EnemyBehaviour.CHASE,
                new PatrolRoute(ROUTE));

        ChaseEnemy enemy = assertInstanceOf(ChaseEnemy.class, NormalEnemies.create(setup, WEAK, world));

        assertEquals(WEAK.speedTilesPerSecond(), enemy.getSpeedTilesPerSecond(), 1e-9);
        assertEquals(WEAK.chaseRangeTiles(), enemy.getChaseRangeTiles());
    }

    private <T extends NormalEnemy> T add(T enemy) {
        world.add(enemy);
        return enemy;
    }
}
