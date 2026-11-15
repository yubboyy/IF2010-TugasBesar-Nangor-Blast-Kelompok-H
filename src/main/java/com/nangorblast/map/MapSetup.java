package com.nangorblast.map;

import java.util.Objects;

/**
 * A validated map together with its config: everything needed to build a fresh World.
 * Restart (F00.4) builds a new World from the same MapSetup, so nothing here ever changes.
 */
public record MapSetup(LoadedMap map, MapConfig config) {

    public MapSetup {
        Objects.requireNonNull(map, "map");
        Objects.requireNonNull(config, "config");
    }

    public GameMap gameMap() {
        return map.map();
    }
}
