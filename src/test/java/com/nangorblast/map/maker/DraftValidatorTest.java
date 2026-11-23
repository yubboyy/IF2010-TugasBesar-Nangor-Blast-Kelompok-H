package com.nangorblast.map.maker;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.InvalidMapException;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.TestMaps;

/** X-03: a draft may only be played once it passes F00.3 and its generated config fits (B03). */
class DraftValidatorTest {

    private final DraftValidator validator = new DraftValidator();

    @Test
    void whiteGlacierIsPlayable() throws InvalidMapException {
        DraftValidator.Result result = validator.check(MapDraft.of(TestMaps.whiteGlacier()), "white glacier");

        assertEquals(List.of(), result.problems());
        assertTrue(result.isPlayable());
        assertEquals(at(9, 7), result.setup().gameMap().bossSpawn());
        assertEquals("white glacier", result.setup().map().name());
    }

    @Test
    void blankMapListsEveryMissingPiece() {
        DraftValidator.Result result = validator.check(MapDraft.blank(), "new map");

        assertFalse(result.isPlayable());
        assertHasProblem(result, "Map has 0 player spawns 'P', expected exactly 1 (F00.3.2)");
        assertHasProblem(result, "Map has 0 Normal Enemy spawns 'E', expected exactly 5 (F00.3.2)");
        assertHasProblem(result, "Map has 0 boss spawns 'B', expected exactly 1 (F00.3.2)");
        assertHasProblem(result, "Map has 0 exits 'X', expected exactly 1 (F00.3.2)");
        assertHasProblem(result, "Map has no Destructible Block 'D'; every map needs some (F07.1.3)");
    }

    @Test
    void aSixthEnemyIsReported() throws InvalidMapException {
        MapDraft draft = MapDraft.of(TestMaps.whiteGlacier());
        draft.place(at(2, 1), MapSymbol.ENEMY_SPAWN);

        assertHasProblem(validator.check(draft, "draft"),
                "Map has 6 Normal Enemy spawns 'E', expected exactly 5 (F00.3.2)");
    }

    @Test
    void aWalledInExitIsReported() throws InvalidMapException {
        MapDraft draft = MapDraft.of(TestMaps.whiteGlacier());
        draft.place(at(11, 1), MapSymbol.WALL);
        draft.place(at(12, 2), MapSymbol.WALL);

        assertHasProblem(validator.check(draft, "draft"), "The player cannot reach the exit at row 2, col 13 (F00.3.5)");
    }

    @Test
    void aMapWithNoWayToGetARemoteDetonatorIsReported() throws InvalidMapException {
        MapDraft draft = MapDraft.of(TestMaps.parse(TestMaps.whiteGlacierReplacing('D', '.')));

        DraftValidator.Result result = validator.check(draft, "draft");

        assertTrue(result.problems().stream().anyMatch(problem -> problem.contains("No reachable Remote Detonator")),
                result.problems().toString());
    }

    @Test
    void placingARemoteDetonatorSatisfiesTheGuarantee() throws InvalidMapException {
        MapDraft draft = MapDraft.of(TestMaps.parse(TestMaps.whiteGlacierReplacing('D', '.')));
        draft.place(at(2, 1), MapSymbol.REMOTE_DETONATOR);
        draft.place(at(3, 1), MapSymbol.DESTRUCTIBLE_BLOCK);

        // The D keeps F07.1.3 happy; the 'r' in the open corridor is what guarantees the detonator.
        assertEquals(List.of(), validator.check(draft, "draft").problems());
    }

    private static void assertHasProblem(DraftValidator.Result result, String expected) {
        assertTrue(result.problems().contains(expected), "expected '" + expected + "' in " + result.problems());
    }
}
