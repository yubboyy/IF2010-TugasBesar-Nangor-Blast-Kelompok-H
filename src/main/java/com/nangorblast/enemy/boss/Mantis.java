package com.nangorblast.enemy.boss;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.map.BossArena;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * White Glacier's boss (F05.3.5). Four attacks: Scythe Swipe, Jump Slam, Spiderling, Wall Crawl.
 * Vulnerable after Scythe Swipe or Jump Slam. In phase 2 a Wall Crawl is followed straight away by
 * a Scythe Swipe toward the player; that swipe also leaves Mantis vulnerable (Q6, interim yes).
 */
public class Mantis extends Boss {

    private final ScytheSwipe scytheSwipe = new ScytheSwipe();
    private final WallCrawl wallCrawl = new WallCrawl();
    private final List<BossAttack> attacks;

    /**
     * @param arena  read from config/ by the map loader (Q5)
     * @param random injected so tests can fix the attack order with a seed (D-18)
     */
    public Mantis(Position spawn, BossArena arena, Random random, WorldMutator world) {
        this(spawn, arena, random, world, BossStats.STANDARD);
    }

    /** @param stats the chosen level (X-05); without Hatchlings Mantis never uses Spiderling */
    public Mantis(Position spawn, BossArena arena, Random random, WorldMutator world, BossStats stats) {
        super(spawn, GameConstants.SCORE_BOSS, GameConstants.MANTIS_SPEED_TILES_PER_SECOND, arena, random, world,
                stats);
        attacks = stats.summonsHatchlings()
                ? List.of(scytheSwipe, new JumpSlam(), new Spiderling(), wallCrawl)
                : List.of(scytheSwipe, new JumpSlam(), wallCrawl);
    }

    @Override
    protected List<BossAttack> attacks() {
        return attacks;
    }

    @Override
    protected Optional<BossAttack> followUpAfter(BossAttack finished) {
        if (finished == wallCrawl && getPhase() == 2) {
            return Optional.of(scytheSwipe);
        }
        return Optional.empty();
    }
}
