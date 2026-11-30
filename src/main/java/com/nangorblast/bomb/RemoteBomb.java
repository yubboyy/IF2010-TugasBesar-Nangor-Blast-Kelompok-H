package com.nangorblast.bomb;

import com.nangorblast.core.BombType;
import com.nangorblast.core.GameConstants;
import com.nangorblast.player.Player;

/** A bomb that waits for a manual trigger instead of using a fuse (F02.2.3). */
public final class RemoteBomb extends Bomb {
    public RemoteBomb(Player owner) {
        super(owner);
    }

    @Override
    public BombType type() {
        return BombType.REMOTE;
    }

    @Override
    public int bossDamage() {
        return GameConstants.BOSS_DAMAGE_REMOTE_BOMB;
    }

    @Override
    public boolean breaksReinforced() {
        return false;
    }
}
