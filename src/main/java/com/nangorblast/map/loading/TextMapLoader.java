package com.nangorblast.map.loading;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nangorblast.core.InvalidMapException;
import com.nangorblast.core.Position;
import com.nangorblast.map.BlockSpec;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.Grid;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapLoader;
import com.nangorblast.map.MapPositions;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.PowerUpSpec;
import com.nangorblast.map.SpawnSpec;
import com.nangorblast.map.TileType;

/**
 * Loads the plain-text map format of config/maps (M-01): one line per map row and one F07.2 legend
 * symbol per tile, with no separators. Lines starting with ';' are comments and blank lines are
 * skipped, so a map file can explain itself.
 *
 * <p>Only the format is checked here (rectangular, known symbols). Whether the map is playable,
 * such as having exactly one 'P', is {@link SpecMapValidator}'s job.
 */
public final class TextMapLoader implements MapLoader {

    private static final Logger log = LoggerFactory.getLogger(TextMapLoader.class);

    private static final String COMMENT_PREFIX = ";";
    private static final char BYTE_ORDER_MARK = '﻿';

    // Legend symbols of the other four map types (F07.2), so the message can say why they are refused.
    private static final Map<Character, String> OTHER_MAP_SYMBOLS = Map.of(
            'W', "a Water Tile (Blue Resort)",
            'S', "a Switch (Blue Resort, Black Fortress)",
            'G', "a closed Gate (Blue Resort, Black Fortress)",
            'g', "an open Gate (Blue Resort, Black Fortress)",
            'H', "a Lava Tile (Red Mountain)",
            'L', "a Laser Trap (Black Fortress)");

    // F07.2 symbols that only ever appear on screen, never in a map file.
    private static final Map<Character, String> SCREEN_ONLY_SYMBOLS = Map.of(
            '*', "the Explosion symbol",
            '!', "the attack Warning symbol");

    @Override
    public LoadedMap load(Path file) throws InvalidMapException {
        String name = String.valueOf(file.getFileName());
        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (NoSuchFileException missing) {
            throw new InvalidMapException("Map file not found: " + file
                    + " (start the game from the project folder so config/ can be found)", missing);
        } catch (IOException unreadable) {
            throw new InvalidMapException("Cannot read map file " + file + ": " + unreadable.getMessage(), unreadable);
        }
        LoadedMap map = parse(name, lines);
        log.info("Loaded map {} ({} x {})", name, map.map().width(), map.map().height());
        return map;
    }

    /** Parses map text that is already in memory. Used by tests and by the Map Maker. */
    public LoadedMap parse(String name, List<String> lines) throws InvalidMapException {
        List<MapLine> rows = mapRows(lines);
        if (rows.isEmpty()) {
            throw new InvalidMapException(name + " has no map rows; expected one line of legend symbols per row");
        }
        int width = rows.get(0).text().length();
        List<MapSymbol> symbols = new ArrayList<>();
        for (int row = 0; row < rows.size(); row++) {
            MapLine line = rows.get(row);
            checkWidth(name, line, row, width);
            for (int column = 0; column < width; column++) {
                symbols.add(symbolAt(name, line, row, column));
            }
        }
        Grid<MapSymbol> grid = Grid.of(width, rows.size(), position -> symbols.get(position.y() * width + position.x()));
        return toLoadedMap(name, grid);
    }

    private static List<MapLine> mapRows(List<String> lines) {
        List<MapLine> rows = new ArrayList<>();
        for (int index = 0; index < lines.size(); index++) {
            String text = lines.get(index).stripTrailing();
            if (index == 0 && !text.isEmpty() && text.charAt(0) == BYTE_ORDER_MARK) {
                text = text.substring(1); // Notepad saves UTF-8 with a byte order mark
            }
            if (!text.isBlank() && !text.startsWith(COMMENT_PREFIX)) {
                rows.add(new MapLine(index + 1, text));
            }
        }
        return rows;
    }

    private static void checkWidth(String name, MapLine line, int row, int expectedWidth) throws InvalidMapException {
        if (line.text().length() != expectedWidth) {
            throw new InvalidMapException(String.format(Locale.ROOT,
                    "Row %d (line %d of %s) has %d tiles but row 1 has %d; every row must be the same width",
                    row + 1, line.number(), name, line.text().length(), expectedWidth));
        }
    }

    private static MapSymbol symbolAt(String name, MapLine line, int row, int column) throws InvalidMapException {
        char symbol = line.text().charAt(column);
        Optional<MapSymbol> known = MapSymbol.fromChar(symbol);
        if (known.isPresent()) {
            return known.get();
        }
        String where = MapPositions.describe(new Position(column, row)) + " (line " + line.number() + " of " + name + ")";
        if (OTHER_MAP_SYMBOLS.containsKey(symbol)) {
            throw new InvalidMapException("Symbol '" + symbol + "' at " + where + " is " + OTHER_MAP_SYMBOLS.get(symbol)
                    + ", which White Glacier does not have. Allowed symbols: " + allowedSymbols());
        }
        if (SCREEN_ONLY_SYMBOLS.containsKey(symbol)) {
            throw new InvalidMapException("Symbol '" + symbol + "' at " + where + " is " + SCREEN_ONLY_SYMBOLS.get(symbol)
                    + ", which only appears on screen. Allowed symbols: " + allowedSymbols());
        }
        throw new InvalidMapException("Unknown symbol '" + symbol + "' at " + where + ". Allowed symbols: " + allowedSymbols());
    }

    private static String allowedSymbols() {
        StringBuilder allowed = new StringBuilder();
        for (MapSymbol symbol : MapSymbol.values()) {
            allowed.append(symbol.symbol()).append(' ');
        }
        return allowed.toString().trim();
    }

    private static LoadedMap toLoadedMap(String name, Grid<MapSymbol> symbols) {
        List<BlockSpec> blocks = new ArrayList<>();
        List<SpawnSpec> spawns = new ArrayList<>();
        List<PowerUpSpec> powerUps = new ArrayList<>();
        for (Position position : symbols.positions()) {
            MapSymbol symbol = symbols.get(position);
            symbol.block().ifPresent(kind -> blocks.add(new BlockSpec(kind, position)));
            symbol.spawn().ifPresent(kind -> spawns.add(new SpawnSpec(kind, position)));
            symbol.powerUp().ifPresent(type -> powerUps.add(new PowerUpSpec(type, position)));
        }
        Grid<TileType> terrain = symbols.map(MapSymbol::ground);
        return new LoadedMap(name, new GameMap(terrain, spawns), blocks, powerUps);
    }

    private record MapLine(int number, String text) {
    }
}
