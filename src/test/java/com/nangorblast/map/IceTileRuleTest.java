package com.nangorblast.map;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.nangorblast.core.Direction;

class IceTileRuleTest {

    private final IceTileRule rule = new IceTileRule(TestMaps.parse("#.IX#").map());

    @ParameterizedTest
    @EnumSource(Direction.class)
    void forcedDirection_onIce_keepsLastMove(Direction lastMove) {
        assertEquals(Optional.of(lastMove), rule.forcedDirection(at(2, 0), lastMove));
    }

    @Test
    void forcedDirection_onFloor_playerIsFree() {
        assertTrue(rule.forcedDirection(at(1, 0), Direction.RIGHT).isEmpty());
    }

    @Test
    void forcedDirection_onExit_playerIsFree() {
        assertTrue(rule.forcedDirection(at(3, 0), Direction.RIGHT).isEmpty());
    }
}
