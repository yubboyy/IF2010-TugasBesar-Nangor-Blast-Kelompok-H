package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.InvalidMapException;
import com.nangorblast.core.Position;
import com.nangorblast.map.TestMaps;
import com.nangorblast.map.maker.DraftValidator;
import com.nangorblast.map.maker.MapDraft;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.UiText;
import com.nangorblast.view.gui.GuiCanvas.Look;

/** G-06, B03: the Map Maker's card says where the cursor is, what is wrong with the map, and shows its menu. */
class MakerPainterTest {

    private final RecordingCanvas canvas = new RecordingCanvas();

    @Test
    void aBlankMapListsItsProblems() {
        MapDraft blank = MapDraft.blank();
        List<String> problems = new DraftValidator().check(blank, "New map").problems();
        paint(frame(blank, "", false, List.of()));

        assertTrue(canvas.shows(UiText.problemCount(problems.size())));
        assertTrue(canvas.showsPart("player spawn"), "F00.3: the first problem is shown");
        assertTrue(canvas.shows("row 2, col 5"), "the cursor counts from 1, like the specification's tables");
    }

    @Test
    void thePlayableWhiteGlacierSaysItIsReady() throws InvalidMapException {
        paint(frame(MapDraft.of(TestMaps.whiteGlacier()), "", false, List.of()));

        assertTrue(canvas.shows(UiText.MAKER_READY));
        assertTrue(canvas.showsPart("Map Maker: Test map *"), "the name and the unsaved mark");
    }

    @Test
    void aRefusedKeyIsAnsweredInRed() {
        paint(frame(MapDraft.blank(), "'q' is not a legend symbol.", true, List.of()));

        assertTrue(canvas.shows("'q' is not a legend symbol."));
        assertTrue(canvas.blocks.stream().anyMatch(block -> block.colour() == GuiPalette.CORAL));
    }

    @Test
    void theMenuIsDrawnAsButtonsWithTheLitOne() throws InvalidMapException {
        List<String> menu = List.of("Play this map", "Save to a slot", "Back to main menu");
        MakerPainter.paint(canvas, frame(MapDraft.of(TestMaps.whiteGlacier()), "", false, menu), 1, 0, 1);

        menu.forEach(option -> assertTrue(canvas.shows(option), option));
        assertEquals(1, canvas.blocksLooking(Look.LIT).size());
        assertTrue(canvas.shows(UiText.MAKER_ESCAPE_HINT));
        assertTrue(canvas.scrim > 0);
    }

    private void paint(MapMakerFrame frame) {
        MakerPainter.paint(canvas, frame, -1, 0, 1);
    }

    private static MapMakerFrame frame(MapDraft draft, String message, boolean failed, List<String> menu) {
        List<String> problems = new DraftValidator().check(draft, "Test map").problems();
        return new MapMakerFrame(draft.rows(), new Position(4, 1), "Test map", true, problems, message, failed,
                menu.isEmpty() ? "" : "MAP MAKER", menu);
    }
}
