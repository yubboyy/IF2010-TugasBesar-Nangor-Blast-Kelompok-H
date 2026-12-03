package com.nangorblast.enemy.boss;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.enemy.Enemy;
import com.nangorblast.map.BossArena;
import com.nangorblast.player.Player;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

/**
 * Shared boss rules (F05.3.1): 8 health, two phases, and an attack cycle of
 * warning (1 s) → active → cooldown (5 s), vulnerable only in the first 4 s of the cooldown after
 * certain attacks. A concrete boss only lists its attacks.
 *
 * <p>Pattern: Template Method + State. {@link #tick} is the fixed cycle and {@link Stage} is its
 * state; subclasses supply {@link #attacks()} and may chain one attack into another with
 * {@link #followUpAfter}.
 *
 * <p>SPEC-QUESTION(D-L1): the boss stays DORMANT until a player enters its arena, so it doesn't
 * flood the map with Hatchlings while the player is still far away.
 *
 * <p>All state is guarded by the world lock.
 */
public abstract class Boss extends Enemy {

    public enum Stage {
        /** Waiting for a player to enter the arena. */
        DORMANT,
        /** About to pick the next attack. */
        READY,
        WARNING,
        ACTIVE,
        COOLDOWN
    }

    private static final Logger log = LoggerFactory.getLogger(Boss.class);

    private final BossArena arena;
    private final Random random;
    private final BossStats stats;
    private Direction facing = Direction.DOWN;
    private int phase = 1;
    private Stage stage = Stage.DORMANT;
    private double stageSecondsLeft;
    private double stageSecondsElapsed;
    private BossAttack currentAttack;
    private BossAttack lastAttack;
    private AttackPlan plan;
    private DamageSource attackHit;
    private boolean vulnerableAfterCurrentAttack;
    // Every activation that did damage, not just the last: overlapping explosions hit on alternate ticks.
    private final Set<Long> hitActivationIds = new HashSet<>();

    protected Boss(Position spawn, int maxHealth, int scoreValue, double speedTilesPerSecond,
                   BossArena arena, Random random, WorldMutator world) {
        this(spawn, scoreValue, speedTilesPerSecond, arena, random, world, new BossStats(maxHealth,
                GameConstants.BOSS_WARNING_SECONDS, GameConstants.BOSS_VULNERABLE_SECONDS, true));
    }

    /** @param stats health, warning and vulnerable window for the chosen level (X-05) */
    protected Boss(Position spawn, int scoreValue, double speedTilesPerSecond, BossArena arena, Random random,
                   WorldMutator world, BossStats stats) {
        super(spawn, stats.maxHealth(), scoreValue, speedTilesPerSecond, world);
        this.arena = Objects.requireNonNull(arena, "arena");
        this.random = Objects.requireNonNull(random, "random");
        this.stats = stats;
    }

    public BossStats getStats() {
        return stats;
    }

    /** Every attack this boss knows, in both phases. Each attack reads the phase itself. */
    protected abstract List<BossAttack> attacks();

    /** Attack that starts right after {@code finished} instead of a cooldown, if any. */
    protected Optional<BossAttack> followUpAfter(BossAttack finished) {
        return Optional.empty();
    }

    @Override
    public EntityKind kind() {
        return EntityKind.BOSS;
    }

    @Override
    public final void tick(double deltaSeconds) {
        if (!isActive()) {
            return;
        }
        if (stage == Stage.DORMANT && anyLivingPlayerInArena()) {
            stage = Stage.READY;
            log.info("{} engages the player", this);
        }
        if (stage != Stage.DORMANT) {
            runCycle(deltaSeconds);
        }
        boolean travelling = stage == Stage.ACTIVE && !currentAttack.allowsContactDamageWhileActive();
        if (!travelling) {
            hurtPlayersOnMyTile();
        }
    }

    /**
     * Bombs only hurt the boss while it is vulnerable (F05.3.1.4–5). Normal/Remote deal 1, Pumped 2,
     * as carried by {@link DamageSource#bossDamage()}. One explosion hits once, even though it lasts
     * several ticks.
     */
    @Override
    public boolean takeDamage(DamageSource source) {
        boolean ignored = !isActive() || !isVulnerable() || source.bossDamage() <= 0
                || hitActivationIds.contains(source.activationId());
        if (ignored) {
            return false;
        }
        hitActivationIds.add(source.activationId());
        int healthLeft = loseHealth(source.bossDamage());
        world.events().publish(new GameEvent.BossDamaged(this, healthLeft));
        if (healthLeft == 0) {
            deactivate();
            world.events().publish(new GameEvent.BossDefeated(this));
            log.info("{} defeated", this);
        } else if (phase == 1 && healthLeft <= stats.phaseTwoHealth()) {
            phase = 2;
            log.info("{} enters phase 2 with {} health", this, healthLeft);
        }
        return true;
    }

    public boolean isVulnerable() {
        return stage == Stage.COOLDOWN && vulnerableAfterCurrentAttack
                && stageSecondsElapsed < stats.vulnerableSeconds() - GameConstants.TIME_EPSILON_SECONDS;
    }

    /**
     * Test cheat (X-05): starts a cooldown that leaves the boss vulnerable right now, as if it had just
     * finished a Scythe Swipe. Any attack in progress is dropped, and the normal cycle goes on afterwards.
     */
    public void openVulnerableWindow() {
        if (!isActive()) {
            return;
        }
        vulnerableAfterCurrentAttack = true;
        enterStage(Stage.COOLDOWN, GameConstants.BOSS_COOLDOWN_SECONDS);
        log.info("{} made vulnerable by a cheat", this);
    }

    /** Tiles to draw as {@code !} (F05.3.1.4). Empty outside the warning. */
    @Override
    public Set<Position> warningTiles() {
        return stage == Stage.WARNING ? plan.zone() : Set.of();
    }

    /** Tiles being hit right now. Empty unless an attack that hurts is active. */
    @Override
    public Set<Position> activeAttackTiles() {
        return stage == Stage.ACTIVE && currentAttack.hurtsPlayersInZone() ? plan.zone() : Set.of();
    }

    public Stage getStage() {
        return stage;
    }

    public int getPhase() {
        return phase;
    }

    public Direction getFacing() {
        return facing;
    }

    public BossArena getArena() {
        return arena;
    }

    /** Name of the attack in warning or active, or empty. Handy for the HUD and logs. */
    public Optional<String> currentAttackName() {
        boolean attacking = stage == Stage.WARNING || stage == Stage.ACTIVE;
        return attacking ? Optional.of(currentAttack.name()) : Optional.empty();
    }

    /** A tile the boss may stand on: inside the arena, walkable, no other enemy (F05.3.1.6). */
    public boolean canEnter(Position position) {
        return arena.contains(position) && world.isWalkableFor(position, kind()) && isFreeOfOtherEnemies(position);
    }

    Random random() {
        return random;
    }

    /** Used by movement attacks (Jump Slam, Wall Crawl). */
    void relocateTo(Position position) {
        moveTo(position);
    }

    private void runCycle(double deltaSeconds) {
        double timeLeft = deltaSeconds;
        // Each pass finishes at most one stage; a 50 ms tick never needs more than a few.
        for (int pass = 0; pass < Stage.values().length * 2; pass++) {
            if (stage == Stage.READY) {
                Optional<BossAttack> next = chooseAttack();
                if (next.isEmpty()) {
                    return;
                }
                startWarning(next.get());
                continue;
            }
            double used = Math.min(timeLeft, stageSecondsLeft);
            timeLeft -= used;
            stageSecondsLeft -= used;
            stageSecondsElapsed += used;
            if (stage == Stage.ACTIVE) {
                applyActiveAttack();
            }
            if (stageSecondsLeft > GameConstants.TIME_EPSILON_SECONDS) {
                return;
            }
            finishStage();
        }
    }

    /** Random among usable attacks, never the previous one if another is usable (F05.3.1.2–3). */
    private Optional<BossAttack> chooseAttack() {
        List<BossAttack> usable = new ArrayList<>();
        for (BossAttack attack : attacks()) {
            if (attack.isUsable(this, world)) {
                usable.add(attack);
            }
        }
        List<BossAttack> candidates = new ArrayList<>(usable);
        candidates.remove(lastAttack);
        if (candidates.isEmpty()) {
            candidates = usable;
        }
        if (candidates.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(candidates.get(random.nextInt(candidates.size())));
    }

    private void startWarning(BossAttack attack) {
        currentAttack = attack;
        plan = attack.lockTarget(this, world);
        facing = plan.facing();
        enterStage(Stage.WARNING, stats.warningSeconds());
        log.debug("{} warns {} on {}", this, attack.name(), plan.zone());
    }

    private void finishStage() {
        switch (stage) {
            case WARNING -> {
                enterStage(Stage.ACTIVE, currentAttack.activeSeconds(phase));
                attackHit = DamageSource.newActivation(DamageType.BOSS_ATTACK, 0);
                currentAttack.onActivate(this, plan, world);
                applyActiveAttack();
            }
            case ACTIVE -> {
                lastAttack = currentAttack;
                Optional<BossAttack> followUp = followUpAfter(currentAttack);
                if (followUp.isPresent()) {
                    startWarning(followUp.get());
                } else {
                    vulnerableAfterCurrentAttack = currentAttack.makesBossVulnerable();
                    enterStage(Stage.COOLDOWN, GameConstants.BOSS_COOLDOWN_SECONDS);
                }
            }
            case COOLDOWN -> {
                vulnerableAfterCurrentAttack = false;
                stage = Stage.READY;
            }
            case DORMANT, READY -> throw new IllegalStateException("Stage " + stage + " has no timer");
        }
    }

    private void enterStage(Stage next, double seconds) {
        stage = next;
        stageSecondsLeft = seconds;
        stageSecondsElapsed = 0;
    }

    private void applyActiveAttack() {
        currentAttack.whileActive(this, plan, stageSecondsElapsed, world);
        if (!currentAttack.hurtsPlayersInZone()) {
            return;
        }
        for (Position tile : plan.zone()) {
            for (Player player : livingPlayersAt(tile)) {
                player.takeDamage(attackHit);
            }
        }
    }

    private boolean anyLivingPlayerInArena() {
        for (Player player : world.entitiesOf(Player.class)) {
            if (!player.isOutOfLives() && arena.contains(player.getPosition())) {
                return true;
            }
        }
        return false;
    }
}
