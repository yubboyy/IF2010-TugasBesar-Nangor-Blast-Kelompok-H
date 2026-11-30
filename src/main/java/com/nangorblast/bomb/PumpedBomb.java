package com.nangorblast.bomb;

import com.nangorblast.core.BombType;
import com.nangorblast.core.GameConstants;
import com.nangorblast.player.Player;

/** A longer-fused bomb with extra range and increased damage to a vulnerable boss (F02.2.2). */
public final class PumpedBomb extends Bomb {
    public PumpedBomb(Player owner) {
        super(owner, GameConstants.PUMPED_BOMB_FUSE_SECONDS,
                Math.min(owner.getBlastRange() + GameConstants.PUMPED_EXTRA_RANGE, GameConstants.PUMPED_MAX_RANGE));
    }

    @Override
    public BombType type() {
        return BombType.PUMPED;
    }

    @Override
    public int bossDamage() {
        return GameConstants.BOSS_DAMAGE_PUMPED_BOMB;
    }

    @Override
    public boolean breaksReinforced() {
        return true;
    }
}
