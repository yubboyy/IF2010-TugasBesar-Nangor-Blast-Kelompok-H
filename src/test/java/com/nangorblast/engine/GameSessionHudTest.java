package com.nangorblast.engine;

import com.nangorblast.core.DamageSource;
import com.nangorblast.core.DamageType;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.enemy.NormalEnemy;
import com.nangorblast.enemy.boss.Boss;
import com.nangorblast.input.KeyInput;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.TileType;
import com.nangorblast.map.loading.MapSetupLoader;
import com.nangorblast.rules.CheatConsole;
import com.nangorblast.rules.Difficulty;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** X-05 extras in a real game: the level and Mantis' health in the HUD, and no win bonus after a cheat. */
class GameSessionHudTest {

    private static MapSetup load() {
        try {
            return new MapSetupLoader().load(Path.of("config", "white_glacier.properties"));
        } catch (Exception broken) {
            throw new IllegalStateException(broken);
        }
    }

    @Test
    void hud_namesTheLevel_andCountsMantisHealthDown() {
        GameSession session = GameSession.start(load(), new Random(7), Difficulty.HARD);
        Hud start = session.snapshot().hud();
        assertEquals("Hard", start.level());
        assertEquals(8, start.bossHealth());
        assertEquals(8, start.bossMaxHealth());

        Boss mantis = session.world().entitiesOf(Boss.class).get(0);
        mantis.openVulnerableWindow();
        mantis.takeDamage(DamageSource.newActivation(DamageType.EXPLOSION, 2));

        assertEquals(6, session.snapshot().hud().bossHealth());
    }

    @Test
    void hud_usesTheMaxHealthOfTheChosenLevel() {
        Hud easy = GameSession.start(load(), new Random(7), Difficulty.EASY).snapshot().hud();

        assertEquals("Easy", easy.level());
        assertEquals(Difficulty.EASY.boss().maxHealth(), easy.bossMaxHealth());
    }

    @Test
    void fairWin_earnsTheBonus() {
        GameSession session = GameSession.start(load(), new Random(7), Difficulty.HARD);
        session.world().entitiesOf(NormalEnemy.class).forEach(NormalEnemy::deactivate);
        session.world().entitiesOf(Boss.class).forEach(Boss::deactivate);

        winAtTheExit(session);

        assertTrue(session.score() > 0, "lives and seconds left count on a fair win");
    }

    @Test
    void cheatedWin_earnsNoBonus() {
        GameSession session = GameSession.start(load(), new Random(7), Difficulty.HARD);
        session.handleCheatKey(KeyInput.of(CheatConsole.OPEN_KEY));
        for (char c : "opensesame".toCharArray()) {
            session.handleCheatKey(KeyInput.of(c));
        }
        session.handleCheatKey(KeyInput.of(KeyInput.Type.ENTER));

        winAtTheExit(session);

        assertEquals(0, session.score());
        assertTrue(session.snapshot().cheat().used());
    }

    private static void winAtTheExit(GameSession session) {
        session.tickEnemies(0.05);
        session.player().respawnAt(exit(session));
        session.tickLogic(0.05);
        assertEquals(GameState.WIN, session.world().state());
    }

    private static Position exit(GameSession session) {
        var map = session.world().map();
        for (int y = 0; y < map.height(); y++) {
            for (int x = 0; x < map.width(); x++) {
                if (map.tileAt(new Position(x, y)) == TileType.EXIT) {
                    return new Position(x, y);
                }
            }
        }
        throw new AssertionError("no exit");
    }
}
