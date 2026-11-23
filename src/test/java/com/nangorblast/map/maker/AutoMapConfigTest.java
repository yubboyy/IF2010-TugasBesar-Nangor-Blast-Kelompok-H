package com.nangorblast.map.maker;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.nangorblast.map.BossArena;
import com.nangorblast.map.EnemyBehaviour;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapConfig;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.NormalEnemySetup;
import com.nangorblast.map.TestMaps;
import com.nangorblast.map.loading.MapSetupValidator;

/** X-03: the gameplay config the Map Maker derives from a map, since the player only draws tiles. */
class AutoMapConfigTest {

    @Test
    void whiteGlacierGetsTheSameArenaAndRemoteBlockAsTheOfficialConfig() {
        MapConfig config = configOf(TestMaps.whiteGlacier());

        assertEquals(new BossArena(at(5, 6), at(12, 8)), config.bossArena());
        assertEquals(Optional.of(at(8, 1)), config.remoteDetonatorBlock());
    }

    @Test
    void oneEnemyPerSpawnInReadingOrderFirstThreePatrolTheRestChase() {
        List<NormalEnemySetup> enemies = configOf(TestMaps.whiteGlacier()).enemies();

        assertEquals(List.of(at(11, 2), at(2, 3), at(10, 5), at(1, 8), at(12, 8)),
                enemies.stream().map(NormalEnemySetup::spawn).toList());
        assertEquals(List.of(EnemyBehaviour.PATROL, EnemyBehaviour.PATROL, EnemyBehaviour.PATROL,
                EnemyBehaviour.CHASE, EnemyBehaviour.CHASE),
                enemies.stream().map(NormalEnemySetup::behaviour).toList());
    }

    @Test
    void routeIsTheStraightCorridorThroughTheSpawn() {
        // Row 3 of White Glacier is "#.E.I....I...#": free from x = 1 to x = 12, walls above and below the spawn.
        NormalEnemySetup enemy = configOf(TestMaps.whiteGlacier()).enemies().get(1);

        assertEquals(List.of(at(1, 3), at(12, 3)), enemy.route().waypoints());
        assertTrue(enemy.route().contains(enemy.spawn()));
    }

    @Test
    void theLongerCorridorWins() {
        LoadedMap map = TestMaps.parse(
                "#####",
                "#.#.#",
                "#E#P#",
                "#.#.#",
                "#.#.#",
                "#####");

        assertEquals(List.of(at(1, 1), at(1, 4)), configOf(map).enemies().get(0).route().waypoints());
    }

    @Test
    void corridorsOfTheSameLengthUseTheHorizontalOne() {
        LoadedMap map = TestMaps.parse(
                "#####",
                "#.###",
                "#E.P#",
                "#####");

        // Up and down the spawn there is one free tile, right of it there is one too: 2 against 2.
        assertEquals(List.of(at(1, 2), at(2, 2)), configOf(map).enemies().get(0).route().waypoints());
    }

    @Test
    void enclosedEnemyGetsASingleWaypointRoute() {
        LoadedMap map = TestMaps.parse(
                "#####",
                "#E#P#",
                "#####");

        assertEquals(List.of(at(1, 1)), configOf(map).enemies().get(0).route().waypoints());
    }

    @Test
    void routeStopsBeforeABlock() {
        // Row 8 of White Glacier is "#E..D....I..E#": the Destructible Block at (4,8) ends the corridor.
        NormalEnemySetup enemy = configOf(TestMaps.whiteGlacier()).enemies().get(3);

        assertEquals(List.of(at(1, 8), at(3, 8)), enemy.route().waypoints());
    }

    @Test
    void routeStopsBeforeOtherSpawns() {
        LoadedMap map = TestMaps.parse(
                "###########",
                "#P.E..E.BD#",
                "###########");

        List<NormalEnemySetup> enemies = configOf(map).enemies();

        assertEquals(List.of(at(2, 1), at(5, 1)), enemies.get(0).route().waypoints());
        assertEquals(List.of(at(4, 1), at(7, 1)), enemies.get(1).route().waypoints());
    }

    @Test
    void remoteDetonatorIsTheFirstDestructibleBlockThePlayerCanReach() {
        LoadedMap map = TestMaps.parse(
                "#######",
                "#D#...#",
                "###.D.#",
                "#P....#",
                "#######");

        // The D at (1,1) comes first in reading order but is walled in.
        assertEquals(Optional.of(at(4, 2)), configOf(map).remoteDetonatorBlock());
    }

    @Test
    void noRemoteBlockWhenTheMapPlacesARemoteDetonator() {
        LoadedMap map = TestMaps.parse(TestMaps.whiteGlacierWith(2, 1, 'r'));

        assertEquals(Optional.empty(), configOf(map).remoteDetonatorBlock());
    }

    @Test
    void anUnreachableRemoteDetonatorDoesNotCountAsTheGuarantee() {
        LoadedMap map = TestMaps.parse(TestMaps.whiteGlacierWith(0, 0, 'r'));

        assertEquals(Optional.of(at(8, 1)), configOf(map).remoteDetonatorBlock());
    }

    @Test
    void noRemoteBlockWhenNoDestructibleBlockIsReachable() {
        LoadedMap map = TestMaps.parse(
                "#####",
                "#D#P#",
                "#####");

        assertEquals(Optional.empty(), configOf(map).remoteDetonatorBlock());
    }

    @Test
    void arenaIsClampedToTheMap() {
        LoadedMap map = TestMaps.parse(
                "#######",
                "#B...P#",
                "#######");

        assertEquals(new BossArena(at(0, 0), at(4, 2)), configOf(map).bossArena());
    }

    @Test
    void mapWithoutBossOrPlayerStillGetsAConfig() {
        MapConfig config = configOf(MapDraft.blank().toLoadedMap("blank"));

        assertEquals(List.of(), config.enemies());
        assertEquals(new BossArena(at(0, 0), at(13, 9)), config.bossArena());
        assertEquals(Optional.empty(), config.remoteDetonatorBlock());
    }

    @Test
    void generatedConfigFitsItsMap() {
        LoadedMap map = TestMaps.whiteGlacier();

        assertEquals(List.of(), new MapSetupValidator().problemsIn(new MapSetup(map, configOf(map))));
    }

    private static MapConfig configOf(LoadedMap map) {
        return AutoMapConfig.forMap(Path.of("test-map"), map);
    }
}
