package com.nangorblast.view.cli;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.Position;
import com.nangorblast.map.TestMaps;
import com.nangorblast.map.maker.MapMakerFrame;

/** X-03: the Map Maker on the 80 x 24 terminal (B03). */
class MapMakerScreenTest {

    private static final int FIRST_MAP_ROW = Layout.BOX_TOP + 1;
    private static final int FIRST_MAP_COLUMN = Layout.MAP_BOX_LEFT + 1;
    private static final int PROBLEMS_ROW = 15;
    private static final int MESSAGE_ROW = 21;

    @Test
    void drawsEveryTileWithItsLegendSymbol() {
        TextCanvas canvas = paint(editing(at(5, 5), List.of()));

        assertEquals("#".repeat(42), mapRow(canvas, 0));
        assertEquals("### P  .  .  I  .  .  .  D  .  .  .  X ###", mapRow(canvas, 1));
        assertEquals("### E  .  .  D  .  .  .  .  I  .  .  E ###", mapRow(canvas, 8));
    }

    @Test
    void drawsPowerUpsAndReinforcedBlocksToo() {
        List<String> rows = TestMaps.whiteGlacierWith(2, 1, 'r', 3, 1, 'R', 5, 1, '+');

        TextCanvas canvas = paint(frame(rows, at(5, 5), "New map", false, List.of(), "", "", List.of()));

        assertEquals("### P  r  R  I  +  .  .  D  .  .  .  X ###", mapRow(canvas, 1));
    }

    @Test
    void marksTheCursorTileWithBrackets() {
        TextCanvas canvas = paint(editing(at(1, 1), List.of()));

        int column = FIRST_MAP_COLUMN + Layout.TILE_WIDTH;
        assertEquals("[P]", canvas.rowText(FIRST_MAP_ROW + 1).substring(column, column + 3));
        assertEquals(Style.SELECTED, canvas.styleAt(column, FIRST_MAP_ROW + 1));
        assertEquals(Style.SELECTED, canvas.styleAt(column + 1, FIRST_MAP_ROW + 1));
    }

    @Test
    void theCursorOnAWallStillShowsTheWall() {
        TextCanvas canvas = paint(editing(at(0, 0), List.of()));

        assertEquals("[#]", canvas.rowText(FIRST_MAP_ROW).substring(FIRST_MAP_COLUMN, FIRST_MAP_COLUMN + 3));
    }

    @Test
    void titleShowsTheMapNameWithAStarOnlyWhileUnsaved() {
        TextCanvas saved = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), "Slot 3", false, List.of(), "", "", List.of()));
        TextCanvas unsaved = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), "Slot 3", true, List.of(), "", "", List.of()));

        assertTrue(saved.rowText(Layout.TITLE_ROW).contains("MAP MAKER: Slot 3"), saved.rowText(Layout.TITLE_ROW));
        assertFalse(saved.rowText(Layout.TITLE_ROW).contains("*"));
        assertTrue(unsaved.rowText(Layout.TITLE_ROW).contains("MAP MAKER: Slot 3 *"), unsaved.rowText(Layout.TITLE_ROW));
    }

    @Test
    void panelShowsTheCursorPositionLikeTheErrorMessagesDo() {
        TextCanvas canvas = paint(editing(at(12, 1), List.of()));

        assertTrue(text(canvas).contains("Cursor row 2, col 13"), text(canvas));
        assertTrue(text(canvas).contains("Tile   X  exit"), text(canvas));
    }

    @Test
    void showsReadyToPlayWhenThereAreNoProblems() {
        TextCanvas canvas = paint(editing(at(1, 1), List.of()));

        int row = rowContaining(canvas, "READY TO PLAY");
        assertEquals(Style.VICTORY, canvas.styleAt(canvas.rowText(row).indexOf("READY"), row));
        assertTrue(canvas.rowText(PROBLEMS_ROW).contains("No problems. Press Enter, then 1 to play."),
                canvas.rowText(PROBLEMS_ROW));
    }

    @Test
    void countsTheProblemsInThePanel() {
        assertTrue(text(paint(editing(at(1, 1), List.of("one")))).contains("Status 1 problem "));
        assertTrue(text(paint(editing(at(1, 1), List.of("one", "two", "three")))).contains("Status 3 problems"));
    }

    @Test
    void listsProblemsAndSaysHowManyDoNotFit() {
        List<String> problems = List.of("first", "second", "third", "fourth", "fifth", "sixth", "seventh");

        TextCanvas canvas = paint(editing(at(1, 1), problems));

        assertTrue(canvas.rowText(PROBLEMS_ROW).startsWith(" - first"), canvas.rowText(PROBLEMS_ROW));
        assertTrue(canvas.rowText(PROBLEMS_ROW + 3).startsWith(" - fourth"));
        assertTrue(canvas.rowText(PROBLEMS_ROW + 4).startsWith(" ... and 3 more"), canvas.rowText(PROBLEMS_ROW + 4));
        assertEquals(Style.ERROR, canvas.styleAt(3, PROBLEMS_ROW));
    }

    @Test
    void fiveProblemsFitWithoutAMoreLine() {
        TextCanvas canvas = paint(editing(at(1, 1), List.of("first", "second", "third", "fourth", "fifth")));

        assertTrue(canvas.rowText(PROBLEMS_ROW + 4).startsWith(" - fifth"), canvas.rowText(PROBLEMS_ROW + 4));
        assertFalse(text(canvas).contains("more"));
    }

    @Test
    void wrapsALongProblemOntoTheNextRow() {
        String longProblem = "No reachable Remote Detonator: set powerup.remoteDetonator.block to a Destructible "
                + "Block or place an 'r' on the map (F06.3.9)";

        TextCanvas canvas = paint(editing(at(1, 1), List.of(longProblem, "second")));

        assertTrue(canvas.rowText(PROBLEMS_ROW).startsWith(" - No reachable Remote Detonator"));
        assertTrue(canvas.rowText(PROBLEMS_ROW + 1).startsWith("   "), canvas.rowText(PROBLEMS_ROW + 1));
        assertTrue(canvas.rowText(PROBLEMS_ROW + 1).contains("(F06.3.9)"), canvas.rowText(PROBLEMS_ROW + 1));
        assertTrue(canvas.rowText(PROBLEMS_ROW + 2).startsWith(" - second"));
    }

    @Test
    void showsTheMessageLine() {
        TextCanvas canvas = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), "New map", true, List.of(),
                "'q' is not a legend symbol.", "", List.of()));

        assertTrue(canvas.rowText(MESSAGE_ROW).contains("> 'q' is not a legend symbol."), canvas.rowText(MESSAGE_ROW));
        assertEquals(Style.ACCENT, canvas.styleAt(canvas.rowText(MESSAGE_ROW).indexOf('\''), MESSAGE_ROW));
    }

    @Test
    void aLongLoaderMessageContinuesOnTheNextRowInsteadOfBeingCutOff() {
        String message = "Unknown symbol 'Z' at row 2, col 4 (line 3 of slot-1.txt). "
                + "Allowed symbols: # D R . P E B X I + f s r h";

        TextCanvas canvas = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), "New map", false, List.of(), message, "",
                List.of()));

        assertTrue(canvas.rowText(MESSAGE_ROW).contains("> Unknown symbol 'Z'"));
        assertTrue(canvas.rowText(MESSAGE_ROW + 1).contains("f s r h"), canvas.rowText(MESSAGE_ROW + 1));
        assertTrue(canvas.rowText(Layout.FOOTER_ROW).contains("Keys"));
    }

    @Test
    void keysAndLegendAreNotCutOff() {
        TextCanvas canvas = paint(editing(at(1, 1), List.of()));

        assertTrue(canvas.rowText(Layout.FOOTER_ROW).contains(
                "Keys    Arrows move   type a symbol to place it   Space floor   Enter menu"),
                canvas.rowText(Layout.FOOTER_ROW));
        assertTrue(text(canvas).contains("+ f s r h  power-ups"));
        assertTrue(text(canvas).contains("P  you   E  enemy   B  Mantis"));
    }

    @Test
    void drawsTheMenuOverTheGreyedOutEditor() {
        TextCanvas canvas = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), "New map", false, List.of(), "",
                "MAP MAKER", List.of("Play this map", "Save to a slot", "Back to main menu")));

        assertTrue(text(canvas).contains("[1]  Play this map"), text(canvas));
        assertTrue(text(canvas).contains("[3]  Back to main menu"));
        assertTrue(text(canvas).contains("+- MAP MAKER -"), text(canvas));
        assertTrue(text(canvas).contains("Press 1, 2 or 3 to choose"));
        assertEquals('#', canvas.symbolAt(FIRST_MAP_COLUMN, FIRST_MAP_ROW));
        assertEquals(Style.DIM, canvas.styleAt(FIRST_MAP_COLUMN, FIRST_MAP_ROW));
    }

    @Test
    void showsTheMenuMessageInsideTheBox() {
        TextCanvas canvas = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), "New map", false, List.of(),
                "Press 1 to 6 to choose, or Esc to keep editing.", "MAP MAKER", List.of("Play this map")));

        int row = rowContaining(canvas, "Press 1 to 6 to choose, or Esc to keep editing.");
        assertEquals(Style.ERROR, canvas.styleAt(canvas.rowText(row).indexOf("Press 1 to 6"), row));
        assertTrue(row < MESSAGE_ROW, "the message belongs inside the menu box, not behind it");
    }

    @Test
    void aLongConfirmationTitleFitsTheBox() {
        TextCanvas canvas = paint(frame(TestMaps.WHITE_GLACIER, at(1, 1), "New map", true, List.of(), "",
                "Replace the map in slot 1?", List.of("Yes, replace it", "No, keep editing")));

        assertTrue(text(canvas).contains("+- Replace the map in slot 1? -"), text(canvas));
        assertTrue(text(canvas).contains("[2]  No, keep editing"));
    }

    private static MapMakerFrame editing(Position cursor, List<String> problems) {
        return frame(TestMaps.WHITE_GLACIER, cursor, "New map", false, problems, "", "", List.of());
    }

    private static MapMakerFrame frame(List<String> rows, Position cursor, String name, boolean unsaved,
            List<String> problems, String message, String menuTitle, List<String> menuOptions) {
        return new MapMakerFrame(rows, cursor, name, unsaved, problems, message, false, menuTitle, menuOptions);
    }

    private static String mapRow(TextCanvas canvas, int y) {
        return canvas.rowText(FIRST_MAP_ROW + y).substring(FIRST_MAP_COLUMN, FIRST_MAP_COLUMN + 42);
    }

    private static TextCanvas paint(MapMakerFrame frame) {
        TextCanvas canvas = new TextCanvas(Layout.WIDTH, Layout.HEIGHT);
        new MapMakerScreen(frame).paint(canvas);
        return canvas;
    }

    private static String text(TextCanvas canvas) {
        StringBuilder all = new StringBuilder();
        for (int row = 0; row < canvas.height(); row++) {
            all.append(canvas.rowText(row)).append('\n');
        }
        return all.toString();
    }

    private static int rowContaining(TextCanvas canvas, String needle) {
        for (int row = 0; row < canvas.height(); row++) {
            if (canvas.rowText(row).contains(needle)) {
                return row;
            }
        }
        throw new AssertionError("no row contains " + needle + "\n" + text(canvas));
    }
}
