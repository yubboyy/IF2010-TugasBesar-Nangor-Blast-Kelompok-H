package com.nangorblast.enemy;

import com.nangorblast.core.Direction;
import com.nangorblast.core.WorldView;

import java.util.Optional;

/**
 * Decides the next tile for a Normal Enemy. Patrol and chase are two strategies, so a Chase
 * Enemy switches behaviour by switching strategy instead of using if/else everywhere.
 *
 * <p>Pattern: Strategy.
 */
public interface MovementStrategy {

    /** @return the direction of the next step, or empty to stay on the current tile */
    Optional<Direction> nextStep(NormalEnemy self, WorldView world);
}
