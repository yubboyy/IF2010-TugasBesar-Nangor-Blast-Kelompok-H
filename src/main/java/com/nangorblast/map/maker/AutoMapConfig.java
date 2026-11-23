package com.nangorblast.map.maker;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.map.BlockSpec;
import com.nangorblast.map.BossArena;
import com.nangorblast.map.EnemyBehaviour;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapConfig;
import com.nangorblast.map.NormalEnemySetup;
import com.nangorblast.map.PatrolRoute;
import com.nangorblast.map.PowerUpSpec;
import com.nangorblast.map.SpawnKind;
import com.nangorblast.map.SpawnSpec;
import com.nangorblast.map.loading.PlayerReachability;

/**
 * Works out the gameplay config of a map made in the Map Maker. The player only draws tiles (B03),
 * so patrol routes, the boss arena and the guaranteed Remote Detonator are derived from the map the
 * same way config/white_glacier.properties sets them by hand.
 */
public final class AutoMapConfig {

    // D-12: three Patrol Enemies and two Chase Enemies, in reading order of the spawns.
    private static final int PATROL_ENEMIES = 3;

    // The official arena is columns 5..12, rows 6..8 around Mantis at (9,7): 4 left, 3 right, 1 up, 1 down.
    private static final int ARENA_LEFT = 4;
    private static final int ARENA_RIGHT = 3;
    private static final int ARENA_UP = 1;
    private static final int ARENA_DOWN = 1;

    private AutoMapConfig() {
    }

    /** Never fails: a map that still misses spawns gets a config for whatever it has so far. */
    public static MapConfig forMap(Path mapFile, LoadedMap map) {
        return new MapConfig(mapFile, enemies(map), arena(map.map()), remoteDetonatorBlock(map));
    }

    private static List<NormalEnemySetup> enemies(LoadedMap map) {
        List<NormalEnemySetup> enemies = new ArrayList<>();
        for (Position spawn : map.map().enemySpawns()) {
            EnemyBehaviour behaviour = enemies.size() < PATROL_ENEMIES ? EnemyBehaviour.PATROL : EnemyBehaviour.CHASE;
            enemies.add(new NormalEnemySetup(spawn, behaviour, routeThrough(map, spawn)));
        }
        return enemies;
    }

    // The straight corridor through the spawn, walked back and forth; the longer of the two directions.
    private static PatrolRoute routeThrough(LoadedMap map, Position spawn) {
        Position left = farthest(map, spawn, Direction.LEFT);
        Position right = farthest(map, spawn, Direction.RIGHT);
        Position up = farthest(map, spawn, Direction.UP);
        Position down = farthest(map, spawn, Direction.DOWN);
        boolean vertical = down.y() - up.y() > right.x() - left.x();
        Position from = vertical ? up : left;
        Position to = vertical ? down : right;
        return new PatrolRoute(from.equals(to) ? List.of(from) : List.of(from, to));
    }

    private static Position farthest(LoadedMap map, Position from, Direction direction) {
        Position current = from;
        while (isFreeForPatrol(map, current.step(direction))) {
            current = current.step(direction);
        }
        return current;
    }

    // Ground an enemy can walk on that holds no block and no other spawn, so a route never runs over the player.
    private static boolean isFreeForPatrol(LoadedMap map, Position tile) {
        if (!map.map().isInside(tile) || !map.map().tileAt(tile).isWalkable() || map.blockAt(tile).isPresent()) {
            return false;
        }
        for (SpawnSpec spawn : map.spawns()) {
            if (spawn.position().equals(tile)) {
                return false;
            }
        }
        return true;
    }

    private static BossArena arena(GameMap map) {
        List<Position> bosses = map.spawnsOf(SpawnKind.BOSS);
        if (bosses.size() != 1) {
            return new BossArena(new Position(0, 0), new Position(map.width() - 1, map.height() - 1));
        }
        Position boss = bosses.get(0);
        return new BossArena(
                new Position(Math.max(0, boss.x() - ARENA_LEFT), Math.max(0, boss.y() - ARENA_UP)),
                new Position(Math.min(map.width() - 1, boss.x() + ARENA_RIGHT),
                        Math.min(map.height() - 1, boss.y() + ARENA_DOWN)));
    }

    // F06.3.9: an 'r' the player can reach is the guarantee; otherwise the first Destructible Block in reach.
    private static Optional<Position> remoteDetonatorBlock(LoadedMap map) {
        List<Position> players = map.map().spawnsOf(SpawnKind.PLAYER);
        if (players.size() != 1) {
            return Optional.empty();
        }
        Set<Position> reachable = new PlayerReachability(map).from(players.get(0));
        for (PowerUpSpec powerUp : map.powerUps()) {
            if (powerUp.type() == PowerUpType.REMOTE_DETONATOR && reachable.contains(powerUp.position())) {
                return Optional.empty();
            }
        }
        for (BlockSpec block : map.blocks()) {
            if (block.kind() == BlockType.DESTRUCTIBLE && reachable.contains(block.position())) {
                return Optional.of(block.position());
            }
        }
        return Optional.empty();
    }
}
