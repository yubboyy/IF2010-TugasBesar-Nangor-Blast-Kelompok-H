package com.nangorblast.bomb;

import com.nangorblast.core.BombType;
import com.nangorblast.core.GameConstants;
import com.nangorblast.player.Player;

public final class NormalBomb extends Bomb {
    public NormalBomb(Player owner) {
        super(owner, GameConstants.NORMAL_BOMB_FUSE_SECONDS);
    }

    @Override
    public BombType type() {
        return BombType.NORMAL;
    }

    @Override
    public int bossDamage() {
        return GameConstants.BOSS_DAMAGE_NORMAL_BOMB;
    }

    @Override
    public boolean breaksReinforced() {
        return false;
    }
}
