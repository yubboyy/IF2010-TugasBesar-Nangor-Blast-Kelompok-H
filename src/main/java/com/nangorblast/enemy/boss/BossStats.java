package com.nangorblast.enemy.boss;

import com.nangorblast.core.GameConstants;

/**
 * How tough a boss is on the chosen level (X-05). {@link #STANDARD} is the spec's Mantis (F05.3).
 * Phase 2 always starts at half health, as in the spec.
 *
 * @param maxHealth          health at the start, above 0
 * @param warningSeconds     how long the red "!" tiles show before an attack lands, above 0
 * @param vulnerableSeconds  how long the boss can be hurt after a Scythe Swipe or Jump Slam, at most the cooldown
 * @param summonsHatchlings  false removes the Spiderling attack, so no Hatchlings ever appear
 */
public record BossStats(int maxHealth, double warningSeconds, double vulnerableSeconds, boolean summonsHatchlings) {

    public static final BossStats STANDARD = new BossStats(GameConstants.BOSS_MAX_HEALTH,
            GameConstants.BOSS_WARNING_SECONDS, GameConstants.BOSS_VULNERABLE_SECONDS, true);

    public BossStats {
        if (maxHealth <= 0) {
            throw new IllegalArgumentException("health must be positive: " + maxHealth);
        }
        if (!(warningSeconds > 0)) {
            throw new IllegalArgumentException("warning must be positive: " + warningSeconds);
        }
        if (!(vulnerableSeconds > 0) || vulnerableSeconds > GameConstants.BOSS_COOLDOWN_SECONDS) {
            throw new IllegalArgumentException("vulnerable window must fit in the cooldown: " + vulnerableSeconds);
        }
    }

    /** Health at which phase 2 starts: half, rounded down (4 of 8 in the spec). */
    public int phaseTwoHealth() {
        return maxHealth / 2;
    }
}
