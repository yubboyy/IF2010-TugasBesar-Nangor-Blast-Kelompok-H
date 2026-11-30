package com.nangorblast.bomb;

import java.util.HashSet;
import java.util.Set;

import com.nangorblast.block.Block;
import com.nangorblast.core.Damageable;
import com.nangorblast.core.Direction;
import com.nangorblast.core.Entity;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;

/** Resolves blast propagation and damage under the world lock (F03). */
final class ExplosionSystem {
    private final WorldMutator world;

    ExplosionSystem(WorldMutator world) {
        this.world = world;
    }

    Explosion start(Bomb bomb) {
        Position center = bomb.getPosition();
        Set<Position> tiles = new HashSet<>();
        tiles.add(center);
        for (Direction direction : Direction.values()) {
            Position at = center;
            for (int distance = 0; distance < bomb.getBlastRange(); distance++) {
                at = at.step(direction);
                if (!world.isInside(at) || stopsBlast(at, bomb)) {
                    break;
                }
                tiles.add(at);
            }
        }
        return new Explosion(tiles, bomb.bossDamage());
    }

    void applyDamage(Explosion explosion) {
        for (Position at : explosion.tiles()) {
            for (Entity entity : world.entitiesAt(at)) {
                if (entity.kind() != EntityKind.POWER_UP && entity instanceof Damageable target) {
                    explosion.hit(target);
                }
            }
        }
    }

    private boolean stopsBlast(Position at, Bomb bomb) {
        // White Glacier walls are block entities. Ice does not stop a blast (F03.2.13).
        var obstacle = world.firstAt(at, Block.class);
        if (obstacle.isEmpty()) {
            return false;
        }
        Block block = obstacle.get();
        if (block.isDestroyedBy(bomb.type())) {
            block.deactivate();
            world.remove(block);
            world.events().publish(new GameEvent.BlockDestroyed(block, at));
        }
        return true;
    }
}
