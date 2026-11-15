package com.nangorblast.block;

import com.nangorblast.core.BombType;
import com.nangorblast.core.Position;

public final class IndestructibleBlock extends Block {
    public IndestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean isDestroyedBy(BombType type) {
        return false;
    }
}
