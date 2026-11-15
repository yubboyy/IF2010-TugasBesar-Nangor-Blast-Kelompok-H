package com.nangorblast.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.nangorblast.core.BlockType;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;

/**
 * Builds a level's starting entities from a validated {@link MapSetup} (F00.2: "create the entities
 * from the map"). It knows the map, not the entity classes: {@code app} hands it small creator
 * functions that call Almer's and Leon's constructors, so this class does not change when theirs do.
 *
 * <p>Pattern: Factory. The engine asks for "the blocks / enemies / boss / power-ups of this map" and
 * never reads map symbols itself. It also shows DIP: it depends on the creator interfaces below,
 * not on concrete Block or Enemy classes.
 *
 * @param <B> the block type (Almer's {@code Block})
 * @param <E> the enemy type (Leon's {@code Enemy}; the boss is an enemy too)
 * @param <U> the power-up type (Almer's {@code PowerUp})
 */
public final class EntityFactory<B, E, U> {

    /** Makes one block. {@code hiddenPowerUp} is a guaranteed drop (F06.3.9); usually empty, then the 30 % roll applies. */
    @FunctionalInterface
    public interface BlockCreator<B> {
        B create(BlockType kind, Position position, Optional<PowerUpType> hiddenPowerUp);
    }

    @FunctionalInterface
    public interface NormalEnemyCreator<E> {
        E create(NormalEnemySetup setup);
    }

    @FunctionalInterface
    public interface BossCreator<E> {
        E create(Position spawn, BossArena arena);
    }

    @FunctionalInterface
    public interface PowerUpCreator<U> {
        U create(PowerUpType type, Position position);
    }

    private final BlockCreator<B> blockCreator;
    private final NormalEnemyCreator<E> enemyCreator;
    private final BossCreator<E> bossCreator;
    private final PowerUpCreator<U> powerUpCreator;

    public EntityFactory(BlockCreator<B> blockCreator, NormalEnemyCreator<E> enemyCreator,
            BossCreator<E> bossCreator, PowerUpCreator<U> powerUpCreator) {
        this.blockCreator = Objects.requireNonNull(blockCreator, "blockCreator");
        this.enemyCreator = Objects.requireNonNull(enemyCreator, "enemyCreator");
        this.bossCreator = Objects.requireNonNull(bossCreator, "bossCreator");
        this.powerUpCreator = Objects.requireNonNull(powerUpCreator, "powerUpCreator");
    }

    /** Every block of the map, with the guaranteed Remote Detonator hidden in its configured block. */
    public List<B> createBlocks(MapSetup setup) {
        Optional<Position> remoteBlock = setup.config().remoteDetonatorBlock();
        List<B> blocks = new ArrayList<>();
        for (BlockSpec spec : setup.map().blocks()) {
            Optional<PowerUpType> hidden = remoteBlock.filter(spec.position()::equals)
                    .map(position -> PowerUpType.REMOTE_DETONATOR);
            blocks.add(blockCreator.create(spec.kind(), spec.position(), hidden));
        }
        return Collections.unmodifiableList(blocks);
    }

    /** One Normal Enemy per configured spawn (F00.3.3), in the order the config lists them. */
    public List<E> createNormalEnemies(MapSetup setup) {
        List<E> enemies = new ArrayList<>();
        for (NormalEnemySetup enemy : setup.config().enemies()) {
            enemies.add(enemyCreator.create(enemy));
        }
        return Collections.unmodifiableList(enemies);
    }

    /** The boss on its spawn inside the arena (F00.2: "Boss ditempatkan pada area boss"). */
    public E createBoss(MapSetup setup) {
        return bossCreator.create(setup.gameMap().bossSpawn(), setup.config().bossArena());
    }

    public List<U> createPowerUps(MapSetup setup) {
        List<U> powerUps = new ArrayList<>();
        for (PowerUpSpec spec : setup.map().powerUps()) {
            powerUps.add(powerUpCreator.create(spec.type(), spec.position()));
        }
        return Collections.unmodifiableList(powerUps);
    }
}
