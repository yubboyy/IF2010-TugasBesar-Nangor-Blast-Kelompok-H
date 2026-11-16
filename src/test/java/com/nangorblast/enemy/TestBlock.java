package com.nangorblast.enemy;

import com.nangorblast.core.Entity;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;

/** Stand-in for Almer's blocks, so enemy tests don't depend on the bomb package. */
public class TestBlock extends Entity {

    public TestBlock(Position position) {
        super(position);
    }

    @Override
    public EntityKind kind() {
        return EntityKind.BLOCK;
    }
}
