package com.nangorblast.map;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class PatrolRouteTest {

    @Test
    void tiles_rectangleLoop_visitsEveryEdgeTileOnceInOrder() {
        PatrolRoute loop = new PatrolRoute(List.of(at(1, 8), at(3, 8), at(3, 7), at(1, 7)));

        assertEquals(List.of(at(1, 8), at(2, 8), at(3, 8), at(3, 7), at(2, 7), at(1, 7)), loop.tiles());
    }

    @Test
    void tiles_twoWaypoints_walksBackAndForth() {
        PatrolRoute corridor = new PatrolRoute(List.of(at(1, 3), at(3, 3)));

        assertEquals(List.of(at(1, 3), at(2, 3), at(3, 3), at(2, 3)), corridor.tiles());
    }

    @Test
    void tiles_singleWaypoint_standsGuard() {
        assertEquals(List.of(at(4, 4)), new PatrolRoute(List.of(at(4, 4))).tiles());
    }

    @Test
    void indexOf_returnsFirstVisit() {
        PatrolRoute corridor = new PatrolRoute(List.of(at(1, 3), at(3, 3)));

        assertEquals(1, corridor.indexOf(at(2, 3)));
        assertEquals(-1, corridor.indexOf(at(9, 9)));
    }

    @Test
    void contains_tileBetweenWaypoints_isOnRoute() {
        PatrolRoute loop = new PatrolRoute(List.of(at(9, 5), at(12, 5)));

        assertTrue(loop.contains(at(10, 5)));
        assertFalse(loop.contains(at(10, 6)));
    }

    @Test
    void constructor_diagonalStep_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new PatrolRoute(List.of(at(1, 1), at(2, 2))));
    }

    @Test
    void constructor_lastToFirstDiagonal_isRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new PatrolRoute(List.of(at(1, 1), at(3, 1), at(3, 3))));
    }

    @Test
    void constructor_noWaypoints_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new PatrolRoute(List.of()));
    }
}
