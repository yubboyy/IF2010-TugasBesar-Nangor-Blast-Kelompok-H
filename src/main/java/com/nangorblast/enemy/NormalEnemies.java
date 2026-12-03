package com.nangorblast.enemy;

import com.nangorblast.core.WorldMutator;
import com.nangorblast.map.NormalEnemySetup;

/**
 * Turns one configured enemy from the map loader into a real Normal Enemy (F05.2, M-05).
 * Fits the map package's {@code EntityFactory.NormalEnemyCreator}:
 * {@code setup -> NormalEnemies.create(setup, world)}.
 *
 * <p>The route is walked tile by tile in the order {@code PatrolRoute.tiles()} gives, starting at
 * the spawn's place on it, as the map package recommends.
 */
public final class NormalEnemies {

    private NormalEnemies() {
    }

    /** An enemy with the spec's speed and detection range. */
    public static NormalEnemy create(NormalEnemySetup setup, WorldMutator world) {
        return create(setup, EnemyStats.STANDARD, world);
    }

    /** An enemy with the speed and detection range of the chosen difficulty (X-05). */
    public static NormalEnemy create(NormalEnemySetup setup, EnemyStats stats, WorldMutator world) {
        return switch (setup.behaviour()) {
            case PATROL -> new PatrolEnemy(setup.spawn(), setup.route().tiles(), stats, world);
            case CHASE -> new ChaseEnemy(setup.spawn(), setup.route().tiles(), stats, world);
        };
    }
}
