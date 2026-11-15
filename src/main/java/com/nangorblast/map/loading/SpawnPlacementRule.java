package com.nangorblast.map.loading;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.nangorblast.core.Position;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapPositions;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.SpawnSpec;
import com.nangorblast.map.TileType;

/**
 * F00.3.4: every spawn is on a tile someone can stand on, and no two spawns share a tile.
 * A text map can't break this (one symbol per tile), but a map built in the Map Maker can.
 */
final class SpawnPlacementRule implements ValidationRule<LoadedMap> {

    @Override
    public List<String> check(LoadedMap loaded) {
        List<String> problems = new ArrayList<>();
        Map<Position, SpawnSpec> firstSpawnAt = new HashMap<>();
        for (SpawnSpec spawn : loaded.spawns()) {
            checkStandable(loaded, spawn, problems);
            SpawnSpec earlier = firstSpawnAt.putIfAbsent(spawn.position(), spawn);
            if (earlier != null) {
                problems.add(String.format("Spawns '%c' and '%c' share %s; spawns may not overlap (F00.3.4)",
                        symbolOf(earlier), symbolOf(spawn), MapPositions.describe(spawn.position())));
            }
        }
        return problems;
    }

    private static void checkStandable(LoadedMap loaded, SpawnSpec spawn, List<String> problems) {
        Position position = spawn.position();
        if (!loaded.map().isInside(position)) {
            problems.add(String.format("Spawn '%c' at %s is outside the map (F00.3.4)",
                    symbolOf(spawn), MapPositions.describe(position)));
            return;
        }
        TileType ground = loaded.map().tileAt(position);
        if (!ground.isWalkable() || ground == TileType.EXIT) {
            problems.add(String.format("Spawn '%c' at %s is on %s, not on a free walkable tile (F00.3.4)",
                    symbolOf(spawn), MapPositions.describe(position), ground));
        } else if (loaded.blockAt(position).isPresent()) {
            problems.add(String.format("Spawn '%c' at %s is under a block (F00.3.4)",
                    symbolOf(spawn), MapPositions.describe(position)));
        }
    }

    private static char symbolOf(SpawnSpec spawn) {
        return MapSymbol.forSpawn(spawn.kind()).symbol();
    }
}
