package com.nangorblast.map;

import java.util.Objects;

import com.nangorblast.core.Position;

/**
 * The rectangle Mantis may not leave (F05.3.1: "batas area pertarungan"), corners inclusive.
 * Walls inside it still block; this only adds the outer border.
 */
// SPEC-QUESTION(Q5): the White Glacier layout marks no arena. Interim bounds live in config/.
public record BossArena(Position topLeft, Position bottomRight) {

    public BossArena {
        Objects.requireNonNull(topLeft, "topLeft");
        Objects.requireNonNull(bottomRight, "bottomRight");
        if (topLeft.x() > bottomRight.x() || topLeft.y() > bottomRight.y()) {
            throw new IllegalArgumentException("Arena corner " + MapPositions.coordinates(topLeft)
                    + " must be above and left of " + MapPositions.coordinates(bottomRight));
        }
    }

    public boolean contains(Position position) {
        return position.x() >= topLeft.x() && position.x() <= bottomRight.x()
                && position.y() >= topLeft.y() && position.y() <= bottomRight.y();
    }

    /** The nearest arena tile to {@code position}; Jump Slam uses it so Mantis never lands outside (Q5). */
    public Position clamp(Position position) {
        int x = Math.max(topLeft.x(), Math.min(bottomRight.x(), position.x()));
        int y = Math.max(topLeft.y(), Math.min(bottomRight.y(), position.y()));
        return new Position(x, y);
    }
}
