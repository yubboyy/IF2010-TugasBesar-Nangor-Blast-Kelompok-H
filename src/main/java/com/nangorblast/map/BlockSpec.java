package com.nangorblast.map;

import java.util.Objects;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.Position;

/** A block the map file places at the start of the game (F00.2). */
public record BlockSpec(BlockType kind, Position position) {

    public BlockSpec {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(position, "position");
    }
}
