package com.nangorblast.map.loading;

import java.nio.file.Path;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nangorblast.core.ConfigException;
import com.nangorblast.core.InvalidMapException;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapConfig;
import com.nangorblast.map.MapLoader;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.MapValidator;

/**
 * The one call the engine makes to get a ready level (F00.2 "load the map", F00.3): read the config,
 * read the map it names, check the map, then check the config against the map. Any problem stops
 * start-up with a message for the player and nothing is half-built (F00.3.7).
 */
public final class MapSetupLoader {

    private static final Logger log = LoggerFactory.getLogger(MapSetupLoader.class);

    private final MapConfigLoader configLoader = new MapConfigLoader();
    private final MapSetupValidator setupValidator = new MapSetupValidator();
    private final MapLoader mapLoader;
    private final MapValidator mapValidator;

    public MapSetupLoader() {
        this(new TextMapLoader(), new SpecMapValidator());
    }

    public MapSetupLoader(MapLoader mapLoader, MapValidator mapValidator) {
        this.mapLoader = Objects.requireNonNull(mapLoader, "mapLoader");
        this.mapValidator = Objects.requireNonNull(mapValidator, "mapValidator");
    }

    /**
     * @throws InvalidMapException when the map file is missing, malformed or breaks F00.3
     * @throws ConfigException when the config file is missing, malformed or does not fit the map
     */
    public MapSetup load(Path configFile) throws InvalidMapException, ConfigException {
        MapConfig config = configLoader.load(configFile);
        LoadedMap map = mapLoader.load(config.mapFile());
        mapValidator.validate(map);
        MapSetup setup = new MapSetup(map, config);
        setupValidator.validate(setup);
        log.info("Level ready from {}: {} Normal Enemies, boss at {}",
                configFile, config.enemies().size(), setup.gameMap().bossSpawn());
        return setup;
    }
}
