package com.nangorblast.bomb;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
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
    private final Set<Bomb> pending = new LinkedHashSet<>();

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
        triggerIfBurning(bomb);
        return true;
    }

    private void triggerIfBurning(Bomb bomb) {
        if (activeBlasts.values().stream().anyMatch(blast -> blast.tiles().contains(bomb.getPosition()))
                && bomb.detonateNow()) {
            Deque<Bomb> triggered = new ArrayDeque<>();
            triggered.addLast(bomb);
            startExplosions(triggered);
        }
    }

    /** Called under the world lock. True when the adjacent bomb moved its first tile. */
    public boolean tryKick(Position bombAt, Direction direction) {
        Bomb bomb = world.firstAt(bombAt, Bomb.class).orElse(null);
        return bomb != null && pending.contains(bomb) && bomb.kickDirection() == null && rollOneTile(bomb, direction);
    }

    private boolean rollOneTile(Bomb bomb, Direction direction) {
        Position next = bomb.getPosition().step(direction);
        if (!canRollTo(next)) {
            bomb.stopRolling();
            return false;
        }
        bomb.rollTo(next, direction);
        triggerIfBurning(bomb);
        return true;
    }

    private boolean canRollTo(Position tile) {
        return world.isWalkableFor(tile, EntityKind.BOMB)
                && world.entitiesAt(tile).stream().noneMatch(entity -> switch (entity.kind()) {
                    case PLAYER, NORMAL_ENEMY, BOSS -> true;
                    default -> false;
                });
    }

    /**
     * Triggers all active Remote Bombs owned by this player (F02.3.3).
     * Call under the world lock. Returns whether any of the player's Remote Bombs was triggered.
     */
    public boolean detonateRemoteBombs(Player owner) {
        Deque<Bomb> triggered = new ArrayDeque<>();
        for (Bomb bomb : pending) {
            if (bomb instanceof RemoteBomb && bomb.getOwner() == owner && bomb.isActive() && bomb.detonateNow()) {
                triggered.addLast(bomb);
            }
        }
        if (triggered.isEmpty()) {
            return false;
        }
        startExplosions(triggered);
        return true;
    }

    @Override
    public void tick(double deltaSeconds) {
        while (deltaSeconds > 0 && !pending.isEmpty()) {
            double nextStep = Double.POSITIVE_INFINITY;
            double nextFuse = Double.POSITIVE_INFINITY;
            for (Bomb bomb : pending) {
                nextStep = Math.min(nextStep, bomb.secondsUntilStep());
                nextFuse = Math.min(nextFuse, bomb.secondsUntilFuse());
            }
            if (nextStep == Double.POSITIVE_INFINITY) {
                tickTimers(deltaSeconds);
                return;
            }
            double elapsed = Math.min(deltaSeconds, Math.min(nextStep, nextFuse));
            // Resolve a fuse or chain at this instant before moving any bomb due for a step.
            tickTimers(elapsed);
            for (Bomb bomb : List.copyOf(pending)) {
                if (bomb.secondsUntilStep() <= GameConstants.TIME_EPSILON_SECONDS) {
                    rollOneTile(bomb, bomb.kickDirection());
                }
            }
            deltaSeconds -= elapsed;
        }
    }

    private void tickTimers(double deltaSeconds) {
        List<Bomb> bombs = List.copyOf(pending);
        Deque<Bomb> triggered = new ArrayDeque<>();
        // Advance every timer before propagation so chained bombs get a full blast duration.
        for (Bomb bomb : bombs) {
            bomb.tick(deltaSeconds);
            if (bomb.isActive()) {
                continue;
            }
            Explosion blast = activeBlasts.get(bomb);
            if (blast == null) {
                triggered.addLast(bomb);
            } else if (!bomb.isFinished()) {
                explosions.applyDamage(blast);
            }
        }
        startExplosions(triggered);

        for (Bomb bomb : bombs) {
            if (bomb.isFinished()) {
                activeBlasts.remove(bomb);
                pending.remove(bomb);
                Player owner = bomb.getOwner();
                owner.onBombFinished();
                world.events().publish(new GameEvent.BombExploded(bomb, owner));
            }
        }
    }

    private void startExplosions(Deque<Bomb> triggered) {
        while (!triggered.isEmpty()) {
            Bomb bomb = triggered.removeFirst();
            world.remove(bomb);
            Explosion blast = explosions.start(bomb);
            activeBlasts.put(bomb, blast);
            explosions.applyDamage(blast);

            for (Position tile : blast.tiles()) {
                Bomb neighbor = world.firstAt(tile, Bomb.class).orElse(null);
                // Deactivate on enqueue so overlapping blasts cannot queue the same bomb twice.
                if (neighbor != null && pending.contains(neighbor) && neighbor.detonateNow()) {
                    triggered.addLast(neighbor);
                }
            }
        }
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
