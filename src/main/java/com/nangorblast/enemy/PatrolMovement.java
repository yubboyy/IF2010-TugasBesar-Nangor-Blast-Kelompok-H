package com.nangorblast.enemy;

import com.nangorblast.core.Direction;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldView;

import java.util.List;
import java.util.Optional;

/**
 * Walks a fixed patrol route: waypoint 1 → 2 → … → last → back to 1, forever (F05.2.1).
 * The path between two waypoints is found with {@link PathFinder}, so the route only needs the
 * corners, and the enemy walks around a bomb that was placed on its way.
 *
 * <p>Also used by a Chase Enemy in PATROL mode. Because it always heads for the current waypoint,
 * a Chase Enemy that lost the player walks back to its route by itself (F05.2.5).
 *
 * <p>A route may go back and forth (A, B, C, B) because waypoints are followed by index. If the
 * spawn tile is on the route, the walk continues from there instead of going to the first waypoint.
 *
 * <p>One instance per enemy: it remembers which waypoint is next.
 */
public final class PatrolMovement implements MovementStrategy {

    private final List<Position> waypoints;
    private int nextWaypoint;

    /**
     * @param waypoints at least one tile; normally read from config/ (M-05)
     * @param spawn     where the enemy starts; if it is on the route, patrolling starts there
     */
    public PatrolMovement(List<Position> waypoints, Position spawn) {
        if (waypoints.isEmpty()) {
            throw new IllegalArgumentException("A patrol route needs at least one waypoint");
        }
        this.waypoints = List.copyOf(waypoints);
        this.nextWaypoint = Math.max(0, this.waypoints.indexOf(spawn));
    }

    @Override
    public Optional<Direction> nextStep(NormalEnemy self, WorldView world) {
        if (self.getPosition().equals(currentTarget())) {
            nextWaypoint = (nextWaypoint + 1) % waypoints.size();
        }
        return PathFinder.firstStepToward(self.getPosition(), currentTarget(), self::canEnter);
    }

    /** The waypoint the enemy is walking to. */
    public Position currentTarget() {
        return waypoints.get(nextWaypoint);
    }

    public List<Position> waypoints() {
        return waypoints;
    }
}
