package com.nangorblast.map;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BossArenaTest {

    private final BossArena arena = new BossArena(at(5, 6), at(12, 8));

    @Test
    void contains_cornersAreInside() {
        assertTrue(arena.contains(at(5, 6)));
        assertTrue(arena.contains(at(12, 8)));
    }

    @Test
    void contains_oneStepOutside_isOutside() {
        assertFalse(arena.contains(at(4, 7)));
        assertFalse(arena.contains(at(9, 5)));
    }

    @Test
    void clamp_playerAboveArena_landsOnTopEdge() {
        assertEquals(at(9, 6), arena.clamp(at(9, 1)));
    }

    @Test
    void clamp_belowLeftOrRightOfArena_landsOnThatEdge() {
        assertEquals(at(9, 8), arena.clamp(at(9, 9)));
        assertEquals(at(5, 7), arena.clamp(at(1, 7)));
        assertEquals(at(12, 7), arena.clamp(at(13, 7)));
    }

    @Test
    void clamp_insidePosition_isUnchanged() {
        assertEquals(at(7, 7), arena.clamp(at(7, 7)));
    }

    @Test
    void constructor_cornersSwapped_isRejected() {
        assertThrows(IllegalArgumentException.class, () -> new BossArena(at(12, 8), at(5, 6)));
    }
}
