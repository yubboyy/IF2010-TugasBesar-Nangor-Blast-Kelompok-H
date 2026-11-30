package com.nangorblast.bomb;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.BombType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BombSystemTest {
    private final InMemoryWorld world = new InMemoryWorld();
    private final BombSystem system = new BombSystem(world);
    private final Position at = new Position(2, 2);
    private final Player owner = new Player(at);

    @Test
    void placeBomb_capturesOwnerPositionAndRange() {
        world.add(owner);
        List<GameEvent.BombPlaced> placed = new ArrayList<>();
        world.events().subscribe(GameEvent.BombPlaced.class, placed::add);
        owner.increaseBlastRange();
        int range = owner.getBlastRange();

        assertTrue(system.placeBomb(owner));
        owner.step(Direction.RIGHT);
        owner.increaseBlastRange();

        Bomb bomb = world.firstAt(at, Bomb.class).orElseThrow();
        assertEquals(range, bomb.getBlastRange());
        assertEquals(List.of(new GameEvent.BombPlaced(bomb, owner)), placed);
        assertFalse(system.placeBomb(owner));
        assertEquals(List.of(new GameEvent.BombPlaced(bomb, owner)), placed);
    }

    @Test
    void placeBomb_occupiedTile_preservesSpareSlot() {
        List<GameEvent.BombPlaced> placed = new ArrayList<>();
        world.events().subscribe(GameEvent.BombPlaced.class, placed::add);
        owner.increaseBombCapacity();
        assertTrue(system.placeBomb(owner));
        assertFalse(system.placeBomb(owner));
        assertEquals(1, owner.getActiveBombs());
        assertEquals(1, world.entitiesOf(Bomb.class).size());
        assertEquals(1, placed.size());
    }

    @Test
    void placeBomb_wall_refusesPlacement() {
        List<GameEvent.BombPlaced> placed = new ArrayList<>();
        world.events().subscribe(GameEvent.BombPlaced.class, placed::add);
        world.addWall(at);
        assertFalse(system.placeBomb(owner));
        assertEquals(0, owner.getActiveBombs());
        assertTrue(placed.isEmpty());
    }

    @Test
    void tick_releasesCapacityOnceAfterExplosionEnds() {
        List<GameEvent.BombExploded> finished = new ArrayList<>();
        world.events().subscribe(GameEvent.BombExploded.class, finished::add);
        system.placeBomb(owner);
        Bomb bomb = world.firstAt(at, Bomb.class).orElseThrow();

        system.tick(2.9);
        system.tick(0);
        assertTrue(bomb.isActive());
        system.tick(0.1);
        assertFalse(bomb.isActive());
        system.tick(0.49);
        assertEquals(1, owner.getActiveBombs());
        assertTrue(finished.isEmpty());
        system.tick(0.01);
        system.tick(1);

        assertEquals(0, owner.getActiveBombs());
        assertEquals(List.of(new GameEvent.BombExploded(bomb, owner)), finished);
        assertTrue(system.placeBomb(owner));
    }

    @Test
    void placeBomb_afterChangingSelection_preservesExistingTypeAndAllowsNormalAgain() {
        owner.increaseBombCapacity();
        assertTrue(system.placeBomb(owner));
        Bomb first = world.firstAt(at, Bomb.class).orElseThrow();
        owner.step(Direction.RIGHT);

        assertTrue(owner.selectBombType(BombType.PUMPED));
        assertEquals(BombType.NORMAL, first.type());
        assertTrue(owner.selectBombType(BombType.NORMAL));
        assertTrue(system.placeBomb(owner));

        Bomb second = world.firstAt(owner.getPosition(), Bomb.class).orElseThrow();
        assertEquals(BombType.NORMAL, second.type());
    }

    @Test
    void detonateNow_calledTwice_finishesOnlyOnce() {
        List<GameEvent.BombExploded> finished = new ArrayList<>();
        world.events().subscribe(GameEvent.BombExploded.class, finished::add);
        assertTrue(system.placeBomb(owner));
        Bomb bomb = world.firstAt(at, Bomb.class).orElseThrow();

        assertTrue(bomb.detonateNow());
        system.tick(0.25);
        assertFalse(bomb.detonateNow());
        assertEquals(1, owner.getActiveBombs());
        assertTrue(finished.isEmpty());
        system.tick(0.25);
        system.tick(1);

        assertEquals(0, owner.getActiveBombs());
        assertEquals(List.of(new GameEvent.BombExploded(bomb, owner)), finished);
    }

    @Test
    void tick_spansBothTimers_finishesInOneUpdate() {
        system.placeBomb(owner);
        system.tick(3.6);
        assertEquals(0, owner.getActiveBombs());
    }
}
