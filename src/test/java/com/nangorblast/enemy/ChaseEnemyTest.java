package com.nangorblast.enemy;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChaseEnemyTest {

    private static final double STEP_SECONDS = 1.0 / GameConstants.NORMAL_ENEMY_SPEED_TILES_PER_SECOND;
    private static final List<Position> ROUTE = List.of(new Position(2, 5), new Position(4, 5));

    private final InMemoryWorld world = new InMemoryWorld();
    private final ChaseEnemy enemy = new ChaseEnemy(new Position(2, 5), ROUTE, world);

    ChaseEnemyTest() {
        world.add(enemy);
    }

    @Test
    void tick_playerFourTilesAway_staysOnPatrolRoute() {
        player(new Position(2, 1));  // distance 4

        enemy.tick(STEP_SECONDS);

        assertEquals(ChaseEnemy.Mode.PATROL, enemy.getMode());
        assertEquals(new Position(3, 5), enemy.getPosition());
    }

    @Test
    void tick_playerThreeTilesAway_switchesToChaseAndStepsCloser() {
        Player player = player(new Position(2, 2));  // distance 3

        enemy.tick(STEP_SECONDS);

        assertEquals(ChaseEnemy.Mode.CHASE, enemy.getMode());
        assertEquals(2, enemy.getPosition().manhattanDistanceTo(player.getPosition()));
    }

    @Test
    void tick_playerEscapes_returnsToPatrolAndHeadsBackToRoute() {
        Player player = player(new Position(2, 2));
        enemy.tick(STEP_SECONDS);
        enemy.tick(STEP_SECONDS);
        Position chasedTo = enemy.getPosition();

        player.respawnAt(new Position(12, 1));
        enemy.tick(STEP_SECONDS);

        assertEquals(ChaseEnemy.Mode.PATROL, enemy.getMode());
        Position waypoint = ROUTE.get(0);
        assertTrue(enemy.getPosition().manhattanDistanceTo(waypoint) < chasedTo.manhattanDistanceTo(waypoint));
    }

    @Test
    void tick_playerOutOfLives_isNotChased() {
        Player player = player(new Position(2, 3));
        for (int i = 0; i < GameConstants.PLAYER_START_LIVES; i++) {
            player.tick(GameConstants.RESPAWN_INVULNERABILITY_SECONDS + 0.1); // each hit starts 1.5 s invulnerability
            player.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1));
        }

        enemy.tick(STEP_SECONDS);

        assertEquals(ChaseEnemy.Mode.PATROL, enemy.getMode());
    }

    @Test
    void hatchling_chasesPlayerFromAcrossTheMap() {
        Player player = player(new Position(12, 8));
        Hatchling hatchling = new Hatchling(new Position(1, 1), world);
        world.add(hatchling);
        int before = hatchling.getPosition().manhattanDistanceTo(player.getPosition());

        hatchling.tick(1.0 / GameConstants.HATCHLING_SPEED_TILES_PER_SECOND);

        assertEquals(before - 1, hatchling.getPosition().manhattanDistanceTo(player.getPosition()));
        assertEquals(GameConstants.SCORE_HATCHLING, hatchling.getScoreValue());
    }

    @Test
    void hatchling_keepsItsSpeedWhenTheStepTimeIsNotAWholeNumberOfTicks() {
        player(new Position(12, 8));
        Hatchling hatchling = new Hatchling(new Position(1, 1), world);
        world.add(hatchling);

        int moves = 0;
        for (int tick = 0; tick < 101; tick++) {       // just over 5 s of 50 ms ticks
            Position before = hatchling.getPosition();
            hatchling.tick(0.05);
            moves += hatchling.getPosition().equals(before) ? 0 : 1;
        }

        assertEquals((int) (5 * GameConstants.HATCHLING_SPEED_TILES_PER_SECOND), moves);
    }

    private Player player(Position at) {
        Player player = new Player(at);
        world.add(player);
        return player;
    }
}
