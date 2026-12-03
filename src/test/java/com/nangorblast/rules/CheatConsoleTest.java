package com.nangorblast.rules;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.Position;
import com.nangorblast.core.WorldMutator;
import com.nangorblast.input.KeyInput;
import com.nangorblast.player.Player;
import com.nangorblast.testing.InMemoryWorld;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Typing into the cheat box of X-05. */
class CheatConsoleTest {

    private final InMemoryWorld world = new InMemoryWorld();
    private final Player player = new Player(new Position(1, 1));
    private int secondsAdded;
    private final CheatConsole console = new CheatConsole(new CheatTarget() {
        @Override
        public WorldMutator world() {
            return world;
        }

        @Override
        public Player player() {
            return player;
        }

        @Override
        public void addSeconds(int seconds) {
            secondsAdded += seconds;
        }
    });

    @Test
    void closedBox_letsGameKeysThrough_andSlashOpensIt() {
        assertFalse(console.accept(KeyInput.of('w')));
        assertFalse(console.accept(KeyInput.of(KeyInput.Type.ENTER)));

        assertTrue(console.accept(KeyInput.of(CheatConsole.OPEN_KEY)));
        assertTrue(console.isOpen());
    }

    @Test
    void openBox_takesEveryKey_soNothingMovesOrExplodes() {
        open();

        assertTrue(console.accept(KeyInput.of('b')));
        assertTrue(console.accept(KeyInput.of('p')));
        assertTrue(console.accept(KeyInput.of(KeyInput.Type.ARROW_UP)));
        assertEquals("BP", console.typed());
    }

    @Test
    void enter_usesTheCode_closesTheBox_andSaysWhatHappened() {
        type("/nangor");

        console.accept(KeyInput.of(KeyInput.Type.ENTER));

        assertFalse(console.isOpen());
        assertEquals(60, secondsAdded);
        assertEquals(Optional.of(new CheatConsole.Message("+60 seconds!", true)), console.message());
        assertTrue(console.wasUsed());
    }

    @Test
    void unknownCode_isRefusedWithAMessage_andCountsAsUnused() {
        type("/hello");

        console.accept(KeyInput.of(KeyInput.Type.ENTER));

        assertEquals(Optional.of(new CheatConsole.Message("Unknown code: HELLO", false)), console.message());
        assertFalse(console.wasUsed());
    }

    @Test
    void escape_cancelsWithoutUsingTheCode() {
        type("/fullheart");

        console.accept(KeyInput.of(KeyInput.Type.ESCAPE));

        assertFalse(console.isOpen());
        assertEquals(GameConstants.PLAYER_START_LIVES, player.getLives());
        assertEquals(Optional.empty(), console.message());
    }

    @Test
    void backspace_deletesTheLastLetter() {
        type("/clickk");

        console.accept(KeyInput.of(KeyInput.Type.BACKSPACE));
        console.accept(KeyInput.of(KeyInput.Type.ENTER));

        assertTrue(player.isRemoteUnlocked());
    }

    @Test
    void onlyLettersAndDigitsAreTyped_upToTheLimit() {
        type("/a-b c");
        assertEquals("ABC", console.typed());

        type("defghijklmnopq");
        assertEquals(CheatConsole.MAX_LENGTH, console.typed().length());
    }

    @Test
    void emptyEnter_justClosesTheBox() {
        open();

        console.accept(KeyInput.of(KeyInput.Type.ENTER));

        assertFalse(console.isOpen());
        assertEquals(Optional.empty(), console.message());
    }

    @Test
    void message_fadesAfterAFewSeconds() {
        type("/nangor");
        console.accept(KeyInput.of(KeyInput.Type.ENTER));

        console.tick(CheatConsole.MESSAGE_SECONDS - 0.1);
        assertTrue(console.message().isPresent());
        console.tick(0.2);
        assertEquals(Optional.empty(), console.message());
    }

    @Test
    void reopening_startsWithAnEmptyBox() {
        type("/abc");
        console.accept(KeyInput.of(KeyInput.Type.ESCAPE));

        open();

        assertEquals("", console.typed());
    }

    private void open() {
        console.accept(KeyInput.of(CheatConsole.OPEN_KEY));
    }

    private void type(String text) {
        for (char c : text.toCharArray()) {
            console.accept(KeyInput.of(c));
        }
    }
}
