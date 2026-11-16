package com.nangorblast.powerup;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.nangorblast.block.DestructibleBlock;
import com.nangorblast.block.ReinforcedBlock;
import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.Entity;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PowerUpTest {
    private final Position at = new Position(2, 2);
    private final InMemoryWorld world = new InMemoryWorld();
    private final Player player = new Player(at);
    private final PowerUpCollector collector = new PowerUpCollector(world);

    @Test
    void collectAt_enemyOnItemAndPlayerElsewhere_leavesItemInWorld() {
        Position next = at.step(Direction.RIGHT);
        PowerUp item = new PowerUp(PowerUpType.HEART, next);
        world.add(item);
        world.add(new Entity(next) {
            @Override
            public EntityKind kind() {
                return EntityKind.NORMAL_ENEMY;
            }
        });

        assertFalse(collector.collectAt(player));
        assertEquals(Optional.of(item), world.firstAt(next, PowerUp.class));
    }

    @Test
    void collectAt_enteringTile_appliesOnceAndPublishesPickup() {
        PowerUp item = new PowerUp(PowerUpType.FIRE_UP, at.step(Direction.RIGHT));
        world.add(item);
        List<GameEvent.PowerUpCollected> events = new ArrayList<>();
        world.events().subscribe(GameEvent.PowerUpCollected.class, events::add);
        assertFalse(collector.collectAt(player));

        player.step(Direction.RIGHT);
        assertTrue(collector.collectAt(player));
        assertFalse(collector.collectAt(player));
        assertFalse(item.isActive());
        assertEquals(2, player.getBlastRange());
        assertEquals(List.of(new GameEvent.PowerUpCollected(player, item)), events);
    }

    @Test
    void collectAt_repeatedItems_respectsCapsAndConsumesEveryItem() {
        for (int round = 0; round < 6; round++) {
            for (PowerUpType type : PowerUpType.values()) {
                world.add(new PowerUp(type, at));
                assertTrue(collector.collectAt(player));
                assertTrue(world.entitiesOf(PowerUp.class).isEmpty());
            }
        }
        assertEquals(3, player.getBombCapacity());
        assertEquals(5, player.getBlastRange());
        assertEquals(5, player.getLives());
        assertEquals(2 * GameConstants.BASE_PLAYER_SPEED_TILES_PER_SECOND, player.getSpeedTilesPerSecond());
        assertTrue(player.isRemoteUnlocked());
    }

    @Test
    void collectAt_afterDamageAndRespawn_preservesUpgrades() {
        for (PowerUpType type : PowerUpType.values()) {
            world.add(new PowerUp(type, at));
            collector.collectAt(player);
        }
        assertTrue(player.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1)));
        player.respawnAt(at);

        assertEquals(2, player.getBombCapacity());
        assertEquals(2, player.getBlastRange());
        assertEquals(1.5 * GameConstants.BASE_PLAYER_SPEED_TILES_PER_SECOND, player.getSpeedTilesPerSecond());
        assertTrue(player.isRemoteUnlocked());
        assertEquals(GameConstants.PLAYER_START_LIVES, player.getLives());
    }

    @Test
    void blockDestroyed_hiddenItem_dropsEvenWhenOrdinaryRollWouldFail() {
        new PowerUpDropper(world, new Random(0));
        DestructibleBlock block = new DestructibleBlock(at, Optional.of(PowerUpType.REMOTE_DETONATOR));
        world.events().publish(new GameEvent.BlockDestroyed(block, at));

        assertEquals(1, world.entitiesOf(PowerUp.class).size());
        assertEquals(PowerUpType.REMOTE_DETONATOR, world.firstAt(at, PowerUp.class).orElseThrow().type());
    }

    @Test
    void blockDestroyed_ordinaryBlock_rollsOnceAndChoosesOneType() {
        Random expected = new Random(17);
        new PowerUpDropper(world, new Random(17));
        for (int i = 0; i < 100; i++) {
            world.events().publish(new GameEvent.BlockDestroyed(new DestructibleBlock(at), at));
            if (expected.nextDouble() < 0.30) {
                List<PowerUp> items = world.entitiesOf(PowerUp.class);
                assertEquals(1, items.size());
                PowerUpType[] types = PowerUpType.values();
                assertEquals(types[expected.nextInt(types.length)], items.get(0).type());
                world.remove(items.get(0));
            } else {
                assertTrue(world.entitiesOf(PowerUp.class).isEmpty());
            }
        }
    }

    @Test
    void blockDestroyed_reinforcedBlock_neverDropsItem() {
        new PowerUpDropper(world, new Random(17));
        for (int i = 0; i < 100; i++) {
            world.events().publish(new GameEvent.BlockDestroyed(new ReinforcedBlock(at), at));
        }
        assertTrue(world.entitiesOf(PowerUp.class).isEmpty());
    }
}
