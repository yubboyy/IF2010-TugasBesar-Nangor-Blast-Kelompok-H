package com.nangorblast.block;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockFactoryTest {
    private final BlockFactory factory = new BlockFactory();

    @ParameterizedTest
    @EnumSource(BlockType.class)
    void create_withoutHiddenItem_buildsRequestedBlockAtMapPosition(BlockType type) {
        Position at = new Position(2, 1);

        Block block = factory.create(type, at, Optional.empty());

        assertEquals(at, block.getPosition());
        switch (type) {
            case INDESTRUCTIBLE -> assertInstanceOf(IndestructibleBlock.class, block);
            case DESTRUCTIBLE -> {
                DestructibleBlock destructible = assertInstanceOf(DestructibleBlock.class, block);
                assertTrue(destructible.getHiddenPowerUp().isEmpty());
            }
            case REINFORCED -> assertInstanceOf(ReinforcedBlock.class, block);
        }
    }

    @Test
    void create_withMapDetonator_preservesGuaranteedItem() {
        Position at = new Position(8, 1);
        Optional<PowerUpType> item = Optional.of(PowerUpType.REMOTE_DETONATOR);

        Block block = factory.create(BlockType.DESTRUCTIBLE, at, item);

        assertEquals(at, block.getPosition());
        assertEquals(item, assertInstanceOf(DestructibleBlock.class, block).getHiddenPowerUp());
    }

    @ParameterizedTest
    @EnumSource(value = BlockType.class, names = {"INDESTRUCTIBLE", "REINFORCED"})
    void create_withHiddenItemInSolidBlock_rejectsInvalidMapEntry(BlockType type) {
        assertThrows(IllegalArgumentException.class,
                () -> factory.create(type, new Position(2, 1), Optional.of(PowerUpType.REMOTE_DETONATOR)));
    }
}
