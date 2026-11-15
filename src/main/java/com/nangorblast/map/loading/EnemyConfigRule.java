package com.nangorblast.map.loading;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.nangorblast.core.Position;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapPositions;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.NormalEnemySetup;

/**
 * F00.3.3 / F05.2: each 'E' spawn gets exactly one configured enemy, and every patrol route starts
 * at its enemy's spawn and only uses tiles an enemy can walk on.
 */
final class EnemyConfigRule implements ValidationRule<MapSetup> {

    @Override
    public List<String> check(MapSetup setup) {
        List<String> problems = new ArrayList<>();
        List<Position> spawns = setup.gameMap().enemySpawns();
        Set<Position> configured = new HashSet<>();
        int number = 0;
        for (NormalEnemySetup enemy : setup.config().enemies()) {
            number++;
            String name = "enemy." + number;
            if (!spawns.contains(enemy.spawn())) {
                problems.add(name + ".spawn " + MapPositions.coordinates(enemy.spawn())
                        + " is not an 'E' spawn on the map (F00.3.3)");
            } else if (!configured.add(enemy.spawn())) {
                problems.add(name + ".spawn " + MapPositions.coordinates(enemy.spawn())
                        + " is configured twice; each spawn makes exactly one enemy (F00.3.3)");
            }
            checkRoute(setup.map(), name, enemy, problems);
        }
        for (Position spawn : spawns) {
            if (!configured.contains(spawn)) {
                problems.add("The 'E' spawn at " + MapPositions.coordinates(spawn)
                        + " has no enemy.N entry in the config (F00.3.3)");
            }
        }
        return problems;
    }

    private static void checkRoute(LoadedMap map, String name, NormalEnemySetup enemy, List<String> problems) {
        if (!enemy.route().contains(enemy.spawn())) {
            problems.add(name + ".route does not pass its spawn " + MapPositions.coordinates(enemy.spawn()) + " (F05.2)");
        }
        for (Position tile : enemy.route().tiles()) {
            if (!isWalkableForEnemy(map, tile)) {
                problems.add(name + ".route crosses " + MapPositions.coordinates(tile)
                        + ", which is a wall, a block or outside the map (F05.2)");
                return; // one message per route is enough to find the mistake
            }
        }
    }

    private static boolean isWalkableForEnemy(LoadedMap map, Position tile) {
        return map.map().isInside(tile) && map.map().tileAt(tile).isWalkable() && map.blockAt(tile).isEmpty();
    }
}
