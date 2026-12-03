package com.nangorblast.enemy.boss;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.Position;
import com.nangorblast.enemy.Hatchling;
import com.nangorblast.map.BossArena;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Mantis built with the stats of an easier or harder level (X-05). */
class BossStatsTest {

    private static final BossArena ARENA = new BossArena(new Position(5, 6), new Position(12, 8));
    private static final BossStats NO_HATCHLINGS = new BossStats(4, 1.5, 5.0, false);

    private final InMemoryWorld world = new InMemoryWorld();
    private final Player player = new Player(new Position(10, 7));

    @Test
    void withoutHatchlings_mantisNeverCallsAny() {
        Mantis mantis = mantis(NO_HATCHLINGS);

        for (int tick = 0; tick < 4000; tick++) {  // 200 s of fighting
            player.addLife();
            mantis.tick(0.05);
        }

        assertTrue(world.entitiesOf(Hatchling.class).isEmpty());
        assertFalse(mantis.attacks().stream().anyMatch(Spiderling.class::isInstance));
    }

    @Test
    void standardMantis_stillKnowsSpiderling() {
        assertTrue(mantis(BossStats.STANDARD).attacks().stream().anyMatch(Spiderling.class::isInstance));
    }

    @Test
    void healthAndPhaseTwo_followTheStats() {
        Mantis mantis = mantis(NO_HATCHLINGS);
        assertEquals(4, mantis.getHealth());

        mantis.openVulnerableWindow();
        mantis.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 2));

        assertEquals(2, mantis.getPhase(), "phase 2 at half health");
    }

    @Test
    void longerVulnerableWindow_lastsAsLongAsTheStatsSay() {
        Mantis mantis = mantis(NO_HATCHLINGS);
        mantis.openVulnerableWindow();

        mantis.tick(4.5);  // past the spec's 4 s

        assertTrue(mantis.isVulnerable());
    }

    private Mantis mantis(BossStats stats) {
        Mantis mantis = new Mantis(new Position(9, 7), ARENA, new Random(3), world, stats);
        world.add(player);
        world.add(mantis);
        return mantis;
    }
}
