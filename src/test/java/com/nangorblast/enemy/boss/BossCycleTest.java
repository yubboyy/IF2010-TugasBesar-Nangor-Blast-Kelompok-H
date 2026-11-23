package com.nangorblast.enemy.boss;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.core.WorldView;
import com.nangorblast.map.BossArena;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The shared boss rules from F05.3.1, tested with simple fake attacks. */
class BossCycleTest {

    private static final BossArena ARENA = new BossArena(new Position(5, 6), new Position(12, 8));
    private static final Position BOSS_SPAWN = new Position(9, 7);
    private static final double TICK = 0.05;

    private final InMemoryWorld world = new InMemoryWorld();
    private final Player player = new Player(new Position(1, 1));

    BossCycleTest() {
        world.add(player);
    }

    @Test
    void newBoss_hasSpecHealthAndWaitsForPlayer() {
        TestBoss boss = boss(new FakeAttack("A", true, Set.of(new Position(1, 2))));

        boss.tick(10);

        assertEquals(GameConstants.BOSS_MAX_HEALTH, boss.getHealth());
        assertEquals(1, boss.getPhase());
        assertEquals(Boss.Stage.DORMANT, boss.getStage());
    }

    @Test
    void tick_playerEntersArena_warnsForOneSecondThenAttacks() {
        Position target = new Position(7, 7);
        TestBoss boss = boss(new FakeAttack("A", true, Set.of(target)));
        player.respawnAt(new Position(6, 6));

        boss.tick(0.5);
        assertEquals(Boss.Stage.WARNING, boss.getStage());
        assertEquals(Set.of(target), boss.warningTiles());
        boss.tick(0.49);
        assertEquals(Boss.Stage.WARNING, boss.getStage());
        boss.tick(0.01);

        assertEquals(Boss.Stage.ACTIVE, boss.getStage());
        assertTrue(boss.warningTiles().isEmpty());
        assertEquals(Set.of(target), boss.activeAttackTiles());
    }

    @Test
    void tick_afterActive_coolsDownFiveSecondsBeforeNextWarning() {
        TestBoss boss = engaged(new FakeAttack("A", true, Set.of()));
        runFor(boss, GameConstants.BOSS_WARNING_SECONDS + 1.0);
        assertEquals(Boss.Stage.COOLDOWN, boss.getStage());

        runFor(boss, GameConstants.BOSS_COOLDOWN_SECONDS - TICK);
        assertEquals(Boss.Stage.COOLDOWN, boss.getStage());
        runFor(boss, TICK);

        assertEquals(Boss.Stage.WARNING, boss.getStage());
    }

    @Test
    void isVulnerable_onlyFirstFourSecondsOfCooldownAfterVulnerableAttack() {
        TestBoss boss = engaged(new FakeAttack("A", true, Set.of()));
        runFor(boss, 2.0);  // warning + active

        assertTrue(boss.isVulnerable());
        runFor(boss, 3.95);
        assertTrue(boss.isVulnerable());
        runFor(boss, 0.1);

        assertFalse(boss.isVulnerable());
        assertEquals(Boss.Stage.COOLDOWN, boss.getStage());
    }

    @Test
    void isVulnerable_neverAfterAttackThatDoesNotGrantIt() {
        TestBoss boss = engaged(new FakeAttack("A", false, Set.of()));
        runFor(boss, 2.0);

        assertEquals(Boss.Stage.COOLDOWN, boss.getStage());
        assertFalse(boss.isVulnerable());
    }

    @Test
    void chooseAttack_neverRepeatsTheSameAttackTwiceInARow() {
        TestBoss boss = engaged(new FakeAttack("A", false, Set.of()), new FakeAttack("B", false, Set.of()),
                new FakeAttack("C", false, Set.of()));
        List<String> order = new ArrayList<>();

        for (int cycle = 0; cycle < 30; cycle++) {
            order.add(boss.currentAttackName().orElseThrow());
            runFor(boss, 7.0);  // warning 1 + active 1 + cooldown 5
        }

        for (int i = 1; i < order.size(); i++) {
            assertNotEquals(order.get(i - 1), order.get(i), "attack repeated at cycle " + i);
        }
    }

    @Test
    void chooseAttack_onlyOneUsableAttack_isAllowedToRepeat() {
        FakeAttack usable = new FakeAttack("A", false, Set.of());
        FakeAttack unusable = new FakeAttack("B", false, Set.of());
        unusable.usable = false;
        TestBoss boss = engaged(usable, unusable);

        runFor(boss, 7.0);

        assertEquals("A", boss.currentAttackName().orElseThrow());
    }

    @Test
    void activeAttack_playerInZone_losesExactlyOneLife() {
        Position playerTile = new Position(6, 6);
        player.respawnAt(playerTile);
        player.tick(2.0);  // invulnerability from respawnAt is over
        TestBoss boss = boss(new FakeAttack("A", true, Set.of(playerTile)));

        runFor(boss, 2.0);

        assertEquals(GameConstants.PLAYER_START_LIVES - 1, player.getLives());
    }

    @Test
    void activeAttack_playerOutsideZone_isUnhurt() {
        player.respawnAt(new Position(6, 6));
        TestBoss boss = boss(new FakeAttack("A", true, Set.of(new Position(7, 7))));

        runFor(boss, 2.0);

        assertEquals(GameConstants.PLAYER_START_LIVES, player.getLives());
    }

    @Test
    void takeDamage_notVulnerable_isIgnored() {
        TestBoss boss = engaged(new FakeAttack("A", true, Set.of()));

        boolean hit = boss.takeDamage(bomb(GameConstants.BOSS_DAMAGE_NORMAL_BOMB));

        assertFalse(hit);
        assertEquals(GameConstants.BOSS_MAX_HEALTH, boss.getHealth());
    }

    @Test
    void takeDamage_whileVulnerable_normalOnePumpedTwo() {
        TestBoss boss = vulnerableBoss();

        boss.takeDamage(bomb(GameConstants.BOSS_DAMAGE_NORMAL_BOMB));
        boss.takeDamage(bomb(GameConstants.BOSS_DAMAGE_PUMPED_BOMB));

        assertEquals(GameConstants.BOSS_MAX_HEALTH - 3, boss.getHealth());
    }

    @Test
    void takeDamage_sameExplosionOnTwoTicks_hitsOnce() {
        TestBoss boss = vulnerableBoss();
        DamageSource explosion = bomb(GameConstants.BOSS_DAMAGE_PUMPED_BOMB);

        boss.takeDamage(explosion);
        boss.takeDamage(explosion);

        assertEquals(GameConstants.BOSS_MAX_HEALTH - 2, boss.getHealth());
    }

    @Test
    void takeDamage_twoExplosionsOverlappingForManyTicks_eachHitsOnce() {
        TestBoss boss = vulnerableBoss();
        DamageSource first = bomb(GameConstants.BOSS_DAMAGE_NORMAL_BOMB);
        DamageSource second = bomb(GameConstants.BOSS_DAMAGE_NORMAL_BOMB);

        for (int tick = 0; tick < 10; tick++) {  // an explosion lasts 0.5 s, so 10 ticks
            boss.takeDamage(first);
            boss.takeDamage(second);
        }

        assertEquals(GameConstants.BOSS_MAX_HEALTH - 2, boss.getHealth());
    }

    @Test
    void takeDamage_reachingHalfHealth_entersPhaseTwo() {
        TestBoss boss = vulnerableBoss();
        List<GameEvent.BossDamaged> damaged = new ArrayList<>();
        world.events().subscribe(GameEvent.BossDamaged.class, damaged::add);

        boss.takeDamage(bomb(2));
        boss.takeDamage(bomb(1));
        assertEquals(1, boss.getPhase());
        boss.takeDamage(bomb(1));

        assertEquals(GameConstants.BOSS_PHASE_TWO_HEALTH, boss.getHealth());
        assertEquals(2, boss.getPhase());
        assertEquals(3, damaged.size());
    }

    @Test
    void takeDamage_lastHealth_defeatsBossAndPublishesEvent() {
        TestBoss boss = vulnerableBoss();
        List<GameEvent.BossDefeated> defeated = new ArrayList<>();
        world.events().subscribe(GameEvent.BossDefeated.class, defeated::add);

        for (int i = 0; i < GameConstants.BOSS_MAX_HEALTH / 2; i++) {
            boss.takeDamage(bomb(GameConstants.BOSS_DAMAGE_PUMPED_BOMB));
        }

        assertFalse(boss.isActive());
        assertEquals(1, defeated.size());
    }

    @Test
    void tick_playerOnBossTile_contactCostsALife() {
        player.respawnAt(BOSS_SPAWN);
        player.tick(2.0);
        TestBoss boss = boss(new FakeAttack("A", false, Set.of()));

        boss.tick(TICK);

        assertEquals(GameConstants.PLAYER_START_LIVES - 1, player.getLives());
    }

    @Test
    void tick_pausedWithZeroDelta_freezesTheCycle() {
        TestBoss boss = engaged(new FakeAttack("A", true, Set.of()));

        for (int i = 0; i < 100; i++) {
            boss.tick(0);
        }

        assertEquals(Boss.Stage.WARNING, boss.getStage());
    }

    private TestBoss boss(BossAttack... attacks) {
        TestBoss boss = new TestBoss(List.of(attacks), world);
        world.add(boss);
        return boss;
    }

    /** Boss with the player inside the arena, already in the first warning. */
    private TestBoss engaged(BossAttack... attacks) {
        player.respawnAt(new Position(6, 6));
        TestBoss boss = boss(attacks);
        boss.tick(0);
        return boss;
    }

    private TestBoss vulnerableBoss() {
        TestBoss boss = engaged(new FakeAttack("A", true, Set.of()));
        runFor(boss, 2.0);
        return boss;
    }

    private static void runFor(Boss boss, double seconds) {
        int ticks = (int) Math.round(seconds / TICK);
        for (int i = 0; i < ticks; i++) {
            boss.tick(TICK);
        }
    }

    private static DamageSource bomb(int bossDamage) {
        return DamageSource.newActivation(DamageType.EXPLOSION, bossDamage);
    }

    private static final class TestBoss extends Boss {

        private final List<BossAttack> attacks;

        TestBoss(List<BossAttack> attacks, WorldMutator world) {
            super(BOSS_SPAWN, GameConstants.BOSS_MAX_HEALTH, GameConstants.SCORE_BOSS,
                    GameConstants.MANTIS_SPEED_TILES_PER_SECOND, ARENA, new Random(7), world);
            this.attacks = attacks;
        }

        @Override
        protected List<BossAttack> attacks() {
            return attacks;
        }
    }

    /** One-second attack that hits a fixed set of tiles. */
    private static final class FakeAttack implements BossAttack {

        private final String name;
        private final boolean vulnerableAfter;
        private final Set<Position> zone;
        private boolean usable = true;

        FakeAttack(String name, boolean vulnerableAfter, Set<Position> zone) {
            this.name = name;
            this.vulnerableAfter = vulnerableAfter;
            this.zone = zone;
        }

        @Override
        public String name() {
            return name;
        }

        @Override
        public boolean isUsable(Boss boss, WorldView world) {
            return usable;
        }

        @Override
        public AttackPlan lockTarget(Boss boss, WorldView world) {
            return AttackPlan.area(Direction.DOWN, boss.getPosition(), zone);
        }

        @Override
        public double activeSeconds(int phase) {
            return 1.0;
        }

        @Override
        public boolean makesBossVulnerable() {
            return vulnerableAfter;
        }

        @Override
        public boolean hurtsPlayersInZone() {
            return true;
        }
    }
}
