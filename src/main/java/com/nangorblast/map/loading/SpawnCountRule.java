package com.nangorblast.map.loading;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.nangorblast.core.GameConstants;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.SpawnKind;
import com.nangorblast.map.TileType;

/** F00.3.2: exactly one player spawn, five Normal Enemy spawns, one boss spawn and one exit. */
final class SpawnCountRule implements ValidationRule<LoadedMap> {

    // F00.3.2 says "tepat satu" (exactly one) for the player spawn, the boss spawn and the exit.
    private static final int EXACTLY_ONE = 1;

    @Override
    public List<String> check(LoadedMap loaded) {
        GameMap map = loaded.map();
        List<String> problems = new ArrayList<>();
        expect(problems, "player spawns", MapSymbol.PLAYER_SPAWN, map.spawnsOf(SpawnKind.PLAYER).size(), EXACTLY_ONE);
        expect(problems, "Normal Enemy spawns", MapSymbol.ENEMY_SPAWN, map.enemySpawns().size(),
                GameConstants.NORMAL_ENEMY_COUNT);
        expect(problems, "boss spawns", MapSymbol.BOSS_SPAWN, map.spawnsOf(SpawnKind.BOSS).size(), EXACTLY_ONE);
        expect(problems, "exits", MapSymbol.EXIT, map.tilesOf(TileType.EXIT).size(), EXACTLY_ONE);
        return problems;
    }

    private static void expect(List<String> problems, String what, MapSymbol symbol, int actual, int expected) {
        if (actual != expected) {
            problems.add(String.format(Locale.ROOT, "Map has %d %s '%c', expected exactly %d (F00.3.2)",
                    actual, what, symbol.symbol(), expected));
        }
    }
}
