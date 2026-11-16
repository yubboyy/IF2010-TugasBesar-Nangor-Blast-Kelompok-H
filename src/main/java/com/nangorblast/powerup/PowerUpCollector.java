package com.nangorblast.powerup;

import java.util.Optional;

import com.nangorblast.core.GameEvent;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.player.Player;

public final class PowerUpCollector {
    private final WorldMutator world;

    public PowerUpCollector(WorldMutator world) {
        this.world = world;
    }

    /** Called under the world lock after each successful player step, including an ice slide. */
    public boolean collectAt(Player player) {
        Optional<PowerUp> found = world.firstAt(player.getPosition(), PowerUp.class);
        if (found.isEmpty()) {
            return false;
        }
        PowerUp item = found.get();
        item.applyTo(player);
        world.remove(item);
        world.events().publish(new GameEvent.PowerUpCollected(player, item));
        return true;
    }
}
