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
import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.EventBus;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.enemy.PatrolEnemy;
import com.nangorblast.enemy.boss.Mantis;
import com.nangorblast.engine.World;
import com.nangorblast.map.BossArena;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Grid;
import com.nangorblast.map.TileType;
import com.nangorblast.player.Player;
import com.nangorblast.powerup.PowerUp;
import com.nangorblast.powerup.PowerUpDropper;
import com.nangorblast.testing.InMemoryWorld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExplosionSystemTest {
    private static final Position CENTER = new Position(2, 2);
    private final InMemoryWorld world = new InMemoryWorld();
    private final BombSystem bombs = new BombSystem(world);
    private final Player owner = new Player(CENTER);

    @Test
    void tick_crossClipsAtMapEdgesAndExpiresAfterHalfSecond() {
        Player cornerOwner = new Player(new Position(0, 0));
        assertTrue(bombs.placeBomb(cornerOwner));
        bombs.tick(2.9);
        assertTrue(bombs.explosionTiles().isEmpty());

        bombs.tick(0.1);
        Set<Position> tiles = bombs.explosionTiles();
        assertEquals(Set.of(new Position(0, 0), new Position(0, 1), new Position(1, 0)), tiles);
        assertThrows(UnsupportedOperationException.class, tiles::clear);
        assertTrue(world.entitiesOf(Bomb.class).isEmpty());
        bombs.tick(0.49);
        bombs.tick(0);
        assertEquals(tiles, bombs.explosionTiles());
        assertEquals(1, cornerOwner.getActiveBombs());

        bombs.tick(0.01);
        assertTrue(bombs.explosionTiles().isEmpty());
        assertEquals(3, tiles.size());
        assertEquals(0, cornerOwner.getActiveBombs());
    }

    @Test
    void tick_crossReachesBeyondIceInAllFourDirections() {
        Position ice = new Position(3, 2);
        GameMap map = new GameMap(Grid.of(5, 5, at -> at.equals(ice) ? TileType.ICE : TileType.FLOOR), List.of());
        World iceWorld = new World(map, new EventBus());
        BombSystem system = new BombSystem(iceWorld);
        owner.increaseBlastRange();

        assertTrue(system.placeBomb(owner));
        system.tick(GameConstants.NORMAL_BOMB_FUSE_SECONDS);

        assertEquals(Set.of(CENTER, new Position(0, 2), new Position(1, 2), ice, new Position(4, 2),
                new Position(2, 0), new Position(2, 1), new Position(2, 3), new Position(2, 4)),
                system.explosionTiles());
    }

    @Test
    void tick_blockStopsRayAndGuaranteedDropSurvives() {
        Position right = new Position(3, 2);
        Position left = new Position(1, 2);
        Position above = new Position(2, 1);
        Position below = new Position(2, 3);
        DestructibleBlock block = new DestructibleBlock(right, Optional.of(PowerUpType.REMOTE_DETONATOR));
        IndestructibleBlock wall = new IndestructibleBlock(above);
        ReinforcedBlock reinforced = new ReinforcedBlock(left);
        PowerUp heart = new PowerUp(PowerUpType.HEART, below);
        world.add(block);
        world.add(wall);
        world.add(reinforced);
        world.add(heart);
        new PowerUpDropper(world, new Random(1));
        List<GameEvent.BlockDestroyed> destroyed = new ArrayList<>();
        world.events().subscribe(GameEvent.BlockDestroyed.class, destroyed::add);
        owner.increaseBlastRange();

        assertTrue(bombs.placeBomb(owner));
        bombs.tick(GameConstants.NORMAL_BOMB_FUSE_SECONDS);
        bombs.tick(0.2);

        assertEquals(Set.of(CENTER, below, new Position(2, 4)), bombs.explosionTiles());
        assertFalse(block.isActive());
        assertTrue(wall.isActive());
        assertTrue(reinforced.isActive());
        assertEquals(List.of(new GameEvent.BlockDestroyed(block, right)), destroyed);
        assertTrue(heart.isActive());
        assertEquals(2, world.entitiesOf(PowerUp.class).size());
        assertEquals(PowerUpType.REMOTE_DETONATOR, world.firstAt(right, PowerUp.class).orElseThrow().type());
    }

    @ParameterizedTest
    @EnumSource(BombType.class)
    void start_reinforcedBlockStopsEveryTypeAndOnlyPumpedDestroysIt(BombType type) {
        Position at = new Position(3, 2);
        ReinforcedBlock block = new ReinforcedBlock(at);
        world.add(block);
        owner.increaseBlastRange();
        Bomb bomb = new Bomb(owner, 0) {
            @Override
            public BombType type() {
                return type;
            }

            @Override
            public int bossDamage() {
                return GameConstants.BOSS_DAMAGE_PUMPED_BOMB;
            }

            @Override
            public boolean breaksReinforced() {
                return type == BombType.PUMPED;
            }
        };

        Explosion blast = new ExplosionSystem(world).start(bomb);

        assertEquals(type != BombType.PUMPED, block.isActive());
        assertFalse(blast.tiles().contains(at));
        assertFalse(blast.tiles().contains(new Position(4, 2)));
    }

    @Test
    void tick_hurtsOwnerAndAnEnemyEnteringWhileBlastIsActiveOnlyOnce() {
        world.add(owner);
        List<GameEvent.EnemyDefeated> defeated = new ArrayList<>();
        world.events().subscribe(GameEvent.EnemyDefeated.class, defeated::add);
        assertTrue(bombs.placeBomb(owner));

        bombs.tick(GameConstants.NORMAL_BOMB_FUSE_SECONDS);
        int expectedLives = GameConstants.PLAYER_START_LIVES - 1;
        assertEquals(expectedLives, owner.getLives());
        Position right = new Position(3, 2);
        PatrolEnemy enemy = new PatrolEnemy(right, List.of(right), world);
        world.add(enemy);
        bombs.tick(0.1);
        bombs.tick(0.1);

        assertEquals(expectedLives, owner.getLives());
        assertFalse(enemy.isActive());
        assertEquals(List.of(new GameEvent.EnemyDefeated(enemy)), defeated);
    }

    @Test
    void tick_respectsPlayerInvulnerabilityAndGuardedMantis() {
        Position right = new Position(3, 2);
        Mantis mantis = new Mantis(right, new BossArena(new Position(1, 1), new Position(5, 5)),
                new Random(3), world);
        world.add(owner);
        world.add(mantis);
        DamageSource contact = DamageSource.newActivation(DamageType.ENEMY_CONTACT, 0);
        assertTrue(owner.takeDamage(contact));
        assertTrue(bombs.placeBomb(owner));

        bombs.tick(GameConstants.NORMAL_BOMB_FUSE_SECONDS);

        assertEquals(GameConstants.PLAYER_START_LIVES - 1, owner.getLives());
        assertEquals(GameConstants.BOSS_MAX_HEALTH, mantis.getHealth());
    }

    @Test
    void tick_mantisBecomesVulnerableDuringBlast_takesNormalDamageOnce() {
        Position right = new Position(3, 2);
        Random firstAttack = new Random(0) {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };
        Mantis mantis = new Mantis(right, new BossArena(new Position(1, 1), new Position(5, 5)),
                firstAttack, world);
        world.add(mantis);
        world.add(owner);
        mantis.tick(GameConstants.BOSS_WARNING_SECONDS + GameConstants.MANTIS_SCYTHE_SWIPE_SECONDS - 0.1);
        assertFalse(mantis.isVulnerable());
        assertTrue(bombs.placeBomb(owner));
        bombs.tick(GameConstants.NORMAL_BOMB_FUSE_SECONDS);
        assertEquals(GameConstants.BOSS_MAX_HEALTH, mantis.getHealth());

        mantis.tick(0.1);
        assertTrue(mantis.isVulnerable());
        bombs.tick(0.1);
        bombs.tick(0.1);

        assertEquals(GameConstants.BOSS_MAX_HEALTH - GameConstants.BOSS_DAMAGE_NORMAL_BOMB, mantis.getHealth());
    }

    @Test
    void tick_spanningFuseAndBlast_appliesDamageAndLeavesNoActiveTiles() {
        world.add(owner);
        assertTrue(bombs.placeBomb(owner));

        bombs.tick(GameConstants.NORMAL_BOMB_FUSE_SECONDS + GameConstants.EXPLOSION_DURATION_SECONDS + 0.1);

        assertEquals(GameConstants.PLAYER_START_LIVES - 1, owner.getLives());
        assertEquals(0, owner.getActiveBombs());
        assertTrue(bombs.explosionTiles().isEmpty());
    }
}
