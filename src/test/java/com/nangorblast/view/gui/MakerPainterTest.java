package com.nangorblast.view.gui;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.Position;
import com.nangorblast.map.TestMaps;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.UiText;
import com.nangorblast.view.gui.RecordingCanvas.Kind;
import com.nangorblast.view.gui.RecordingCanvas.Op;

/** X-03 / G-03: the Map Maker in the GUI shows the same frame the CLI shows (B03). */
class MakerPainterTest {

    @Test
    void drawsEveryTileSpawnsAndPickupsOnTheirGround() {
        RecordingCanvas canvas = paint(frame(TestMaps.whiteGlacierWith(2, 1, 'r', 3, 1, 'R'), at(5, 5), List.of()));

        assertEquals(List.of(SpriteId.WALL), canvas.spritesAt(tileX(0), tileY(0)));
        assertEquals(List.of(SpriteId.FLOOR, SpriteId.PLAYER), canvas.spritesAt(tileX(1), tileY(1)));
        assertEquals(List.of(SpriteId.FLOOR, SpriteId.POWER_REMOTE), canvas.spritesAt(tileX(2), tileY(1)));
        assertEquals(List.of(SpriteId.FLOOR, SpriteId.BLOCK_REINFORCED), canvas.spritesAt(tileX(3), tileY(1)));
        assertEquals(List.of(SpriteId.ICE), canvas.spritesAt(tileX(4), tileY(1)));
        assertEquals(List.of(SpriteId.FLOOR, SpriteId.BLOCK_DESTRUCTIBLE), canvas.spritesAt(tileX(8), tileY(1)));
        assertEquals(List.of(SpriteId.EXIT), canvas.spritesAt(tileX(12), tileY(1)));
        assertEquals(List.of(SpriteId.FLOOR, SpriteId.ENEMY), canvas.spritesAt(tileX(11), tileY(2)));
        assertEquals(List.of(SpriteId.FLOOR, SpriteId.BOSS), canvas.spritesAt(tileX(9), tileY(7)));
    }

    @Test
    void theCursorIsDrawnOverItsTile() {
        RecordingCanvas canvas = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), List.of()));

        assertEquals(List.of(SpriteId.FLOOR, SpriteId.PLAYER, SpriteId.CURSOR), canvas.spritesAt(tileX(1), tileY(1)));
        assertEquals(1, canvas.sprites(SpriteId.CURSOR).size());
    }

    @Test
    void titleShowsTheMapNameWithAStarOnlyWhileUnsaved() {
        RecordingCanvas saved = paint(new MapMakerFrame(TestMaps.WHITE_GLACIER, at(1, 1), "Slot 3", false, List.of(),
                "", false, "", List.of()));
        RecordingCanvas unsaved = paint(new MapMakerFrame(TestMaps.WHITE_GLACIER, at(1, 1), "Slot 3", true, List.of(),
                "", false, "", List.of()));

        assertEquals(Tint.ACCENT, saved.text("-  MAP MAKER: Slot 3").tint());
        assertTrue(unsaved.hasText("-  MAP MAKER: Slot 3 *"));
    }

    @Test
    void panelNamesTheTileUnderTheCursor() {
        RecordingCanvas canvas = paint(frame(TestMaps.WHITE_GLACIER, at(12, 1), List.of()));

        assertTrue(canvas.hasText("row 2, col 13"));
        assertTrue(canvas.hasText("X  exit"));
    }

    @Test
    void statusSaysReadyOrCountsTheProblems() {
        RecordingCanvas ready = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), List.of()));
        RecordingCanvas one = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), List.of("one")));
        RecordingCanvas three = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), List.of("one", "two", "three")));

        assertEquals(Tint.VICTORY, ready.text(UiText.MAKER_READY).tint());
        assertTrue(ready.hasText(UiText.MAKER_NO_PROBLEMS));
        assertEquals(Tint.ERROR, one.text("1 problem").tint());
        assertEquals(Tint.ERROR, three.text("3 problems").tint());
    }

    @Test
    void showsTheLegendAndTheKeys() {
        RecordingCanvas canvas = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), List.of()));

        for (String line : UiText.MAKER_LEGEND) {
            assertTrue(canvas.hasText(line), line);
        }
        assertEquals(GuiLayout.KEYS_Y, canvas.text(UiText.MAKER_KEYS).y());
    }

    @Test
    void longProblemsAreWrappedInsideThePanelAndTheRestIsCounted() {
        String longProblem = "No reachable Remote Detonator: set powerup.remoteDetonator.block to a Destructible "
                + "Block or place an 'r' on the map (F06.3.9)";
        List<String> problems = List.of(longProblem, longProblem, longProblem, longProblem, "the last one");

        RecordingCanvas canvas = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), problems));

        Op first = canvas.textContaining("- No reachable Remote Detonator").orElseThrow();
        assertEquals(Tint.ERROR, first.tint());
        assertTrue(canvas.textContaining("more").isPresent(), canvas.texts().toString());
        assertFalse(canvas.hasText("- the last one"), "it cannot fit, so it must be counted, not drawn");
        for (Op op : canvas.ops) {
            if (op.isText() && op.x() >= GuiLayout.PANEL_X) {
                assertTrue(op.right() <= GuiLayout.PANEL_X + GuiLayout.PANEL_WIDTH, "text leaves the panel: " + op);
                assertTrue(op.y() + op.height() <= GuiLayout.PANEL_Y + GuiLayout.PANEL_HEIGHT, "below the panel: " + op);
            }
        }
    }

    @Test
    void aFewShortProblemsAreAllListed() {
        RecordingCanvas canvas = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), List.of("first", "second")));

        assertTrue(canvas.hasText("- first"));
        assertTrue(canvas.hasText("- second"));
        assertFalse(canvas.textContaining("more").isPresent());
    }

    @Test
    void showsTheMessageOnTheHintLine() {
        RecordingCanvas canvas = paint(new MapMakerFrame(TestMaps.WHITE_GLACIER, at(1, 1), "New map", true, List.of(),
                "'q' is not a legend symbol.", true, "", List.of()));

        Op message = canvas.text("> 'q' is not a legend symbol.");
        assertEquals(Tint.ACCENT, message.tint());
        assertEquals(GuiLayout.HINT_Y, message.y());
    }

    @Test
    void aMessageLongerThanTheWindowIsShortenedWithDots() {
        RecordingCanvas canvas = paint(new MapMakerFrame(TestMaps.WHITE_GLACIER, at(1, 1), "New map", true, List.of(),
                "Could not save slot 1: " + "folder/".repeat(40), true, "", List.of()));

        canvas.assertInsideWindow();
        assertTrue(canvas.textContaining("> Could not save slot 1").orElseThrow().text().endsWith("..."));
    }

    @Test
    void anOpenMenuIsDrawnOverTheDarkenedEditor() {
        RecordingCanvas canvas = paint(new MapMakerFrame(TestMaps.WHITE_GLACIER, at(1, 1), "New map", false, List.of(),
                "", false, "MAP MAKER", List.of("Play this map", "Save to a slot", "Back to main menu")));

        int scrim = canvas.indexOf(canvas.ofKind(Kind.SCRIM).get(0));
        assertTrue(canvas.indexOf(canvas.sprites(SpriteId.CURSOR).get(0)) < scrim);
        assertTrue(scrim < canvas.indexOf(canvas.text("[1]")));
        assertEquals(canvas.text("[3]").y(), canvas.text("Back to main menu").y());
        assertEquals(Tint.TITLE, canvas.text("MAP MAKER").tint());
        assertTrue(canvas.hasText("Press 1, 2 or 3 to choose"));
        assertEquals(Tint.DIM, canvas.text(UiText.MAKER_ESCAPE_HINT).tint());
        canvas.assertInsideWindow();
    }

    @Test
    void aWrongKeyInTheMenuIsAnsweredInsideTheMenu() {
        RecordingCanvas canvas = paint(new MapMakerFrame(TestMaps.WHITE_GLACIER, at(1, 1), "New map", false, List.of(),
                "Press 1 to 6 to choose, or Esc to keep editing.", true, "MAP MAKER", List.of("Play this map")));

        Op answer = canvas.text("Press 1 to 6 to choose, or Esc to keep editing.");
        assertEquals(Tint.ERROR, answer.tint());
        assertTrue(answer.y() < GuiLayout.HINT_Y);
        assertFalse(canvas.hasText(UiText.MAKER_ESCAPE_HINT));
        assertFalse(canvas.textContaining("> Press").isPresent(), "not repeated on the hint line behind the menu");
    }

    @Test
    void theEditorStaysInsideTheWindow() {
        paint(frame(TestMaps.WHITE_GLACIER, at(13, 9), List.of("one", "two", "three", "four", "five", "six")))
                .assertInsideWindow();
    }

    private static MapMakerFrame frame(List<String> rows, Position cursor, List<String> problems) {
        return new MapMakerFrame(rows, cursor, "New map", false, problems, "", false, "", List.of());
    }

    private static int tileX(int x) {
        return GuiLayout.MAP_X + x * GuiLayout.TILE;
    }

    private static int tileY(int y) {
        return GuiLayout.MAP_Y + y * GuiLayout.TILE;
    }

    private static RecordingCanvas paint(MapMakerFrame frame) {
        RecordingCanvas canvas = new RecordingCanvas();
        ScreenPainter.paint(canvas, new GuiScreen.Maker(frame));
        return canvas;
    }
}
