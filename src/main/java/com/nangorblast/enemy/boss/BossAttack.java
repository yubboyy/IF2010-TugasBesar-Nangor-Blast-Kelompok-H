package com.nangorblast.enemy.boss;

import com.nangorblast.core.WorldMutator;
import com.nangorblast.core.WorldView;

/**
 * One boss attack. {@link Boss} runs the same cycle for every attack (warning → active →
 * cooldown); each attack only describes its own area, duration, and side effects.
 * Adding an attack means adding a class, not changing Boss (Open/Closed).
 *
 * <p>Pattern: Strategy.
 */
public interface BossAttack {

    String name();

    /** Can this attack be chosen now, given range and situation (F05.3.1.2)? */
    boolean isUsable(Boss boss, WorldView world);

    /** Locks direction, target, and area at the start of the warning (F05.3.1.5). */
    AttackPlan lockTarget(Boss boss, WorldView world);

    /** How long the attack stays active after the warning. */
    double activeSeconds(int phase);

    /** True if the boss is vulnerable during the first 4 s of the cooldown after this attack (F05.3.1.4). */
    boolean makesBossVulnerable();

    /** True if players standing in the zone while active lose a life (F05.3.1.6). */
    boolean hurtsPlayersInZone();

    /** False while the boss is travelling and must not deal contact damage (Wall Crawl). */
    default boolean allowsContactDamageWhileActive() {
        return true;
    }

    /** Runs once when the warning ends and the attack becomes active. */
    default void onActivate(Boss boss, AttackPlan plan, WorldMutator world) {
    }

    /** Runs every tick while active, with the time since activation. */
    default void whileActive(Boss boss, AttackPlan plan, double activeSecondsElapsed, WorldMutator world) {
    }
}
