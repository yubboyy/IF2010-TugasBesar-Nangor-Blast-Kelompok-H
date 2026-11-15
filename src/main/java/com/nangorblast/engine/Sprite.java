package com.nangorblast.engine;

import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;

import java.util.Objects;

/**
 * One entity as the view should draw it.
 *
 * @param variant subtype the view needs to pick a symbol, e.g. "PUMPED" for a bomb or
 *                "SPEED_UP" for a power-up; empty string when the kind is enough
 */
public record Sprite(EntityKind kind, Position position, String variant) {

    public Sprite {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(position, "position");
        Objects.requireNonNull(variant, "variant");
    }
}
