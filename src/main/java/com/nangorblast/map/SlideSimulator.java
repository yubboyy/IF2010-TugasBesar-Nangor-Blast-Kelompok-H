package com.nangorblast.map;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

import com.nangorblast.core.Direction;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;

/**
 * Works out where one player move ends, slides included (F07.3.4, M-03/M-04).
 *
 * <p>It does not decide what is in the way: the caller passes {@code canEnter}. In the game that is
 * the real collision check ({@code WorldView.isWalkableFor}), which already knows about blocks,
 * bombs and enemies; the map validator passes a check built from the map file alone. This keeps a
 * single place that decides what blocks movement.
 */
public final class SlideSimulator {

    // A slide on a 14 x 10 map can never visit more tiles than the map has; past that a rule is looping.
    private static final int MAX_TILES_PER_MOVE = GameConstants.MAP_WIDTH * GameConstants.MAP_HEIGHT;

    private final TerrainRule terrain;

    public SlideSimulator(TerrainRule terrain) {
        this.terrain = Objects.requireNonNull(terrain, "terrain");
    }

    /**
     * Moves from {@code from} towards {@code direction} and keeps going while the terrain forces it.
     * The move stops on the first tile where the player is free again (normal ground), or on the
     * tile before anything {@code canEnter} refuses: block, bomb, enemy or the map edge.
     */
    public MovePath move(Position from, Direction direction, Predicate<Position> canEnter) {
        List<Position> entered = new ArrayList<>();
        Position current = from;
        Optional<Direction> heading = Optional.of(direction);
        while (heading.isPresent()) {
            Position next = current.step(heading.get());
            if (!canEnter.test(next)) {
                break; // F07.3.4.3: stop on the tile before the obstacle, never pass through it
            }
            current = next;
            entered.add(current);
            if (entered.size() > MAX_TILES_PER_MOVE) {
                throw new IllegalStateException("Terrain keeps moving the player in a loop from " + from);
            }
            heading = terrain.forcedDirection(current, heading.get());
        }
        return new MovePath(from, entered);
    }
}
