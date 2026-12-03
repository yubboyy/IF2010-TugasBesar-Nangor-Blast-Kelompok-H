package com.nangorblast.enemy;

import com.nangorblast.core.GameConstants;

/**
 * How fast a Normal Enemy walks and how close a player must come before a Chase Enemy starts chasing.
 * The difficulty levels (X-05) pick these; {@link #STANDARD} holds the values from the spec (F05.2).
 *
 * @param speedTilesPerSecond walking speed, above 0
 * @param chaseRangeTiles Manhattan distance at which a Chase Enemy switches to CHASE, 0 or more
 */
public record EnemyStats(double speedTilesPerSecond, int chaseRangeTiles) {

    /** The spec's Normal Enemy: 2.5 tiles/s (D-09) and a 3-tile detection range (F05.2.2). */
    public static final EnemyStats STANDARD = new EnemyStats(
            GameConstants.NORMAL_ENEMY_SPEED_TILES_PER_SECOND, GameConstants.CHASE_DETECTION_RANGE_TILES);

    public EnemyStats {
        if (!(speedTilesPerSecond > 0)) {
            throw new IllegalArgumentException("speed must be positive: " + speedTilesPerSecond);
        }
        if (chaseRangeTiles < 0) {
            throw new IllegalArgumentException("chase range must not be negative: " + chaseRangeTiles);
        }
    }
}
