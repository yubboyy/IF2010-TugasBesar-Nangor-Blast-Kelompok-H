package com.nangorblast.map.loading;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapPositions;
import com.nangorblast.map.SpawnKind;
import com.nangorblast.map.TileType;

/**
 * F00.3.5: from 'P' the player can reach the boss and the exit.
 * F00.3.6: the map can be finished, so every Normal Enemy spawn is reachable too.
 * Both use {@link PlayerReachability}, which follows the real movement rules, ice included.
 */
final class ReachabilityRule implements ValidationRule<LoadedMap> {

    @Override
    public List<String> check(LoadedMap loaded) {
        GameMap map = loaded.map();
        if (map.width() > GameConstants.MAP_WIDTH || map.height() > GameConstants.MAP_HEIGHT) {
            return List.of(); // MapSizeRule already reports it, and the slide limit assumes the real size
        }
        List<Position> playerSpawns = map.spawnsOf(SpawnKind.PLAYER);
        if (playerSpawns.size() != 1) {
            return List.of(); // SpawnCountRule already reports it; there is no single start to search from
        }
        Set<Position> reachable = new PlayerReachability(loaded).from(playerSpawns.get(0));
        List<String> problems = new ArrayList<>();
        requireAll(reachable, map.spawnsOf(SpawnKind.BOSS), "the boss", "F00.3.5", problems);
        requireAll(reachable, map.tilesOf(TileType.EXIT), "the exit", "F00.3.5", problems);
        requireAll(reachable, map.enemySpawns(), "the Normal Enemy", "F00.3.6", problems);
        return problems;
    }

    private static void requireAll(Set<Position> reachable, List<Position> targets, String what, String specId,
            List<String> problems) {
        for (Position target : targets) {
            if (!reachable.contains(target)) {
                problems.add(String.format("The player cannot reach %s at %s (%s)",
                        what, MapPositions.describe(target), specId));
            }
        }
    }
}
