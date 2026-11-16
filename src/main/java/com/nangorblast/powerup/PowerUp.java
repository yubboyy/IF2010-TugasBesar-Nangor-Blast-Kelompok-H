package com.nangorblast.powerup;

import java.util.Objects;

import com.nangorblast.core.Entity;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.player.Player;

public final class PowerUp extends Entity {
    private final PowerUpType type;

    public PowerUp(PowerUpType type, Position at) {
        super(at);
        this.type = Objects.requireNonNull(type, "type");
    }

    @Override
    public EntityKind kind() {
        return EntityKind.POWER_UP;
    }

    public PowerUpType type() {
        return type;
    }

    /** Applies this item once; even a player already at the cap consumes it (F06). */
    public void applyTo(Player player) {
        if (!isActive()) {
            return;
        }
        switch (type) {
            case BOMB_UP -> player.increaseBombCapacity();
            case FIRE_UP -> player.increaseBlastRange();
            case SPEED_UP -> player.increaseSpeed();
            case REMOTE_DETONATOR -> player.unlockRemote();
            case HEART -> player.addLife();
        }
        deactivate();
    }
}
