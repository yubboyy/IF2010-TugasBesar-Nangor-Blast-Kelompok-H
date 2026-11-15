package com.nangorblast.map.loading;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.Position;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.TestMaps;

class PlayerReachabilityTest {

    @Test
    void from_whiteGlacierSpawn_reachesBossExitAndEveryEnemy() {
        LoadedMap map = TestMaps.whiteGlacier();

        Set<Position> reachable = new PlayerReachability(map).from(map.map().playerSpawn());

        assertTrue(reachable.contains(map.map().bossSpawn()));
        assertTrue(reachable.contains(map.map().exit()));
        assertTrue(reachable.containsAll(map.map().enemySpawns()));
    }

    @Test
    void from_whiteGlacierSpawn_neverRestsInTheMiddleOfTheIceColumn() {
        LoadedMap map = TestMaps.whiteGlacier();

        Set<Position> reachable = new PlayerReachability(map).from(map.map().playerSpawn());

        assertFalse(reachable.contains(at(4, 2)), "(4,2) needs a turn on ice to reach");
        assertTrue(reachable.contains(at(4, 5)), "(4,5) is reached by sliding up into the wall above it");
    }

    @Test
    void from_destructibleBlockInTheWay_bombsThroughIt() {
        LoadedMap map = TestMaps.parse("#PDX#");

        assertTrue(new PlayerReachability(map).from(at(1, 0)).contains(at(3, 0)));
    }

    @Test
    void from_reinforcedBlockInTheWay_pumpedBombBreaksIt() {
        LoadedMap map = TestMaps.parse("#PRX#");

        assertTrue(new PlayerReachability(map).from(at(1, 0)).contains(at(3, 0)));
    }

    @Test
    void from_wallInTheWay_cannotPass() {
        LoadedMap map = TestMaps.parse("#P#X#");

        assertFalse(new PlayerReachability(map).from(at(1, 0)).contains(at(3, 0)));
    }

    @Test
    void from_exitBehindIceCorner_isNotReachable() {
        LoadedMap map = TestMaps.parse(
                "#######",
                "#P.II.#",
                "####.##",
                "####X##",
                "#######");

        assertFalse(new PlayerReachability(map).from(at(1, 1)).contains(at(4, 3)));
    }

    @Test
    void from_sameCornerWithoutIce_reachesExit() {
        LoadedMap map = TestMaps.parse(
                "#######",
                "#P....#",
                "####.##",
                "####X##",
                "#######");

        assertTrue(new PlayerReachability(map).from(at(1, 1)).contains(at(4, 3)));
    }
}
