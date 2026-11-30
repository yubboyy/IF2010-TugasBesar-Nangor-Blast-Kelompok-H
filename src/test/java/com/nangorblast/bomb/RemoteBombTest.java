package com.nangorblast.bomb;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.nangorblast.block.DestructibleBlock;
import com.nangorblast.block.IndestructibleBlock;
import com.nangorblast.block.ReinforcedBlock;
import com.nangorblast.core.BombType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.enemy.PatrolEnemy;
import com.nangorblast.enemy.boss.Mantis;
import com.nangorblast.map.BossArena;
import com.nangorblast.player.Player;
import com.nangorblast.powerup.PowerUp;
import com.nangorblast.powerup.PowerUpCollector;
import com.nangorblast.testing.InMemoryWorld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RemoteBombTest {
    private static final Position CENTER = new Position(2, 2);
    private final InMemoryWorld world = new InMemoryWorld();
    private final BombSystem bombs = new BombSystem(world);
    private final Player owner = new Player(CENTER);

    @Test
    void remoteNeedsDetonatorAndWaitsForManualTrigger() {
        assertFalse(owner.selectBombType(BombType.REMOTE));
        assertFalse(bombs.detonateRemoteBombs(owner));

        world.add(new PowerUp(PowerUpType.REMOTE_DETONATOR, CENTER));
        assertTrue(new PowerUpCollector(world).collectAt(owner));
        assertTrue(owner.selectBombType(BombType.REMOTE));
        owner.increaseBlastRange();
        assertTrue(bombs.placeBomb(owner));
        RemoteBomb remote = assertInstanceOf(RemoteBomb.class, world.firstAt(CENTER, Bomb.class).orElseThrow());

        owner.increaseBlastRange();
        bombs.tick(60);
        assertTrue(remote.isActive());
        assertTrue(bombs.explosionTiles().isEmpty());
        assertEquals(1, owner.getActiveBombs());

        Position enemyTile = new Position(4, 2);
        PatrolEnemy enemy = new PatrolEnemy(enemyTile, List.of(enemyTile), world);
        world.add(enemy);
        assertTrue(bombs.detonateRemoteBombs(owner));

        assertFalse(remote.isActive());
        assertTrue(world.firstAt(CENTER, Bomb.class).isEmpty());
        assertEquals(2, remote.getBlastRange());
        assertTrue(bombs.explosionTiles().contains(enemyTile));
        assertFalse(bombs.explosionTiles().contains(new Position(5, 2)));
        assertFalse(enemy.isActive());
    }

    @ParameterizedTest
    @EnumSource(value = BombType.class, names = {"NORMAL", "PUMPED"})
    void detonateTriggersOnlyTheOwnersRemotesAndFinishesOnce(BombType timedType) {
        List<GameEvent.BombExploded> finished = new ArrayList<>();
        world.events().subscribe(GameEvent.BombExploded.class, finished::add);
        owner.increaseBombCapacity();
        owner.increaseBombCapacity();
        owner.unlockRemote();
        assertTrue(owner.selectBombType(BombType.REMOTE));
        assertTrue(bombs.placeBomb(owner));
        Bomb first = world.firstAt(CENTER, Bomb.class).orElseThrow();
        owner.step(Direction.RIGHT);
        assertTrue(bombs.placeBomb(owner));
        Bomb second = world.firstAt(owner.getPosition(), Bomb.class).orElseThrow();
        assertTrue(owner.selectBombType(timedType));
        owner.step(Direction.RIGHT);
        owner.step(Direction.RIGHT);
        assertTrue(bombs.placeBomb(owner));
        Bomb timed = world.firstAt(owner.getPosition(), Bomb.class).orElseThrow();

        Player other = new Player(new Position(9, 2));
        other.unlockRemote();
        assertTrue(other.selectBombType(BombType.REMOTE));
        assertTrue(bombs.placeBomb(other));
        Bomb otherRemote = world.firstAt(other.getPosition(), Bomb.class).orElseThrow();

        assertTrue(bombs.detonateRemoteBombs(owner));
        assertFalse(bombs.detonateRemoteBombs(owner));
        assertTrue(timed.isActive());
        assertTrue(otherRemote.isActive());
        Set<Position> activeTiles = bombs.explosionTiles();
        assertTrue(activeTiles.containsAll(Set.of(first.getPosition(), second.getPosition())));
        assertEquals(3, owner.getActiveBombs());

        bombs.tick(0.49);
        assertEquals(activeTiles, bombs.explosionTiles());
        assertTrue(finished.isEmpty());
        bombs.tick(0.01);
        bombs.tick(0.1);

        assertTrue(bombs.explosionTiles().isEmpty());
        assertEquals(1, owner.getActiveBombs());
        assertEquals(1, other.getActiveBombs());
        assertEquals(List.of(new GameEvent.BombExploded(first, owner), new GameEvent.BombExploded(second, owner)),
                finished);
    }

    @Test
    void detonationUsesTheSameObstacleAndPowerUpRules() {
        Position right = new Position(3, 2);
        Position left = new Position(1, 2);
        Position above = new Position(2, 1);
        Position below = new Position(2, 3);
        DestructibleBlock destructible = new DestructibleBlock(right, Optional.empty());
        ReinforcedBlock reinforced = new ReinforcedBlock(left);
        IndestructibleBlock wall = new IndestructibleBlock(above);
        PowerUp heart = new PowerUp(PowerUpType.HEART, below);
        world.add(destructible);
        world.add(reinforced);
        world.add(wall);
        world.add(heart);

        owner.unlockRemote();
        owner.increaseBlastRange();
        assertTrue(owner.selectBombType(BombType.REMOTE));
        assertTrue(bombs.placeBomb(owner));
        assertTrue(bombs.detonateRemoteBombs(owner));

        assertEquals(Set.of(CENTER, below, new Position(2, 4)), bombs.explosionTiles());
        assertFalse(destructible.isActive());
        assertTrue(reinforced.isActive());
        assertTrue(wall.isActive());
        assertTrue(heart.isActive());
    }

    @Test
    void mantisTakesOneDamageOnlyWhenVulnerable() {
        Random firstAttack = new Random(0) {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };
        Mantis mantis = new Mantis(new Position(3, 2), new BossArena(new Position(1, 1), new Position(5, 5)),
                firstAttack, world);
        world.add(mantis);
        world.add(owner);
        mantis.tick(GameConstants.BOSS_WARNING_SECONDS + GameConstants.MANTIS_SCYTHE_SWIPE_SECONDS - 0.1);
        assertFalse(mantis.isVulnerable());

        owner.unlockRemote();
        assertTrue(owner.selectBombType(BombType.REMOTE));
        assertTrue(bombs.placeBomb(owner));
        assertTrue(bombs.detonateRemoteBombs(owner));
        assertEquals(GameConstants.BOSS_MAX_HEALTH, mantis.getHealth());

        mantis.tick(0.15);
        assertTrue(mantis.isVulnerable());
        bombs.tick(0.1);
        bombs.tick(0.1);

        assertEquals(GameConstants.BOSS_MAX_HEALTH - 1, mantis.getHealth());
    }
}
