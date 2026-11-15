package com.nangorblast.map;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class GameMapTest {

    private final GameMap map = TestMaps.whiteGlacier().map();

    @Test
    void spawnGetters_whiteGlacier_matchSpecPositions() {
        assertEquals(at(1, 1), map.playerSpawn());
        assertEquals(at(9, 7), map.bossSpawn());
        assertEquals(at(12, 1), map.exit());
        assertEquals(List.of(at(11, 2), at(2, 3), at(10, 5), at(1, 8), at(12, 8)), map.enemySpawns());
    }

    @Test
    void tilesOf_ice_findsTheSevenIceTiles() {
        assertEquals(List.of(at(4, 1), at(4, 2), at(4, 3), at(9, 3), at(4, 5), at(4, 7), at(9, 8)),
                map.tilesOf(TileType.ICE));
    }

    @Test
    void tileAt_spawnTiles_areFloorUnderneath() {
        assertEquals(TileType.FLOOR, map.tileAt(at(1, 1)));
        assertEquals(TileType.FLOOR, map.tileAt(at(9, 7)));
    }

    @Test
    void terrainSymbols_whiteGlacier_matchesSpecRowsWithoutEntities() {
        char[][] symbols = map.terrainSymbols();

        assertEquals(10, symbols.length);
        assertEquals("#...I.......X#", new String(symbols[1]));
        assertEquals("#...I........#", new String(symbols[7]));
    }

    @Test
    void terrainSymbols_returnsAFreshArrayEachTime() {
        char[][] first = map.terrainSymbols();
        first[1][1] = '*';

        assertEquals('.', map.terrainSymbols()[1][1]);
    }

    @Test
    void tileAt_outsideMap_throws() {
        assertThrows(IllegalArgumentException.class, () -> map.tileAt(at(14, 0)));
    }

    @Test
    void playerSpawn_mapWithTwoPlayers_failsLoudly() {
        GameMap twoPlayers = TestMaps.parse("#PP#").map();

        assertThrows(IllegalStateException.class, twoPlayers::playerSpawn);
    }
}
