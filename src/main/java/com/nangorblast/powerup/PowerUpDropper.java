package com.nangorblast.powerup;

import java.util.Objects;
import java.util.Optional;
import java.util.Random;

import com.nangorblast.block.DestructibleBlock;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.core.WorldMutator;

/** Pattern: Observer — one instance per world listens for destroyed blocks (F06). */
public final class PowerUpDropper {
    private final WorldMutator world;
    private final Random random;

    public PowerUpDropper(WorldMutator world, Random random) {
        this.world = world;
        this.random = Objects.requireNonNull(random, "random");
        world.events().subscribe(GameEvent.BlockDestroyed.class, this::onBlockDestroyed);
    }

    private void onBlockDestroyed(GameEvent.BlockDestroyed event) {
        if (!(event.block() instanceof DestructibleBlock block)) {
            return;
        }
        Optional<PowerUpType> hidden = block.getHiddenPowerUp();
        if (hidden.isPresent()) {
            world.add(new PowerUp(hidden.get(), event.at()));
        } else if (random.nextDouble() < GameConstants.POWER_UP_DROP_CHANCE) {
            PowerUpType[] types = PowerUpType.values();
            world.add(new PowerUp(types[random.nextInt(types.length)], event.at()));
        }
    }
}
