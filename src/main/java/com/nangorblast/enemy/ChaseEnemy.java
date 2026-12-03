package com.nangorblast.enemy;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;

import java.util.List;

/**
 * A Normal Enemy with two modes (F05.2.2–5): PATROL while every player is more than 3 tiles away,
 * CHASE as soon as one comes within 3 tiles. When the player gets away again it walks back to its
 * patrol route.
 *
 * <p>Pattern: State. The mode is checked every tick and picks which movement strategy to use.
 */
public class ChaseEnemy extends NormalEnemy {

    public enum Mode {
        PATROL,
        CHASE
    }

    private final PatrolMovement patrol;
    private final ChaseMovement chase = new ChaseMovement();
    private final int chaseRangeTiles;
    private Mode mode = Mode.PATROL;

    public ChaseEnemy(Position spawn, List<Position> patrolRoute, WorldMutator world) {
        this(spawn, patrolRoute, EnemyStats.STANDARD, world);
    }

    /** @param stats walking speed and detection range for the chosen difficulty (X-05) */
    public ChaseEnemy(Position spawn, List<Position> patrolRoute, EnemyStats stats, WorldMutator world) {
        super(spawn, GameConstants.SCORE_NORMAL_ENEMY, stats.speedTilesPerSecond(), world);
        this.patrol = new PatrolMovement(patrolRoute, spawn);
        this.chaseRangeTiles = stats.chaseRangeTiles();
    }

    @Override
    public void tick(double deltaSeconds) {
        if (isActive()) {
            mode = playerWithinDetectionRange() ? Mode.CHASE : Mode.PATROL;
        }
        super.tick(deltaSeconds);
    }

    @Override
    protected MovementStrategy currentMovement() {
        return mode == Mode.CHASE ? chase : patrol;
    }

    public Mode getMode() {
        return mode;
    }

    public List<Position> getPatrolRoute() {
        return patrol.waypoints();
    }

    /** Tiles at which this enemy starts chasing: 3 in the spec, fewer on an easier level. */
    public int getChaseRangeTiles() {
        return chaseRangeTiles;
    }

    // D-10: "3 tiles" is grid (Manhattan) distance, walls don't block detection.
    private boolean playerWithinDetectionRange() {
        return ChaseMovement.nearestLivingPlayer(getPosition(), world)
                .map(player -> player.getPosition().manhattanDistanceTo(getPosition()) <= chaseRangeTiles)
                .orElse(false);
    }
}
