package com.nangorblast.map.loading;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.nangorblast.core.ConfigException;
import com.nangorblast.core.GameException;
import com.nangorblast.core.InvalidMapException;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.TestMaps;

/** F00.2 + F00.3 end to end: the real files load, and a broken file stops start-up. */
class MapSetupLoaderTest {

    private final MapSetupLoader loader = new MapSetupLoader();

    @Test
    void load_realWhiteGlacierConfig_givesReadyLevel() throws GameException {
        MapSetup setup = loader.load(Path.of("config", "white_glacier.properties"));

        assertEquals(at(1, 1), setup.gameMap().playerSpawn());
        assertEquals(5, setup.config().enemies().size());
    }

    @Test
    void load_mapBreaksF003_throwsInvalidMap(@TempDir Path folder) throws IOException {
        Files.write(folder.resolve("map.txt"), TestMaps.whiteGlacierWith(1, 1, '.'), StandardCharsets.UTF_8);
        Path config = writeConfig(folder, Files.readString(Path.of("config", "white_glacier.properties")));

        InvalidMapException error = assertThrows(InvalidMapException.class, () -> loader.load(config));

        assertTrue(error.getMessage().contains("Map has 0 player spawns 'P'"), error.getMessage());
    }

    @Test
    void load_configDoesNotFitMap_throwsConfigException(@TempDir Path folder) throws IOException {
        Files.write(folder.resolve("map.txt"), TestMaps.WHITE_GLACIER, StandardCharsets.UTF_8);
        String config = Files.readString(Path.of("config", "white_glacier.properties"))
                .replace("powerup.remoteDetonator.block = 8,1", "powerup.remoteDetonator.block = 2,1");
        Path configFile = writeConfig(folder, config);

        ConfigException error = assertThrows(ConfigException.class, () -> loader.load(configFile));

        assertTrue(error.getMessage().startsWith("The config does not fit map map.txt:"), error.getMessage());
    }

    private static Path writeConfig(Path folder, String whiteGlacierConfig) throws IOException {
        Path file = folder.resolve("level.properties");
        String pointedAtTempMap = whiteGlacierConfig.replace("map.file = maps/white_glacier.txt", "map.file = map.txt");
        Files.write(file, List.of(pointedAtTempMap), StandardCharsets.UTF_8);
        return file;
    }
}
