package com.nangorblast.map;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;

class MapPositionsTest {

    @Test
    void describe_usesOneBasedRowAndColumnLikeTheSpecTables() {
        assertEquals("row 2, col 13", MapPositions.describe(at(12, 1)));
    }

    @Test
    void coordinates_usesZeroBasedXy() {
        assertEquals("12,1", MapPositions.coordinates(at(12, 1)));
    }

    @Test
    void parse_allowsSpacesAroundNumbers() {
        assertEquals(Optional.of(at(3, 4)), MapPositions.parse(" 3 , 4 "));
    }

    @Test
    void parse_wrongSeparatorOrNegative_isEmpty() {
        assertTrue(MapPositions.parse("3;4").isEmpty());
        assertTrue(MapPositions.parse("-1,4").isEmpty());
        assertTrue(MapPositions.parse("99999999999,1").isEmpty());
    }
}
