package com.nangorblast.map.loading;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.nangorblast.core.ConfigException;
import com.nangorblast.map.BossArena;
import com.nangorblast.map.EnemyBehaviour;
import com.nangorblast.map.MapConfig;
import com.nangorblast.map.NormalEnemySetup;

/** M-05: the config file format and its error messages. */
class MapConfigLoaderTest {

    private static final Path CONFIG_FILE = Path.of("config", "white_glacier.properties");
    private static final String MINIMAL = """
            map.file = maps/test.txt
            boss.arena.topLeft = 5,6
            boss.arena.bottomRight = 12,8
            enemy.1.spawn = 1,1
            enemy.1.behaviour = PATROL
            enemy.1.route = 1,1 3,1
            """;

    private final MapConfigLoader loader = new MapConfigLoader();

    @Test
    void load_whiteGlacierConfig_readsEveryEnemyArenaAndRemoteBlock() throws ConfigException {
        MapConfig config = loader.load(CONFIG_FILE);

        assertEquals(Path.of("config", "maps", "white_glacier.txt"), config.mapFile());
        assertEquals(List.of(at(11, 2), at(2, 3), at(10, 5), at(1, 8), at(12, 8)),
                config.enemies().stream().map(NormalEnemySetup::spawn).toList());
        assertEquals(3, config.enemies().stream().filter(enemy -> enemy.behaviour() == EnemyBehaviour.PATROL).count());
        assertEquals(new BossArena(at(5, 6), at(12, 8)), config.bossArena());
        assertEquals(Optional.of(at(8, 1)), config.remoteDetonatorBlock());
    }

    @Test
    void parse_minimalConfig_hasNoRemoteBlock() throws ConfigException {
        MapConfig config = parse(MINIMAL);

        assertEquals(Optional.empty(), config.remoteDetonatorBlock());
        assertEquals(List.of(at(1, 1), at(2, 1), at(3, 1), at(2, 1)), config.enemies().get(0).route().tiles());
    }

    @Test
    void parse_lowercaseBehaviour_isAccepted() throws ConfigException {
        MapConfig config = parse(MINIMAL.replace("PATROL", "chase"));

        assertEquals(EnemyBehaviour.CHASE, config.enemies().get(0).behaviour());
    }

    @Test
    void parse_missingMapFile_namesTheKey() {
        assertError(MINIMAL.replace("map.file = maps/test.txt", ""), "test.properties: 'map.file' is missing");
    }

    @Test
    void parse_badCoordinate_namesKeyAndValue() {
        assertError(MINIMAL.replace("enemy.1.spawn = 1,1", "enemy.1.spawn = 1;1"),
                "test.properties: 'enemy.1.spawn' has '1;1', expected coordinates like 3,4");
    }

    @Test
    void parse_unknownBehaviour_listsTheAllowedOnes() {
        assertError(MINIMAL.replace("PATROL", "WANDER"),
                "test.properties: 'enemy.1.behaviour' has 'WANDER', expected one of [PATROL, CHASE]");
    }

    @Test
    void parse_diagonalRoute_isRejected() {
        assertError(MINIMAL.replace("1,1 3,1", "1,1 3,3"),
                "test.properties: 'enemy.1.route' is not a valid route: Waypoints 1,1 and 3,3 are not on the same row or column");
    }

    @Test
    void parse_misspelledKey_isCaughtAsTypo() {
        assertError(MINIMAL + "enemy.1.behavior = CHASE\n", "test.properties: 'enemy.1.behavior' is not a known setting (typo?)");
    }

    @Test
    void parse_arenaCornersSwapped_isRejected() {
        String swapped = MINIMAL.replace("topLeft = 5,6", "topLeft = 12,8").replace("bottomRight = 12,8", "bottomRight = 5,6");

        ConfigException error = assertThrows(ConfigException.class, () -> parse(swapped));

        assertTrue(error.getMessage().contains("do not form a rectangle"), error.getMessage());
    }

    @Test
    void load_missingFile_saysWhereToStartTheGame() {
        ConfigException error = assertThrows(ConfigException.class, () -> loader.load(Path.of("config", "nope.properties")));

        assertTrue(error.getMessage().startsWith("Config file not found"), error.getMessage());
    }

    @Test
    void parse_enemyNumberTooLargeForAnInt_isAConfigErrorNotACrash() {
        assertError(MINIMAL + "enemy.99999999999.spawn = 1,1\n",
                "test.properties: 'enemy.99999999999.spawn' has too large an enemy number");
    }

    @Test
    void parse_mapFileThatIsNoValidPath_isAConfigErrorNotACrash() {
        // Properties reads the six characters \\u0000 as NUL, which no operating system allows in a file name.
        ConfigException error = assertThrows(ConfigException.class,
                () -> parse(MINIMAL.replace("maps/test.txt", "maps/te\\u0000st.txt")));

        assertTrue(error.getMessage().startsWith("test.properties: 'map.file' is not a valid file name"), error.getMessage());
    }

    @Test
    void parse_coordinateOutsideTheMap_isRejectedBeforeARouteExpandsToMillionsOfTiles() {
        assertError(MINIMAL.replace("1,1 3,1", "1,1 3000000,1"),
                "test.properties: 'enemy.1.route' has '3000000,1', which is outside the 14 x 10 map");
    }

    @Test
    void load_byteOrderMarkFromAWindowsEditor_isIgnored(@TempDir Path folder) throws IOException, ConfigException {
        Path file = folder.resolve("level.properties");
        Files.writeString(file, "\uFEFF" + MINIMAL);

        assertEquals(1, loader.load(file).enemies().size());
    }

    private void assertError(String properties, String expectedMessage) {
        ConfigException error = assertThrows(ConfigException.class, () -> parse(properties));
        assertEquals(expectedMessage, error.getMessage());
    }

    private MapConfig parse(String text) throws ConfigException {
        Properties properties = new Properties();
        try {
            properties.load(new StringReader(text));
        } catch (IOException e) {
            throw new AssertionError(e);
        }
        return loader.parse(Path.of("config", "test.properties"), properties);
    }
}
