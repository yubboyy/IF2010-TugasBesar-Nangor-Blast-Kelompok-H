package com.nangorblast.view.gui;

import com.badlogic.gdx.Input.Keys;
import com.nangorblast.engine.CheatStatus;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.input.KeyInput;
import com.nangorblast.view.TestSnapshots;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** How the window shows the cheat box of X-05 and lets its keys through. */
class CheatHudTest {

    private final RecordingCanvas canvas = new RecordingCanvas();

    @Test
    void ordinaryGame_showsNoCheatAtAll() {
        paint(CheatStatus.NONE);

        assertFalse(canvas.shows(HudPainter.CHEAT_BADGE));
        assertFalse(canvas.shows(HudPainter.CHEAT_TITLE));
    }

    @Test
    void openBox_showsWhatIsTypedAndTheKeysThatEndIt() {
        paint(new CheatStatus(true, "NANG", Optional.empty(), false, false));

        assertTrue(canvas.shows(HudPainter.CHEAT_TITLE));
        assertTrue(canvas.showsPart("NANG"));
        assertTrue(canvas.shows(HudPainter.CHEAT_KEYS));
        assertTrue(canvas.scrim > 0, "the frozen board is darkened behind the box");
    }

    @Test
    void acceptedCode_showsAGreenMessageAndTheBadge() {
        paint(new CheatStatus(false, "", Optional.of("+60 seconds!"), true, true));

        RecordingCanvas.Text message = canvas.text("+60 seconds!");
        assertEquals(GuiPalette.FOREST, message.rgba());
        assertTrue(canvas.shows(HudPainter.CHEAT_BADGE));
    }

    @Test
    void unknownCode_showsARedMessage_withoutTheBadge() {
        paint(new CheatStatus(false, "", Optional.of("Unknown code: HELLO"), false, false));

        assertEquals(GuiPalette.CORAL, canvas.text("Unknown code: HELLO").rgba());
        assertFalse(canvas.shows(HudPainter.CHEAT_BADGE));
    }

    @Test
    void whileTyping_mIsALetter_andBackspaceIsSent() {
        AtomicInteger soundToggles = new AtomicInteger();
        GdxInputSource window = new GdxInputSource(soundToggles::incrementAndGet, () -> { });
        window.update(0, game(new CheatStatus(true, "", Optional.empty(), false, false)));

        window.keyDown(Keys.M);
        window.keyTyped('m');
        window.keyUp(Keys.M);
        window.keyDown(Keys.BACKSPACE);
        window.keyTyped('\b');

        assertEquals(0, soundToggles.get());
        assertEquals(List.of(KeyInput.of('m'), KeyInput.of(KeyInput.Type.BACKSPACE)), drain(window));
    }

    @Test
    void outsideTheBox_mStillTogglesTheSound() {
        AtomicInteger soundToggles = new AtomicInteger();
        GdxInputSource window = new GdxInputSource(soundToggles::incrementAndGet, () -> { });
        window.update(0, game(CheatStatus.NONE));

        window.keyDown(Keys.M);
        window.keyTyped('m');

        assertEquals(1, soundToggles.get());
        assertEquals(List.of(), drain(window));
    }

    @Test
    void heldWalkingKey_doesNotRepeatIntoTheBox() {
        HeldMoveRepeater repeater = new HeldMoveRepeater();
        repeater.press(Keys.W, KeyInput.of('w'));

        assertEquals(Optional.empty(),
                repeater.update(5, game(new CheatStatus(true, "", Optional.empty(), false, false))));
        assertTrue(repeater.update(5, game(CheatStatus.NONE)).isPresent(), "in the game it walks on");
    }

    private void paint(CheatStatus cheat) {
        HudPainter.paint(canvas, snapshot(cheat), AvatarLook.values()[0], 0, true);
    }

    private static GuiScreen.Game game(CheatStatus cheat) {
        return new GuiScreen.Game(snapshot(cheat), "White Glacier");
    }

    private static GameSnapshot snapshot(CheatStatus cheat) {
        GameSnapshot plain = TestSnapshots.whiteGlacierAtStart();
        return new GameSnapshot(plain.terrain(), plain.sprites(), plain.explosionTiles(), plain.warningTiles(),
                plain.hud(), plain.state(), cheat);
    }

    private static List<KeyInput> drain(GdxInputSource window) {
        List<KeyInput> keys = new ArrayList<>();
        for (Optional<KeyInput> key = window.poll(); key.isPresent(); key = window.poll()) {
            keys.add(key.get());
        }
        return keys;
    }
}
