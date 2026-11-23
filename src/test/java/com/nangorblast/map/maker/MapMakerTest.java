package com.nangorblast.map.maker;

import static com.nangorblast.map.TestMaps.at;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.nangorblast.input.KeyInput;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.TestMaps;

/** X-03: the Map Maker's keys, menus, validation gate and save slots (B03). */
class MapMakerTest {

    private static final KeyInput ENTER = KeyInput.of(KeyInput.Type.ENTER);
    private static final KeyInput ESCAPE = KeyInput.of(KeyInput.Type.ESCAPE);
    private static final KeyInput CLOSED = KeyInput.of(KeyInput.Type.CLOSED);

    @TempDir
    Path folder;

    private final List<MapSetup> played = new ArrayList<>();
    private final List<MapMakerFrame> shown = new ArrayList<>();
    private final Deque<KeyInput> queued = new ArrayDeque<>();
    private boolean playtestClosesTheWindow;
    private CustomMapStore store;
    private MapMaker maker;

    @Test
    void refusedActionsAreMarkedAsFailedAndTheNextKeyClearsThat() throws InterruptedException {
        maker.handle(ENTER);
        maker.handle(KeyInput.of('1'));               // play a map that has problems
        assertTrue(maker.frame().failed(), maker.frame().message());

        maker.handle(KeyInput.of(KeyInput.Type.ARROW_RIGHT));
        assertFalse(maker.frame().failed());

        maker.handle(ENTER);
        maker.handle(KeyInput.of('3'));
        maker.handle(KeyInput.of('2'));               // an empty slot
        assertTrue(maker.frame().failed(), maker.frame().message());

        maker.handle(KeyInput.of('~'));               // no such symbol
        assertTrue(maker.frame().failed());

        maker.handle(ENTER);
        maker.handle(KeyInput.of('2'));
        maker.handle(KeyInput.of('1'));               // saved
        assertFalse(maker.frame().failed(), maker.frame().message());
    }

    @BeforeEach
    void setUp() throws IOException {
        Path official = folder.resolve("white_glacier.txt");
        Files.write(official, TestMaps.WHITE_GLACIER);
        store = new CustomMapStore(folder.resolve("custom"));
        maker = newMaker(official);
    }

    private MapMaker newMaker(Path official) {
        return new MapMaker(shown::add, () -> Optional.of(queued.isEmpty() ? CLOSED : queued.poll()), store, official,
                setup -> {
                    played.add(setup);
                    return playtestClosesTheWindow;
                });
    }

    @Test
    void startsWithABlankMapAndTheCursorInsideTheBorder() {
        MapMakerFrame frame = maker.frame();

        assertEquals(MapDraft.blank().rows(), frame.rows());
        assertEquals(at(1, 1), frame.cursor());
        assertEquals("New map", frame.mapName());
        assertFalse(frame.unsaved());
        assertFalse(frame.isMenuOpen());
        assertFalse(frame.isPlayable());
    }

    @Test
    void arrowKeysMoveTheCursorAndStopAtTheEdge() throws InterruptedException {
        press(KeyInput.Type.ARROW_RIGHT, 2);
        press(KeyInput.Type.ARROW_DOWN, 3);
        assertEquals(at(3, 4), maker.frame().cursor());

        press(KeyInput.Type.ARROW_LEFT, 20);
        press(KeyInput.Type.ARROW_UP, 20);
        assertEquals(at(0, 0), maker.frame().cursor());

        press(KeyInput.Type.ARROW_RIGHT, 20);
        press(KeyInput.Type.ARROW_DOWN, 20);
        assertEquals(at(13, 9), maker.frame().cursor());
    }

    @Test
    void typingALegendSymbolPlacesItUnderTheCursor() throws InterruptedException {
        type('P');

        assertEquals("#P...........#", maker.frame().rows().get(1));
        assertTrue(maker.frame().unsaved());
    }

    @Test
    void symbolsAreCaseSensitiveLikeTheLegend() throws InterruptedException {
        type('D');
        assertEquals("#D...........#", maker.frame().rows().get(1));

        type('d');
        assertEquals("#D...........#", maker.frame().rows().get(1));
        assertEquals("'d' is not a legend symbol.", maker.frame().message());

        type('s');
        assertEquals("#s...........#", maker.frame().rows().get(1));
    }

    @Test
    void spacePlacesFloor() throws InterruptedException {
        type('I');
        type(' ');

        assertEquals("#............#", maker.frame().rows().get(1));
    }

    @Test
    void unknownCharacterShowsAMessageAndChangesNothing() throws InterruptedException {
        type('q');

        assertEquals("'q' is not a legend symbol.", maker.frame().message());
        assertEquals(MapDraft.blank().rows(), maker.frame().rows());
        assertFalse(maker.frame().unsaved());
    }

    @Test
    void enterOpensTheMenuAndEscapeClosesIt() throws InterruptedException {
        maker.handle(ENTER);

        assertTrue(maker.frame().isMenuOpen());
        assertEquals("MAP MAKER", maker.frame().menuTitle());
        assertEquals(List.of("Play this map", "Save to a slot", "Load from a slot", "Start from White Glacier",
                "New blank map", "Back to main menu"), maker.frame().menuOptions());

        maker.handle(ESCAPE);

        assertFalse(maker.frame().isMenuOpen());
        assertEquals("", maker.frame().menuTitle());
    }

    @Test
    void typingWhileTheMenuIsOpenDoesNotEditTheMap() throws InterruptedException {
        maker.handle(ENTER);
        type('P');

        assertEquals(MapDraft.blank().rows(), maker.frame().rows());
        assertTrue(maker.frame().isMenuOpen());
        assertEquals("Press 1 to 6 to choose, or Esc to keep editing.", maker.frame().message());
    }

    @Test
    void startFromWhiteGlacierLoadsTheOfficialLayout() throws InterruptedException {
        chooseFromMenu('4');

        assertEquals(TestMaps.WHITE_GLACIER, maker.frame().rows());
        assertEquals("White Glacier (copy)", maker.frame().mapName());
        assertEquals(List.of(), maker.frame().problems());
        assertTrue(maker.frame().isPlayable());
        assertFalse(maker.frame().unsaved());
    }

    @Test
    void problemsAreRecomputedAfterEveryEdit() throws InterruptedException {
        chooseFromMenu('4');
        press(KeyInput.Type.ARROW_RIGHT, 11); // the exit of White Glacier is at (12, 1)
        assertEquals(at(12, 1), maker.frame().cursor());

        type('.');
        assertTrue(maker.frame().problems().contains("Map has 0 exits 'X', expected exactly 1 (F00.3.2)"),
                maker.frame().problems().toString());

        type('X');
        assertEquals(List.of(), maker.frame().problems());
    }

    @Test
    void playIsRefusedWhileProblemsRemain() throws InterruptedException {
        int problems = maker.frame().problems().size();

        chooseFromMenu('1');

        assertEquals(List.of(), played);
        assertEquals("Fix the " + problems + " problems before playing.", maker.frame().message());
        assertFalse(maker.frame().isMenuOpen());
        assertEquals(Optional.empty(), maker.result());
    }

    @Test
    void playRunsThePlaytestWithTheValidatedSetup() throws InterruptedException {
        chooseFromMenu('4');

        chooseFromMenu('1');

        assertEquals(1, played.size());
        assertEquals(at(9, 7), played.get(0).gameMap().bossSpawn());
        assertEquals(5, played.get(0).config().enemies().size());
        assertEquals(Optional.empty(), maker.result());
        assertFalse(maker.frame().isMenuOpen());
    }

    @Test
    void playtestClosingTheWindowEndsTheEditor() throws InterruptedException {
        playtestClosesTheWindow = true;
        chooseFromMenu('4');

        chooseFromMenu('1');

        assertEquals(Optional.of(MapMaker.Exit.CLOSED), maker.result());
    }

    @Test
    void saveThenLoadRestoresTheMap() throws InterruptedException {
        chooseFromMenu('4');
        type('I');
        List<String> edited = maker.frame().rows();

        chooseFromMenu('2');
        type('3');

        assertEquals("Saved to slot 3.", maker.frame().message());
        assertEquals("Slot 3", maker.frame().mapName());
        assertFalse(maker.frame().unsaved());
        assertFalse(maker.frame().isMenuOpen());

        chooseFromMenu('5');
        assertEquals(MapDraft.blank().rows(), maker.frame().rows());

        chooseFromMenu('3');
        type('3');

        assertEquals(edited, maker.frame().rows());
        assertEquals("Loaded slot 3.", maker.frame().message());
        assertEquals("Slot 3", maker.frame().mapName());
    }

    @Test
    void slotMenuShowsWhichSlotsAreUsed() throws InterruptedException {
        chooseFromMenu('2');
        type('3');

        chooseFromMenu('3');

        assertEquals("LOAD FROM SLOT", maker.frame().menuTitle());
        assertEquals(List.of("Slot 1 (empty)", "Slot 2 (empty)", "Slot 3 (saved)", "Slot 4 (empty)", "Slot 5 (empty)"),
                maker.frame().menuOptions());
    }

    @Test
    void loadingAnEmptySlotShowsAMessageAndKeepsTheDraft() throws InterruptedException {
        type('P');

        chooseFromMenu('3');
        type('2');

        assertEquals("Slot 2 is empty.", maker.frame().message());
        assertEquals("#P...........#", maker.frame().rows().get(1));
        assertTrue(maker.frame().unsaved());
    }

    @Test
    void anInvalidSlotKeyShowsAMessageAndKeepsTheSlotMenuOpen() throws InterruptedException {
        chooseFromMenu('2');
        type('6');

        assertEquals("Press 1 to 5 to pick a slot, or Esc to go back.", maker.frame().message());
        assertEquals("SAVE TO SLOT", maker.frame().menuTitle());

        maker.handle(ESCAPE);
        assertEquals("MAP MAKER", maker.frame().menuTitle());
    }

    @Test
    void savingOverAUsedSlotIsConfirmed() throws InterruptedException, IOException {
        chooseFromMenu('2');
        type('1');
        List<String> firstSave = Files.readAllLines(store.fileOf(1));
        type('I');

        chooseFromMenu('2');
        type('1');

        assertEquals("Replace the map in slot 1?", maker.frame().menuTitle());
        assertEquals(List.of("Yes, replace it", "No, keep editing"), maker.frame().menuOptions());

        type('2');
        assertEquals(firstSave, Files.readAllLines(store.fileOf(1)));
        assertTrue(maker.frame().unsaved());

        chooseFromMenu('2');
        type('1');
        type('1');
        assertEquals("#I...........#", Files.readAllLines(store.fileOf(1)).get(2));
        assertFalse(maker.frame().unsaved());
    }

    @Test
    void discardIsConfirmedWhenThereAreUnsavedChanges() throws InterruptedException {
        type('P');

        chooseFromMenu('5');

        assertEquals("Discard unsaved changes?", maker.frame().menuTitle());
        assertEquals(List.of("Yes, discard them", "No, keep editing"), maker.frame().menuOptions());

        type('2');
        assertEquals("#P...........#", maker.frame().rows().get(1));
        assertFalse(maker.frame().isMenuOpen());

        chooseFromMenu('5');
        type('1');
        assertEquals(MapDraft.blank().rows(), maker.frame().rows());
        assertFalse(maker.frame().unsaved());
    }

    @Test
    void noConfirmationWhenNothingChanged() throws InterruptedException {
        chooseFromMenu('6');

        assertEquals(Optional.of(MapMaker.Exit.BACK_TO_MENU), maker.result());
    }

    @Test
    void leavingWithUnsavedChangesAsksFirst() throws InterruptedException {
        type('P');

        chooseFromMenu('6');
        assertEquals(Optional.empty(), maker.result());
        assertEquals("Discard unsaved changes?", maker.frame().menuTitle());

        type('1');
        assertEquals(Optional.of(MapMaker.Exit.BACK_TO_MENU), maker.result());
    }

    @Test
    void closedInputEndsTheEditorInAnyMode() throws InterruptedException {
        maker.handle(ENTER);

        maker.handle(CLOSED);

        assertEquals(Optional.of(MapMaker.Exit.CLOSED), maker.result());
    }

    @Test
    void aMissingOfficialMapShowsTheLoaderMessage() throws InterruptedException {
        maker = newMaker(folder.resolve("nowhere.txt"));

        chooseFromMenu('4');

        assertTrue(maker.frame().message().startsWith("Map file not found"), maker.frame().message());
        assertEquals(MapDraft.blank().rows(), maker.frame().rows());
    }

    @Test
    void runShowsAFrameBeforeEveryKeyAndReturnsTheResult() throws InterruptedException {
        queued.add(ENTER);
        queued.add(KeyInput.of('6'));

        assertEquals(MapMaker.Exit.BACK_TO_MENU, maker.run());

        assertEquals(2, shown.size());
        assertFalse(shown.get(0).isMenuOpen());
        assertTrue(shown.get(1).isMenuOpen());
    }

    @Test
    void comingBackToTheMapMakerKeepsASavedMapAndStartsInEditMode() throws InterruptedException {
        queued.addAll(List.of(KeyInput.of('I'), ENTER, KeyInput.of('2'), KeyInput.of('1'), ENTER, KeyInput.of('6')));
        assertEquals(MapMaker.Exit.BACK_TO_MENU, maker.run());
        shown.clear();

        assertEquals(MapMaker.Exit.CLOSED, maker.run());

        assertEquals("#I...........#", shown.get(0).rows().get(1));
        assertEquals("Slot 1", shown.get(0).mapName());
        assertFalse(shown.get(0).isMenuOpen());
    }

    @Test
    void leavingAndDiscardingStartsFromABlankMapNextTime() throws InterruptedException {
        queued.addAll(List.of(KeyInput.of('I'), ENTER, KeyInput.of('6'), KeyInput.of('1')));
        assertEquals(MapMaker.Exit.BACK_TO_MENU, maker.run());
        shown.clear();

        assertEquals(MapMaker.Exit.CLOSED, maker.run());

        assertEquals(MapDraft.blank().rows(), shown.get(0).rows());
        assertFalse(shown.get(0).unsaved());
    }

    @Test
    void playRefusalUsesTheSingularForOneProblem() throws InterruptedException {
        chooseFromMenu('4');
        press(KeyInput.Type.ARROW_RIGHT, 11);
        type('.');
        assertEquals(1, maker.frame().problems().size());

        chooseFromMenu('1');

        assertEquals("Fix the 1 problem before playing.", maker.frame().message());
    }

    private void type(char character) throws InterruptedException {
        maker.handle(KeyInput.of(character));
    }

    private void press(KeyInput.Type type, int times) throws InterruptedException {
        for (int i = 0; i < times; i++) {
            maker.handle(KeyInput.of(type));
        }
    }

    private void chooseFromMenu(char option) throws InterruptedException {
        maker.handle(ENTER);
        type(option);
    }
}
