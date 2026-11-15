package com.nangorblast.block;

import java.util.Objects;
import java.util.Optional;

import com.nangorblast.core.BombType;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;

public final class DestructibleBlock extends Block {
    private final Optional<PowerUpType> hiddenPowerUp;

    public DestructibleBlock(Position position) {
        this(position, Optional.empty());
    }

    public DestructibleBlock(Position position, Optional<PowerUpType> hiddenPowerUp) {
        super(position);
        this.hiddenPowerUp = Objects.requireNonNull(hiddenPowerUp, "hiddenPowerUp");
    }

    /** Returns the guaranteed drop assigned by the map, if any (F06). */
    public Optional<PowerUpType> getHiddenPowerUp() {
        return hiddenPowerUp;
    }

    @Override
    public boolean isDestroyedBy(BombType type) {
        return true;
    }
}
