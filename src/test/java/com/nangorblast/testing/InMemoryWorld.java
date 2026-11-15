package com.nangorblast.testing;

import com.nangorblast.core.Entity;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.EventBus;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A simple single-threaded world for unit tests, until the real World exists (C-02).
 * Not used by the game itself; it only lives under src/test.
 *
 * <p>Collision is a simplified version of the real rule: walls, blocks, and bombs block
 * everyone; enemies and the boss block the player. Good enough to test one system at a time.
 *
 * <pre>{@code
 * InMemoryWorld world = new InMemoryWorld();
 * world.addWall(new Position(2, 1));
 * world.add(new NormalBomb(player, new Position(1, 1)));
 * }</pre>
 */
public class InMemoryWorld implements WorldMutator {

    private final List<Entity> entities = new ArrayList<>();
    private final Set<Position> walls = new HashSet<>();
    private final EventBus events = new EventBus();
    private int remainingSeconds = GameConstants.GAME_DURATION_SECONDS;
    private GameState state = GameState.PLAYING;

    public void addWall(Position position) {
        walls.add(position);
    }

    public void setRemainingSeconds(int remainingSeconds) {
        this.remainingSeconds = remainingSeconds;
    }

    public void setState(GameState state) {
        this.state = state;
    }

    @Override
    public void add(Entity entity) {
        entities.add(entity);
    }

    @Override
    public void remove(Entity entity) {
        entities.remove(entity);
    }

    @Override
    public EventBus events() {
        return events;
    }

    @Override
    public boolean isInside(Position position) {
        return position.isInsideMap();
    }

    @Override
    public boolean isWalkableFor(Position position, EntityKind mover) {
        if (!isInside(position) || walls.contains(position)) {
            return false;
        }
        for (Entity entity : entitiesAt(position)) {
            if (blocks(entity.kind(), mover)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public List<Entity> entitiesAt(Position position) {
        List<Entity> found = new ArrayList<>();
        for (Entity entity : entities) {
            if (entity.isActive() && entity.getPosition().equals(position)) {
                found.add(entity);
            }
        }
        return found;
    }

    @Override
    public <T extends Entity> List<T> entitiesOf(Class<T> type) {
        List<T> found = new ArrayList<>();
        for (Entity entity : entities) {
            if (entity.isActive() && type.isInstance(entity)) {
                found.add(type.cast(entity));
            }
        }
        return found;
    }

    @Override
    public <T extends Entity> Optional<T> firstAt(Position position, Class<T> type) {
        for (Entity entity : entitiesAt(position)) {
            if (type.isInstance(entity)) {
                return Optional.of(type.cast(entity));
            }
        }
        return Optional.empty();
    }

    @Override
    public int remainingSeconds() {
        return remainingSeconds;
    }

    @Override
    public GameState state() {
        return state;
    }

    private static boolean blocks(EntityKind occupant, EntityKind mover) {
        return switch (occupant) {
            case BLOCK, BOMB -> true;
            case NORMAL_ENEMY, BOSS -> mover == EntityKind.PLAYER;
            case PLAYER, POWER_UP -> false;
        };
    }
}
