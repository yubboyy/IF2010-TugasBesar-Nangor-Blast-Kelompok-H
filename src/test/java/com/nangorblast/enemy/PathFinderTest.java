package com.nangorblast.enemy;

import com.nangorblast.core.Direction;
import com.nangorblast.core.Position;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PathFinderTest {

    @Test
    void shortestPath_wallInTheWay_goesAround() {
        Set<Position> walls = Set.of(new Position(3, 2));
        Predicate<Position> open = tile -> !walls.contains(tile);

        List<Position> path = PathFinder.shortestPath(new Position(2, 2), new Position(4, 2), open);

        assertEquals(4, path.size());
        assertEquals(new Position(4, 2), path.get(path.size() - 1));
        assertTrue(path.stream().noneMatch(walls::contains));
    }

    @Test
    void firstStepToward_goalReachable_returnsDirection() {
        Optional<Direction> step = PathFinder.firstStepToward(new Position(2, 2), new Position(2, 5), tile -> true);

        assertEquals(Optional.of(Direction.DOWN), step);
    }

    @Test
    void firstStepToward_goalWalledOff_returnsEmpty() {
        Set<Position> walls = Set.of(new Position(5, 4), new Position(5, 6), new Position(4, 5), new Position(6, 5));

        Optional<Direction> step = PathFinder.firstStepToward(new Position(1, 1), new Position(5, 5),
                tile -> !walls.contains(tile));

        assertTrue(step.isEmpty());
    }

    @Test
    void nearestTiles_skipsTakenTilesAndReturnsClosestFirst() {
        Position taken = new Position(5, 4);

        List<Position> tiles = PathFinder.nearestTiles(new Position(5, 5), 3, tile -> true, tile -> !tile.equals(taken));

        assertEquals(3, tiles.size());
        assertTrue(tiles.stream().allMatch(tile -> tile.manhattanDistanceTo(new Position(5, 5)) == 1));
        assertFalse(tiles.contains(taken));
    }
}
