package com.nangorblast.map;

import java.util.Objects;

import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;

/** A power-up placed directly on the map instead of dropped by a block (F06: "ditempatkan pada lokasi tertentu"). */
public record PowerUpSpec(PowerUpType type, Position position) {

    public PowerUpSpec {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(position, "position");
    }
}
