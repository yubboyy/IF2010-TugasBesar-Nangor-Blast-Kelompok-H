package com.nangorblast.enemy.boss;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.enemy.Hatchling;
import com.nangorblast.enemy.TestBlock;
import com.nangorblast.map.BossArena;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;

import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Mantis' four attacks (F05.3.5) and how they stop at blocks (F05.3.1.8). */
class MantisAttackTest {

    private static final BossArena ARENA = new BossArena(new Position(5, 6), new Position(12, 8));
    private static final Position BOSS_SPAWN = new Position(9, 7);

    private final InMemoryWorld world = new InMemoryWorld();
    private final Player player = new Player(new Position(10, 7));
    private final Mantis mantis = new Mantis(BOSS_SPAWN, ARENA, new Random(3), world);

    MantisAttackTest() {
        world.add(player);
        world.add(mantis);
    }

    @Test
    void scytheSwipe_phaseOne_hitsThreeTilesAcrossTheFront() {
        Set<Position> zone = ScytheSwipe.zone(BOSS_SPAWN, Direction.RIGHT, 1, world);

        assertEquals(Set.of(new Position(10, 6), new Position(10, 7), new Position(10, 8)), zone);
    }

    @Test
    void scytheSwipe_phaseTwo_hitsThreeWideTwoDeep() {
        Set<Position> zone = ScytheSwipe.zone(BOSS_SPAWN, Direction.RIGHT, 2, world);

        assertEquals(6, zone.size());
        assertTrue(zone.contains(new Position(11, 7)));
    }

    @Test
    void scytheSwipe_blockInFront_stopsThatColumn() {
        world.add(new TestBlock(new Position(10, 7)));

        Set<Position> zone = ScytheSwipe.zone(BOSS_SPAWN, Direction.RIGHT, 2, world);

        assertFalse(zone.contains(new Position(10, 7)));
        assertFalse(zone.contains(new Position(11, 7)));
        assertEquals(4, zone.size());
    }

    @Test
    void scytheSwipe_usableOnlyWhenPlayerIsInReach() {
        ScytheSwipe swipe = new ScytheSwipe();
        assertTrue(swipe.isUsable(mantis, world));

        player.respawnAt(new Position(12, 7));

        assertFalse(swipe.isUsable(mantis, world));
    }

    @Test
    void scytheSwipe_lockTarget_facesThePlayer() {
        player.respawnAt(new Position(9, 6));

        AttackPlan plan = new ScytheSwipe().lockTarget(mantis, world);

        assertEquals(Direction.UP, plan.facing());
        assertTrue(plan.zone().contains(new Position(9, 6)));
    }

    @Test
    void jumpSlam_phaseOne_hitsThreeByThreeAroundThePlayer() {
        player.respawnAt(new Position(6, 7));

        AttackPlan plan = new JumpSlam().lockTarget(mantis, world);

        assertEquals(new Position(6, 7), plan.target());
        assertEquals(9, plan.zone().size());
    }

    @Test
    void jumpSlam_blockInsideSquare_isNotHit() {
        player.respawnAt(new Position(6, 7));
        world.add(new TestBlock(new Position(7, 7)));

        AttackPlan plan = new JumpSlam().lockTarget(mantis, world);

        assertFalse(plan.zone().contains(new Position(7, 7)));
        assertEquals(8, plan.zone().size());
    }

    @Test
    void jumpSlam_targetIsClampedIntoArena() {
        player.respawnAt(new Position(6, 3));

        AttackPlan plan = new JumpSlam().lockTarget(mantis, world);

        assertEquals(new Position(6, 6), plan.target());
    }

    @Test
    void jumpSlam_onActivate_landsOnLockedTargetEvenIfPlayerMoved() {
        player.respawnAt(new Position(6, 7));
        JumpSlam slam = new JumpSlam();
        AttackPlan plan = slam.lockTarget(mantis, world);
        player.respawnAt(new Position(12, 8));

        slam.onActivate(mantis, plan, world);

        assertEquals(new Position(6, 7), mantis.getPosition());
    }

    @Test
    void jumpSlam_phaseTwo_hitsFiveByFive() {
        forcePhaseTwo();
        player.respawnAt(new Position(8, 7));

        AttackPlan plan = new JumpSlam().lockTarget(mantis, world);

        assertEquals(25, plan.zone().size());
    }

    @Test
    void spiderling_phaseOne_summonsThreeHatchlingsOnEmptyTiles() {
        Spiderling spiderling = new Spiderling();
        AttackPlan plan = spiderling.lockTarget(mantis, world);

        spiderling.onActivate(mantis, plan, world);

        assertEquals(3, world.entitiesOf(Hatchling.class).size());
        for (Hatchling hatchling : world.entitiesOf(Hatchling.class)) {
            assertEquals(1, world.entitiesAt(hatchling.getPosition()).size());
        }
    }

    @Test
    void spiderling_phaseTwo_summonsFour() {
        forcePhaseTwo();
        int before = world.entitiesOf(Hatchling.class).size();  // the fight may already have summoned some
        Spiderling spiderling = new Spiderling();

        spiderling.onActivate(mantis, spiderling.lockTarget(mantis, world), world);

        assertEquals(before + 4, world.entitiesOf(Hatchling.class).size());
    }

    @Test
    void spiderling_enoughHatchlingsAlive_isNotUsable() {
        Spiderling spiderling = new Spiderling();
        spiderling.onActivate(mantis, spiderling.lockTarget(mantis, world), world);

        assertFalse(spiderling.isUsable(mantis, world));
    }

    @Test
    void spiderling_doesNotHurtOrMakeVulnerable() {
        Spiderling spiderling = new Spiderling();

        assertFalse(spiderling.hurtsPlayersInZone());
        assertFalse(spiderling.makesBossVulnerable());
    }

    @Test
    void wallCrawl_movesToATileNextToTheArenaWallWithinOneSecond() {
        WallCrawl crawl = new WallCrawl();
        AttackPlan plan = crawl.lockTarget(mantis, world);
        crawl.onActivate(mantis, plan, world);

        crawl.whileActive(mantis, plan, GameConstants.MANTIS_WALL_CRAWL_SECONDS, world);

        assertEquals(plan.target(), mantis.getPosition());
        assertTrue(WallCrawl.isOnArenaEdge(ARENA, mantis.getPosition()));
        assertFalse(crawl.allowsContactDamageWhileActive());
    }

    @Test
    void wallCrawl_followUp_isScytheSwipeOnlyInPhaseTwo() {
        BossAttack crawl = mantis.attacks().stream().filter(WallCrawl.class::isInstance).findFirst().orElseThrow();
        assertTrue(mantis.followUpAfter(crawl).isEmpty());

        forcePhaseTwo();

        assertTrue(mantis.followUpAfter(crawl).orElseThrow() instanceof ScytheSwipe);
    }

    @Test
    void vulnerableAttacks_areScytheSwipeAndJumpSlamOnly() {
        for (BossAttack attack : mantis.attacks()) {
            boolean expected = attack instanceof ScytheSwipe || attack instanceof JumpSlam;
            assertEquals(expected, attack.makesBossVulnerable(), attack.name());
        }
    }

    @Test
    void mantis_fullFight_reachesPhaseTwoAndIsDefeated() {
        forcePhaseTwo();
        assertEquals(2, mantis.getPhase());

        damageWhenVulnerable(GameConstants.BOSS_PHASE_TWO_HEALTH);

        assertFalse(mantis.isActive());
    }

    /** Plays the real attack cycle and drops Pumped Bombs during vulnerability until health is 4. */
    private void forcePhaseTwo() {
        damageWhenVulnerable(GameConstants.BOSS_MAX_HEALTH - GameConstants.BOSS_PHASE_TWO_HEALTH);
    }

    private void damageWhenVulnerable(int totalDamage) {
        int dealt = 0;
        for (int tick = 0; tick < 20_000 && dealt < totalDamage; tick++) {
            player.addLife();  // keep the test player alive through the attacks
            mantis.tick(0.05);
            if (mantis.isVulnerable()) {
                mantis.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION,
                        GameConstants.BOSS_DAMAGE_PUMPED_BOMB));
                dealt += GameConstants.BOSS_DAMAGE_PUMPED_BOMB;
            }
        }
        assertTrue(dealt >= totalDamage, "Mantis never became vulnerable often enough");
    }
}
