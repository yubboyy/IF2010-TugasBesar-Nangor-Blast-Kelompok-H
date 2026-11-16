package com.nangorblast.enemy;

import com.nangorblast.core.Direction;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldView;
import com.nangorblast.player.Player;

import java.util.Comparator;
import java.util.Optional;

/**
 * Walks toward the nearest player that still has lives (F05.2.4). Recomputed every step, which at
 * enemy speed is less often than the 0.25 s limit from D-11.
 */
public final class ChaseMovement implements MovementStrategy {

    @Override
    public Optional<Direction> nextStep(NormalEnemy self, WorldView world) {
        return nearestLivingPlayer(self.getPosition(), world)
                .flatMap(player -> PathFinder.firstStepToward(
                        self.getPosition(), player.getPosition(), self::canEnter));
    }

    /** Closest player by grid distance, ignoring players with no lives left. */
    public static Optional<Player> nearestLivingPlayer(Position from, WorldView world) {
        return world.entitiesOf(Player.class).stream()
                .filter(player -> !player.isOutOfLives())
                .min(Comparator.comparingInt(player -> player.getPosition().manhattanDistanceTo(from)));
    }
}
