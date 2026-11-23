package com.nangorblast.map.loading;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.nangorblast.core.ConfigException;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.map.BossArena;
import com.nangorblast.map.EnemyBehaviour;
import com.nangorblast.map.MapConfig;
import com.nangorblast.map.MapPositions;
import com.nangorblast.map.NormalEnemySetup;
import com.nangorblast.map.PatrolRoute;

/**
 * Reads a map's gameplay config, for example config/white_glacier.properties (M-05). It holds which
 * map file to load, each Normal Enemy's behaviour and patrol route, the boss arena, and the
 * Destructible Block that hides the guaranteed Remote Detonator. Coordinates are 0-based "x,y",
 * the same as {@link Position}.
 *
 * <p>Only the file itself is checked here. Whether the config fits the map (routes walkable, one
 * entry per 'E') is checked by {@link MapSetupValidator}.
 */
public final class MapConfigLoader {

    private static final String BYTE_ORDER_MARK = "\uFEFF";
    static final String MAP_FILE = "map.file";
    static final String ARENA_TOP_LEFT = "boss.arena.topLeft";
    static final String ARENA_BOTTOM_RIGHT = "boss.arena.bottomRight";
    static final String REMOTE_DETONATOR_BLOCK = "powerup.remoteDetonator.block";

    private static final Pattern ENEMY_KEY = Pattern.compile("enemy\\.(\\d+)\\.(spawn|behaviour|route)");
    private static final Set<String> FIXED_KEYS = Set.of(MAP_FILE, ARENA_TOP_LEFT, ARENA_BOTTOM_RIGHT,
            REMOTE_DETONATOR_BLOCK);

    public MapConfig load(Path file) throws ConfigException {
        Properties properties = new Properties();
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8);
            // Windows editors may save a byte order mark, which would become part of the first key.
            properties.load(new StringReader(text.startsWith(BYTE_ORDER_MARK) ? text.substring(1) : text));
        } catch (NoSuchFileException missing) {
            throw new ConfigException("Config file not found: " + file
                    + " (start the game from the project folder so config/ can be found)", missing);
        } catch (IOException | IllegalArgumentException unreadable) {
            throw new ConfigException("Cannot read config file " + file + ": " + unreadable.getMessage(), unreadable);
        }
        return parse(file, properties);
    }

    /** Builds the config from properties already in memory; {@code file} names the source and anchors map.file. */
    public MapConfig parse(Path file, Properties properties) throws ConfigException {
        Keys keys = new Keys(String.valueOf(file.getFileName()), properties);
        keys.rejectUnknown();
        String mapName = keys.required(MAP_FILE);
        Path mapFile;
        try {
            mapFile = resolveSibling(file, mapName);
        } catch (InvalidPathException badName) {
            throw keys.error(MAP_FILE, "is not a valid file name: " + badName.getReason());
        }
        List<NormalEnemySetup> enemies = readEnemies(keys);
        BossArena arena = keys.arena();
        Optional<Position> remoteDetonatorBlock = keys.optionalPosition(REMOTE_DETONATOR_BLOCK);
        return new MapConfig(mapFile, enemies, arena, remoteDetonatorBlock);
    }

    private static List<NormalEnemySetup> readEnemies(Keys keys) throws ConfigException {
        List<NormalEnemySetup> enemies = new ArrayList<>();
        for (int number : keys.enemyNumbers()) {
            String prefix = "enemy." + number + ".";
            Position spawn = keys.position(prefix + "spawn");
            EnemyBehaviour behaviour = keys.enumValue(prefix + "behaviour", EnemyBehaviour.class);
            PatrolRoute route = keys.route(prefix + "route");
            enemies.add(new NormalEnemySetup(spawn, behaviour, route));
        }
        return enemies;
    }

    // map.file is written relative to the config file, so the game works from any working folder layout.
    private static Path resolveSibling(Path configFile, String relative) {
        Path folder = configFile.getParent();
        return folder == null ? Path.of(relative) : folder.resolve(relative);
    }

    /** Typed access to the properties, with messages that name the file and the key. */
    private static final class Keys {

        private final String source;
        private final Properties properties;

        Keys(String source, Properties properties) {
            this.source = source;
            this.properties = properties;
        }

        void rejectUnknown() throws ConfigException {
            for (String key : properties.stringPropertyNames()) {
                if (!FIXED_KEYS.contains(key) && !ENEMY_KEY.matcher(key).matches()) {
                    throw error(key, "is not a known setting (typo?)");
                }
            }
        }

        SortedSet<Integer> enemyNumbers() throws ConfigException {
            SortedSet<Integer> numbers = new TreeSet<>();
            for (String key : properties.stringPropertyNames()) {
                Matcher matcher = ENEMY_KEY.matcher(key);
                if (matcher.matches()) {
                    try {
                        numbers.add(Integer.parseInt(matcher.group(1)));
                    } catch (NumberFormatException tooLarge) {
                        throw error(key, "has too large an enemy number");
                    }
                }
            }
            return numbers;
        }

        String required(String key) throws ConfigException {
            String value = properties.getProperty(key);
            if (value == null || value.isBlank()) {
                throw error(key, "is missing");
            }
            return value.trim();
        }

        Position position(String key) throws ConfigException {
            return parsePosition(key, required(key));
        }

        Optional<Position> optionalPosition(String key) throws ConfigException {
            String value = properties.getProperty(key);
            if (value == null || value.isBlank()) {
                return Optional.empty();
            }
            return Optional.of(parsePosition(key, value));
        }

        /** Reads an enum constant by name, ignoring case, and lists the allowed names when it is wrong. */
        <E extends Enum<E>> E enumValue(String key, Class<E> type) throws ConfigException {
            String value = required(key);
            for (E constant : type.getEnumConstants()) {
                if (constant.name().equals(value.toUpperCase(Locale.ROOT))) {
                    return constant;
                }
            }
            throw error(key, "has '" + value + "', expected one of " + List.of(type.getEnumConstants()));
        }

        PatrolRoute route(String key) throws ConfigException {
            List<Position> waypoints = new ArrayList<>();
            for (String token : required(key).split("\\s+")) {
                waypoints.add(parsePosition(key, token));
            }
            try {
                return new PatrolRoute(waypoints);
            } catch (IllegalArgumentException notStraight) {
                throw error(key, "is not a valid route: " + notStraight.getMessage());
            }
        }

        BossArena arena() throws ConfigException {
            Position topLeft = position(ARENA_TOP_LEFT);
            Position bottomRight = position(ARENA_BOTTOM_RIGHT);
            try {
                return new BossArena(topLeft, bottomRight);
            } catch (IllegalArgumentException flipped) {
                throw error(ARENA_TOP_LEFT, "and " + ARENA_BOTTOM_RIGHT + " do not form a rectangle: "
                        + flipped.getMessage());
            }
        }

        private Position parsePosition(String key, String text) throws ConfigException {
            Position position = MapPositions.parse(text)
                    .orElseThrow(() -> error(key, "has '" + text.trim() + "', expected coordinates like 3,4"));
            // Checked here, before PatrolRoute.tiles() expands a typo like 30000000,3 into that many tiles.
            if (!position.isInsideMap()) {
                throw error(key, "has '" + text.trim() + "', which is outside the " + GameConstants.MAP_WIDTH
                        + " x " + GameConstants.MAP_HEIGHT + " map");
            }
            return position;
        }

        private ConfigException error(String key, String problem) {
            return new ConfigException(source + ": '" + key + "' " + problem);
        }
    }
}
