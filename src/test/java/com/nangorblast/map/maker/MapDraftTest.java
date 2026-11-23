package com.nangorblast.map.maker;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.InvalidMapException;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.TestMaps;

/** X-03: the grid the Map Maker edits (B03 "membuat atau mengubah map"). */
class MapDraftTest {

    @Test
    void blankDraftHasWallBorderAndFloorInside() {
        MapDraft draft = MapDraft.blank();

        assertEquals(14, draft.width());
        assertEquals(10, draft.height());
        assertEquals(10, draft.rows().size());
        assertEquals("##############", draft.rows().get(0));
        assertEquals("#............#", draft.rows().get(1));
        assertEquals("#............#", draft.rows().get(8));
        assertEquals("##############", draft.rows().get(9));
    }

    @Test
    void placeChangesOneTileAndReportsChange() {
        MapDraft draft = MapDraft.blank();

        assertTrue(draft.place(at(3, 2), MapSymbol.ICE));

        assertEquals(MapSymbol.ICE, draft.symbolAt(at(3, 2)));
        assertEquals("#..I.........#", draft.rows().get(2));
        assertEquals("#............#", draft.rows().get(1));
        assertEquals("#............#", draft.rows().get(3));
    }

    @Test
    void placingTheSameSymbolReportsNoChange() {
        assertFalse(MapDraft.blank().place(at(3, 2), MapSymbol.FLOOR));
    }

    @Test
    void theBorderCanBeEditedToo() {
        MapDraft draft = MapDraft.blank();

        assertTrue(draft.place(at(0, 0), MapSymbol.FLOOR));

        assertEquals(".#############", draft.rows().get(0));
    }

    @Test
    void placeOutsideTheMapIsRefused() {
        MapDraft draft = MapDraft.blank();

        assertThrows(IllegalArgumentException.class, () -> draft.place(at(14, 0), MapSymbol.FLOOR));
        assertThrows(IllegalArgumentException.class, () -> draft.place(at(0, 10), MapSymbol.FLOOR));
        assertThrows(IllegalArgumentException.class, () -> draft.place(at(-1, 3), MapSymbol.FLOOR));
        assertFalse(draft.isInside(at(14, 0)));
        assertTrue(draft.isInside(at(13, 9)));
    }

    @Test
    void roundTripsThroughLoadedMap() throws InvalidMapException {
        MapDraft draft = MapDraft.of(TestMaps.whiteGlacier());

        assertEquals(TestMaps.WHITE_GLACIER, draft.rows());
        assertEquals(TestMaps.WHITE_GLACIER, MapDraft.of(draft.toLoadedMap("again")).rows());
    }

    @Test
    void keepsEveryLegendSymbolIncludingPowerUpsAndReinforcedBlocks() throws InvalidMapException {
        List<String> rows = TestMaps.whiteGlacierWith(2, 1, '+', 3, 1, 'f', 5, 1, 's', 6, 1, 'r', 7, 1, 'h', 9, 1, 'R');

        assertEquals(rows, MapDraft.of(TestMaps.parse(rows)).rows());
    }

    @Test
    void toLoadedMapCarriesTheNameAndTheTiles() {
        MapDraft draft = MapDraft.blank();
        draft.place(at(1, 1), MapSymbol.PLAYER_SPAWN);

        LoadedMap loaded = draft.toLoadedMap("slot-3");

        assertEquals("slot-3", loaded.name());
        assertEquals(at(1, 1), loaded.map().playerSpawn());
    }

    @Test
    void refusesAMapOfTheWrongSize() {
        LoadedMap small = TestMaps.parse("###", "#P#", "###");

        InvalidMapException refused = assertThrows(InvalidMapException.class, () -> MapDraft.of(small));

        assertTrue(refused.getMessage().contains("3 x 3"), refused.getMessage());
        assertTrue(refused.getMessage().contains("14 x 10"), refused.getMessage());
    }
}
