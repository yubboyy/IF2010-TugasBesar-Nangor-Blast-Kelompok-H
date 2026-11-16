package com.nangorblast.engine;

import com.nangorblast.block.DestructibleBlock;
import com.nangorblast.bomb.NormalBomb;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.EventBus;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.enemy.PatrolEnemy;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Grid;
import com.nangorblast.map.TileType;
import com.nangorblast.player.Player;
import com.nangorblast.powerup.PowerUp;
import com.nangorblast.core.PowerUpType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldTest {

    /** 5 x 3 room: walls around the edge, floor inside. */
    private final GameMap map = new GameMap(Grid.of(5, 3, at ->
            at.x() == 0 || at.y() == 0 || at.x() == 4 || at.y() == 2 ? TileType.WALL : TileType.FLOOR), List.of());
    private final World world = new World(map, new EventBus());

    @Test
    void wallsAndOutsideAreNotWalkable() {
        assertFalse(world.isWalkableFor(new Position(0, 1), EntityKind.PLAYER));
        assertFalse(world.isWalkableFor(new Position(-1, 1), EntityKind.NORMAL_ENEMY));
        assertTrue(world.isWalkableFor(new Position(1, 1), EntityKind.PLAYER));
    }

    @Test
    void blocksAndBombsStopEveryone() {
        Player owner = new Player(new Position(2, 1));
        world.add(new DestructibleBlock(new Position(1, 1)));
        world.add(new NormalBomb(owner));
        for (EntityKind mover : List.of(EntityKind.PLAYER, EntityKind.NORMAL_ENEMY, EntityKind.BOSS)) {
            assertFalse(world.isWalkableFor(new Position(1, 1), mover));
            assertFalse(world.isWalkableFor(new Position(2, 1), mover));
        }
    }

    @Test
    void enemiesStopOnlyThePlayer() {
        world.add(new PatrolEnemy(new Position(2, 1), List.of(new Position(2, 1)), world));
        assertFalse(world.isWalkableFor(new Position(2, 1), EntityKind.PLAYER));
        assertTrue(world.isWalkableFor(new Position(2, 1), EntityKind.NORMAL_ENEMY));
    }

    @Test
    void playerAndPowerUpsStopNoOne_soEnemiesCanReachThePlayerAndBombsFitUnderIt() {
        world.add(new Player(new Position(1, 1)));
        world.add(new PowerUp(PowerUpType.HEART, new Position(3, 1)));
        assertTrue(world.isWalkableFor(new Position(1, 1), EntityKind.NORMAL_ENEMY));
        assertTrue(world.isWalkableFor(new Position(1, 1), EntityKind.PLAYER));
        assertTrue(world.isWalkableFor(new Position(3, 1), EntityKind.PLAYER));
    }

    @Test
    void inactiveEntitiesAreInvisible() {
        DestructibleBlock block = new DestructibleBlock(new Position(1, 1));
        world.add(block);
        block.deactivate();
        assertTrue(world.isWalkableFor(new Position(1, 1), EntityKind.PLAYER));
        assertTrue(world.entitiesAt(new Position(1, 1)).isEmpty());
        assertTrue(world.firstAt(new Position(1, 1), DestructibleBlock.class).isEmpty());
    }

    @Test
    void timerCountsDownAndRoundsUp() {
        assertEquals(GameConstants.GAME_DURATION_SECONDS, world.remainingSeconds());
        world.countDown(0.4);
        assertEquals(GameConstants.GAME_DURATION_SECONDS, world.remainingSeconds());
        world.countDown(GameConstants.GAME_DURATION_SECONDS);
        assertEquals(0, world.remainingSeconds());
        world.countDown(5);
        assertEquals(0, world.remainingSeconds());
    }
}
