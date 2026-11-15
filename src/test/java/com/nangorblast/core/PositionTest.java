package com.nangorblast.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PositionTest {

    @Test
    void step_up_decreasesRow() {
        Position start = new Position(3, 4);

        Position next = start.step(Direction.UP);

        assertEquals(new Position(3, 3), next);
    }

    @Test
    void step_thenOpposite_returnsToStart() {
        Position start = new Position(5, 5);

        for (Direction direction : Direction.values()) {
            assertEquals(start, start.step(direction).step(direction.opposite()));
        }
    }

    @Test
    void manhattanDistanceTo_ignoresDiagonals() {
        Position enemy = new Position(2, 2);

        assertEquals(3, enemy.manhattanDistanceTo(new Position(4, 3)));
        assertEquals(0, enemy.manhattanDistanceTo(enemy));
    }

    @Test
    void isInsideMap_cornersAndEdges() {
        assertTrue(new Position(0, 0).isInsideMap());
        assertTrue(new Position(13, 9).isInsideMap());
        assertFalse(new Position(14, 9).isInsideMap());
        assertFalse(new Position(0, -1).isInsideMap());
    }
}
