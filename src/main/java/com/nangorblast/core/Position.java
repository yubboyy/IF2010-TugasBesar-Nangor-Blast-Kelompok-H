package com.nangorblast.core;

/**
 * A tile on the grid. 0-based: x is the column (0..13), y is the row (0..9).
 * The spec tables are 1-based, so subtract 1 when copying coordinates from them.
 *
 * <p>Immutable, so it is safe to share between threads and to use as a map key.
 */
public record Position(int x, int y) {

    /** The neighbouring tile in the given direction. It may be outside the map. */
    public Position step(Direction direction) {
        return new Position(x + direction.dx(), y + direction.dy());
    }

    /** Grid distance without diagonals. Used for the 3-tile Chase detection range (D-10). */
    public int manhattanDistanceTo(Position other) {
        return Math.abs(x - other.x) + Math.abs(y - other.y);
    }

    public boolean isInsideMap() {
        return x >= 0 && x < GameConstants.MAP_WIDTH && y >= 0 && y < GameConstants.MAP_HEIGHT;
    }
}
