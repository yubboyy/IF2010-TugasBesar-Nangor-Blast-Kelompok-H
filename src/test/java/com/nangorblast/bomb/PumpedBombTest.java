package com.nangorblast.bomb;

import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.nangorblast.block.ReinforcedBlock;
import com.nangorblast.core.BombType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.enemy.boss.Mantis;
import com.nangorblast.map.BossArena;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PumpedBombTest {
    private static final Position CENTER = new Position(2, 2);
    private final InMemoryWorld world = new InMemoryWorld();
    private final BombSystem bombs = new BombSystem(world);
    private final Player owner = new Player(CENTER);

    @Test
    void selectAndPlace_changeOnlyAffectsTheNextBomb() {
        assertEquals(BombType.NORMAL, owner.getSelectedBombType());
        assertTrue(owner.selectBombType(BombType.PUMPED));
        assertTrue(bombs.placeBomb(owner));
        Bomb pumped = world.firstAt(CENTER, Bomb.class).orElseThrow();
        assertInstanceOf(PumpedBomb.class, pumped);
        assertEquals(1, owner.getActiveBombs());

        assertTrue(owner.selectBombType(BombType.NORMAL));
        assertEquals(BombType.PUMPED, pumped.type());
        owner.step(Direction.RIGHT);
        assertFalse(bombs.placeBomb(owner));
        bombs.tick(4.49);
        assertTrue(pumped.isActive());
        assertTrue(bombs.explosionTiles().isEmpty());

        bombs.tick(0.01);
        assertFalse(pumped.isActive());
        assertTrue(bombs.explosionTiles().contains(CENTER));
        assertEquals(1, owner.getActiveBombs());
        bombs.tick(0.49);
        assertTrue(bombs.explosionTiles().contains(CENTER));
        bombs.tick(0.01);
        assertTrue(bombs.explosionTiles().isEmpty());
        assertEquals(0, owner.getActiveBombs());

        assertTrue(bombs.placeBomb(owner));
        assertInstanceOf(NormalBomb.class, world.firstAt(owner.getPosition(), Bomb.class).orElseThrow());
    }

    @ParameterizedTest
    @CsvSource({"0, 3", "1, 4", "4, 7"})
    void placeBomb_capturesNormalRangePlusTwoUpToSeven(int fireUps, int expectedRange) {
        for (int upgrade = 0; upgrade < fireUps; upgrade++) {
            owner.increaseBlastRange();
        }
        assertTrue(owner.selectBombType(BombType.PUMPED));
        assertTrue(bombs.placeBomb(owner));
        Bomb pumped = world.firstAt(CENTER, Bomb.class).orElseThrow();

        owner.increaseBlastRange();
        bombs.tick(4.5);

        assertEquals(expectedRange, pumped.getBlastRange());
        assertTrue(bombs.explosionTiles().contains(new Position(2 + expectedRange, 2)));
        assertFalse(bombs.explosionTiles().contains(new Position(3 + expectedRange, 2)));
    }

    @Test
    void tick_destroysReinforcedBlockAndStopsBeforeTheNextTile() {
        Position barrier = new Position(4, 2);
        world.add(new ReinforcedBlock(barrier));
        assertTrue(owner.selectBombType(BombType.PUMPED));
        assertTrue(bombs.placeBomb(owner));

        bombs.tick(4.5);

        assertTrue(world.firstAt(barrier, ReinforcedBlock.class).isEmpty());
        assertTrue(bombs.explosionTiles().contains(new Position(3, 2)));
        assertFalse(bombs.explosionTiles().contains(new Position(5, 2)));
    }

    @Test
    void tick_hurtsMantisByTwoOnceItBecomesVulnerable() {
        Random firstAttack = new Random(0) {
            @Override
            public int nextInt(int bound) {
                return 0;
            }
        };
        Mantis mantis = new Mantis(new Position(3, 2), new BossArena(new Position(1, 1), new Position(5, 5)),
                firstAttack, world);
        world.add(mantis);
        world.add(owner);
        mantis.tick(GameConstants.BOSS_WARNING_SECONDS + GameConstants.MANTIS_SCYTHE_SWIPE_SECONDS - 0.1);
        assertFalse(mantis.isVulnerable());
        assertTrue(owner.selectBombType(BombType.PUMPED));
        assertTrue(bombs.placeBomb(owner));
        bombs.tick(4.5);
        assertEquals(GameConstants.BOSS_MAX_HEALTH, mantis.getHealth());

        mantis.tick(0.15);
        assertTrue(mantis.isVulnerable());
        bombs.tick(0.1);
        bombs.tick(0.1);

        assertEquals(GameConstants.BOSS_MAX_HEALTH - 2, mantis.getHealth());
    }
}
