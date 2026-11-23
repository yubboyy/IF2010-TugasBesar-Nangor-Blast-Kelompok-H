package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.badlogic.gdx.Input.Keys;
import com.nangorblast.input.KeyInput;
import com.nangorblast.view.TestSnapshots;

/** G-01: LibGDX key events become library-free keys, so the menus and the engine never see LibGDX. No window is needed. */
class GdxInputSourceTest {

    private final AtomicInteger soundToggles = new AtomicInteger();
    private final AtomicInteger fullscreenToggles = new AtomicInteger();
    private final GdxInputSource input = new GdxInputSource(soundToggles::incrementAndGet,
            fullscreenToggles::incrementAndGet);

    @Test
    void specialKeysBecomeTheirKeyTypes() {
        input.keyDown(Keys.UP);
        input.keyDown(Keys.DOWN);
        input.keyDown(Keys.LEFT);
        input.keyDown(Keys.RIGHT);
        input.keyDown(Keys.ENTER);
        input.keyDown(Keys.NUMPAD_ENTER);
        input.keyDown(Keys.ESCAPE);

        assertEquals(List.of(KeyInput.Type.ARROW_UP, KeyInput.Type.ARROW_DOWN, KeyInput.Type.ARROW_LEFT,
                KeyInput.Type.ARROW_RIGHT, KeyInput.Type.ENTER, KeyInput.Type.ENTER, KeyInput.Type.ESCAPE),
                drain().stream().map(KeyInput::type).toList());
    }

    @Test
    void leftAndRightOnTheMainMenuChangeTheOutfitAndNeverReachTheMenu() {
        List<Integer> steps = new ArrayList<>();
        GdxInputSource window = new GdxInputSource(() -> { }, () -> { }, steps::add);
        window.update(0, new GuiScreen.Menu(List.of("Start Game", "Exit"), Optional.empty()));
        window.keyDown(Keys.RIGHT);
        window.keyDown(Keys.LEFT);

        assertEquals(List.of(1, -1), steps);
        assertEquals(Optional.empty(), window.poll());

        window.update(0, new GuiScreen.Game(TestSnapshots.whiteGlacierAtStart(), "White Glacier"));
        window.keyDown(Keys.LEFT);
        assertEquals(List.of(1, -1), steps, "in the game the arrows walk");
        assertEquals(Optional.of(KeyInput.of(KeyInput.Type.ARROW_LEFT)), window.poll());
    }

    @Test
    void upDownAndEnterPickAMenuButtonByItsNumber() {
        GdxInputSource window = new GdxInputSource(() -> { }, () -> { });
        window.update(0, new GuiScreen.Menu(List.of("Start Game", "How to Play", "Map Maker", "Exit"), Optional.empty()));
        window.keyDown(Keys.DOWN);
        window.keyDown(Keys.DOWN);
        window.keyDown(Keys.ENTER);

        assertEquals(Optional.of(KeyInput.of('3')), window.poll(), "the menu still only takes numbers (F09.1.2)");
        assertEquals(Optional.empty(), window.poll(), "the arrows themselves never reach the menu");

        window.keyDown(Keys.UP);
        window.keyDown(Keys.UP);
        window.keyDown(Keys.UP);
        assertEquals(3, window.focus().lit(), "up from the first button goes round to the last");
    }

    @Test
    void enterStillOpensTheMapMakersMenuWhileEditing() {
        GdxInputSource window = new GdxInputSource(() -> { }, () -> { });
        window.update(0, new GuiScreen.Maker(new com.nangorblast.map.maker.MapMakerFrame(List.of("#P#"),
                new com.nangorblast.core.Position(1, 0), "New map", false, List.of(), "", false, "", List.of())));
        window.keyDown(Keys.ENTER);

        assertEquals(Optional.of(KeyInput.of(KeyInput.Type.ENTER)), window.poll());
    }

    @Test
    void typedCharactersKeepTheirCaseBecauseTheLegendNeedsIt() {
        press(Keys.D, 'D');
        press(Keys.S, 's');
        press(Keys.NUM_3, '#');
        press(Keys.SPACE, ' ');

        assertEquals(List.of(KeyInput.of('D'), KeyInput.of('s'), KeyInput.of('#'), KeyInput.of(' ')), drain());
    }

    @Test
    void controlCharactersAreDropped() {
        press(Keys.ENTER, '\n');
        press(Keys.BACKSPACE, '\b');
        press(Keys.TAB, '\t');

        assertEquals(List.of(KeyInput.of(KeyInput.Type.ENTER)), drain());
    }

    @Test
    void aCharacterTheFontLacksArrivesAsAQuestionMarkSoTheMenuCanRefuseIt() {
        press(Keys.NUM_2, '\u00e9');                  // an unshifted 2 on a French keyboard

        assertEquals(List.of(KeyInput.of('?')), drain(), "F09.1.2.6: an invalid choice gets an answer");
    }

    @Test
    void aHeldKeyThatTypesNothingDoesNotAdoptAWalkingKeysRepeat() {
        GuiScreen game = new GuiScreen.Game(TestSnapshots.whiteGlacierAtStart(), "White Glacier");
        input.keyDown(Keys.D);
        input.keyTyped('d');
        input.keyDown(Keys.CAPS_LOCK);                // held down, and it types nothing
        input.keyTyped('d');                          // the operating system's repeat
        input.keyUp(Keys.D);
        drain();

        for (int frame = 0; frame < 60; frame++) {
            input.update(1f / 60, game);
        }
        assertEquals(List.of(), drain(), "D was released, so Deeper stops");
    }

    @Test
    void losingFocusForgetsTheKeysThatWereDown() {
        GuiScreen game = new GuiScreen.Game(TestSnapshots.whiteGlacierAtStart(), "White Glacier");
        input.keyDown(Keys.D);
        input.keyTyped('d');
        drain();

        input.releaseAll();                           // the key-up never arrives

        for (int frame = 0; frame < 60; frame++) {
            input.update(1f / 60, game);
        }
        assertEquals(List.of(), drain());
        input.keyDown(Keys.D);
        input.keyTyped('d');
        assertEquals(List.of(KeyInput.of('d')), drain(), "the next press is a new one");
    }

    @Test
    void theRepeatsOfTheOperatingSystemAreDropped() {
        input.keyDown(Keys.D);
        for (int i = 0; i < 10; i++) {
            input.keyTyped('d');                      // one press and nine repeats
        }

        assertEquals(List.of(KeyInput.of('d')), drain());
    }

    @Test
    void aTapShorterThanOneFrameIsNotLostWhenItsCharacterArrivesAfterTheRelease() {
        GuiScreen game = new GuiScreen.Game(TestSnapshots.whiteGlacierAtStart(), "White Glacier");
        input.keyDown(Keys.D);
        input.keyUp(Keys.D);                          // both in one poll of the window system
        input.keyTyped('d');

        assertEquals(List.of(KeyInput.of('d')), drain());
        for (int frame = 0; frame < 60; frame++) {
            input.update(1f / 60, game);
        }
        assertEquals(List.of(), drain(), "already released, so Deeper does not keep walking");
    }

    @Test
    void aReleasedKeyThatTypedNothingDoesNotAdoptTheNextKeysCharacter() {
        input.keyDown(Keys.F1);
        input.keyUp(Keys.F1);
        input.keyDown(Keys.D);
        input.keyTyped('d');
        input.keyTyped('d');                          // the operating system's repeat

        assertEquals(List.of(KeyInput.of('d')), drain());
    }

    @Test
    void aRepeatThatArrivesAfterTheReleaseIsNotANewPress() {
        input.keyDown(Keys.D);
        input.keyTyped('d');
        input.keyUp(Keys.D);
        input.keyTyped('d');

        assertEquals(List.of(KeyInput.of('d')), drain());
    }

    @Test
    void shiftWhileAKeyIsHeldDoesNotLetARepeatThrough() {
        input.keyDown(Keys.D);
        input.keyTyped('d');
        input.keyDown(Keys.SHIFT_LEFT);
        input.keyTyped('D');

        assertEquals(List.of(KeyInput.of('d')), drain());
    }

    @Test
    void mTogglesTheSoundAndF11TheFullscreenWithoutReachingTheGame() {
        press(Keys.M, 'm');
        press(Keys.M, 'M');
        input.keyDown(Keys.F11);

        assertEquals(2, soundToggles.get());
        assertEquals(1, fullscreenToggles.get());
        assertEquals(List.of(), drain());
    }

    @Test
    void aHeldMoveKeyIsRepeatedIntoTheQueueDuringTheGame() {
        GuiScreen game = new GuiScreen.Game(TestSnapshots.whiteGlacierAtStart(), "White Glacier");
        input.keyDown(Keys.D);
        input.keyTyped('d');
        drain();

        for (int frame = 0; frame < 30; frame++) {
            input.update(1f / 60, game);
        }
        assertFalse(drain().isEmpty());

        input.keyUp(Keys.D);
        for (int frame = 0; frame < 30; frame++) {
            input.update(1f / 60, game);
        }
        assertEquals(List.of(), drain(), "released");
    }

    @Test
    void closedIsAnsweredForEverEvenWithKeysStillWaiting() {
        press(Keys.B, 'b');

        input.close();

        for (int i = 0; i < 3; i++) {
            assertEquals(Optional.of(KeyInput.of(KeyInput.Type.CLOSED)), input.poll());
        }
    }

    private void press(int keycode, char typed) {
        input.keyDown(keycode);
        input.keyTyped(typed);
        input.keyUp(keycode);
    }

    private List<KeyInput> drain() {
        List<KeyInput> keys = new ArrayList<>();
        for (Optional<KeyInput> key = input.poll(); key.isPresent(); key = input.poll()) {
            keys.add(key.get());
        }
        return keys;
    }
}
