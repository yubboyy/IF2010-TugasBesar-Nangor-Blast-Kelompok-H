package com.nangorblast.engine;

import com.nangorblast.block.Block;
import com.nangorblast.bomb.Bomb;
import com.nangorblast.core.BombType;
import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.enemy.Hatchling;
import com.nangorblast.enemy.NormalEnemy;
import com.nangorblast.enemy.boss.Boss;
import com.nangorblast.input.Command;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.loading.MapSetupLoader;
import com.nangorblast.player.Player;
import com.nangorblast.powerup.PowerUp;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameSessionTest {

    private final GameSession session = GameSession.start(load(), new Random(7));
    private final World world = session.world();
    private final Player player = session.player();

    private static MapSetup load() {
        try {
            return new MapSetupLoader().load(Path.of("config", "white_glacier.properties"));
        } catch (Exception broken) {
            throw new IllegalStateException(broken);
        }
    }

    @Test
    void startsLikeF00_2() {
        assertEquals(GameState.PLAYING, world.state());
        assertEquals(GameConstants.GAME_DURATION_SECONDS, world.remainingSeconds());
        assertEquals(new Position(1, 1), player.getPosition());
        assertEquals(GameConstants.PLAYER_START_LIVES, player.getLives());
        assertEquals(5, world.entitiesOf(NormalEnemy.class).size());
        assertEquals(1, world.entitiesOf(Boss.class).size());
        assertTrue(world.entitiesOf(Block.class).size() > 0);
        assertEquals(0, session.score());
    }

    @Test
    void movesThePlayerAndSlidesOverTheIceInRowOne() {
        for (int i = 0; i < 2; i++) {             // (1,1) -> (3,1), one step per key
            session.handle(Command.MOVE_RIGHT);
            session.tickLogic(0.25);
        }
        assertEquals(new Position(3, 1), player.getPosition());
        session.handle(Command.MOVE_RIGHT);       // onto the ice at (4,1)
        session.tickLogic(0.25);
        session.handle(Command.MOVE_DOWN);        // ignored while sliding
        session.tickLogic(0.25);
        assertEquals(new Position(5, 1), player.getPosition(), "slides off the ice onto floor");
    }

    @Test
    void placeBombPutsANormalBombUnderThePlayer() {
        session.handle(Command.PLACE_BOMB);
        assertEquals(1, world.entitiesOf(Bomb.class).size());
        assertEquals(player.getPosition(), world.entitiesOf(Bomb.class).get(0).getPosition());
    }

    @Test
    void pauseFreezesTheTimerAndIgnoresMoves() {
        session.pause();
        session.tickLogic(10);
        session.handle(Command.MOVE_RIGHT);
        session.tickLogic(1);
        assertEquals(GameConstants.GAME_DURATION_SECONDS, world.remainingSeconds());
        assertEquals(new Position(1, 1), player.getPosition());
        session.resume();
        session.tickLogic(10);
        assertEquals(GameConstants.GAME_DURATION_SECONDS - 10, world.remainingSeconds());
    }

    @Test
    void oneHitGivesExactlyOneRespawnAndOneEvent() {
        List<GameEvent.PlayerDamaged> damaged = new ArrayList<>();
        world.events().subscribe(GameEvent.PlayerDamaged.class, damaged::add);
        session.handle(Command.MOVE_RIGHT);
        session.tickLogic(0.25);
        assertNotEquals(player.getSpawn(), player.getPosition());

        assertTrue(player.takeDamage(DamageSource.newActivation(DamageType.ENEMY_CONTACT, 0)));
        session.tickLogic(0);
        session.tickEnemies(0);
        assertEquals(1, damaged.size());
        assertEquals(GameConstants.PLAYER_START_LIVES - 1, damaged.get(0).livesLeft());
        assertEquals(player.getSpawn(), player.getPosition());
        assertTrue(player.isInvulnerable());
    }

    @Test
    void twoDifferentHitsInTheSameTickCostOnlyOneLife() {
        assertTrue(player.takeDamage(DamageSource.newActivation(DamageType.ENEMY_CONTACT, 0)));
        assertFalse(player.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1)));
        session.tickEnemies(0);
        assertEquals(GameConstants.PLAYER_START_LIVES - 1, player.getLives());
    }

    @Test
    void lastLifeEndsTheGameWithLose() {
        List<GameEvent.PlayerDied> died = new ArrayList<>();
        world.events().subscribe(GameEvent.PlayerDied.class, died::add);
        for (int i = 0; i < GameConstants.PLAYER_START_LIVES; i++) {
            player.tick(GameConstants.RESPAWN_INVULNERABILITY_SECONDS + 1);
            player.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1));
            session.tickBombsAndMap(0);
        }
        session.tickLogic(0.05);
        assertEquals(1, died.size());
        assertEquals(GameState.LOSE, world.state());
    }

    @Test
    void pauseCannotHoldBackTheLoseOfTheLastLife() {
        for (int i = 0; i < GameConstants.PLAYER_START_LIVES; i++) {
            player.tick(GameConstants.RESPAWN_INVULNERABILITY_SECONDS + 1);
            player.takeDamage(DamageSource.newActivation(DamageType.ENEMY_CONTACT, 0));
            session.tickEnemies(0);
        }
        session.pause();                          // P pressed before the next logic tick
        session.tickLogic(0.05);
        assertEquals(GameState.LOSE, world.state());
    }

    @Test
    void respawningOntoAPowerUpCollectsIt() {
        world.add(new Hatchling(player.getSpawn(), world)); // the spawn is taken, so respawn is next to it
        world.add(new PowerUp(PowerUpType.FIRE_UP, new Position(1, 2)));
        world.add(new PowerUp(PowerUpType.FIRE_UP, new Position(2, 1)));

        player.takeDamage(DamageSource.newActivation(DamageType.ENEMY_CONTACT, 0));
        session.tickEnemies(0);

        assertEquals(GameConstants.PLAYER_START_BLAST_RANGE + 1, player.getBlastRange(), "F06.3.1");
        assertTrue(world.firstAt(player.getPosition(), PowerUp.class).isEmpty());
    }

    @Test
    void theHitIsReportedBeforeAHeartOnTheRespawnTileHeals() {
        List<GameEvent> order = new ArrayList<>();
        world.events().subscribe(GameEvent.PlayerDamaged.class, order::add);
        world.events().subscribe(GameEvent.PowerUpCollected.class, order::add);
        world.add(new Hatchling(player.getSpawn(), world));
        world.add(new PowerUp(PowerUpType.HEART, new Position(1, 2)));
        world.add(new PowerUp(PowerUpType.HEART, new Position(2, 1)));
        DamageSource hit = DamageSource.newActivation(DamageType.ENEMY_CONTACT, 0);

        player.takeDamage(hit);
        session.tickEnemies(0);

        assertEquals(new GameEvent.PlayerDamaged(player, hit, GameConstants.PLAYER_START_LIVES - 1), order.get(0));
        assertTrue(order.get(1) instanceof GameEvent.PowerUpCollected);
        assertEquals(GameConstants.PLAYER_START_LIVES, player.getLives(), "healed afterwards");
    }

    @Test
    void timerRunningOutLoses() {
        session.tickLogic(GameConstants.GAME_DURATION_SECONDS + 1);
        assertEquals(GameState.LOSE, world.state());
        session.tickLogic(1);
        assertEquals(GameState.LOSE, world.state());
    }

    @Test
    void snapshotShowsPlayerEnemiesAndHud() {
        GameSnapshot snapshot = session.snapshot();
        assertEquals(10, snapshot.height());
        assertEquals(14, snapshot.width());
        assertEquals(1, snapshot.sprites().stream().filter(s -> s.kind() == EntityKind.PLAYER).count());
        assertEquals(5, snapshot.sprites().stream().filter(s -> s.kind() == EntityKind.NORMAL_ENEMY).count());
        assertEquals(1, snapshot.sprites().stream().filter(s -> s.kind() == EntityKind.BOSS).count());
        assertFalse(snapshot.sprites().stream().anyMatch(s -> s.kind() == EntityKind.BLOCK
                && s.variant().equals("INDESTRUCTIBLE")), "walls come from the terrain, not sprites");
        assertEquals(GameConstants.PLAYER_START_LIVES, snapshot.hud().lives());
        assertEquals(GameState.PLAYING, snapshot.state());
    }

    @Test
    void snapshotShowsExplosionTilesOnlyWhileTheBlastLasts() {
        Position bombTile = player.getPosition();
        session.handle(Command.PLACE_BOMB);

        session.tickBombsAndMap(GameConstants.NORMAL_BOMB_FUSE_SECONDS - 0.1);
        assertTrue(session.snapshot().explosionTiles().isEmpty(), "no fire before the fuse ends");

        session.tickBombsAndMap(0.1);                                   // fuse ends, blast starts
        assertTrue(session.snapshot().explosionTiles().contains(bombTile),
                "the bomb's own tile burns");

        session.tickBombsAndMap(GameConstants.EXPLOSION_DURATION_SECONDS);  // blast over
        assertTrue(session.snapshot().explosionTiles().isEmpty(), "fire is gone after 0.5 s");
    }

    @Test
    void detonateSetsOffTheRemoteBombInsteadOfAFuse() {
        player.unlockRemote();
        player.selectBombType(BombType.REMOTE);
        Position bombTile = player.getPosition();
        session.handle(Command.PLACE_BOMB);

        session.tickBombsAndMap(GameConstants.PUMPED_BOMB_FUSE_SECONDS + 1);   // no fuse: still waiting
        assertTrue(session.snapshot().explosionTiles().isEmpty(), "a remote bomb never explodes by itself");

        session.handle(Command.DETONATE);
        assertTrue(session.snapshot().explosionTiles().contains(bombTile), "DETONATE starts the blast");
    }

    @Test
    void restartIsAFreshWorldWithItsOwnEventBus() {
        GameSession again = GameSession.start(load(), new Random(7));
        assertNotEquals(world, again.world());
        assertFalse(world.events() == again.world().events());
        assertFalse(world.lock() == again.world().lock());
    }

    @Test
    void defeatedEnemyAddsItsPointsToTheHud() {
        NormalEnemy enemy = world.entitiesOf(NormalEnemy.class).get(0);
        world.events().publish(new GameEvent.EnemyDefeated(enemy));
        assertEquals(enemy.getScoreValue(), session.score());
        assertEquals(enemy.getScoreValue(), session.snapshot().hud().score());
    }
}
