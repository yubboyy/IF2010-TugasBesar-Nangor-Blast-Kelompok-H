package com.nangorblast.map;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;

class EntityFactoryTest {

    private record FakeBlock(BlockType kind, Position position, Optional<PowerUpType> hidden) {
    }

    private record FakeEnemy(String what, Position position) {
    }

    private record FakePowerUp(PowerUpType type, Position position) {
    }

    private final EntityFactory<FakeBlock, FakeEnemy, FakePowerUp> factory = new EntityFactory<>(
            FakeBlock::new,
            setup -> new FakeEnemy(setup.behaviour().name(), setup.spawn()),
            (spawn, arena) -> new FakeEnemy("MANTIS", spawn),
            FakePowerUp::new);

    @Test
    void createBlocks_hidesRemoteDetonatorOnlyInConfiguredBlock() {
        MapSetup setup = whiteGlacierSetup(Optional.of(at(8, 1)));

        List<FakeBlock> blocks = factory.createBlocks(setup);

        List<FakeBlock> hiding = blocks.stream().filter(block -> block.hidden().isPresent()).toList();
        assertEquals(List.of(new FakeBlock(BlockType.DESTRUCTIBLE, at(8, 1), Optional.of(PowerUpType.REMOTE_DETONATOR))),
                hiding);
    }

    @Test
    void createBlocks_makesOneBlockPerBlockSymbol() {
        MapSetup setup = whiteGlacierSetup(Optional.empty());

        List<FakeBlock> blocks = factory.createBlocks(setup);

        assertEquals(4, blocks.stream().filter(block -> block.kind() == BlockType.DESTRUCTIBLE).count());
        assertEquals(setup.gameMap().tilesOf(TileType.WALL).size(),
                blocks.stream().filter(block -> block.kind() == BlockType.INDESTRUCTIBLE).count());
    }

    @Test
    void createNormalEnemies_onePerConfiguredSpawnWithItsBehaviour() {
        List<FakeEnemy> enemies = factory.createNormalEnemies(whiteGlacierSetup(Optional.empty()));

        assertEquals(List.of(new FakeEnemy("PATROL", at(11, 2)), new FakeEnemy("CHASE", at(10, 5))), enemies);
    }

    @Test
    void createBoss_startsOnBossSpawn() {
        assertEquals(new FakeEnemy("MANTIS", at(9, 7)), factory.createBoss(whiteGlacierSetup(Optional.empty())));
    }

    @Test
    void createPowerUps_buildsPlacedPowerUps() {
        LoadedMap withPowerUps = TestMaps.parse(TestMaps.whiteGlacierWith(2, 1, 'r', 3, 1, 'h'));
        MapSetup setup = new MapSetup(withPowerUps, config(Optional.empty()));

        assertEquals(List.of(new FakePowerUp(PowerUpType.REMOTE_DETONATOR, at(2, 1)), new FakePowerUp(PowerUpType.HEART, at(3, 1))),
                factory.createPowerUps(setup));
    }

    private static MapSetup whiteGlacierSetup(Optional<Position> remoteBlock) {
        return new MapSetup(TestMaps.whiteGlacier(), config(remoteBlock));
    }

    private static MapConfig config(Optional<Position> remoteBlock) {
        List<NormalEnemySetup> enemies = List.of(
                new NormalEnemySetup(at(11, 2), EnemyBehaviour.PATROL, new PatrolRoute(List.of(at(11, 2)))),
                new NormalEnemySetup(at(10, 5), EnemyBehaviour.CHASE, new PatrolRoute(List.of(at(10, 5)))));
        return new MapConfig(Path.of("white_glacier.txt"), enemies, new BossArena(at(5, 6), at(12, 8)), remoteBlock);
    }
}
