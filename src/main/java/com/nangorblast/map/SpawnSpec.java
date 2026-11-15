package com.nangorblast.map;

import java.util.Objects;

import com.nangorblast.core.Position;

/** A spawn point read from the map file (F00.2, F07.1.2). */
public record SpawnSpec(SpawnKind kind, Position position) {

    public SpawnSpec {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(position, "position");
    }
}
