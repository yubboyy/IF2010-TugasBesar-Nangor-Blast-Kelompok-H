package com.nangorblast.map;

/**
 * What the ground of a tile is made of (F07.2). Blocks, spawns and power-ups are not tiles: they
 * sit on top of a tile as separate entities, so destroying a block never changes the terrain.
 */
public enum TileType {
    FLOOR(true),
    WALL(false),
    ICE(true),
    EXIT(true);

    private final boolean walkable;

    TileType(boolean walkable) {
        this.walkable = walkable;
    }

    /** True when the ground lets someone stand here. Blocks, bombs and enemies on top are checked elsewhere. */
    public boolean isWalkable() {
        return walkable;
    }
}
