package com.nangorblast.enemy.boss;

import com.nangorblast.core.Direction;
import com.nangorblast.core.Entity;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldView;
import com.nangorblast.enemy.ChaseMovement;
import com.nangorblast.player.Player;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

/** Geometry shared by the Mantis attacks: which tiles an attack covers and where it stops. */
final class AttackAreas {

    private AttackAreas() {
    }

    /**
     * True if a boss attack can't reach this tile: outside the map, a wall, or a block.
     * Attacks never break blocks and stop at them (F05.3.1.8).
     *
     * <p>WorldView has no direct "is this a wall" query, so a wall is a tile that isn't walkable
     * while nothing stands on it (a bomb or an enemy also makes a tile unwalkable, but those
     * don't stop attacks). CCR to Yubi: a {@code WorldView.blocksAttacks(Position)} would be cleaner.
     */
    static boolean isSolid(WorldView world, Position tile) {
        if (!world.isInside(tile)) {
            return true;
        }
        boolean hasBlock = false;
        for (Entity entity : world.entitiesAt(tile)) {
            if (entity.kind() == EntityKind.BLOCK) {
                hasBlock = true;
            }
        }
        if (hasBlock) {
            return true;
        }
        return !world.isWalkableFor(tile, EntityKind.BOSS) && world.entitiesAt(tile).isEmpty();
    }

    /** Square of side {@code 2 * radius + 1} around {@code center}, without solid tiles. */
    static Set<Position> square(WorldView world, Position center, int radius) {
        Set<Position> tiles = new LinkedHashSet<>();
        for (int dy = -radius; dy <= radius; dy++) {
            for (int dx = -radius; dx <= radius; dx++) {
                Position tile = new Position(center.x() + dx, center.y() + dy);
                if (!isSolid(world, tile)) {
                    tiles.add(tile);
                }
            }
        }
        return tiles;
    }

    /** Direction from {@code from} toward {@code to} along the longer axis; {@code fallback} if equal. */
    static Direction facingToward(Position from, Position to, Direction fallback) {
        int dx = to.x() - from.x();
        int dy = to.y() - from.y();
        if (dx == 0 && dy == 0) {
            return fallback;
        }
        if (Math.abs(dx) >= Math.abs(dy)) {
            return dx > 0 ? Direction.RIGHT : Direction.LEFT;
        }
        return dy > 0 ? Direction.DOWN : Direction.UP;
    }

    /** The two directions at a right angle to {@code direction}. */
    static Direction[] sidewaysOf(Direction direction) {
        return switch (direction) {
            case UP, DOWN -> new Direction[] {Direction.LEFT, Direction.RIGHT};
            case LEFT, RIGHT -> new Direction[] {Direction.UP, Direction.DOWN};
        };
    }

    static Optional<Player> nearestLivingPlayer(Boss boss, WorldView world) {
        return ChaseMovement.nearestLivingPlayer(boss.getPosition(), world);
    }
}
