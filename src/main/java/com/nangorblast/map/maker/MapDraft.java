package com.nangorblast.map.maker;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.InvalidMapException;
import com.nangorblast.core.Position;
import com.nangorblast.map.BlockSpec;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.PowerUpSpec;
import com.nangorblast.map.SpawnSpec;
import com.nangorblast.map.loading.TextMapLoader;

/**
 * The 14 x 10 map being edited in the Map Maker (B03): one legend symbol per tile, changeable.
 * Whether the result can be played is not decided here; see {@link DraftValidator}.
 *
 * <p>Not thread-safe: only the thread that runs the Map Maker touches it.
 */
public final class MapDraft {

    private static final int WIDTH = GameConstants.MAP_WIDTH;
    private static final int HEIGHT = GameConstants.MAP_HEIGHT;

    private final MapSymbol[][] symbols = new MapSymbol[HEIGHT][WIDTH]; // [y][x]

    private MapDraft() {
    }

    /** A walled-in empty map: the usual starting point. */
    public static MapDraft blank() {
        MapDraft draft = new MapDraft();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                boolean border = x == 0 || y == 0 || x == WIDTH - 1 || y == HEIGHT - 1;
                draft.symbols[y][x] = border ? MapSymbol.WALL : MapSymbol.FLOOR;
            }
        }
        return draft;
    }

    /** The draft of a map that was loaded from a file, so it can be edited further. */
    public static MapDraft of(LoadedMap map) throws InvalidMapException {
        int width = map.map().width();
        int height = map.map().height();
        if (width != WIDTH || height != HEIGHT) {
            throw new InvalidMapException(String.format(Locale.ROOT, "Map %s is %d x %d tiles; the Map Maker edits %d x %d maps",
                    map.name(), width, height, WIDTH, HEIGHT));
        }
        MapDraft draft = new MapDraft();
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                draft.symbols[y][x] = symbolAt(map, new Position(x, y));
            }
        }
        return draft;
    }

    public int width() {
        return WIDTH;
    }

    public int height() {
        return HEIGHT;
    }

    public boolean isInside(Position position) {
        return position.x() >= 0 && position.x() < WIDTH && position.y() >= 0 && position.y() < HEIGHT;
    }

    public MapSymbol symbolAt(Position position) {
        requireInside(position);
        return symbols[position.y()][position.x()];
    }

    /** Puts {@code symbol} on a tile. @return true when the tile changed */
    public boolean place(Position position, MapSymbol symbol) {
        requireInside(position);
        Objects.requireNonNull(symbol, "symbol");
        if (symbols[position.y()][position.x()] == symbol) {
            return false;
        }
        symbols[position.y()][position.x()] = symbol;
        return true;
    }

    /** The map as text, one row per string: the format of config/maps without the comment lines. */
    public List<String> rows() {
        List<String> rows = new ArrayList<>();
        for (MapSymbol[] row : symbols) {
            StringBuilder text = new StringBuilder();
            for (MapSymbol symbol : row) {
                text.append(symbol.symbol());
            }
            rows.add(text.toString());
        }
        return rows;
    }

    /** The same map in the form the validators and the game use. */
    public LoadedMap toLoadedMap(String name) {
        try {
            return new TextMapLoader().parse(name, rows());
        } catch (InvalidMapException impossible) {
            // rows() only writes legend symbols in 10 rows of 14, which the loader always accepts
            throw new IllegalStateException("A draft produced text the map loader refuses", impossible);
        }
    }

    private void requireInside(Position position) {
        if (!isInside(position)) {
            throw new IllegalArgumentException(position + " is outside the " + WIDTH + " x " + HEIGHT + " map");
        }
    }

    // A map file has one symbol per tile, so at most one of block, spawn and power-up is present.
    private static MapSymbol symbolAt(LoadedMap map, Position position) {
        Optional<BlockSpec> block = map.blockAt(position);
        if (block.isPresent()) {
            return MapSymbol.forBlock(block.get().kind());
        }
        for (SpawnSpec spawn : map.spawns()) {
            if (spawn.position().equals(position)) {
                return MapSymbol.forSpawn(spawn.kind());
            }
        }
        Optional<PowerUpSpec> powerUp = map.powerUpAt(position);
        if (powerUp.isPresent()) {
            return MapSymbol.forPowerUp(powerUp.get().type());
        }
        return MapSymbol.forTerrain(map.map().tileAt(position));
    }
}
