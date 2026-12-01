package com.nangorblast.score;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.EventBus;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.enemy.Hatchling;
import com.nangorblast.enemy.PatrolEnemy;
import com.nangorblast.enemy.boss.Mantis;
import com.nangorblast.map.BossArena;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoreServiceTest {
    private final Position spawn = new Position(2, 2);
    private final InMemoryWorld world = new InMemoryWorld();
    private final EventBus events = world.events();
    private final ScoreService scores = new ScoreService(events);

    @Test
    void newSessionStartsAtZero() {
        assertEquals(0, scores.score());
    }

    @Test
    void enemyAndHatchlingDefeatsAddTheirPointsOnce() {
        PatrolEnemy enemy = patrol();
        Hatchling hatchling = new Hatchling(spawn, world);
        DamageSource blast = DamageSource.newActivation(DamageType.EXPLOSION, 1);

        assertTrue(enemy.takeDamage(blast));
        assertFalse(enemy.takeDamage(blast));
        assertEquals(100, scores.score());

        assertTrue(hatchling.takeDamage(blast));
        assertEquals(200, scores.score());
    }

    @Test
    void bossAddsPointsOnlyWhenDefeated() {
        Mantis mantis = mantis();

        events.publish(new GameEvent.BossDamaged(mantis, 1));
        assertEquals(0, scores.score());

        events.publish(new GameEvent.BossDefeated(mantis));
        assertEquals(500, scores.score());
    }

    @Test
    void winAddsLifeAndTimeBonusExactlyOnce() {
        events.publish(new GameEvent.EnemyDefeated(patrol()));
        events.publish(new GameEvent.BossDefeated(mantis()));
        assertEquals(600, scores.score());

        scores.awardWinBonus(2, 12);
        assertEquals(920, scores.score());

        scores.awardWinBonus(3, 50);
        assertEquals(920, scores.score());
    }

    @Test
    void playerDeathKeepsEarnedPointsWithoutAddingBonus() {
        events.publish(new GameEvent.EnemyDefeated(patrol()));
        events.publish(new GameEvent.PlayerDied(new Player(spawn)));

        assertEquals(100, scores.score());
    }

    @Test
    void restartUsesAFreshServiceAndEventBus() {
        scores.awardWinBonus(1, 1);
        EventBus restartedEvents = new EventBus();
        ScoreService restarted = new ScoreService(restartedEvents);
        assertEquals(0, restarted.score());

        restartedEvents.publish(new GameEvent.EnemyDefeated(patrol()));
        restarted.awardWinBonus(2, 0);
        assertEquals(300, restarted.score());
        assertEquals(110, scores.score());
    }

    private PatrolEnemy patrol() {
        return new PatrolEnemy(spawn, List.of(spawn), world);
    }

    private Mantis mantis() {
        return new Mantis(spawn, new BossArena(new Position(1, 1), new Position(5, 5)), new Random(0), world);
    }
}
