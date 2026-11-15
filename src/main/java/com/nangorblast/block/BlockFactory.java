package com.nangorblast.block;

import java.util.Objects;
import java.util.Optional;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;

/** Pattern: Simple Factory — creates the block described by the map (F04). */
public final class BlockFactory {
    /** An empty hiddenPowerUp leaves a destructible block eligible for a normal drop (F06). */
    public Block create(BlockType type, Position at, Optional<PowerUpType> hiddenPowerUp) {
        Objects.requireNonNull(hiddenPowerUp, "hiddenPowerUp");
        if (hiddenPowerUp.isPresent() && type != BlockType.DESTRUCTIBLE) {
            throw new IllegalArgumentException("Only destructible blocks can hold a hidden power-up");
        }
        return switch (type) {
            case INDESTRUCTIBLE -> new IndestructibleBlock(at);
            case DESTRUCTIBLE -> new DestructibleBlock(at, hiddenPowerUp);
            case REINFORCED -> new ReinforcedBlock(at);
        };
    }
}
