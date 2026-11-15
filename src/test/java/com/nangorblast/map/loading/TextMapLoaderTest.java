package com.nangorblast.map.loading;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.InvalidMapException;
import com.nangorblast.map.BlockSpec;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.PowerUpSpec;
import com.nangorblast.map.SpawnKind;
import com.nangorblast.map.TestMaps;
import com.nangorblast.map.TileType;

/** M-01: the map file format, one test per symbol and per kind of mistake. */
class TextMapLoaderTest {

    private static final Path WHITE_GLACIER_FILE = Path.of("config", "maps", "white_glacier.txt");

    private final TextMapLoader loader = new TextMapLoader();

    @Test
    void load_whiteGlacierFile_matchesTheSpecLayout() throws InvalidMapException {
        LoadedMap loaded = loader.load(WHITE_GLACIER_FILE);

        assertEquals(TestMaps.whiteGlacier().map().terrain(), loaded.map().terrain());
        assertEquals(TestMaps.whiteGlacier().spawns(), loaded.spawns());
        assertEquals(TestMaps.whiteGlacier().blocks(), loaded.blocks());
        assertEquals("white_glacier.txt", loaded.name());
    }

    @ParameterizedTest
    @EnumSource(MapSymbol.class)
    void parse_eachLegendSymbol_putsTheRightThingOnItsTile(MapSymbol symbol) throws InvalidMapException {
        LoadedMap loaded = loader.parse("one-symbol", List.of("###", "#" + symbol.symbol() + "#", "###"));

        assertEquals(symbol.ground(), loaded.map().tileAt(at(1, 1)));
        assertEquals(symbol.block(), loaded.blockAt(at(1, 1)).map(BlockSpec::kind));
        assertEquals(symbol.spawn(), loaded.spawns().stream()
                .filter(spawn -> spawn.position().equals(at(1, 1))).map(spawn -> spawn.kind()).findFirst());
        assertEquals(symbol.powerUp(), loaded.powerUpAt(at(1, 1)).map(PowerUpSpec::type));
    }

    @Test
    void parse_wall_isWallGroundWithIndestructibleBlock() throws InvalidMapException {
        LoadedMap loaded = loader.parse("wall", List.of("#"));

        assertEquals(TileType.WALL, loaded.map().tileAt(at(0, 0)));
        assertEquals(Optional.of(BlockType.INDESTRUCTIBLE), loaded.blockAt(at(0, 0)).map(BlockSpec::kind));
    }

    @Test
    void parse_commentsAndBlankLines_areSkipped() throws InvalidMapException {
        LoadedMap loaded = loader.parse("commented", List.of("; a comment", "", "#P#", "   ", "; another", "#.#"));

        assertEquals(3, loaded.map().width());
        assertEquals(2, loaded.map().height());
        assertEquals(List.of(at(1, 0)), loaded.map().spawnsOf(SpawnKind.PLAYER));
    }

    @Test
    void parse_byteOrderMarkFromNotepad_isIgnored() throws InvalidMapException {
        LoadedMap loaded = loader.parse("bom", List.of("﻿#P#"));

        assertEquals(3, loaded.map().width());
    }

    @Test
    void parse_trailingSpaces_areIgnored() throws InvalidMapException {
        LoadedMap loaded = loader.parse("spaces", List.of("#P#   ", "#.#"));

        assertEquals(3, loaded.map().width());
    }

    @Test
    void parse_raggedRow_namesRowAndLine() {
        InvalidMapException error = assertThrows(InvalidMapException.class,
                () -> loader.parse("ragged", List.of("; header", "####", "###")));

        assertEquals("Row 2 (line 3 of ragged) has 3 tiles but row 1 has 4; every row must be the same width",
                error.getMessage());
    }

    @Test
    void parse_unknownSymbol_namesRowColumnAndLine() {
        InvalidMapException error = assertThrows(InvalidMapException.class,
                () -> loader.parse("typo", List.of("####", "#.Z#")));

        assertTrue(error.getMessage().startsWith("Unknown symbol 'Z' at row 2, col 3 (line 2 of typo)"),
                error.getMessage());
    }

    @Test
    void parse_waterTileFromBlueResort_explainsWhyItIsRefused() {
        InvalidMapException error = assertThrows(InvalidMapException.class,
                () -> loader.parse("water", List.of("#W#")));

        assertTrue(error.getMessage().contains("is a Water Tile (Blue Resort), which White Glacier does not have"),
                error.getMessage());
    }

    @Test
    void parse_explosionSymbol_explainsItIsScreenOnly() {
        InvalidMapException error = assertThrows(InvalidMapException.class,
                () -> loader.parse("screen", List.of("#*#")));

        assertTrue(error.getMessage().contains("only appears on screen"), error.getMessage());
    }

    @Test
    void parse_onlyComments_isRejected() {
        assertThrows(InvalidMapException.class, () -> loader.parse("empty", List.of("; nothing here")));
    }

    @Test
    void load_missingFile_saysWhereToStartTheGame() {
        InvalidMapException error = assertThrows(InvalidMapException.class,
                () -> loader.load(Path.of("config", "maps", "no_such_map.txt")));

        assertTrue(error.getMessage().startsWith("Map file not found"), error.getMessage());
    }
}
