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
import com.nangorblast.view.TestSnapshots;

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

        assertEquals(-1, animation.motion(arrived).dx(), 1e-6f);
        assertEquals(0, animation.motion(arrived).dy(), 1e-6f);

        animation.advance(0.08f, RUNNING);
        assertTrue(animation.motion(arrived).dx() < 0 && animation.motion(arrived).dx() > -1);

        animation.advance(0.5f, RUNNING);
        assertEquals(Animation.Motion.STILL, animation.motion(arrived));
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
    void eachPlayerTurnsOnItsOwnInCoop() { // B04
        Sprite second = new Sprite(EntityKind.PLAYER, at(5, 5), Sprite.SECOND_PLAYER);
        follow(game(player(1, 1), new Sprite(EntityKind.PLAYER, at(4, 5), Sprite.SECOND_PLAYER), BOSS),
                game(player(1, 1), second, BOSS));
        assertEquals(Direction.RIGHT, animation.facing(second));

        follow(game(player(2, 1), second, BOSS), game(player(1, 1), second, BOSS));
        assertEquals(Direction.LEFT, animation.facing(player(1, 1)));
        assertEquals(Direction.RIGHT, animation.facing(second), "Deeper's step does not turn player 2");
    }

    @Test
    void aRespawnJumpsInsteadOfGliding() {
        Sprite respawned = player(1, 1);
        follow(game(player(2, 1), BOSS), game(new Hud(2, 0, 300, BombType.NORMAL, 1, 1, false), respawned, BOSS));

        assertEquals(Animation.Motion.STILL, animation.motion(respawned), "next door, but it is a respawn");
        assertEquals(Direction.DOWN, animation.facing());
    }

    @Test
    void mantisGlidesAlsoWhenItJumpsSeveralTiles() {
        Sprite landed = new Sprite(EntityKind.BOSS, at(6, 7), "");
        follow(game(player(1, 1), BOSS), game(player(1, 1), landed));

        assertEquals(3, animation.motion(landed).dx(), 1e-6f);
        assertEquals(3, animation.motion(landed).tiles(), "the jump arc grows with the distance");
    }

    @Test
    void anEnemyGlidesFromTheTileItLeft() {
        Sprite walked = new Sprite(EntityKind.NORMAL_ENEMY, at(11, 3), "");
        follow(game(player(1, 1), BOSS, new Sprite(EntityKind.NORMAL_ENEMY, at(11, 2), "")),
                game(player(1, 1), BOSS, walked));

        assertEquals(-1, animation.motion(walked).dy(), 1e-6f);
    }

    @Test
    void effectsAppearAtTheirTileAndEndByThemselves() {
        Sprite bomb = new Sprite(EntityKind.BOMB, at(2, 1), BombType.NORMAL.name());
        follow(game(player(1, 1), BOSS, bomb), game(player(1, 1), BOSS));

        assertEquals(List.of(new Animation.Effect(Animation.Kind.PUFF, at(2, 1))), animation.effects());

        animation.advance(1, RUNNING);
        assertEquals(List.of(), animation.effects());
    }

    @Test
    void timeStandsStillDuringPauseSoThePictureFreezes() {
        Sprite arrived = player(2, 1);
        GuiScreen.Game moved = game(arrived, BOSS);
        follow(game(player(1, 1), BOSS), moved);
        animation.advance(0.05f, moved);
        float shift = animation.motion(arrived).dx();

        GuiScreen pause = new GuiScreen.Pause(List.of("Resume"), Optional.of(moved));
        follow(moved, pause);
        animation.advance(0.05f, pause);

        assertEquals(shift, animation.motion(arrived).dx());
        assertTrue(shift != 0);
    }

    @Test
    void aNewGameForgetsTheOldOne() {
        Sprite arrived = player(1, 1);
        follow(game(player(2, 1), BOSS), game(arrived, BOSS));

        follow(new GuiScreen.Menu(List.of("Start Game"), Optional.empty()), game(arrived, BOSS));

        assertEquals(Animation.Motion.STILL, animation.motion(arrived));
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
