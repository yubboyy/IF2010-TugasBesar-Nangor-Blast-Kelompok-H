package com.nangorblast.view.gui;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Hud;
import com.nangorblast.engine.Sprite;
import com.nangorblast.view.TestSnapshots;
import com.nangorblast.view.UiText;
import com.nangorblast.view.gui.GuiCanvas.Look;

/** G-06: the HUD shows the same values as the snapshot, and every state in words or shapes too. */
class HudPainterTest {

    private final RecordingCanvas canvas = new RecordingCanvas();

    @Test
    void livesAreFullAndEmptyHearts() {
        paint(TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(), new Hud(2, 0, 300, BombType.NORMAL, 1, 1, false)));

        assertEquals(2, canvas.count(Icon.HEART));
        assertEquals(3, canvas.count(Icon.HEART_EMPTY), "F01.1: five lives at most");
    }

    @Test
    void bombsAndRangeShowTheirLimits() {
        paint(TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(), new Hud(3, 0, 300, BombType.NORMAL, 2, 4, false)));

        assertTrue(canvas.shows("2/3"));
        assertTrue(canvas.shows("4/5"));
        assertTrue(canvas.shows(UiText.keysFor(com.nangorblast.input.Command.PLACE_BOMB)), "the key that places one");
    }

    @Test
    void theChosenBombTypeStandsUpAndRemoteIsOffUntilFound() {
        paint(TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(), TestSnapshots.hudWith(300, BombType.PUMPED, false)));

        assertTrue(canvas.text("Pumped").y() < canvas.text("Normal").y(), "F02.3.3: the chosen type is raised");
        assertEquals(1, canvas.blocksLooking(Look.OFF).size(), "Remote is locked");
        assertEquals(1, canvas.count(Icon.LOCK));
    }

    @Test
    void anUnlockedRemoteIsNotGreyedOut() {
        paint(TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(), TestSnapshots.hudWith(300, BombType.REMOTE, true)));

        assertEquals(List.of(), canvas.blocksLooking(Look.OFF));
        assertEquals(0, canvas.count(Icon.LOCK));
    }

    @Test
    void clockAndScoreAreBigNumbers() {
        paint(TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(), new Hud(3, 700, 252, BombType.NORMAL, 1, 1, false)));

        assertTrue(canvas.shows("04:12"));
        assertTrue(canvas.shows("000700"));
    }

    @Test
    void mantisAndTheExitAreSpelledOut() {
        paint(TestSnapshots.whiteGlacierAtStart());
        assertTrue(canvas.shows("Mantis guarded"));
        assertTrue(canvas.shows("Exit locked"));
        assertTrue(canvas.shows("5 left"));

        RecordingCanvas vulnerable = new RecordingCanvas();
        HudPainter.paint(vulnerable, TestSnapshots.snapshot(List.of(new Sprite(EntityKind.BOSS, at(9, 7), Sprite.VULNERABLE)),
                Set.of(), Set.of(), TestSnapshots.startHud()), AvatarLook.GLACIER_SCOUT, 0, true);
        assertTrue(vulnerable.shows("Bomb Mantis now!"), "F05.3.1: the vulnerable window in words");

        RecordingCanvas cleared = new RecordingCanvas();
        HudPainter.paint(cleared, TestSnapshots.snapshot(List.of(), Set.of(), Set.of(), TestSnapshots.startHud()),
                AvatarLook.GLACIER_SCOUT, 0, true);
        assertTrue(cleared.shows("Exit open!"));
        assertTrue(cleared.shows("Mantis beaten"));
    }

    @Test
    void theHintShowsUnlessThePauseMenuCoversTheGame() {
        GameSnapshot danger = TestSnapshots.snapshot(List.of(new Sprite(EntityKind.PLAYER, at(1, 1), "")), Set.of(),
                Set.of(at(1, 1)), TestSnapshots.startHud());

        HudPainter.paint(canvas, danger, AvatarLook.GLACIER_SCOUT, 0, true);
        assertTrue(canvas.showsPart("Mantis attack incoming"));

        RecordingCanvas paused = new RecordingCanvas();
        HudPainter.paint(paused, danger, AvatarLook.GLACIER_SCOUT, 0, false);
        assertFalse(paused.showsPart("Mantis attack incoming"));
    }

    @Test
    void coopShowsBothPlayersInTheSameCard() { // B04: each player's own lives, bombs and range
        GameSnapshot one = TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(), new Hud(2, 0, 300, BombType.NORMAL, 1, 1, false));
        Hud second = new Hud(4, 0, 300, BombType.NORMAL, 2, 3, false);
        paint(new GameSnapshot(one.terrain(), one.sprites(), one.explosionTiles(), one.warningTiles(), one.hud(),
                one.state(), one.cheat(), java.util.Optional.of(second)));

        assertEquals(6, canvas.count(Icon.HEART), "2 + 4 lives");
        assertEquals(4, canvas.count(Icon.HEART_EMPTY));
        assertTrue(canvas.shows("2/3"), "player 2's bombs");
        assertTrue(canvas.shows("3/5"), "player 2's range");
        assertTrue(canvas.shows("L"), "player 2's bomb key");
        assertTrue(canvas.shows("O"), "player 2's detonate key");
        assertTrue(canvas.shows("J") && canvas.shows("K") && canvas.shows("I"), "player 2's bomb type keys");
    }

    private void paint(GameSnapshot snapshot) {
        HudPainter.paint(canvas, snapshot, AvatarLook.GLACIER_SCOUT, 0, true);
    }
}
