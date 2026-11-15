package com.nangorblast.block;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.testing.InMemoryWorld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockTest {
    private static final Position TILE = new Position(2, 2);

    @Test
    void destructibleBlock_withoutAssignedItem_hasNoGuaranteedDrop() {
        assertTrue(new DestructibleBlock(TILE).getHiddenPowerUp().isEmpty());
    }

    @Test
    void destructibleBlock_withHiddenDetonator_preservesDropAfterDestruction() {
        DestructibleBlock block = new DestructibleBlock(TILE, Optional.of(PowerUpType.REMOTE_DETONATOR));

        block.deactivate();

        assertEquals(Optional.of(PowerUpType.REMOTE_DETONATOR), block.getHiddenPowerUp());
    }

    @ParameterizedTest
    @EnumSource(BombType.class)
    void indestructibleBlock_hitByBomb_keepsTileBlocked(BombType type) {
        assertBlastOutcome(new IndestructibleBlock(TILE), type, false);
    }

    @ParameterizedTest
    @EnumSource(BombType.class)
    void destructibleBlock_hitByBomb_freesTile(BombType type) {
        assertBlastOutcome(new DestructibleBlock(TILE), type, true);
    }

    @ParameterizedTest
    @EnumSource(BombType.class)
    void reinforcedBlock_hitByBomb_onlyPumpedFreesTile(BombType type) {
        assertBlastOutcome(new ReinforcedBlock(TILE), type, type == BombType.PUMPED);
    }

    private void assertBlastOutcome(Block block, BombType type, boolean shouldBreak) {
        InMemoryWorld world = new InMemoryWorld();
        world.add(block);
        assertTrue(block.isActive());
        assertEquals(EntityKind.BLOCK, block.kind());
        assertFalse(world.isWalkableFor(TILE, EntityKind.PLAYER));

        boolean breaks = block.isDestroyedBy(type);
        assertEquals(shouldBreak, breaks);
        if (breaks) {
            block.deactivate();
            world.remove(block);
        }

        assertEquals(shouldBreak, world.isWalkableFor(TILE, EntityKind.PLAYER));
    }
}
