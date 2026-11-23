package com.nangorblast.view.gui;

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
import com.nangorblast.view.UiText;
import com.nangorblast.view.cli.TestSnapshots;
import com.nangorblast.view.gui.RecordingCanvas.Kind;
import com.nangorblast.view.gui.RecordingCanvas.Op;

/** G-03: the GUI's HUD shows what the CLI's does: lives, score, time, bomb, limits, Mantis, exit (F09.3). */
class HudPanelTest {

    @Test
    void startOfGame_showsTheSpecStartingValues() {
        RecordingCanvas canvas = paint(TestSnapshots.whiteGlacierAtStart());

        assertEquals(3, canvas.sprites(SpriteId.HEART_FULL).size());
        assertEquals(2, canvas.sprites(SpriteId.HEART_EMPTY).size());
        assertTrue(canvas.hasText("3/5"));
        assertEquals(Tint.HUD_VALUE, canvas.text("000000").tint());
        assertTrue(canvas.hasText("05:00"));
        assertTrue(canvas.hasText("1 (max 3)  Range 1/5"));
        assertEquals(Tint.DIM, canvas.text(UiText.BOSS_GUARDED).tint());
        assertTrue(canvas.hasText("5 left"));
        assertEquals(Tint.DIM, canvas.text(UiText.EXIT_LOCKED).tint());
    }

    @Test
    void heartsFollowTheLivesFromZeroToFive() {
        assertEquals(0, paint(withHud(new Hud(0, 0, 300, BombType.NORMAL, 1, 1, false))).sprites(SpriteId.HEART_FULL).size());
        assertEquals(5, paint(withHud(new Hud(0, 0, 300, BombType.NORMAL, 1, 1, false))).sprites(SpriteId.HEART_EMPTY).size());
        assertEquals(5, paint(withHud(new Hud(5, 0, 300, BombType.NORMAL, 1, 1, false))).sprites(SpriteId.HEART_FULL).size());
        assertEquals(0, paint(withHud(new Hud(5, 0, 300, BombType.NORMAL, 1, 1, false))).sprites(SpriteId.HEART_EMPTY).size());
    }

    @Test
    void heartsAreDrawnLeftToRightFullOnesFirst() {
        RecordingCanvas canvas = paint(TestSnapshots.whiteGlacierAtStart());

        List<Op> hearts = canvas.ops.stream().filter(op -> op.kind() == Kind.SPRITE).toList();
        for (int i = 1; i < hearts.size(); i++) {
            assertTrue(hearts.get(i).x() > hearts.get(i - 1).x());
        }
        assertEquals(SpriteId.HEART_FULL, hearts.get(2).sprite());
        assertEquals(SpriteId.HEART_EMPTY, hearts.get(3).sprite());
        assertEquals(0, hearts.get(0).width() % SpriteArt.SIZE, "hearts scale by a whole number");
    }

    @Test
    void scoreAlwaysHasSixDigits() {
        assertTrue(paint(withHud(new Hud(3, 1850, 300, BombType.NORMAL, 1, 1, false))).hasText("001850"));
    }

    @Test
    void timeBarShrinksWithTheTimerAndTurnsRedUnderOneMinute() {
        Op full = timeBar(paint(TestSnapshots.whiteGlacierAtStart()));
        Op half = timeBar(paint(withHud(TestSnapshots.hudWith(150, BombType.NORMAL, false))));
        RecordingCanvas lowCanvas = paint(withHud(TestSnapshots.hudWith(45, BombType.NORMAL, false)));
        Op low = timeBar(lowCanvas);

        assertEquals(Tint.BAR_FULL, full.tint());
        assertEquals(HudPanel.TIME_BAR_WIDTH, full.width());
        assertEquals(HudPanel.TIME_BAR_WIDTH / 2, half.width());
        assertEquals(Tint.BAR_LOW, low.tint());
        assertEquals(Tint.ERROR, lowCanvas.text("00:45").tint());
    }

    @Test
    void anEmptyTimerDrawsNoBarButKeepsTheTrack() {
        RecordingCanvas canvas = paint(withHud(TestSnapshots.hudWith(0, BombType.NORMAL, false)));

        assertTrue(canvas.hasText("00:00"));
        assertTrue(canvas.ops.stream().anyMatch(op -> op.kind() == Kind.FILL && op.tint() == Tint.BAR_EMPTY));
        assertTrue(canvas.ops.stream().noneMatch(op -> op.kind() == Kind.FILL
                && (op.tint() == Tint.BAR_FULL || op.tint() == Tint.BAR_LOW)));
    }

    @Test
    void theSelectedBombTypeIsHighlighted() {
        RecordingCanvas canvas = paint(withHud(TestSnapshots.hudWith(300, BombType.PUMPED, true)));

        Op selected = canvas.text("Pumped");
        assertEquals(Tint.SELECTED_TEXT, selected.tint());
        assertEquals(Tint.HUD_VALUE, canvas.text("Normal").tint());
        assertEquals(Tint.HUD_VALUE, canvas.text("Remote").tint());
        Op highlight = canvas.ops.stream().filter(op -> op.kind() == Kind.FILL && op.tint() == Tint.SELECTED)
                .findFirst().orElseThrow();
        assertTrue(canvas.indexOf(highlight) < canvas.indexOf(selected), "the highlight is behind the word");
        assertTrue(highlight.x() <= selected.x() && highlight.x() + highlight.width() >= selected.right());
        assertTrue(highlight.y() <= selected.y() && highlight.y() + highlight.height() >= selected.y() + selected.height());
    }

    @Test
    void remoteIsGreyedOutUntilTheDetonatorIsFound() {
        RecordingCanvas locked = paint(withHud(TestSnapshots.hudWith(300, BombType.NORMAL, false)));
        RecordingCanvas unlocked = paint(withHud(TestSnapshots.hudWith(300, BombType.REMOTE, true)));

        assertEquals(Tint.DIM, locked.text("Remote").tint());
        assertEquals(Tint.DIM, locked.text(UiText.REMOTE_LOCKED).tint());
        assertEquals(Tint.ACCENT, unlocked.text(UiText.REMOTE_READY).tint());
        assertEquals(Tint.SELECTED_TEXT, unlocked.text("Remote").tint());
    }

    @Test
    void aVulnerableMantisIsSpelledOut() {
        RecordingCanvas canvas = paint(TestSnapshots.snapshot(List.of(new Sprite(EntityKind.BOSS, at(9, 7),
                Sprite.VULNERABLE)), Set.of(), Set.of(), TestSnapshots.startHud()));

        assertEquals(Tint.ACCENT, canvas.text(UiText.BOSS_VULNERABLE).tint());
    }

    @Test
    void withEveryoneDefeatedThePanelPointsToTheExit() {
        RecordingCanvas canvas = paint(TestSnapshots.snapshot(List.of(new Sprite(EntityKind.PLAYER, at(1, 1), "")),
                Set.of(), Set.of(), TestSnapshots.startHud()));

        assertEquals(Tint.ACCENT, canvas.text(UiText.BOSS_DEFEATED).tint());
        assertTrue(canvas.hasText("0 left"));
        assertEquals(Tint.VICTORY, canvas.text(UiText.EXIT_OPEN).tint());
    }

    @Test
    void theAvatarsFollowTheStateOfDeeperAndMantis() {
        Sprite deeper = new Sprite(EntityKind.PLAYER, at(1, 1), "");
        Sprite hurt = new Sprite(EntityKind.PLAYER, at(1, 1), Sprite.INVULNERABLE);
        Sprite open = new Sprite(EntityKind.BOSS, at(9, 7), Sprite.VULNERABLE);
        Hud noLives = new Hud(0, 0, 300, BombType.NORMAL, 1, 1, false);

        assertEquals(List.of(AvatarId.DEEPER, AvatarId.MANTIS), paint(TestSnapshots.whiteGlacierAtStart()).avatars());
        assertEquals(List.of(AvatarId.DEEPER_HURT, AvatarId.MANTIS_VULNERABLE), paint(TestSnapshots.snapshot(
                List.of(hurt, open), Set.of(), Set.of(), TestSnapshots.startHud())).avatars());
        assertEquals(List.of(AvatarId.DEEPER, AvatarId.MANTIS_DEFEATED), paint(TestSnapshots.snapshot(
                List.of(deeper), Set.of(), Set.of(), TestSnapshots.startHud())).avatars());
        assertEquals(AvatarId.DEEPER_DOWN, paint(withHud(noLives)).avatars().get(0));
    }

    @Test
    void theAvatarsCoverNoValue() {
        RecordingCanvas canvas = paint(TestSnapshots.whiteGlacierAtStart());

        canvas.assertClearOfWords(canvas.ofKind(Kind.AVATAR));
    }

    @Test
    void everythingStaysInsideThePanel() {
        Hud busiest = new Hud(5, 999_999, 59, BombType.REMOTE, 3, 5, true);
        RecordingCanvas canvas = paint(TestSnapshots.snapshot(List.of(new Sprite(EntityKind.BOSS, at(9, 7),
                Sprite.VULNERABLE)), Set.of(), Set.of(), busiest));

        for (Op op : canvas.ops) {
            assertTrue(op.left() >= GuiLayout.PANEL_X && op.right() <= GuiLayout.PANEL_X + GuiLayout.PANEL_WIDTH
                    && op.y() >= GuiLayout.PANEL_Y - RecordingCanvas.LINE_HEIGHT
                    && op.y() + op.height() <= GuiLayout.PANEL_Y + GuiLayout.PANEL_HEIGHT, "outside the panel: " + op);
        }
    }

    private static Op timeBar(RecordingCanvas canvas) {
        return canvas.ops.stream().filter(op -> op.kind() == Kind.FILL
                && (op.tint() == Tint.BAR_FULL || op.tint() == Tint.BAR_LOW)).findFirst().orElseThrow();
    }

    private static GameSnapshot withHud(Hud hud) {
        return TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(), hud);
    }

    private static RecordingCanvas paint(GameSnapshot snapshot) {
        RecordingCanvas canvas = new RecordingCanvas();
        HudPanel.paint(canvas, snapshot);
        return canvas;
    }
}
