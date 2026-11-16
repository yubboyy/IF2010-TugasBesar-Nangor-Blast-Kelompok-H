package com.nangorblast.player;

import com.nangorblast.bomb.NormalBomb;
import com.nangorblast.core.Direction;
import com.nangorblast.core.Position;
import com.nangorblast.map.TerrainRule;
import com.nangorblast.testing.InMemoryWorld;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerControllerTest {

    private static final double STEP = 1.0 / 5.0; // base speed 5 tiles per second (D-08)

    private final InMemoryWorld world = new InMemoryWorld();
    private final Player player = new Player(new Position(1, 1));
    private final List<Position> stepped = new ArrayList<>();
    private Set<Position> ice = Set.of();
    private final TerrainRule rule = (at, last) -> ice.contains(at) ? Optional.of(last) : Optional.empty();
    private final PlayerController controller = new PlayerController(world, player, rule,
            p -> stepped.add(p.getPosition()));

    @Test
    void movesOneTileAndThenWaitsForTheSpeedInterval() {
        controller.requestMove(Direction.RIGHT);
        controller.tick(0.01);
        assertEquals(new Position(2, 1), player.getPosition());
        assertEquals(Direction.RIGHT, player.getDirection());

        controller.requestMove(Direction.RIGHT);
        controller.tick(0.05);
        assertEquals(new Position(2, 1), player.getPosition(), "too early for the next step");
        controller.tick(STEP);
        assertEquals(new Position(3, 1), player.getPosition());
        assertEquals(List.of(new Position(2, 1), new Position(3, 1)), stepped);
    }

    @Test
    void wallsStopThePlayer() {
        world.addWall(new Position(2, 1));
        controller.requestMove(Direction.RIGHT);
        controller.tick(STEP);
        assertEquals(new Position(1, 1), player.getPosition());
        assertTrue(stepped.isEmpty());
    }

    @Test
    void playerMayLeaveItsBombButNotWalkBackOntoIt() {
        world.add(player);
        world.add(new NormalBomb(player));
        controller.requestMove(Direction.RIGHT);
        controller.tick(STEP);
        assertEquals(new Position(2, 1), player.getPosition());
        controller.requestMove(Direction.LEFT);
        controller.tick(STEP);
        assertEquals(new Position(2, 1), player.getPosition());
    }

    @Test
    void iceKeepsSlidingIgnoresKeysAndStopsOnNormalGround() {
        ice = Set.of(new Position(2, 1), new Position(3, 1));
        controller.requestMove(Direction.RIGHT);
        controller.tick(STEP);
        assertEquals(new Position(2, 1), player.getPosition());
        assertTrue(controller.isSliding());

        controller.requestMove(Direction.DOWN);                 // ignored while sliding
        controller.tick(STEP);
        assertEquals(new Position(3, 1), player.getPosition());
        controller.tick(STEP);
        assertEquals(new Position(4, 1), player.getPosition()); // first normal tile
        assertFalse(controller.isSliding());
        assertEquals(Direction.RIGHT, player.getDirection());
        assertEquals(3, stepped.size(), "power-ups are collected on every slide step");
    }

    @Test
    void slideStopsInFrontOfAnObstacleAndThenTheNextKeyWorks() {
        ice = Set.of(new Position(2, 1), new Position(3, 1));
        world.addWall(new Position(4, 1));
        controller.requestMove(Direction.RIGHT);
        controller.tick(STEP);
        controller.tick(STEP);
        controller.tick(STEP);
        assertEquals(new Position(3, 1), player.getPosition());
        assertFalse(controller.isSliding());
        controller.requestMove(Direction.DOWN);
        controller.tick(STEP);
        assertEquals(new Position(3, 2), player.getPosition());
    }

    @Test
    void pausedTimeDoesNotMoveThePlayer() {
        controller.requestMove(Direction.RIGHT);
        controller.tick(0);
        assertEquals(new Position(1, 1), player.getPosition());
    }
}
