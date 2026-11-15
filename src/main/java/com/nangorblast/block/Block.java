package com.nangorblast.block;

import com.nangorblast.core.BombType;
import com.nangorblast.core.Entity;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.Position;

/** A block occupies one tile and stops the blast that reaches it (F03, F04). */
public abstract class Block extends Entity {
    protected Block(Position position) {
        super(position);
    }

    @Override
    public final EntityKind kind() {
        return EntityKind.BLOCK;
    }

    /** Returns whether this bomb type can destroy the block (F04). */
    public abstract boolean isDestroyedBy(BombType type);
}
