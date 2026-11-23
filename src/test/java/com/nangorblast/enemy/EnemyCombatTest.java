package com.nangorblast.enemy;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EnemyCombatTest {

    private static final double STEP_SECONDS = 1.0 / GameConstants.NORMAL_ENEMY_SPEED_TILES_PER_SECOND;

    private final InMemoryWorld world = new InMemoryWorld();
    private final List<GameEvent.EnemyDefeated> defeated = new ArrayList<>();

    EnemyCombatTest() {
        world.events().subscribe(GameEvent.EnemyDefeated.class, defeated::add);
    }

    @Test
    void takeDamage_explosion_defeatsEnemyAndPublishesEvent() {
        PatrolEnemy enemy = patrolEnemy(new Position(2, 2), new Position(2, 2));

        boolean hit = enemy.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1));

        assertTrue(hit);
        assertFalse(enemy.isActive());
        assertEquals(1, defeated.size());
        assertSame(enemy, defeated.get(0).enemy());
    }

    @Test
    void takeDamage_bossAttackOrContact_isIgnored() {
        PatrolEnemy enemy = patrolEnemy(new Position(2, 2), new Position(2, 2));

        assertFalse(enemy.takeDamage(DamageSource.newActivation(DamageType.BOSS_ATTACK, 0)));
        assertFalse(enemy.takeDamage(DamageSource.newActivation(DamageType.ENEMY_CONTACT, 0)));

        assertTrue(enemy.isActive());
    }

    @Test
    void takeDamage_alreadyDefeated_publishesNoSecondEvent() {
        PatrolEnemy enemy = patrolEnemy(new Position(2, 2), new Position(2, 2));
        enemy.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1));

        boolean secondHit = enemy.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1));

        assertFalse(secondHit);
        assertEquals(1, defeated.size());
    }

    @Test
    void tick_enemyStepsOntoPlayer_playerLosesOneLife() {
        Player player = player(new Position(3, 2));
        patrolEnemy(new Position(2, 2), new Position(3, 2)).tick(STEP_SECONDS);

        assertEquals(GameConstants.PLAYER_START_LIVES - 1, player.getLives());
    }

    @Test
    void tick_enemyStaysOnPlayer_hitsOnlyOncePerContact() {
        Player player = player(new Position(3, 2));
        PatrolEnemy enemy = patrolEnemy(new Position(2, 2), new Position(3, 2));

        for (int i = 0; i < 40; i++) {
            enemy.tick(STEP_SECONDS / 4);
        }

        assertEquals(GameConstants.PLAYER_START_LIVES - 1, player.getLives());
    }

    @Test
    void tick_contactAgainAfterSeparating_hitsAgain() {
        Player player = player(new Position(3, 2));
        PatrolEnemy enemy = patrolEnemy(new Position(2, 2), new Position(3, 2), new Position(2, 2));

        for (int i = 0; i < 3; i++) {
            enemy.tick(STEP_SECONDS);  // onto the player, back off, onto the player again
            player.tick(GameConstants.RESPAWN_INVULNERABILITY_SECONDS + 0.1); // let the 1.5 s invulnerability pass
        }

        assertEquals(GameConstants.PLAYER_START_LIVES - 2, player.getLives());
    }

    @Test
    void tick_followsPlayerToTheRespawnTile_isANewContact() {
        Player player = player(new Position(3, 2));
        PatrolEnemy enemy = patrolEnemy(new Position(2, 2), new Position(3, 2), new Position(4, 2));
        enemy.tick(STEP_SECONDS);                        // first contact costs a life

        player.respawnAt(new Position(4, 2));
        enemy.tick(STEP_SECONDS);                        // follows at once, while the player is invulnerable
        player.tick(GameConstants.RESPAWN_INVULNERABILITY_SECONDS + 0.1);
        enemy.tick(0.01);

        assertEquals(GameConstants.PLAYER_START_LIVES - 2, player.getLives());
    }

    @Test
    void tick_defeatedEnemy_neitherMovesNorHurts() {
        Player player = player(new Position(3, 2));
        PatrolEnemy enemy = patrolEnemy(new Position(2, 2), new Position(3, 2));
        enemy.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1));

        enemy.tick(STEP_SECONDS);

        assertEquals(new Position(2, 2), enemy.getPosition());
        assertEquals(GameConstants.PLAYER_START_LIVES, player.getLives());
    }

    private PatrolEnemy patrolEnemy(Position spawn, Position... route) {
        PatrolEnemy enemy = new PatrolEnemy(spawn, List.of(route), world);
        world.add(enemy);
        return enemy;
    }

    private Player player(Position at) {
        Player player = new Player(at);
        world.add(player);
        return player;
    }
}
