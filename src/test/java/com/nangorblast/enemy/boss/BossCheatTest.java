package com.nangorblast.enemy.boss;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.map.BossArena;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** {@link Boss#openVulnerableWindow()}, the test cheat of X-05. */
class BossCheatTest {

    private static final BossArena ARENA = new BossArena(new Position(5, 6), new Position(12, 8));

    private final InMemoryWorld world = new InMemoryWorld();
    private final Mantis mantis = new Mantis(new Position(9, 7), ARENA, new Random(3), world);

    BossCheatTest() {
        world.add(new Player(new Position(1, 1)));  // outside the arena, so Mantis would stay DORMANT
        world.add(mantis);
    }

    @Test
    void dormantMantis_becomesVulnerableAndTakesBombs() {
        mantis.openVulnerableWindow();

        assertEquals(Boss.Stage.COOLDOWN, mantis.getStage());
        assertTrue(mantis.isVulnerable());
        assertTrue(mantis.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION,
                GameConstants.BOSS_DAMAGE_PUMPED_BOMB)));
        assertEquals(GameConstants.BOSS_MAX_HEALTH - GameConstants.BOSS_DAMAGE_PUMPED_BOMB, mantis.getHealth());
    }

    @Test
    void window_lastsTheNormalFourSeconds() {
        mantis.openVulnerableWindow();

        mantis.tick(GameConstants.BOSS_VULNERABLE_SECONDS - 0.05);
        assertTrue(mantis.isVulnerable());
        mantis.tick(0.1);
        assertFalse(mantis.isVulnerable());
    }

    @Test
    void defeatedMantis_staysDefeated() {
        mantis.deactivate();

        mantis.openVulnerableWindow();

        assertFalse(mantis.isVulnerable());
    }
}
