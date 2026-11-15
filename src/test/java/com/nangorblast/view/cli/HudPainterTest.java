package com.nangorblast.view.cli;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Hud;
import com.nangorblast.engine.Sprite;

/** C-03: the HUD shows lives, score, time, selected bomb and its limits, and Mantis (F09.3, F02.3.3). */
class HudPainterTest {

    private static final int DIVIDER_ROW = 7;

    @Test
    void paint_startOfGame_showsSpecStartingValues() {
        TextCanvas canvas = paint(TestSnapshots.whiteGlacierAtStart());

        assertEquals(boxRow("Lives  <3 <3 <3 .. .. 3/5"), canvas.rowText(1));
        assertEquals(boxRow("Score  000000"), canvas.rowText(2));
        assertEquals(boxRow("Time   05:00 [############]"), canvas.rowText(3));
        assertEquals(boxRow("Bombs  1 (max 3)  Range 1/5"), canvas.rowText(5));
        assertEquals(boxRow("Mantis guarded"), canvas.rowText(8));
        assertEquals(boxRow("Enemy  5 left"), canvas.rowText(9));
        assertEquals(boxRow("Exit   locked"), canvas.rowText(10));
    }

    @Test
    void paint_everyLine_keepsTheBoxBorderIntact() {
        Hud busiest = new Hud(5, 999999, 59, BombType.REMOTE, 3, 5, true);
        GameSnapshot snapshot = TestSnapshots.snapshot(List.of(new Sprite(EntityKind.BOSS, at(9, 7),
                Sprite.VULNERABLE)), Set.of(), Set.of(), busiest);

        TextCanvas canvas = paint(snapshot);

        for (int row = 1; row < HudPainter.HEIGHT - 1; row++) {
            char expected = row == DIVIDER_ROW ? '+' : '|';
            assertEquals(expected, canvas.symbolAt(Layout.HUD_BOX_WIDTH - 1, row), "right border on row " + row);
        }
    }

    @Test
    void paint_selectedBomb_isBracketedAndHighlighted() {
        TextCanvas canvas = paint(withHud(TestSnapshots.hudWith(300, BombType.PUMPED, false)));

        assertTrue(canvas.rowText(4).contains("[Pumped]"), canvas.rowText(4));
        assertEquals(Style.SELECTED, canvas.styleAt(canvas.rowText(4).indexOf("[Pumped]"), 4));
    }

    @Test
    void paint_remoteNotUnlocked_isGreyedOutWithAHint() {
        TextCanvas canvas = paint(withHud(TestSnapshots.hudWith(300, BombType.NORMAL, false)));

        assertTrue(canvas.rowText(6).contains("locked (find an 'r')"), canvas.rowText(6));
        assertEquals(Style.DIM, canvas.styleAt(canvas.rowText(4).indexOf("Remote"), 4));
    }

    @Test
    void paint_remoteUnlocked_saysHowToDetonate() {
        assertTrue(paint(withHud(TestSnapshots.hudWith(300, BombType.REMOTE, true))).rowText(6)
                .contains("READY - Q detonates"));
    }

    @Test
    void paint_underOneMinute_timeTurnsRed() {
        TextCanvas canvas = paint(withHud(TestSnapshots.hudWith(45, BombType.NORMAL, false)));

        assertTrue(canvas.rowText(3).contains("00:45"), canvas.rowText(3));
        assertEquals(Style.ERROR, canvas.styleAt(canvas.rowText(3).indexOf("00:45"), 3));
    }

    @Test
    void paint_vulnerableMantis_saysBombItNow() {
        GameSnapshot snapshot = TestSnapshots.snapshot(List.of(new Sprite(EntityKind.BOSS, at(9, 7),
                Sprite.VULNERABLE)), Set.of(), Set.of(), TestSnapshots.startHud());

        TextCanvas canvas = paint(snapshot);

        assertTrue(canvas.rowText(DIVIDER_ROW).contains("MANTIS"), canvas.rowText(DIVIDER_ROW));
        assertEquals(boxRow("Mantis VULNERABLE - BOMB IT!"), canvas.rowText(8));
    }

    @Test
    void paint_everyoneDefeated_pointsToTheExit() {
        TextCanvas canvas = paint(TestSnapshots.snapshot(List.of(new Sprite(EntityKind.PLAYER, at(1, 1), "")),
                Set.of(), Set.of(), TestSnapshots.startHud()));

        assertEquals(boxRow("Mantis DEFEATED"), canvas.rowText(8));
        assertEquals(boxRow("Enemy  0 left"), canvas.rowText(9));
        assertEquals(boxRow("Exit   OPEN - reach the X!"), canvas.rowText(10));
    }

    private static GameSnapshot withHud(Hud hud) {
        return TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(), hud);
    }

    // "| " + content padded to the inner width + "|", the way every HUD line is laid out.
    private static String boxRow(String content) {
        return "| " + String.format("%-" + (Layout.HUD_BOX_WIDTH - 3) + "s", content) + "|";
    }

    private static TextCanvas paint(GameSnapshot snapshot) {
        TextCanvas canvas = new TextCanvas(Layout.HUD_BOX_WIDTH, HudPainter.HEIGHT);
        HudPainter.paint(canvas, 0, 0, snapshot);
        return canvas;
    }
}
