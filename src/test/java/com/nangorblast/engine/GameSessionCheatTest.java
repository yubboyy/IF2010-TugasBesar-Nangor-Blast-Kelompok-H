package com.nangorblast.engine;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.enemy.NormalEnemy;
import com.nangorblast.enemy.boss.Boss;
import com.nangorblast.input.KeyInput;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.loading.MapSetupLoader;
import com.nangorblast.rules.CheatConsole;
import com.nangorblast.rules.Difficulty;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The cheat box of X-05 inside a real game on the White Glacier map. */
class GameSessionCheatTest {

    private final GameSession session = GameSession.start(load(), new Random(7), Difficulty.HARD);

    private static MapSetup load() {
        try {
            return new MapSetupLoader().load(Path.of("config", "white_glacier.properties"));
        } catch (Exception broken) {
            throw new IllegalStateException(broken);
        }
    }

    @Test
    void openBox_holdsTheClockAndTheEnemiesStill() {
        Position enemyBefore = firstEnemy().getPosition();
        int secondsBefore = session.world().remainingSeconds();
        session.handleCheatKey(KeyInput.of(CheatConsole.OPEN_KEY));

        for (int tick = 0; tick < 100; tick++) {
            session.tickLogic(0.05);
            session.tickEnemies(0.05);
            session.tickBombsAndMap(0.05);
        }

        assertEquals(secondsBefore, session.world().remainingSeconds());
        assertEquals(enemyBefore, firstEnemy().getPosition());
        assertEquals(GameState.PLAYING, session.world().state(), "no pause menu, just the box");
    }

    @Test
    void nangor_givesSixtySeconds_butNeverMoreThanTheFullGame() {
        session.tickLogic(100);
        enter("nangor");
        assertEquals(GameConstants.GAME_DURATION_SECONDS - 100 + 60, session.world().remainingSeconds());

        enter("nangor");
        assertEquals(GameConstants.GAME_DURATION_SECONDS, session.world().remainingSeconds());
    }

    @Test
    void deepergod_keepsTheLives_whateverHits() {
        enter("deepergod");

        session.player().takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 1));

        assertEquals(GameConstants.PLAYER_START_LIVES, session.player().getLives());
    }

    @Test
    void opensesame_clearsTheMap_soOnlyTheExitIsLeft() {
        enter("opensesame");
        session.tickEnemies(0.05);  // the enemy loop removes what the cheat deactivated

        assertTrue(session.world().entitiesOf(NormalEnemy.class).isEmpty());
        assertTrue(session.world().entitiesOf(Boss.class).isEmpty());
        assertEquals(GameState.PLAYING, session.world().state(), "nobody stands on the exit yet");
    }

    @Test
    void snapshot_carriesTheBox_theMessage_andTheBadge() {
        assertEquals(CheatStatus.NONE, session.snapshot().cheat());

        session.handleCheatKey(KeyInput.of(CheatConsole.OPEN_KEY));
        session.handleCheatKey(KeyInput.of('c'));
        CheatStatus typing = session.snapshot().cheat();
        assertTrue(typing.typing());
        assertEquals("C", typing.typed());

        session.handleCheatKey(KeyInput.of('l'));
        session.handleCheatKey(KeyInput.of('i'));
        session.handleCheatKey(KeyInput.of('c'));
        session.handleCheatKey(KeyInput.of('k'));
        session.handleCheatKey(KeyInput.of(KeyInput.Type.ENTER));
        CheatStatus done = session.snapshot().cheat();
        assertFalse(done.typing());
        assertEquals(Optional.of("Remote Detonator unlocked!"), done.message());
        assertTrue(done.accepted());
        assertTrue(done.used());
    }

    @Test
    void whilePaused_slashDoesNotOpenTheBox() {
        session.pause();

        assertFalse(session.handleCheatKey(KeyInput.of(CheatConsole.OPEN_KEY)));
        assertFalse(session.cheats().isOpen());
    }

    private void enter(String code) {
        session.handleCheatKey(KeyInput.of(CheatConsole.OPEN_KEY));
        for (char c : code.toCharArray()) {
            session.handleCheatKey(KeyInput.of(c));
        }
        session.handleCheatKey(KeyInput.of(KeyInput.Type.ENTER));
    }

    private NormalEnemy firstEnemy() {
        return session.world().entitiesOf(NormalEnemy.class).get(0);
    }
}
