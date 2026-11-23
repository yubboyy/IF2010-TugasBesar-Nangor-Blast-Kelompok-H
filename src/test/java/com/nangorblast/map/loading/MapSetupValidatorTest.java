package com.nangorblast.map.loading;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.ConfigException;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.map.BossArena;
import com.nangorblast.map.EnemyBehaviour;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.MapConfig;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.NormalEnemySetup;
import com.nangorblast.map.PatrolRoute;
import com.nangorblast.map.PowerUpSpec;
import com.nangorblast.map.TestMaps;

/** M-05: the config must fit the map it belongs to. */
class MapSetupValidatorTest {

    private static final BossArena ARENA = new BossArena(at(5, 6), at(12, 8));

    private final MapSetupValidator validator = new MapSetupValidator();

    @Test
    void problemsIn_realWhiteGlacierConfig_none() throws ConfigException {
        MapConfig config = new MapConfigLoader().load(Path.of("config", "white_glacier.properties"));

        assertEquals(List.of(), validator.problemsIn(new MapSetup(TestMaps.whiteGlacier(), config)));
    }

    @Test
    void problemsIn_enemyOnTileWithoutE_reportsIt() {
        List<NormalEnemySetup> enemies = validEnemies();
        enemies.set(0, guard(at(3, 1)));

        assertProblem(setup(enemies, Optional.of(at(8, 1))), "enemy.1.spawn 3,1 is not an 'E' spawn on the map (F00.3.3)");
    }

    @Test
    void problemsIn_spawnWithoutEnemyEntry_reportsIt() {
        List<NormalEnemySetup> enemies = validEnemies();
        enemies.remove(4);

        assertProblem(setup(enemies, Optional.of(at(8, 1))),
                "The 'E' spawn at 12,8 has no enemy.N entry in the config (F00.3.3)");
    }

    @Test
    void problemsIn_sameSpawnTwice_reportsIt() {
        List<NormalEnemySetup> enemies = validEnemies();
        enemies.add(guard(at(11, 2)));

        assertProblem(setup(enemies, Optional.of(at(8, 1))),
                "enemy.6.spawn 11,2 is configured twice; each spawn makes exactly one enemy (F00.3.3)");
    }

    @Test
    void problemsIn_routeAwayFromSpawn_reportsIt() {
        List<NormalEnemySetup> enemies = validEnemies();
        enemies.set(0, new NormalEnemySetup(at(11, 2), EnemyBehaviour.PATROL, new PatrolRoute(List.of(at(10, 3), at(12, 3)))));

        assertProblem(setup(enemies, Optional.of(at(8, 1))), "enemy.1.route does not pass its spawn 11,2 (F05.2)");
    }

    @Test
    void problemsIn_routeThroughWall_reportsIt() {
        List<NormalEnemySetup> enemies = validEnemies();
        enemies.set(0, new NormalEnemySetup(at(11, 2), EnemyBehaviour.PATROL, new PatrolRoute(List.of(at(11, 2), at(11, 0)))));

        assertProblem(setup(enemies, Optional.of(at(8, 1))),
                "enemy.1.route crosses 11,0, which is a wall, a block or outside the map (F05.2)");
    }

    @Test
    void problemsIn_routeThroughDestructibleBlock_reportsIt() {
        List<NormalEnemySetup> enemies = validEnemies();
        enemies.set(3, new NormalEnemySetup(at(1, 8), EnemyBehaviour.PATROL, new PatrolRoute(List.of(at(1, 8), at(5, 8)))));

        assertProblem(setup(enemies, Optional.of(at(8, 1))),
                "enemy.4.route crosses 4,8, which is a wall, a block or outside the map (F05.2)");
    }

    @Test
    void problemsIn_remoteDetonatorOnFloor_reportsIt() {
        assertProblem(setup(validEnemies(), Optional.of(at(2, 1))),
                "powerup.remoteDetonator.block 2,1 is not a Destructible Block 'D', so nothing would drop there (F06.3.9)");
    }

    @Test
    void problemsIn_remoteDetonatorBlockSealedOff_reportsIt() {
        LoadedMap sealed = TestMaps.parse(TestMaps.whiteGlacierWith(7, 1, '#', 9, 1, '#'));

        List<String> problems = validator.problemsIn(new MapSetup(sealed, config(validEnemies(), Optional.of(at(8, 1)))));

        assertTrue(problems.contains("powerup.remoteDetonator.block 8,1 cannot be reached by the player (F06.3.9)"),
                problems.toString());
    }

    @Test
    void problemsIn_noRemoteDetonatorAnywhere_reportsIt() {
        assertProblem(setup(validEnemies(), Optional.empty()),
                "No reachable Remote Detonator: set powerup.remoteDetonator.block to a Destructible Block"
                        + " or place an 'r' on the map (F06.3.9)");
    }

    @Test
    void problemsIn_remoteDetonatorPlacedOnMap_isEnough() {
        LoadedMap map = TestMaps.whiteGlacier();
        LoadedMap withR = new LoadedMap(map.name(), map.map(), map.blocks(),
                List.of(new PowerUpSpec(PowerUpType.REMOTE_DETONATOR, at(2, 1))));

        assertEquals(List.of(), validator.problemsIn(new MapSetup(withR, config(validEnemies(), Optional.empty()))));
    }

    @Test
    void problemsIn_bossOutsideArena_reportsIt() {
        MapConfig config = new MapConfig(Path.of("m.txt"), validEnemies(), new BossArena(at(1, 1), at(3, 3)),
                Optional.of(at(8, 1)));

        assertProblem(new MapSetup(TestMaps.whiteGlacier(), config),
                "The boss spawn 9,7 is outside the boss arena (F00.2: the boss starts in its area)");
    }

    private void assertProblem(MapSetup setup, String expected) {
        List<String> problems = validator.problemsIn(setup);
        assertTrue(problems.contains(expected), "expected <" + expected + "> in " + problems);
    }

    private static MapSetup setup(List<NormalEnemySetup> enemies, Optional<Position> remoteBlock) {
        return new MapSetup(TestMaps.whiteGlacier(), config(enemies, remoteBlock));
    }

    private static MapConfig config(List<NormalEnemySetup> enemies, Optional<Position> remoteBlock) {
        return new MapConfig(Path.of("white_glacier.txt"), enemies, ARENA, remoteBlock);
    }

    private static List<NormalEnemySetup> validEnemies() {
        List<NormalEnemySetup> enemies = new ArrayList<>();
        for (Position spawn : TestMaps.whiteGlacier().map().enemySpawns()) {
            enemies.add(guard(spawn));
        }
        return enemies;
    }

    private static NormalEnemySetup guard(Position spawn) {
        return new NormalEnemySetup(spawn, EnemyBehaviour.PATROL, new PatrolRoute(List.of(spawn)));
    }
}
