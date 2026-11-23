package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameState;
import com.nangorblast.input.KeyInput;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.cli.TestSnapshots;

/** G-04: a held move key keeps Deeper walking, only while the game (or the editor's cursor) wants it. */
class HeldMoveRepeaterTest {

    private static final float FRAME = 1f / 60;
    private static final KeyInput D = KeyInput.of('d');
    private static final KeyInput W = KeyInput.of('w');
    private static final KeyInput RIGHT = KeyInput.of(KeyInput.Type.ARROW_RIGHT);
    private static final GuiScreen GAME = new GuiScreen.Game(TestSnapshots.whiteGlacierAtStart(), "White Glacier");

    private final HeldMoveRepeater repeater = new HeldMoveRepeater();

    @Test
    void aTapDoesNotRepeat() {
        repeater.press(1, D);
        List<KeyInput> whileDown = hold(0.12f, GAME);
        repeater.release(1);

        assertEquals(List.of(), whileDown, "a quick tap is one tile");
        assertEquals(List.of(), hold(1, GAME));
    }

    @Test
    void holdingRepeatsOftenEnoughForEveryPlayerSpeed() {
        repeater.press(1, D);

        List<KeyInput> sent = hold(1.2f, GAME);

        assertTrue(sent.size() >= 25 && sent.size() <= 35, "about 30 a second after a short delay: " + sent.size());
        assertTrue(sent.stream().allMatch(D::equals));
    }

    @Test
    void theNewestKeyWinsAndReleasingItResumesTheOlderOne() {
        repeater.press(1, D);
        repeater.press(2, W);
        assertTrue(hold(0.5f, GAME).stream().allMatch(W::equals));

        repeater.release(2);

        List<KeyInput> after = hold(0.5f, GAME);
        assertTrue(!after.isEmpty() && after.stream().allMatch(D::equals), after.toString());
    }

    @Test
    void aTurnTapIsNotOverwrittenByTheKeyThatIsStillHeld() {
        repeater.press(1, D);
        hold(0.5f, GAME);
        repeater.press(2, W);
        hold(0.06f, GAME);

        repeater.release(2);

        assertEquals(List.of(), hold(0.17f, GAME), "the engine may need a step and a tick to take the turn");
        List<KeyInput> after = hold(0.3f, GAME);
        assertTrue(!after.isEmpty() && after.stream().allMatch(D::equals), after.toString());
    }

    @Test
    void enterAndEscEndTheRepeatSoAnArrowDoesNotLeakIntoTheMenu() {
        for (KeyInput.Type opensMenu : List.of(KeyInput.Type.ENTER, KeyInput.Type.ESCAPE)) {
            repeater.press(1, RIGHT);
            hold(0.5f, editor(List.of()));

            repeater.press(2, KeyInput.of(opensMenu));

            assertEquals(List.of(), hold(0.5f, editor(List.of())), opensMenu + " while an arrow is held");
        }
    }

    @Test
    void placingABombDoesNotInterruptWalking() {
        repeater.press(1, D);
        hold(0.5f, GAME);

        repeater.press(2, KeyInput.of('b'));

        List<KeyInput> after = hold(0.1f, GAME);
        assertTrue(!after.isEmpty() && after.stream().allMatch(D::equals), after.toString());
    }

    @Test
    void keysThatDoNotMoveNeverRepeat() {
        repeater.press(1, KeyInput.of('p'));
        repeater.press(2, KeyInput.of('b'));
        repeater.press(3, KeyInput.of(KeyInput.Type.ENTER));

        assertEquals(List.of(), hold(1, GAME));
    }

    @Test
    void nothingRepeatsOnAMenuPauseOrEndScreen() {
        repeater.press(1, D);
        repeater.press(2, RIGHT);

        assertEquals(List.of(), hold(1, new GuiScreen.Menu(List.of("Start Game"), Optional.empty())));
        assertEquals(List.of(), hold(1, new GuiScreen.Pause(List.of("Resume"), Optional.empty())));
        assertEquals(List.of(), hold(1, new GuiScreen.GameOver(GameState.LOSE, 0)));
    }

    @Test
    void theEditorRepeatsOnlyArrowsAndSlowerSoLettersAreNeverTypedTwice() {
        repeater.press(1, RIGHT);
        repeater.press(2, KeyInput.of('s'));          // a legend symbol in the editor, "down" in the game

        List<KeyInput> sent = hold(1.2f, editor(List.of()));

        assertTrue(sent.size() >= 6 && sent.size() <= 14, sent.toString());
        assertTrue(sent.stream().allMatch(RIGHT::equals));
        assertEquals(List.of(), hold(1, editor(List.of("Play this map"))), "not while its menu is open");
    }

    @Test
    void losingFocusForgetsEveryHeldKey() {
        repeater.press(1, D);

        repeater.clear();

        assertEquals(List.of(), hold(1, GAME));
    }

    private List<KeyInput> hold(float seconds, GuiScreen screen) {
        List<KeyInput> sent = new ArrayList<>();
        for (float time = 0; time < seconds; time += FRAME) {
            repeater.update(FRAME, screen).ifPresent(sent::add);
        }
        return sent;
    }

    private static GuiScreen editor(List<String> menu) {
        return new GuiScreen.Maker(new MapMakerFrame(List.of("...", "..."), com.nangorblast.map.TestMaps.at(0, 0),
                "New map", false, List.of(), "", false, menu.isEmpty() ? "" : "MAP MAKER", menu));
    }
}
