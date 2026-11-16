package com.nangorblast.enemy;

import com.nangorblast.core.Direction;
import com.nangorblast.core.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Breadth-first search on the 14 × 10 grid (D-11). The map is tiny, so a full search per step is
 * cheap and always finds the shortest path around blocks and bombs.
 *
 * <p>Neighbours are visited in {@link Direction} order, so equal-length paths are chosen the same
 * way every time. That keeps enemy movement and tests deterministic.
 */
public final class PathFinder {

    private PathFinder() {
    }

    /** First step of a shortest path, or empty if already there or the goal can't be reached. */
    public static Optional<Direction> firstStepToward(Position from, Position goal, Predicate<Position> canEnter) {
        List<Position> path = shortestPath(from, goal, canEnter);
        if (path.isEmpty()) {
            return Optional.empty();
        }
        return directionBetween(from, path.get(0));
    }

    /**
     * Tiles to walk from {@code from} to {@code goal}, excluding {@code from} and including
     * {@code goal}. Empty if {@code from} equals {@code goal} or no path exists.
     */
    public static List<Position> shortestPath(Position from, Position goal, Predicate<Position> canEnter) {
        Map<Position, Position> cameFrom = searchFrom(from, canEnter);
        if (from.equals(goal) || !cameFrom.containsKey(goal)) {
            return List.of();
        }
        return pathTo(goal, from, cameFrom);
    }

    /** Every tile reachable from {@code from}, mapped to the tile it was reached from. */
    public static Map<Position, Position> searchFrom(Position from, Predicate<Position> canEnter) {
        Map<Position, Position> cameFrom = new HashMap<>();
        Queue<Position> frontier = new ArrayDeque<>();
        cameFrom.put(from, from);
        frontier.add(from);
        while (!frontier.isEmpty()) {
            Position current = frontier.remove();
            for (Direction direction : Direction.values()) {
                Position next = current.step(direction);
                if (next.isInsideMap() && !cameFrom.containsKey(next) && canEnter.test(next)) {
                    cameFrom.put(next, current);
                    frontier.add(next);
                }
            }
        }
        return cameFrom;
    }

    /** Rebuilds the path found by {@link #searchFrom}. {@code goal} must be a key of {@code cameFrom}. */
    public static List<Position> pathTo(Position goal, Position start, Map<Position, Position> cameFrom) {
        List<Position> path = new ArrayList<>();
        for (Position at = goal; !at.equals(start); at = cameFrom.get(at)) {
            path.add(at);
        }
        Collections.reverse(path);
        return path;
    }

    /**
     * Up to {@code count} tiles closest to {@code from} (by walking distance) that pass {@code isFree}.
     * Used to place Hatchlings "on empty tiles nearby" (F05.3.5).
     */
    public static List<Position> nearestTiles(Position from, int count, Predicate<Position> canPass,
                                              Predicate<Position> isFree) {
        List<Position> found = new ArrayList<>();
        Queue<Position> frontier = new ArrayDeque<>();
        Set<Position> seen = new HashSet<>();
        frontier.add(from);
        seen.add(from);
        while (!frontier.isEmpty() && found.size() < count) {
            Position current = frontier.remove();
            if (!current.equals(from) && isFree.test(current)) {
                found.add(current);
            }
            for (Direction direction : Direction.values()) {
                Position next = current.step(direction);
                if (next.isInsideMap() && !seen.contains(next) && canPass.test(next)) {
                    seen.add(next);
                    frontier.add(next);
                }
            }
        }
        return found;
    }

    private static Optional<Direction> directionBetween(Position from, Position neighbour) {
        for (Direction direction : Direction.values()) {
            if (from.step(direction).equals(neighbour)) {
                return Optional.of(direction);
            }
        }
        return Optional.empty();
    }
}
