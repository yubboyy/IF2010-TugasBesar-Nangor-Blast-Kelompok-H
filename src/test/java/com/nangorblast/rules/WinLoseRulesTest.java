package com.nangorblast.rules;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.enemy.Hatchling;
import com.nangorblast.enemy.PatrolEnemy;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WinLoseRulesTest {

    private static final Position EXIT = new Position(12, 1);

    private final InMemoryWorld world = new InMemoryWorld();
    private final WinLoseRules rules = new WinLoseRules(EXIT);
    private final Player player = new Player(new Position(1, 1));

    WinLoseRulesTest() {
        world.add(player);
    }

    @Test
    void check_playerAliveTimeLeftEnemiesAlive_gameContinues() {
        world.add(new PatrolEnemy(new Position(5, 5), List.of(new Position(5, 5)), world));

        assertEquals(Optional.empty(), rules.check(world));
    }

    @Test
    void check_noLivesLeft_isLose() {
        loseAllLives(player);

        assertEquals(Optional.of(GameState.LOSE), rules.check(world));
    }

    @Test
    void check_timerAtZero_isLose() {
        world.setRemainingSeconds(0);

        assertEquals(Optional.of(GameState.LOSE), rules.check(world));
    }

    @Test
    void check_onExitWithEnemyAlive_gameContinues() {
        world.add(new PatrolEnemy(new Position(5, 5), List.of(new Position(5, 5)), world));
        player.respawnAt(EXIT);

        assertEquals(Optional.empty(), rules.check(world));
    }

    @Test
    void check_onExitWithBossAlive_gameContinues() {
        world.add(standInBoss(new Position(9, 7)));
        player.respawnAt(EXIT);

        assertEquals(Optional.empty(), rules.check(world));
    }

    @Test
    void check_allDefeatedButNotOnExit_gameContinues() {
        assertEquals(Optional.empty(), rules.check(world));
    }

    @Test
    void check_allDefeatedAndOnExit_isWin() {
        PatrolEnemy enemy = new PatrolEnemy(new Position(5, 5), List.of(new Position(5, 5)), world);
        world.add(enemy);
        enemy.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1));
        player.respawnAt(EXIT);

        assertEquals(Optional.of(GameState.WIN), rules.check(world));
    }

    @Test
    void check_onExitInTheLastSecond_winBeatsTimer() {
        player.respawnAt(EXIT);
        world.setRemainingSeconds(0);

        assertEquals(Optional.of(GameState.WIN), rules.check(world));
    }

    @Test
    void check_hatchlingStillAlive_blocksWin() {
        // Follows HATCHLINGS_REQUIRED_FOR_WIN (Q2). If asistensi says no, flip the constant and this test.
        world.add(new Hatchling(new Position(5, 5), world));
        player.respawnAt(EXIT);

        assertEquals(Optional.empty(), rules.check(world));
    }

    @Test
    void check_secondPlayerStillAlive_isNotLose() {
        loseAllLives(player);
        world.add(new Player(new Position(3, 3)));

        assertEquals(Optional.empty(), rules.check(world));
    }

    @Test
    void check_paused_neverEndsTheGame() {
        loseAllLives(player);
        world.setState(GameState.PAUSED);

        assertEquals(Optional.empty(), rules.check(world));
    }

    /** Any Enemy of kind BOSS; keeps this test independent of the boss package. */
    private Enemy standInBoss(Position at) {
        return new Enemy(at, GameConstants.BOSS_MAX_HEALTH, GameConstants.SCORE_BOSS, 1.0, world) {
            @Override
            public EntityKind kind() {
                return EntityKind.BOSS;
            }

            @Override
            public boolean takeDamage(DamageSource source) {
                return false;
            }

            @Override
            public void tick(double deltaSeconds) {
            }
        };
    }

    private static void loseAllLives(Player player) {
        for (int i = 0; i < GameConstants.PLAYER_START_LIVES; i++) {
            player.tick(GameConstants.RESPAWN_INVULNERABILITY_SECONDS + 0.1); // each hit starts 1.5 s invulnerability
            player.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1));
        }
    }
}
