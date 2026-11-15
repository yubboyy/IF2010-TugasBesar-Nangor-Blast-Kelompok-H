package com.nangorblast.map;

import java.util.Objects;
import java.util.Optional;

import com.nangorblast.core.Direction;
import com.nangorblast.core.Position;

/**
 * F07.3.4 Ice Tile: a player standing on ice keeps the last movement direction and cannot turn.
 * On any other tile the player is free again.
 *
 * <p>Stopping in front of an obstacle is not decided here: a blocked step simply ends the slide,
 * and the caller knows what blocks (see {@link SlideSimulator}). Bombs never slide (F07.3.4.5).
 */
public final class IceTileRule implements TerrainRule {

    private final GameMap map;

    public IceTileRule(GameMap map) {
        this.map = Objects.requireNonNull(map, "map");
    }

    // SPEC-QUESTION(Q8): only the player slides, because F07.3.4 only names the player. Enemies
    // should not use this rule until the assistant says otherwise.
    @Override
    public Optional<Direction> forcedDirection(Position at, Direction lastMove) {
        if (map.tileAt(at) == TileType.ICE) {
            return Optional.of(lastMove);
        }
        return Optional.empty();
    }
}
