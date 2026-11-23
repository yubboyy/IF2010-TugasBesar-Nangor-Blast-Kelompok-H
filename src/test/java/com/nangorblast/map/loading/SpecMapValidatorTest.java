package com.nangorblast.map.loading;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.InvalidMapException;
import com.nangorblast.map.BlockSpec;
import com.nangorblast.map.GameMap;
import com.nangorblast.map.LoadedMap;
import com.nangorblast.map.SpawnKind;
import com.nangorblast.map.SpawnSpec;
import com.nangorblast.map.TestMaps;

/** M-02: the spec map passes, and every F00.3 rule has a map that breaks it. */
class SpecMapValidatorTest {

    private final SpecMapValidator validator = new SpecMapValidator();

    @Test
    void validate_whiteGlacierFromSpec_passes() {
        assertDoesNotThrow(() -> validator.validate(TestMaps.whiteGlacier()));
    }

    @Test
    void validate_mapMuchWiderThanTheLimit_isRejectedWithAMessage() {
        String wall = "#".repeat(154);
        LoadedMap wide = TestMaps.parse(List.of(wall, "#P" + "I".repeat(150) + "X#", wall));

        InvalidMapException error = assertThrows(InvalidMapException.class, () -> validator.validate(wide));

        assertTrue(error.getMessage().contains("(F00.3.1)"), error.getMessage());
    }

    @Test
    void problems_onASystemWithOtherDigits_stillUseAscii() {
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("ar-SA"));
            List<String> problems = validator.problemsIn(TestMaps.parse(List.of("####", "#..#", "####")));
            InvalidMapException ragged = assertThrows(InvalidMapException.class,
                    () -> new TextMapLoader().parse("ragged", List.of("####", "###")));

            assertTrue(problems.contains("Map is 4 x 3 tiles, expected 14 x 10 (F00.3.1)"), problems.toString());
            assertTrue(problems.contains("Map has 0 boss spawns 'B', expected exactly 1 (F00.3.2)"), problems.toString());
            assertTrue(ragged.getMessage().contains("has 3 tiles"), ragged.getMessage());
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    void validate_brokenMap_throwsWithEveryProblemListed() {
        LoadedMap broken = TestMaps.parse(TestMaps.whiteGlacierWith(1, 1, '.', 9, 7, '.'));

        InvalidMapException error = assertThrows(InvalidMapException.class, () -> validator.validate(broken));

        assertTrue(error.getMessage().startsWith("Map test-map cannot be played:"), error.getMessage());
        assertTrue(error.getMessage().contains("0 player spawns"), error.getMessage());
        assertTrue(error.getMessage().contains("0 boss spawns"), error.getMessage());
    }

    @Test
    void problemsIn_oneRowMissing_reportsSize() {
        List<String> rows = new ArrayList<>(TestMaps.WHITE_GLACIER);
        rows.remove(4);

        assertProblem(TestMaps.parse(rows), "Map is 14 x 9 tiles, expected 14 x 10 (F00.3.1)");
    }

    @Test
    void problemsIn_extraColumn_reportsSize() {
        List<String> rows = new ArrayList<>();
        TestMaps.WHITE_GLACIER.forEach(row -> rows.add(row + "#"));

        assertProblem(TestMaps.parse(rows), "Map is 15 x 10 tiles, expected 14 x 10 (F00.3.1)");
    }

    @Test
    void problemsIn_noPlayerSpawn_reportsCount() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierWith(1, 1, '.')),
                "Map has 0 player spawns 'P', expected exactly 1 (F00.3.2)");
    }

    @Test
    void problemsIn_twoPlayerSpawns_reportsCount() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierWith(2, 1, 'P')),
                "Map has 2 player spawns 'P', expected exactly 1 (F00.3.2)");
    }

    @Test
    void problemsIn_fourEnemySpawns_reportsCount() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierWith(11, 2, '.')),
                "Map has 4 Normal Enemy spawns 'E', expected exactly 5 (F00.3.2)");
    }

    @Test
    void problemsIn_sixEnemySpawns_reportsCount() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierWith(3, 1, 'E')),
                "Map has 6 Normal Enemy spawns 'E', expected exactly 5 (F00.3.2)");
    }

    @Test
    void problemsIn_twoBossSpawns_reportsCount() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierWith(7, 7, 'B')),
                "Map has 2 boss spawns 'B', expected exactly 1 (F00.3.2)");
    }

    @Test
    void problemsIn_noExit_reportsCount() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierWith(12, 1, '.')),
                "Map has 0 exits 'X', expected exactly 1 (F00.3.2)");
    }

    @Test
    void problemsIn_spawnUnderABlock_reportsPlacement() {
        LoadedMap map = TestMaps.whiteGlacier();
        List<BlockSpec> blocks = new ArrayList<>(map.blocks());
        blocks.add(new BlockSpec(BlockType.DESTRUCTIBLE, at(1, 1)));

        assertProblem(new LoadedMap("maker", map.map(), blocks, map.powerUps()),
                "Spawn 'P' at row 2, col 2 is under a block (F00.3.4)");
    }

    @Test
    void problemsIn_spawnOnAWall_reportsPlacement() {
        LoadedMap map = TestMaps.whiteGlacier();
        List<SpawnSpec> spawns = new ArrayList<>(map.spawns());
        spawns.removeIf(spawn -> spawn.kind() == SpawnKind.BOSS);
        spawns.add(new SpawnSpec(SpawnKind.BOSS, at(0, 0)));
        LoadedMap bossInWall = new LoadedMap("maker", new GameMap(map.map().terrain(), spawns), map.blocks(), map.powerUps());

        assertProblem(bossInWall, "Spawn 'B' at row 1, col 1 is on WALL, not on a free walkable tile (F00.3.4)");
    }

    @Test
    void problemsIn_twoSpawnsOnOneTile_reportsOverlap() {
        LoadedMap map = TestMaps.whiteGlacier();
        List<SpawnSpec> spawns = new ArrayList<>(map.spawns());
        spawns.removeIf(spawn -> spawn.position().equals(at(11, 2)));
        spawns.add(new SpawnSpec(SpawnKind.NORMAL_ENEMY, at(1, 1)));
        LoadedMap overlapping = new LoadedMap("maker", new GameMap(map.map().terrain(), spawns), map.blocks(), map.powerUps());

        assertProblem(overlapping, "Spawns 'P' and 'E' share row 2, col 2; spawns may not overlap (F00.3.4)");
    }

    @Test
    void problemsIn_noIce_reportsMissingMechanic() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierReplacing('I', '.')),
                "Map has no Ice Tile 'I'; White Glacier's mechanic is ice (F07.1.4, F07.3.4)");
    }

    @Test
    void problemsIn_noDestructibleBlock_reportsMissingBlocks() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierReplacing('D', '.')),
                "Map has no Destructible Block 'D'; every map needs some (F07.1.3)");
    }

    @Test
    void problemsIn_noIndestructibleBlock_reportsMissingBlocks() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierReplacing('#', '.')),
                "Map has no Indestructible Block '#'; every map needs some (F07.1.3)");
    }

    @Test
    void problemsIn_exitWalledIn_reportsUnreachableExit() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierWith(11, 1, '#', 12, 2, '#')),
                "The player cannot reach the exit at row 2, col 13 (F00.3.5)");
    }

    @Test
    void problemsIn_bossWalledIn_reportsUnreachableBoss() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierWith(8, 7, '#', 10, 7, '#', 9, 8, '#')),
                "The player cannot reach the boss at row 8, col 10 (F00.3.5)");
    }

    @Test
    void problemsIn_enemyWalledIn_reportsMapCannotBeCompleted() {
        assertProblem(TestMaps.parse(TestMaps.whiteGlacierWith(1, 7, '#', 2, 8, '#')),
                "The player cannot reach the Normal Enemy at row 9, col 2 (F00.3.6)");
    }

    @Test
    void problemsIn_exitOnlyReachableByTurningOnIce_isRejected() {
        // The exit sits in the middle of the ice column at x = 4. Reaching it would need a turn
        // while sliding along row 1 or row 3, which F07.3.4 does not allow.
        LoadedMap exitInIceColumn = TestMaps.parse(TestMaps.whiteGlacierWith(12, 1, '.', 4, 2, 'X'));

        assertProblem(exitInIceColumn, "The player cannot reach the exit at row 3, col 5 (F00.3.5)");
    }

    @Test
    void problemsIn_sameExitWithFloorInsteadOfIce_isAccepted() {
        LoadedMap exitInFloorColumn = TestMaps.parse(TestMaps.whiteGlacierWith(12, 1, '.', 4, 2, 'X', 4, 1, '.', 4, 3, '.'));

        assertEquals(List.of(), validator.problemsIn(exitInFloorColumn));
    }

    private void assertProblem(LoadedMap map, String expected) {
        List<String> problems = validator.problemsIn(map);
        assertTrue(problems.contains(expected), "expected <" + expected + "> in " + problems);
    }
}
