package com.nangorblast.map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.PowerUpType;

class MapSymbolTest {

    @Test
    void symbols_areAllDifferent() {
        Set<Character> seen = new HashSet<>();
        for (MapSymbol symbol : MapSymbol.values()) {
            assertTrue(seen.add(symbol.symbol()), "duplicate symbol " + symbol.symbol());
        }
    }

    @ParameterizedTest
    @EnumSource(MapSymbol.class)
    void fromChar_eachLegendSymbol_findsItself(MapSymbol symbol) {
        assertEquals(Optional.of(symbol), MapSymbol.fromChar(symbol.symbol()));
    }

    @Test
    void fromChar_waterTileFromAnotherMap_isUnknown() {
        assertTrue(MapSymbol.fromChar('W').isEmpty());
    }

    @ParameterizedTest
    @EnumSource(TileType.class)
    void forTerrain_givesSymbolWhoseGroundIsThatTile(TileType tile) {
        assertEquals(tile, MapSymbol.forTerrain(tile).ground());
    }

    @ParameterizedTest
    @EnumSource(BlockType.class)
    void forBlock_roundTrips(BlockType kind) {
        assertEquals(Optional.of(kind), MapSymbol.forBlock(kind).block());
    }

    @ParameterizedTest
    @EnumSource(SpawnKind.class)
    void forSpawn_roundTrips(SpawnKind kind) {
        assertEquals(Optional.of(kind), MapSymbol.forSpawn(kind).spawn());
    }

    @ParameterizedTest
    @EnumSource(PowerUpType.class)
    void forPowerUp_roundTrips(PowerUpType type) {
        assertEquals(Optional.of(type), MapSymbol.forPowerUp(type).powerUp());
    }

    @Test
    void legendLetters_matchSpecF072() {
        assertEquals('#', MapSymbol.WALL.symbol());
        assertEquals('D', MapSymbol.DESTRUCTIBLE_BLOCK.symbol());
        assertEquals('R', MapSymbol.REINFORCED_BLOCK.symbol());
        assertEquals('I', MapSymbol.ICE.symbol());
        assertEquals('X', MapSymbol.EXIT.symbol());
        assertEquals('+', MapSymbol.BOMB_UP.symbol());
        assertEquals('r', MapSymbol.REMOTE_DETONATOR.symbol());
    }
}
