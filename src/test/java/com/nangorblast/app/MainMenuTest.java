package com.nangorblast.app;

import com.nangorblast.core.InvalidInputException;
import com.nangorblast.input.KeyInput;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MainMenuTest {

    @Test
    void numberKeysPickTheOptions() throws InvalidInputException {
        assertEquals(List.of("Start Game", "2 Players (Co-op)", "How to Play", "Map Maker", "Exit"),
                MainMenu.labels());
        assertEquals(MainMenu.START_GAME, MainMenu.choose(KeyInput.of('1')));
        assertEquals(MainMenu.TWO_PLAYERS, MainMenu.choose(KeyInput.of('2')));
        assertEquals(MainMenu.HOW_TO_PLAY, MainMenu.choose(KeyInput.of('3')));
        assertEquals(MainMenu.MAP_MAKER, MainMenu.choose(KeyInput.of('4')));
        assertEquals(MainMenu.EXIT, MainMenu.choose(KeyInput.of('5')));
    }

    @Test
    void anythingElseIsAnInvalidChoice() {
        assertThrows(InvalidInputException.class, () -> MainMenu.choose(KeyInput.of('6')));
        assertThrows(InvalidInputException.class, () -> MainMenu.choose(KeyInput.of('0')));
        assertThrows(InvalidInputException.class, () -> MainMenu.choose(KeyInput.of('x')));
        assertThrows(InvalidInputException.class, () -> MainMenu.choose(KeyInput.of(KeyInput.Type.ENTER)));
    }

    @Test
    void theErrorMessageNamesTheValidKeys() {
        InvalidInputException invalid = assertThrows(InvalidInputException.class,
                () -> MainMenu.choose(KeyInput.of('9')));

        assertTrue(invalid.getMessage().contains("1-5"), invalid.getMessage());
    }
}
