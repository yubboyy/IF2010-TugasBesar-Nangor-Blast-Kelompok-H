package com.nangorblast.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import com.nangorblast.core.Position;

/**
 * The terrain and spawn points of a level. It is immutable: blocks, bombs and enemies change during
 * play, but the ground never does, so every thread may read the map without the world lock.
 *
 * <p>The single-spawn getters ({@link #playerSpawn()}, {@link #bossSpawn()}, {@link #exit()})
 * expect a map that a {@link MapValidator} has accepted, and fail loudly otherwise.
 */
public final class GameMap {

    private final Grid<TileType> terrain;
    private final List<SpawnSpec> spawns;

    public GameMap(Grid<TileType> terrain, List<SpawnSpec> spawns) {
        this.terrain = Objects.requireNonNull(terrain, "terrain");
        this.spawns = List.copyOf(spawns);
    }

    public int width() {
        return terrain.width();
    }

    public int height() {
        return terrain.height();
    }

    public boolean isInside(Position position) {
        return terrain.isInside(position);
    }

    /** The ground at {@code position}. Ask {@link #isInside(Position)} first: outside the map there is no tile. */
    public TileType tileAt(Position position) {
        return terrain.get(position);
    }

    public Grid<TileType> terrain() {
        return terrain;
    }

    /**
     * The terrain as F07.2 legend symbols ('#', '.', 'I', 'X'), indexed {@code [y][x]}: the format of
     * {@code GameSnapshot.terrain}. Blocks, spawns and power-ups are entities and are not included.
     * Returns a new array each call; the map itself never changes, so the engine may build it once.
     */
    public char[][] terrainSymbols() {
        char[][] symbols = new char[height()][width()];
        for (Position position : terrain.positions()) {
            symbols[position.y()][position.x()] = MapSymbol.forTerrain(terrain.get(position)).symbol();
        }
        return symbols;
    }

    public List<Position> tilesOf(TileType type) {
        return terrain.positionsWhere(tile -> tile == type);
    }

    public List<SpawnSpec> spawns() {
        return spawns;
    }

    public List<Position> spawnsOf(SpawnKind kind) {
        List<Position> positions = new ArrayList<>();
        for (SpawnSpec spawn : spawns) {
            if (spawn.kind() == kind) {
                positions.add(spawn.position());
            }
        }
        return Collections.unmodifiableList(positions);
    }

    public Position playerSpawn() {
        return single(spawnsOf(SpawnKind.PLAYER), "player spawn");
    }

    /** The five Normal Enemy spawn points in reading order (F05.2). */
    public List<Position> enemySpawns() {
        return spawnsOf(SpawnKind.NORMAL_ENEMY);
    }

    public Position bossSpawn() {
        return single(spawnsOf(SpawnKind.BOSS), "boss spawn");
    }

    public Position exit() {
        return single(tilesOf(TileType.EXIT), "exit");
    }

    private static Position single(List<Position> found, String what) {
        if (found.size() != 1) {
            throw new IllegalStateException("Expected exactly one " + what + " but the map has " + found.size()
                    + "; validate the map before using it");
        }
        return found.get(0);
    }
}
