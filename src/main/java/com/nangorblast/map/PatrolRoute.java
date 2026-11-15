package com.nangorblast.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.nangorblast.core.Position;

/**
 * A Normal Enemy's patrol loop, read from config/ (F05.2, M-05). Waypoints are the corners of the
 * route: each one shares a row or a column with the next, and the last one leads back to the first.
 *
 * <p>A route may pass the same tile twice (a back-and-forth corridor), so enemies should walk it
 * by index: start at {@link #indexOf(Position)} and keep taking {@code tiles().get(i % size)}.
 */
public record PatrolRoute(List<Position> waypoints) {

    public PatrolRoute {
        waypoints = List.copyOf(waypoints);
        if (waypoints.isEmpty()) {
            throw new IllegalArgumentException("A patrol route needs at least one waypoint");
        }
        for (int i = 0; i < waypoints.size(); i++) {
            Position from = waypoints.get(i);
            Position to = waypoints.get((i + 1) % waypoints.size());
            if (from.x() != to.x() && from.y() != to.y()) {
                throw new IllegalArgumentException("Waypoints " + MapPositions.coordinates(from) + " and "
                        + MapPositions.coordinates(to) + " are not on the same row or column");
            }
        }
    }

    /** Every tile of the loop in walking order, starting at the first waypoint; after the last tile comes the first. */
    public List<Position> tiles() {
        List<Position> tiles = new ArrayList<>();
        for (int i = 0; i < waypoints.size(); i++) {
            addSegment(tiles, waypoints.get(i), waypoints.get((i + 1) % waypoints.size()));
        }
        if (tiles.isEmpty()) {
            tiles.add(waypoints.get(0)); // a single waypoint: the enemy stands guard there
        }
        return Collections.unmodifiableList(tiles);
    }

    public boolean contains(Position tile) {
        return tiles().contains(tile);
    }

    /** Index in {@link #tiles()} of the first visit to {@code tile}, or -1 when the route does not pass it. */
    public int indexOf(Position tile) {
        return tiles().indexOf(tile);
    }

    // Adds the tiles from `from` up to, but not including, `to`; the next segment starts at `to`.
    private static void addSegment(List<Position> tiles, Position from, Position to) {
        int stepX = Integer.signum(to.x() - from.x());
        int stepY = Integer.signum(to.y() - from.y());
        Position current = from;
        while (!current.equals(to)) {
            tiles.add(current);
            current = new Position(current.x() + stepX, current.y() + stepY);
        }
    }
}
