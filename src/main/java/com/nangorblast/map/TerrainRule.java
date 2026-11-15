package com.nangorblast.map;

import java.util.Optional;

import com.nangorblast.core.Direction;
import com.nangorblast.core.Position;

/**
 * A map mechanic that can take over the player's movement. White Glacier has one: the Ice Tile.
 * The movement code asks it after every step; while it returns a direction the player keeps moving
 * that way and movement keys are ignored (F07.3.4).
 */
public interface TerrainRule {

    /**
     * The direction the player is forced to keep moving after arriving at {@code at} by moving
     * {@code lastMove}, or empty when the player may choose the next move freely.
     */
    Optional<Direction> forcedDirection(Position at, Direction lastMove);
}
