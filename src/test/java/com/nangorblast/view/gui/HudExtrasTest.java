package com.nangorblast.view.gui;

import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.engine.Hud;
import com.nangorblast.engine.Sprite;
import com.nangorblast.view.TestSnapshots;
import com.nangorblast.view.UiText;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** X-05 extras on screen: the level, Mantis' health and the marked score of a cheated game. */
class HudExtrasTest {

    private final RecordingCanvas canvas = new RecordingCanvas();

    @Test
    void hud_showsTheLevelInCapitals() {
        paint(new Hud(3, 0, 300, BombType.NORMAL, 1, 1, false, "Impossible", 12, 12));

        assertTrue(canvas.shows("IMPOSSIBLE"));
    }

    @Test
    void mantisChip_showsHealthLeft() {
        paint(new Hud(3, 0, 300, BombType.NORMAL, 1, 1, false, "Hard", 5, 8));

        assertTrue(canvas.shows("Mantis 5/8"));
    }

    @Test
    void vulnerableMantis_saysBombItWithHealthLeft() {
        Hud hud = new Hud(3, 0, 300, BombType.NORMAL, 1, 1, false, "Hard", 3, 8);
        Sprite vulnerable = new Sprite(EntityKind.BOSS, new Position(9, 7), Sprite.VULNERABLE);
        HudPainter.paint(canvas, TestSnapshots.whiteGlacier(List.of(vulnerable), Set.of(), Set.of(), hud),
                AvatarLook.GLACIER_SCOUT, 0, true);

        assertTrue(canvas.shows("Bomb Mantis! 3/8"));
    }

    @Test
    void hudWithoutLevelOrHealth_looksAsBefore() {
        paint(TestSnapshots.startHud());

        assertTrue(canvas.shows("Mantis guarded"));
        assertFalse(canvas.showsPart("/8"));
    }

    @Test
    void cheatedGame_marksTheFinalScore() {
        ScreenPainter.paint(canvas, new GuiScreen.GameOver(GameState.WIN, 900, true), AvatarLook.PENGUIN, -1, 0, 1,
                true);

        assertTrue(canvas.shows(ScreenPainter.CHEATED_SCORE));
        assertTrue(canvas.shows(UiText.FINAL_SCORE_LABEL));
    }

    @Test
    void fairGame_keepsThePlainLabel() {
        ScreenPainter.paint(canvas, new GuiScreen.GameOver(GameState.WIN, 900), AvatarLook.PENGUIN, -1, 0, 1, true);

        assertTrue(canvas.shows(UiText.FINAL_SCORE_LABEL));
        assertFalse(canvas.shows(ScreenPainter.CHEATED_SCORE));
    }

    @Test
    void window_passesTheCheatMarkOn() {
        AtomicReference<GuiScreen> screen = new AtomicReference<>(new GuiScreen.Blank());
        GdxGameView view = new GdxGameView(screen, "White Glacier", () -> { });

        view.showGameOver(GameState.LOSE, 100, true);

        assertTrue(((GuiScreen.GameOver) screen.get()).cheated());
    }

    private void paint(Hud hud) {
        HudPainter.paint(canvas, TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(), hud),
                AvatarLook.GLACIER_SCOUT, 0, true);
    }
}
