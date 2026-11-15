package com.nangorblast.map;

import java.util.Optional;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.PowerUpType;

/**
 * The F07.2 legend symbols a White Glacier map may contain, and what each one puts on the map.
 * Reading this enum top to bottom is reading the legend. The loader, the CLI renderer and the
 * Map Maker all take their symbols from here, so a symbol is defined in one place only.
 */
public enum MapSymbol {
    // '#' is wall ground with an Indestructible Block on it: the terrain alone answers "can I stand
    // here?", and the explosion code still finds a Block that stops the blast (F04.2.1, F03.2).
    WALL('#', TileType.WALL, BlockType.INDESTRUCTIBLE, null, null),
    DESTRUCTIBLE_BLOCK('D', TileType.FLOOR, BlockType.DESTRUCTIBLE, null, null),
    REINFORCED_BLOCK('R', TileType.FLOOR, BlockType.REINFORCED, null, null),
    FLOOR('.', TileType.FLOOR, null, null, null),
    PLAYER_SPAWN('P', TileType.FLOOR, null, SpawnKind.PLAYER, null),
    ENEMY_SPAWN('E', TileType.FLOOR, null, SpawnKind.NORMAL_ENEMY, null),
    BOSS_SPAWN('B', TileType.FLOOR, null, SpawnKind.BOSS, null),
    EXIT('X', TileType.EXIT, null, null, null),
    ICE('I', TileType.ICE, null, null, null),
    BOMB_UP('+', TileType.FLOOR, null, null, PowerUpType.BOMB_UP),
    FIRE_UP('f', TileType.FLOOR, null, null, PowerUpType.FIRE_UP),
    SPEED_UP('s', TileType.FLOOR, null, null, PowerUpType.SPEED_UP),
    REMOTE_DETONATOR('r', TileType.FLOOR, null, null, PowerUpType.REMOTE_DETONATOR),
    HEART('h', TileType.FLOOR, null, null, PowerUpType.HEART);

    private final char symbol;
    private final TileType ground;
    private final BlockType block;
    private final SpawnKind spawn;
    private final PowerUpType powerUp;

    MapSymbol(char symbol, TileType ground, BlockType block, SpawnKind spawn, PowerUpType powerUp) {
        this.symbol = symbol;
        this.ground = ground;
        this.block = block;
        this.spawn = spawn;
        this.powerUp = powerUp;
    }

    public static Optional<MapSymbol> fromChar(char symbol) {
        for (MapSymbol candidate : values()) {
            if (candidate.symbol == symbol) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    /** The plain terrain symbol for a tile: '.', '#', 'I' or 'X'. */
    public static MapSymbol forTerrain(TileType tile) {
        return switch (tile) {
            case FLOOR -> FLOOR;
            case WALL -> WALL;
            case ICE -> ICE;
            case EXIT -> EXIT;
        };
    }

    public static MapSymbol forBlock(BlockType kind) {
        for (MapSymbol candidate : values()) {
            if (candidate.block == kind) {
                return candidate;
            }
        }
        throw new IllegalArgumentException("No legend symbol for block " + kind);
    }

    public static MapSymbol forSpawn(SpawnKind kind) {
        for (MapSymbol candidate : values()) {
            if (candidate.spawn == kind) {
                return candidate;
            }
        }
        throw new IllegalArgumentException("No legend symbol for spawn " + kind);
    }

    public static MapSymbol forPowerUp(PowerUpType type) {
        for (MapSymbol candidate : values()) {
            if (candidate.powerUp == type) {
                return candidate;
            }
        }
        throw new IllegalArgumentException("No legend symbol for power-up " + type);
    }

    public char symbol() {
        return symbol;
    }

    public TileType ground() {
        return ground;
    }

    public Optional<BlockType> block() {
        return Optional.ofNullable(block);
    }

    public Optional<SpawnKind> spawn() {
        return Optional.ofNullable(spawn);
    }

    public Optional<PowerUpType> powerUp() {
        return Optional.ofNullable(powerUp);
    }
}
