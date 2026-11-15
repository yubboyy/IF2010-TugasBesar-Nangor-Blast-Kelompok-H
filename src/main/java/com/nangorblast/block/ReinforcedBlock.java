package com.nangorblast.block;

import com.nangorblast.core.BombType;
import com.nangorblast.core.Position;

public final class ReinforcedBlock extends Block {
    public ReinforcedBlock(Position position) {
        super(position);
    }

    @Override
    public boolean isDestroyedBy(BombType type) {
        return type == BombType.PUMPED;
    }
}
