package com.nangorblast.core;

import java.util.List;
import java.util.Optional;

/**
 * Read-only access to the game state. Every system gets this to ask questions about the world.
 * The engine's World implements it (C-02).
 *
 * <p>Queries are generic over the entity type, e.g. {@code world.entitiesOf(Bomb.class)}, so
 * core doesn't need to know any other owner's classes (no package cycles).
 *
 * <p>Call these only while holding the world lock, i.e. from inside a {@code tick}.
 */
public interface WorldView {

    boolean isInside(Position position);

    /**
     * The single collision rule for the whole game (F01.2.1.2, F04, F05.3.1.6).
     * Combines map tiles, blocks, bombs, and enemies. Don't write a second collision check elsewhere.
     */
    boolean isWalkableFor(Position position, EntityKind mover);

    /** Active entities on a tile. Empty list if there are none. */
    List<Entity> entitiesAt(Position position);

    /** All active entities of a type, e.g. {@code entitiesOf(Enemy.class)}. */
    <T extends Entity> List<T> entitiesOf(Class<T> type);

    /** The first active entity of a type on a tile, e.g. the bomb a player is standing on. */
    <T extends Entity> Optional<T> firstAt(Position position, Class<T> type);

    int remainingSeconds();

    GameState state();
}
