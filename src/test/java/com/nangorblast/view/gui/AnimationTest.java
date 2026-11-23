package com.nangorblast.view.gui;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.BombType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.engine.Hud;
import com.nangorblast.engine.Sprite;
import com.nangorblast.view.cli.TestSnapshots;

/** G-05: the picture glides from tile to tile and short effects play, while the model stays grid-based. */
class AnimationTest {

    private static final Sprite BOSS = new Sprite(EntityKind.BOSS, at(9, 7), "");
    private static final Hud HUD = TestSnapshots.startHud();

    private static final GuiScreen RUNNING = game(BOSS);

    private final Animation animation = new Animation();

    @Test
    void aStepStartsOneTileBackAndEndsOnTheTile() {
        Sprite arrived = player(2, 1);
        follow(game(player(1, 1), BOSS), game(arrived, BOSS));

        assertEquals(-GuiLayout.TILE, animation.shiftX(arrived));
        assertEquals(0, animation.shiftY(arrived));

        animation.advance(0.08f, RUNNING);
        assertTrue(animation.shiftX(arrived) < 0 && animation.shiftX(arrived) > -GuiLayout.TILE);

        animation.advance(0.5f, RUNNING);
        assertEquals(0, animation.shiftX(arrived));
    }

    @Test
    void deeperTurnsToTheDirectionOfTheLastStep() {
        assertEquals(Direction.DOWN, animation.facing());

        follow(game(player(2, 1), BOSS), game(player(1, 1), BOSS));
        assertEquals(Direction.LEFT, animation.facing());

        follow(game(player(1, 2), BOSS), game(player(1, 1), BOSS));
        assertEquals(Direction.UP, animation.facing());
    }

    @Test
    void aRespawnJumpsInsteadOfGliding() {
        Sprite respawned = player(1, 1);
        follow(game(player(2, 1), BOSS), game(new Hud(2, 0, 300, BombType.NORMAL, 1, 1, false), respawned, BOSS));

        assertEquals(0, animation.shiftX(respawned), "next door, but it is a respawn");
        assertEquals(Direction.DOWN, animation.facing());
    }

    @Test
    void mantisGlidesAlsoWhenItJumpsSeveralTiles() {
        Sprite landed = new Sprite(EntityKind.BOSS, at(6, 7), "");
        follow(game(player(1, 1), BOSS), game(player(1, 1), landed));

        assertEquals(3 * GuiLayout.TILE, animation.shiftX(landed));
    }

    @Test
    void anEnemyGlidesFromTheTileItLeft() {
        Sprite walked = new Sprite(EntityKind.NORMAL_ENEMY, at(11, 3), "");
        follow(game(player(1, 1), BOSS, new Sprite(EntityKind.NORMAL_ENEMY, at(11, 2), "")),
                game(player(1, 1), BOSS, walked));

        assertEquals(-GuiLayout.TILE, animation.shiftY(walked));
    }

    @Test
    void effectsAppearAtTheirTileAndEndByThemselves() {
        Sprite bomb = new Sprite(EntityKind.BOMB, at(2, 1), BombType.NORMAL.name());
        follow(game(player(1, 1), BOSS, bomb), game(player(1, 1), BOSS));

        assertEquals(List.of(new Animation.Effect(SpriteId.PUFF, at(2, 1))), animation.effects());

        animation.advance(1, RUNNING);
        assertEquals(List.of(), animation.effects());
    }

    @Test
    void timeStandsStillDuringPauseSoThePictureFreezes() {
        Sprite arrived = player(2, 1);
        GuiScreen.Game moved = game(arrived, BOSS);
        follow(game(player(1, 1), BOSS), moved);
        animation.advance(0.05f, moved);
        int shift = animation.shiftX(arrived);

        GuiScreen pause = new GuiScreen.Pause(List.of("Resume"), Optional.of(moved));
        follow(moved, pause);
        animation.advance(0.05f, pause);

        assertEquals(shift, animation.shiftX(arrived));
        assertTrue(shift != 0);
    }

    @Test
    void aNewGameForgetsTheOldOne() {
        Sprite arrived = player(1, 1);
        follow(game(player(2, 1), BOSS), game(arrived, BOSS));

        follow(new GuiScreen.Menu(List.of("Start Game"), Optional.empty()), game(arrived, BOSS));

        assertEquals(0, animation.shiftX(arrived));
        assertEquals(Direction.DOWN, animation.facing());
        assertEquals(List.of(), animation.effects());
    }

    private void follow(GuiScreen before, GuiScreen after) {
        animation.follow(before, after, Cues.between(before, after));
    }

    private static Sprite player(int x, int y) {
        return new Sprite(EntityKind.PLAYER, at(x, y), "");
    }

    private static GuiScreen.Game game(Sprite... sprites) {
        return game(HUD, sprites);
    }

    private static GuiScreen.Game game(Hud hud, Sprite... sprites) {
        return new GuiScreen.Game(TestSnapshots.snapshot(List.of(sprites), Set.of(), Set.of(), hud), "White Glacier");
    }
}
