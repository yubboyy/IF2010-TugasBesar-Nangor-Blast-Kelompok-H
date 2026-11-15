package com.nangorblast.map;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class GridTest {

    private final Grid<Integer> numbers = Grid.of(3, 2, position -> position.y() * 10 + position.x());

    @Test
    void get_readsTheCellBuiltForThatPosition() {
        assertEquals(12, numbers.get(at(2, 1)));
    }

    @Test
    void isInside_checksAllFourEdges() {
        assertTrue(numbers.isInside(at(0, 0)));
        assertTrue(numbers.isInside(at(2, 1)));
        assertFalse(numbers.isInside(at(-1, 0)));
        assertFalse(numbers.isInside(at(3, 0)));
        assertFalse(numbers.isInside(at(0, 2)));
    }

    @Test
    void get_outside_throwsInsteadOfWrappingAround() {
        assertThrows(IllegalArgumentException.class, () -> numbers.get(at(3, 0)));
    }

    @Test
    void positions_areRowByRow() {
        assertEquals(List.of(at(0, 0), at(1, 0), at(2, 0), at(0, 1), at(1, 1), at(2, 1)), numbers.positions());
    }

    @Test
    void positionsWhere_returnsOnlyMatches() {
        assertEquals(List.of(at(1, 1), at(2, 1)), numbers.positionsWhere(value -> value > 10));
    }

    @Test
    void map_keepsSizeAndConvertsEveryCell() {
        Grid<String> text = numbers.map(value -> "#" + value);

        assertEquals(3, text.width());
        assertEquals(2, text.height());
        assertEquals("#12", text.get(at(2, 1)));
    }

    @Test
    void positions_cannotBeChangedFromOutside() {
        assertThrows(UnsupportedOperationException.class, () -> numbers.positions().clear());
    }

    @Test
    void equals_sameSizeAndCells_isEqual() {
        assertEquals(numbers, Grid.of(3, 2, position -> position.y() * 10 + position.x()));
    }

    @Test
    void of_nonPositiveSize_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> Grid.of(0, 2, position -> 1));
    }
}
