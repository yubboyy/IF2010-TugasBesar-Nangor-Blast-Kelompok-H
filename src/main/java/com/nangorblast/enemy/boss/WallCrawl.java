package com.nangorblast.enemy.boss;

import com.nangorblast.core.Direction;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.core.WorldView;
import com.nangorblast.enemy.PathFinder;
import com.nangorblast.map.BossArena;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Wall Crawl (F05.3.5): Mantis scuttles along the arena wall to a new tile in 1 s. No damage while
 * moving, contact damage again once it arrives. The warning marks the destination.
 * In phase 2 Mantis follows up with a Scythe Swipe toward the player (see {@link Mantis}).
 *
 * <p>Destinations are arena tiles next to a wall, a block, or the arena edge, reachable inside
 * the arena. The walk is spread evenly over the active second.
 *
 * <p>One instance per Mantis: it remembers how far along the path the current crawl is.
 */
final class WallCrawl implements BossAttack {

    private int stepsTaken;

    @Override
    public String name() {
        return "Wall Crawl";
    }

    @Override
    public boolean isUsable(Boss boss, WorldView world) {
        return !destinations(boss, world).isEmpty();
    }

    @Override
    public AttackPlan lockTarget(Boss boss, WorldView world) {
        Map<Position, Position> cameFrom = PathFinder.searchFrom(boss.getPosition(), boss::canEnter);
        List<Position> options = destinations(boss, cameFrom, world);
        if (options.isEmpty()) {
            return AttackPlan.area(boss.getFacing(), boss.getPosition(), Set.of(boss.getPosition()));
        }
        Position destination = options.get(boss.random().nextInt(options.size()));
        List<Position> path = PathFinder.pathTo(destination, boss.getPosition(), cameFrom);
        return new AttackPlan(
                AttackAreas.facingToward(boss.getPosition(), destination, boss.getFacing()),
                destination, Set.of(destination), path);
    }

    @Override
    public double activeSeconds(int phase) {
        return GameConstants.MANTIS_WALL_CRAWL_SECONDS;
    }

    @Override
    public boolean makesBossVulnerable() {
        return false;
    }

    @Override
    public boolean hurtsPlayersInZone() {
        return false;
    }

    @Override
    public boolean allowsContactDamageWhileActive() {
        return false;
    }

    @Override
    public void onActivate(Boss boss, AttackPlan plan, WorldMutator world) {
        stepsTaken = 0;
    }

    @Override
    public void whileActive(Boss boss, AttackPlan plan, double activeSecondsElapsed, WorldMutator world) {
        List<Position> path = plan.path();
        if (path.isEmpty()) {
            return;
        }
        double secondsPerStep = activeSeconds(boss.getPhase()) / path.size();
        int stepsDue = Math.min(path.size(),
                (int) ((activeSecondsElapsed + GameConstants.TIME_EPSILON_SECONDS) / secondsPerStep));
        while (stepsTaken < stepsDue) {
            Position next = path.get(stepsTaken);
            if (!boss.canEnter(next)) {
                stepsTaken = path.size();  // something moved into the way: stop where we are
                return;
            }
            boss.relocateTo(next);
            stepsTaken++;
        }
    }

    private static List<Position> destinations(Boss boss, WorldView world) {
        return destinations(boss, PathFinder.searchFrom(boss.getPosition(), boss::canEnter), world);
    }

    private static List<Position> destinations(Boss boss, Map<Position, Position> reachable, WorldView world) {
        List<Position> found = new ArrayList<>();
        for (Position tile : reachable.keySet()) {
            if (!tile.equals(boss.getPosition()) && isNextToWall(boss, world, tile)) {
                found.add(tile);
            }
        }
        // HashMap order isn't stable; sort so a seeded Random always picks the same tile.
        found.sort(Comparator.comparingInt(Position::y).thenComparingInt(Position::x));
        return found;
    }

    static boolean isOnArenaEdge(BossArena arena, Position tile) {
        return arena.contains(tile)
                && (tile.x() == arena.topLeft().x() || tile.x() == arena.bottomRight().x()
                || tile.y() == arena.topLeft().y() || tile.y() == arena.bottomRight().y());
    }

    private static boolean isNextToWall(Boss boss, WorldView world, Position tile) {
        if (isOnArenaEdge(boss.getArena(), tile)) {
            return true;
        }
        for (Direction direction : Direction.values()) {
            if (AttackAreas.isSolid(world, tile.step(direction))) {
                return true;
            }
        }
        return false;
    }
}
