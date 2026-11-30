package com.nangorblast.bomb;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.nangorblast.block.DestructibleBlock;
import com.nangorblast.core.BombType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.Entity;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BombChainReactionTest {
    private final InMemoryWorld world = new InMemoryWorld();
    private final BombSystem bombs = new BombSystem(world);

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void fuseTriggersThreeBombsInOneTickRegardlessOfPlacementOrder(boolean reverseOrder) {
        Player first = playerWithBomb(2, 2, BombType.NORMAL);
        Player second = playerWithBomb(3, 2, BombType.PUMPED);
        Player third = playerWithBomb(6, 2, BombType.REMOTE);
        List<Player> players = List.of(first, second, third);
        for (Player player : reverseOrder ? players.reversed() : players) {
            assertTrue(bombs.placeBomb(player));
        }
        Bomb firstBomb = world.firstAt(first.getPosition(), Bomb.class).orElseThrow();
        Position thirdRay = new Position(6, 3);
        List<Entity> finished = new ArrayList<>();
        world.events().subscribe(GameEvent.BombExploded.class, event -> finished.add(event.bomb()));

        bombs.tick(3.2);

        assertTrue(world.entitiesOf(Bomb.class).isEmpty());
        assertTrue(bombs.explosionTiles().contains(thirdRay));
        assertTrue(finished.isEmpty());

        bombs.tick(0.49);
        assertEquals(1, finished.size());
        assertEquals(firstBomb, finished.getFirst());
        assertTrue(bombs.explosionTiles().contains(thirdRay));
        assertEquals(1, second.getActiveBombs());
        assertEquals(1, third.getActiveBombs());

        bombs.tick(0.01);
        assertTrue(bombs.explosionTiles().isEmpty());
        assertEquals(3, finished.size());
        assertEquals(0, first.getActiveBombs());
        assertEquals(0, second.getActiveBombs());
        assertEquals(0, third.getActiveBombs());
    }

    @Test
    void overlappingChainBranchesExplodeEachBombOnce() {
        Player trigger = playerWithBomb(2, 2, BombType.REMOTE);
        Player below = playerWithBomb(2, 3, BombType.REMOTE);
        Player right = playerWithBomb(3, 2, BombType.REMOTE);
        Player shared = playerWithBomb(3, 3, BombType.PUMPED);
        List<Player> players = List.of(trigger, below, right, shared);
        for (Player player : players) {
            assertTrue(bombs.placeBomb(player));
        }
        List<Bomb> placed = world.entitiesOf(Bomb.class);
        List<Entity> finished = new ArrayList<>();
        world.events().subscribe(GameEvent.BombExploded.class, event -> finished.add(event.bomb()));

        assertTrue(bombs.detonateRemoteBombs(trigger));

        assertFalse(bombs.detonateRemoteBombs(trigger));
        assertTrue(world.entitiesOf(Bomb.class).isEmpty());
        assertTrue(bombs.explosionTiles().contains(new Position(6, 3)));
        assertTrue(finished.isEmpty());

        bombs.tick(0.5);
        bombs.tick(0.5);
        assertEquals(4, finished.size());
        assertEquals(Set.copyOf(placed), Set.copyOf(finished));
        for (Player player : players) {
            assertEquals(0, player.getActiveBombs());
        }
    }

    @Test
    void destructibleBlockStopsTheChainEvenAfterBeingDestroyed() {
        Player trigger = playerWithBomb(2, 2, BombType.REMOTE);
        Player protectedPlayer = playerWithBomb(4, 2, BombType.REMOTE);
        trigger.increaseBlastRange();
        DestructibleBlock block = new DestructibleBlock(new Position(3, 2), Optional.empty());
        world.add(block);
        assertTrue(bombs.placeBomb(trigger));
        assertTrue(bombs.placeBomb(protectedPlayer));

        assertTrue(bombs.detonateRemoteBombs(trigger));
        bombs.tick(0.1);

        assertFalse(block.isActive());
        assertFalse(bombs.explosionTiles().contains(block.getPosition()));
        assertFalse(bombs.explosionTiles().contains(protectedPlayer.getPosition()));
        assertTrue(world.firstAt(protectedPlayer.getPosition(), Bomb.class).isPresent());
    }

    @Test
    void placingABombInActiveFireStartsItsOwnFullDuration() {
        Player owner = playerWithBomb(2, 2, BombType.NORMAL);
        owner.increaseBombCapacity();
        assertTrue(bombs.placeBomb(owner));
        bombs.tick(3.25);

        owner.step(Direction.RIGHT);
        assertTrue(bombs.explosionTiles().contains(owner.getPosition()));
        assertTrue(bombs.placeBomb(owner));

        Position newRay = new Position(4, 2);
        assertTrue(world.entitiesOf(Bomb.class).isEmpty());
        assertTrue(bombs.explosionTiles().contains(newRay));
        bombs.tick(0.25);
        assertEquals(1, owner.getActiveBombs());
        assertEquals(Set.of(new Position(3, 2), new Position(2, 2), newRay,
                new Position(3, 1), new Position(3, 3)), bombs.explosionTiles());

        bombs.tick(0.25);
        assertEquals(0, owner.getActiveBombs());
        assertTrue(bombs.explosionTiles().isEmpty());
    }

    private static Player playerWithBomb(int x, int y, BombType type) {
        Player player = new Player(new Position(x, y));
        if (type == BombType.REMOTE) {
            player.unlockRemote();
        }
        assertTrue(player.selectBombType(type));
        return player;
    }
}
