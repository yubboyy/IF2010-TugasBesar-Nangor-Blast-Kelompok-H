package com.nangorblast.view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.nangorblast.input.Command;
import com.nangorblast.input.KeyBindings;
import com.nangorblast.input.KeyInput;

/** C-03: the keys on screen are the keys that really work. */
class UiTextTest {

    @Test
    void keysFor_everyCommandNamesALetterThatDoesThatCommand() {
        for (Command command : Command.values()) {
            String key = UiText.keysFor(command);

            assertEquals(1, key.length(), command + " shows '" + key + "'");
            assertEquals(Optional.of(command), KeyBindings.toCommand(KeyInput.of(key.charAt(0))));
        }
    }

    @Test
    void keysFor_severalCommandsKeepTheOrderTheyWereAskedIn() {
        assertEquals("W A S D", UiText.keysFor(Command.MOVE_UP, Command.MOVE_LEFT, Command.MOVE_DOWN, Command.MOVE_RIGHT));
    }

    @Test
    void numbersUseAsciiDigitsWhateverTheSystemLanguage() {
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("ar-SA")); // its digits are not in the game's font

            assertEquals("02:05", UiText.clock(125));
            assertEquals("001200", UiText.score(1200));
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    void theKeyLineNamesTheKeyOfEveryCommand() {
        List<String> words = List.of(UiText.KEYS.split(" +"));

        for (Command command : Command.values()) {
            assertTrue(words.contains(UiText.keysFor(command)), command + " is missing from: " + UiText.KEYS);
        }
    }
}
