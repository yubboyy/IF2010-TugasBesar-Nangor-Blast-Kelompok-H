package com.nangorblast.engine;

import com.nangorblast.core.Entity;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.EventBus;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.map.GameMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

/**
 * The game world of one play-through (C-09): terrain, every entity, the timer, the state and the event bus.
 *
 * <p><b>Concurrency.</b> All fields are guarded by {@link #lock()}. Every thread that reads or changes the
 * world (logic, enemy, bomb/map) holds this one lock for its whole tick; the render thread never touches
 * the world and only reads an immutable {@link GameSnapshot}. Because there is exactly one lock and code
 * never waits for another lock while holding it, the threads cannot deadlock on lock order.
 *
 * <p>Movement rules match the shared test world {@code InMemoryWorld} that the enemy tests already use:
 * walls, blocks and active bombs stop everyone; enemies and the boss stop only the player; the player and
 * power-ups stop no one. So enemies can step onto the player (contact damage) and a bomb can be placed on
 * the player's own tile.
 */
public final class World implements WorldMutator {

    private final ReentrantLock lock = new ReentrantLock();
    private final GameMap map;
    private final EventBus events;
    private final List<Entity> entities = new ArrayList<>();
    private double secondsLeft = GameConstants.GAME_DURATION_SECONDS;
    private GameState state = GameState.PLAYING;

    public World(GameMap map, EventBus events) {
        this.map = Objects.requireNonNull(map, "map");
        this.events = Objects.requireNonNull(events, "events");
    }

    /** The single lock that guards this world. Hold it while calling any other method. */
    public ReentrantLock lock() {
        return lock;
    }

    public GameMap map() {
        return map;
    }

    @Override
    public void add(Entity entity) {
        entities.add(Objects.requireNonNull(entity, "entity"));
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
        return map.isInside(position);
    }

    @Override
    public boolean isWalkableFor(Position position, EntityKind mover) {
        if (!isInside(position) || !map.tileAt(position).isWalkable()) {
            return false;
        }
        for (Entity entity : entities) {
            if (entity.isActive() && entity.getPosition().equals(position) && blocks(entity.kind(), mover)) {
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
        for (Entity entity : entities) {
            if (entity.isActive() && entity.getPosition().equals(position) && type.isInstance(entity)) {
                return Optional.of(type.cast(entity));
            }
        }
        return Optional.empty();
    }

    /** Every active entity, in the order they were added. A copy, so callers may add or remove while looping. */
    public List<Entity> activeEntities() {
        return entitiesOf(Entity.class);
    }

    @Override
    public int remainingSeconds() {
        return (int) Math.ceil(Math.max(0, secondsLeft - GameConstants.TIME_EPSILON_SECONDS));
    }

    /** Adds time to the clock for the NANGOR cheat (X-05), never past the full game length. */
    public void addSeconds(int seconds) {
        secondsLeft = Math.min(GameConstants.GAME_DURATION_SECONDS, secondsLeft + Math.max(0, seconds));
    }

    /** Counts the game timer down. Only called while PLAYING, so pause freezes it (F09.5). */
    public void countDown(double deltaSeconds) {
        secondsLeft = Math.max(0, secondsLeft - Math.max(0, deltaSeconds));
    }

    @Override
    public GameState state() {
        return state;
    }

    public void setState(GameState state) {
        this.state = Objects.requireNonNull(state, "state");
    }

    private static boolean blocks(EntityKind occupant, EntityKind mover) {
        return switch (occupant) {
            case BLOCK, BOMB -> true;
            case NORMAL_ENEMY, BOSS -> mover == EntityKind.PLAYER;
            case PLAYER, POWER_UP -> false;
        };
    }
}
