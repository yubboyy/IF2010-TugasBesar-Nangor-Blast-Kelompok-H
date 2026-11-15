package com.nangorblast.map.loading;

import java.util.ArrayList;
import java.util.List;

import com.nangorblast.core.Position;
import com.nangorblast.map.BossArena;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.MapPositions;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.SpawnKind;

/** Q5 interim: the configured boss arena lies inside the map and contains the boss spawn (F00.2). */
final class BossArenaRule implements ValidationRule<MapSetup> {

    @Override
    public List<String> check(MapSetup setup) {
        GameMap map = setup.gameMap();
        BossArena arena = setup.config().bossArena();
        List<String> problems = new ArrayList<>();
        if (!map.isInside(arena.topLeft()) || !map.isInside(arena.bottomRight())) {
            problems.add("The boss arena " + MapPositions.coordinates(arena.topLeft()) + " to "
                    + MapPositions.coordinates(arena.bottomRight()) + " reaches outside the map");
        }
        for (Position bossSpawn : map.spawnsOf(SpawnKind.BOSS)) {
            if (!arena.contains(bossSpawn)) {
                problems.add("The boss spawn " + MapPositions.coordinates(bossSpawn)
                        + " is outside the boss arena (F00.2: the boss starts in its area)");
            }
        }
        return problems;
    }
}
