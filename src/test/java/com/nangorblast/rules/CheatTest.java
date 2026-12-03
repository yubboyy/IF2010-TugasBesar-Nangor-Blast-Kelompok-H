package com.nangorblast.rules;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameEvent;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.enemy.Hatchling;
import com.nangorblast.enemy.PatrolEnemy;
import com.nangorblast.enemy.boss.Mantis;
import com.nangorblast.map.BossArena;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every cheat code of X-05, one test each, against a small stand-in for the game session. */
class CheatTest {

    private static final BossArena ARENA = new BossArena(new Position(5, 6), new Position(12, 8));

    private final InMemoryWorld world = new InMemoryWorld();
    private final Player player = new Player(new Position(1, 1));
    private final PatrolEnemy enemy = new PatrolEnemy(new Position(3, 3), List.of(new Position(3, 3)), world);
    private final Hatchling hatchling = new Hatchling(new Position(4, 4), world);
    private final Mantis mantis = new Mantis(new Position(9, 7), ARENA, new Random(3), world);
    private final FakeSession session = new FakeSession();
    private final List<GameEvent> events = new ArrayList<>();

    CheatTest() {
        world.add(player);
        world.add(enemy);
        world.add(hatchling);
        world.add(mantis);
        world.events().subscribe(GameEvent.class, events::add);
    }

    @Test
    void find_ignoresCaseAndSpaces_andRejectsUnknownCodes() {
        assertEquals(Optional.of(Cheat.NANGOR), Cheat.find("nangor"));
        assertEquals(Optional.of(Cheat.BIGBOOM), Cheat.find("  BigBoom "));
        assertEquals(Optional.empty(), Cheat.find("NANGO"));
        assertEquals(Optional.empty(), Cheat.find(""));
    }

    @Test
    void nangor_addsSixtySeconds() {
        String message = Cheat.NANGOR.apply(session);

        assertEquals(60, session.secondsAdded);
        assertEquals("+60 seconds!", message);
    }

    @Test
    void deepergod_switchesInvincibilityOnAndOff() {
        assertEquals("God mode on", Cheat.DEEPERGOD.apply(session));
        assertTrue(player.isInvincible());

        assertEquals("God mode off", Cheat.DEEPERGOD.apply(session));
        assertFalse(player.isInvincible());
    }

    @Test
    void bigboom_maximisesTheBlastRange() {
        Cheat.BIGBOOM.apply(session);

        assertEquals(GameConstants.PLAYER_MAX_BLAST_RANGE, player.getBlastRange());
    }

    @Test
    void morebomb_maximisesTheBombCapacity() {
        Cheat.MOREBOMB.apply(session);

        assertEquals(GameConstants.PLAYER_MAX_BOMB_CAPACITY, player.getBombCapacity());
    }

    @Test
    void click_unlocksTheRemoteDetonator() {
        Cheat.CLICK.apply(session);

        assertTrue(player.isRemoteUnlocked());
    }

    @Test
    void fullheart_fillsTheLives() {
        Cheat.FULLHEART.apply(session);

        assertEquals(GameConstants.PLAYER_MAX_LIVES, player.getLives());
    }

    @Test
    void mantisnap_makesMantisVulnerable() {
        Cheat.MANTISNAP.apply(session);

        assertTrue(mantis.isVulnerable());
    }

    @Test
    void mantisnap_afterMantisIsBeaten_saysSo() {
        mantis.deactivate();

        assertEquals("Mantis is already beaten", Cheat.MANTISNAP.apply(session));
    }

    @Test
    void opensesame_removesEveryEnemyAndMantis_withoutPoints() {
        Cheat.OPENSESAME.apply(session);

        assertFalse(enemy.isActive());
        assertFalse(hatchling.isActive());
        assertFalse(mantis.isActive());
        assertTrue(events.isEmpty(), "no EnemyDefeated or BossDefeated, so a cheat earns no points");
    }

    @Test
    void repeating_aMaxingCheat_changesNothingMore() {
        Cheat.BIGBOOM.apply(session);
        Cheat.BIGBOOM.apply(session);

        assertEquals(GameConstants.PLAYER_MAX_BLAST_RANGE, player.getBlastRange());
    }

    /** The parts of the game session a cheat may touch. */
    private final class FakeSession implements CheatTarget {
        int secondsAdded;

        @Override
        public WorldMutator world() {
            return world;
        }

        @Override
        public Player player() {
            return player;
        }

        @Override
        public void addSeconds(int seconds) {
            secondsAdded += seconds;
        }
    }
}
