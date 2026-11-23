package com.nangorblast.map.loading;

import java.util.List;
import java.util.Locale;

import com.nangorblast.core.GameConstants;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.LoadedMap;

/** F00.3.1 / F07.1.1: a map is exactly 14 x 10 tiles. */
final class MapSizeRule implements ValidationRule<LoadedMap> {

    @Override
    public List<String> check(LoadedMap loaded) {
        GameMap map = loaded.map();
        if (map.width() == GameConstants.MAP_WIDTH && map.height() == GameConstants.MAP_HEIGHT) {
            return List.of();
        }
        return List.of(String.format(Locale.ROOT, "Map is %d x %d tiles, expected %d x %d (F00.3.1)",
                map.width(), map.height(), GameConstants.MAP_WIDTH, GameConstants.MAP_HEIGHT));
    }
}
