package com.nangorblast.enemy;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.Entity;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnemySystemTest {

    private static final double STEP_SECONDS = 1.0 / GameConstants.NORMAL_ENEMY_SPEED_TILES_PER_SECOND;

    private final List<Entity> removed = new ArrayList<>();
    private final InMemoryWorld world = new InMemoryWorld() {
        @Override
        public void remove(Entity entity) {
            removed.add(entity);
            super.remove(entity);
        }
    };
    private final EnemySystem system = new EnemySystem(world);

    @Test
    void tick_movesEveryEnemy() {
        PatrolEnemy first = enemy(new Position(2, 2), new Position(4, 2));
        PatrolEnemy second = enemy(new Position(2, 6), new Position(4, 6));

        system.tick(STEP_SECONDS);

        assertEquals(new Position(3, 2), first.getPosition());
        assertEquals(new Position(3, 6), second.getPosition());
    }

    @Test
    void tick_defeatedEnemy_isRemovedFromWorld() {
        PatrolEnemy enemy = enemy(new Position(2, 2), new Position(4, 2));
        system.tick(0);
        enemy.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1));

        system.tick(STEP_SECONDS);

        assertEquals(List.of(enemy), removed);
        assertTrue(system.normalEnemies().isEmpty());
    }

    @Test
    void tick_enemyAddedLater_isTickedToo() {
        system.tick(STEP_SECONDS);
        Hatchling late = new Hatchling(new Position(5, 5), world);
        world.add(late);
        world.add(new Player(new Position(5, 8)));

        system.tick(1.0 / GameConstants.HATCHLING_SPEED_TILES_PER_SECOND);

        assertEquals(new Position(5, 6), late.getPosition());
    }

    @Test
    void normalEnemies_fivePatrolAndChaseSpawns_areAllCounted() {
        enemy(new Position(11, 2), new Position(11, 1));
        enemy(new Position(2, 3), new Position(1, 3));
        enemy(new Position(12, 8), new Position(10, 8));
        world.add(new ChaseEnemy(new Position(10, 5), List.of(new Position(9, 5)), world));
        world.add(new ChaseEnemy(new Position(1, 8), List.of(new Position(3, 8)), world));

        assertEquals(GameConstants.NORMAL_ENEMY_COUNT, system.normalEnemies().size());
        assertTrue(system.normalEnemies().stream().allMatch(enemy -> enemy.getHealth() == 1));
    }

    private PatrolEnemy enemy(Position spawn, Position... route) {
        PatrolEnemy enemy = new PatrolEnemy(spawn, List.of(route), world);
        world.add(enemy);
        return enemy;
    }
}
