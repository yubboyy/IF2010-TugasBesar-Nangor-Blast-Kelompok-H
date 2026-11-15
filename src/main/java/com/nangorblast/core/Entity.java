package com.nangorblast.core;

import java.util.Objects;

/**
 * Base class for everything that occupies a tile: player, enemies, boss, bombs, blocks, power-ups.
 * Each owner extends it for their own types (Inheritance) and answers {@link #kind()} (Polymorphism).
 *
 * <p>Fields are only read and written by loop threads while they hold the world lock.
 */
public abstract class Entity {

    private Position position;  // guarded by world lock
    private boolean active = true;  // guarded by world lock

    protected Entity(Position position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    public abstract EntityKind kind();

    public Position getPosition() {
        return position;
    }

    /** False once the entity is destroyed, defeated, picked up, or has exploded. */
    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        active = false;
    }

    /** Only the entity itself (or its subclass) decides when it moves. */
    protected void moveTo(Position newPosition) {
        position = Objects.requireNonNull(newPosition, "newPosition");
    }

    @Override
    public String toString() {
        return kind() + "@" + position;
    }
}
