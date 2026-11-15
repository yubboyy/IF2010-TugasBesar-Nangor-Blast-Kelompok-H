package com.nangorblast.map;

import java.util.List;
import java.util.Objects;

import com.nangorblast.core.Position;

/**
 * The tiles one player move passes through, in order. A normal step has one tile; a slide over
 * ice has several. Empty when the very first step was blocked.
 */
public record MovePath(Position start, List<Position> tiles) {

    public MovePath {
        Objects.requireNonNull(start, "start");
        tiles = List.copyOf(tiles);
    }

    /** Where the player comes to rest: the last tile entered, or the start if nothing was entered. */
    public Position end() {
        return tiles.isEmpty() ? start : tiles.get(tiles.size() - 1);
    }

    public boolean hasMoved() {
        return !tiles.isEmpty();
    }

    /** True when ice carried the player further than the one step that was asked for. */
    public boolean isSlide() {
        return tiles.size() > 1;
    }
}
