package com.nangorblast.bomb;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.core.Tickable;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.player.Player;

/** Placement and capacity accounting run under the engine's world lock. */
public final class BombSystem implements Tickable {
    private final WorldMutator world;
    private final ExplosionSystem explosions;
    private final Map<Bomb, Explosion> activeBlasts = new HashMap<>();
    private final List<Bomb> pending = new ArrayList<>();

    public BombSystem(WorldMutator world) {
        this.world = world;
        explosions = new ExplosionSystem(world);
    }

    /** Places the selected bomb if its type, tile and capacity permit it (F02). */
    public boolean placeBomb(Player player) {
        Position at = player.getPosition();
        if (!player.canPlaceBomb() || !world.isWalkableFor(at, EntityKind.PLAYER)
                || world.firstAt(at, Bomb.class).isPresent()) {
            return false;
        }
        Bomb bomb = switch (player.getSelectedBombType()) {
            case NORMAL -> new NormalBomb(player);
            case PUMPED -> new PumpedBomb(player);
            case REMOTE -> new RemoteBomb(player);
        };
        world.add(bomb);
        pending.add(bomb);
        player.onBombPlaced();
        world.events().publish(new GameEvent.BombPlaced(bomb, player));
        return true;
    }

    /**
     * Triggers all active Remote Bombs owned by this player (F02.3.3).
     * Call under the world lock. Returns whether any bomb was triggered.
     */
    public boolean detonateRemoteBombs(Player owner) {
        boolean triggered = false;
        for (Bomb bomb : List.copyOf(pending)) {
            if (bomb instanceof RemoteBomb && bomb.getOwner() == owner && bomb.isActive() && bomb.detonateNow()) {
                startExplosion(bomb);
                triggered = true;
            }
        }
        return triggered;
    }

    @Override
    public void tick(double deltaSeconds) {
        if (deltaSeconds <= 0) {
            return;
        }
        for (Bomb bomb : List.copyOf(pending)) {
            bomb.tick(deltaSeconds);
            if (bomb.isActive()) {
                continue;
            }
            Explosion blast = activeBlasts.get(bomb);
            if (blast == null) {
                startExplosion(bomb);
            } else if (!bomb.isFinished()) {
                explosions.applyDamage(blast);
            }
            if (bomb.isFinished()) {
                activeBlasts.remove(bomb);
                pending.remove(bomb);
                Player owner = bomb.getOwner();
                owner.onBombFinished();
                world.events().publish(new GameEvent.BombExploded(bomb, owner));
            }
        }
    }

    private void startExplosion(Bomb bomb) {
        world.remove(bomb);
        Explosion blast = explosions.start(bomb);
        activeBlasts.put(bomb, blast);
        explosions.applyDamage(blast);
    }

    /** Returns an immutable view of the active blast tiles. Read under the world lock (F03). */
    public Set<Position> explosionTiles() {
        Set<Position> tiles = new HashSet<>();
        for (Explosion blast : activeBlasts.values()) {
            tiles.addAll(blast.tiles());
        }
        return Set.copyOf(tiles);
    }
}
