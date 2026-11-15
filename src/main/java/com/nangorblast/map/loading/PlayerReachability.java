package com.nangorblast.map.loading;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.Position;
import com.nangorblast.map.IceTileRule;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MovePath;
import com.nangorblast.map.SlideSimulator;

/**
 * Finds every tile where the player can come to rest, starting from one tile and moving the way the
 * real player moves (F00.3.5-F00.3.6). Breadth-first search with an {@code ArrayDeque} as the queue.
 *
 * <ul>
 *   <li>Walls and Indestructible Blocks never open.</li>
 *   <li>Destructible and Reinforced Blocks can be bombed away: the Pumped Bomb, which breaks
 *       Reinforced Blocks, is available from the start (F02.2.2).</li>
 *   <li>Entering ice slides the player on until normal ground or an obstacle (F07.3.4), so a route
 *       that only works "if you could turn on ice" is not found.</li>
 * </ul>
 *
 * <p>Simplification: a breakable block counts as gone when the player walks into it, but as still
 * standing when a slide reaches it. That can only make the check stricter: it never accepts a map
 * the player cannot finish. Enemies are ignored because they move and can be defeated.
 */
public final class PlayerReachability {

    private final LoadedMap loaded;
    private final SlideSimulator slides;

    public PlayerReachability(LoadedMap loaded) {
        this.loaded = Objects.requireNonNull(loaded, "loaded");
        this.slides = new SlideSimulator(new IceTileRule(loaded.map()));
    }

    /** Every tile reachable from {@code start}, including {@code start} itself. */
    public Set<Position> from(Position start) {
        Set<Position> visited = new HashSet<>();
        Deque<Position> queue = new ArrayDeque<>();
        visited.add(start);
        queue.add(start);
        while (!queue.isEmpty()) {
            Position here = queue.poll();
            for (Direction direction : Direction.values()) {
                Optional<Position> next = restingTileAfter(here, direction);
                if (next.isPresent() && visited.add(next.get())) {
                    queue.add(next.get());
                }
            }
        }
        return Collections.unmodifiableSet(visited);
    }

    private Optional<Position> restingTileAfter(Position from, Direction direction) {
        Position target = from.step(direction);
        if (!isInsideAndStandable(target)) {
            return Optional.empty();
        }
        // A breakable block in the first step is bombed first; for this move its tile is open.
        Predicate<Position> canEnter = isBreakable(target)
                ? position -> position.equals(target) || isOpenNow(position)
                : this::isOpenNow;
        MovePath move = slides.move(from, direction, canEnter);
        return move.hasMoved() ? Optional.of(move.end()) : Optional.empty();
    }

    private boolean isInsideAndStandable(Position position) {
        return loaded.map().isInside(position) && loaded.map().tileAt(position).isWalkable();
    }

    private boolean isOpenNow(Position position) {
        return isInsideAndStandable(position) && loaded.blockAt(position).isEmpty();
    }

    private boolean isBreakable(Position position) {
        return loaded.blockAt(position)
                .map(block -> block.kind() != BlockType.INDESTRUCTIBLE)
                .orElse(false);
    }
}
