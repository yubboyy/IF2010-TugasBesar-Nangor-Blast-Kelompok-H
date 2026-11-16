package com.nangorblast.bomb;

import java.util.ArrayList;
import java.util.List;

import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.core.Tickable;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.player.Player;

/** Placement and capacity accounting run under the engine's world lock. */
public final class BombSystem implements Tickable {
    private final WorldMutator world;
    private final List<Bomb> pending = new ArrayList<>();

    public BombSystem(WorldMutator world) {
        this.world = world;
    }

    /** Places a Normal Bomb if the selected type, tile and capacity permit it (F02). */
    public boolean placeBomb(Player player) {
        Position at = player.getPosition();
        if (!player.canPlaceBomb() || player.getSelectedBombType() != BombType.NORMAL
                || !world.isWalkableFor(at, EntityKind.PLAYER) || world.firstAt(at, Bomb.class).isPresent()) {
            return false;
        }
        Bomb bomb = new NormalBomb(player);
        world.add(bomb);
        pending.add(bomb);
        player.onBombPlaced();
        world.events().publish(new GameEvent.BombPlaced(bomb, player));
        return true;
    }

    @Override
    public void tick(double deltaSeconds) {
        for (Bomb bomb : List.copyOf(pending)) {
            bomb.tick(deltaSeconds);
            if (bomb.isFinished()) {
                pending.remove(bomb);
                world.remove(bomb);
                Player owner = bomb.getOwner();
                owner.onBombFinished();
                world.events().publish(new GameEvent.BombExploded(bomb, owner));
            }
        }
    }
}
