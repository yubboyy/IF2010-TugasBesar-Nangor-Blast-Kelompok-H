package com.nangorblast.bomb;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.block.DestructibleBlock;
import com.nangorblast.core.BombType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.player.Player;
import com.nangorblast.powerup.PowerUp;
import com.nangorblast.testing.InMemoryWorld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BombKickTest {
    private static final Position START = new Position(2, 2);
    private final Player owner = new Player(START);
    private final InMemoryWorld world = new InMemoryWorld();
    private final BombSystem bombs = new BombSystem(world);

    @Test
    void tryKick_stopsAtBlockAndRejectsBlockedFirstStep() {
        Bomb bomb = placeRemote(owner);
        world.add(new DestructibleBlock(new Position(5, 2), Optional.empty()));
        world.addWall(new Position(1, 2));

        assertFalse(bombs.tryKick(START, Direction.LEFT));
        assertEquals(START, bomb.getPosition());
        assertTrue(bombs.tryKick(START, Direction.RIGHT));
        assertEquals(new Position(3, 2), bomb.getPosition());
        bombs.tick(0.4);

        Position stop = new Position(4, 2);
        assertSame(bomb, world.firstAt(stop, Bomb.class).orElseThrow());
        assertTrue(world.firstAt(START, Bomb.class).isEmpty());
        assertEquals(1, owner.getActiveBombs());
    }

    @Test
    void tryKick_stopsBeforeAnotherBombAndTheMapEdge() {
        Bomb bomb = placeRemote(owner);
        Bomb obstacle = placeRemote(new Player(new Position(5, 2)));

        assertTrue(bombs.tryKick(START, Direction.RIGHT));
        bombs.tick(1);
        assertEquals(new Position(4, 2), bomb.getPosition());
        assertEquals(new Position(5, 2), obstacle.getPosition());

        assertTrue(bombs.tryKick(bomb.getPosition(), Direction.LEFT));
        bombs.tick(1);
        assertEquals(new Position(0, 2), bomb.getPosition());
        assertFalse(bombs.tryKick(bomb.getPosition(), Direction.LEFT));
    }

    @Test
    void tick_checksNewOccupantsAndLetsBombCrossPowerUp() {
        Bomb bomb = placeRemote(owner);
        Position itemTile = new Position(4, 2);
        PowerUp powerUp = new PowerUp(PowerUpType.HEART, itemTile);
        world.add(powerUp);

        assertTrue(bombs.tryKick(START, Direction.RIGHT));
        world.add(new Player(new Position(5, 2)));
        bombs.tick(0.4);

        assertEquals(itemTile, bomb.getPosition());
        assertTrue(powerUp.isActive());
    }

    @Test
    void tick_nearFuseExpiryKeepsFuseAndExplodesBeforeNextRoll() {
        assertTrue(bombs.placeBomb(owner));
        bombs.tick(2.9);
        assertTrue(bombs.tryKick(START, Direction.RIGHT));

        bombs.tick(0);
        assertTrue(world.firstAt(new Position(3, 2), Bomb.class).isPresent());
        assertTrue(bombs.explosionTiles().isEmpty());
        bombs.tick(0.09);
        assertTrue(bombs.explosionTiles().isEmpty());
        bombs.tick(0.01);

        assertEquals(cross(new Position(3, 2)), bombs.explosionTiles());
        assertEquals(1, owner.getActiveBombs());
        bombs.tick(GameConstants.EXPLOSION_DURATION_SECONDS);
        assertEquals(0, owner.getActiveBombs());
    }

    @Test
    void tick_longAndSplitUpdatesUseSamePositionAtFuseExpiry() {
        InMemoryWorld secondWorld = new InMemoryWorld();
        BombSystem split = new BombSystem(secondWorld);
        assertTrue(bombs.placeBomb(owner));
        assertTrue(split.placeBomb(new Player(START)));
        bombs.tick(2.4);
        split.tick(2.4);
        assertTrue(bombs.tryKick(START, Direction.RIGHT));
        assertTrue(split.tryKick(START, Direction.RIGHT));

        bombs.tick(0.75);
        split.tick(0.2);
        split.tick(0.2);
        split.tick(0.2);
        split.tick(0.15);

        // The fuse and third timed step are due together. The bomb explodes first.
        assertEquals(cross(new Position(5, 2)), bombs.explosionTiles());
        assertEquals(bombs.explosionTiles(), split.explosionTiles());
        bombs.tick(0.35);
        split.tick(0.35);
        assertTrue(bombs.explosionTiles().isEmpty());
        assertTrue(split.explosionTiles().isEmpty());
    }

    @Test
    void detonateRemoteBombs_duringRollUsesCurrentTile() {
        Bomb bomb = placeRemote(owner);
        assertTrue(bombs.tryKick(START, Direction.RIGHT));
        bombs.tick(0.2);

        Position center = new Position(4, 2);
        assertEquals(center, bomb.getPosition());
        assertTrue(bombs.detonateRemoteBombs(owner));
        assertEquals(cross(center), bombs.explosionTiles());
        assertFalse(bombs.tryKick(center, Direction.RIGHT));
    }

    @Test
    void tick_rollingIntoActiveFireStartsChainAndReleasesCapacityOnce() {
        Player trigger = new Player(new Position(4, 3));
        placeRemote(trigger);
        Bomb rolling = placeRemote(owner);
        List<GameEvent.BombExploded> finished = new ArrayList<>();
        world.events().subscribe(GameEvent.BombExploded.class, finished::add);

        assertTrue(bombs.detonateRemoteBombs(trigger));
        assertTrue(bombs.tryKick(START, Direction.RIGHT));
        bombs.tick(0.2);

        assertEquals(new Position(4, 2), rolling.getPosition());
        assertFalse(rolling.isActive());
        assertTrue(bombs.explosionTiles().containsAll(cross(rolling.getPosition())));
        assertEquals(1, owner.getActiveBombs());
        bombs.tick(0.5);
        bombs.tick(0.5);
        assertEquals(0, owner.getActiveBombs());
        assertEquals(1, finished.stream().filter(event -> event.bomb() == rolling).count());
    }

    private Bomb placeRemote(Player player) {
        player.unlockRemote();
        assertTrue(player.selectBombType(BombType.REMOTE));
        assertTrue(bombs.placeBomb(player));
        return world.firstAt(player.getPosition(), Bomb.class).orElseThrow();
    }

    private static Set<Position> cross(Position center) {
        return Set.of(center, center.step(Direction.UP), center.step(Direction.DOWN),
                center.step(Direction.LEFT), center.step(Direction.RIGHT));
    }
}
