package com.nangorblast.input;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeyBindingsTest {

    @Test
    void wasdAndArrowsMove() {
        assertEquals(Optional.of(Command.MOVE_UP), KeyBindings.toCommand(KeyInput.of('w')));
        assertEquals(Optional.of(Command.MOVE_LEFT), KeyBindings.toCommand(KeyInput.of('A')));
        assertEquals(Optional.of(Command.MOVE_DOWN), KeyBindings.toCommand(KeyInput.of(KeyInput.Type.ARROW_DOWN)));
        assertEquals(Optional.of(Command.MOVE_RIGHT), KeyBindings.toCommand(KeyInput.of(KeyInput.Type.ARROW_RIGHT)));
    }

    @Test
    void bombKeysAndPauseFollowTheReadme() {
        assertEquals(Optional.of(Command.PLACE_BOMB), KeyBindings.toCommand(KeyInput.of('b')));
        assertEquals(Optional.of(Command.SELECT_NORMAL_BOMB), KeyBindings.toCommand(KeyInput.of('n')));
        assertEquals(Optional.of(Command.SELECT_PUMPED_BOMB), KeyBindings.toCommand(KeyInput.of('e')));
        assertEquals(Optional.of(Command.SELECT_REMOTE_BOMB), KeyBindings.toCommand(KeyInput.of('r')));
        assertEquals(Optional.of(Command.DETONATE), KeyBindings.toCommand(KeyInput.of('q')));
        assertEquals(Optional.of(Command.PAUSE), KeyBindings.toCommand(KeyInput.of('P')));
    }

    @Test
    void otherKeysMeanNothing() {
        assertEquals(Optional.empty(), KeyBindings.toCommand(KeyInput.of('x')));
        assertEquals(Optional.empty(), KeyBindings.toCommand(KeyInput.of(KeyInput.Type.ENTER)));
        assertEquals(Optional.empty(), KeyBindings.toCommand(KeyInput.of(KeyInput.Type.CLOSED)));
    }

    @Test
    void withOnePlayerEveryKeyBelongsToDeeper() {
        assertEquals(Optional.of(PlayerCommand.first(Command.MOVE_UP)),
                KeyBindings.toPlayerCommand(KeyInput.of(KeyInput.Type.ARROW_UP), 1));
        assertEquals(Optional.of(PlayerCommand.first(Command.PLACE_BOMB)), KeyBindings.toPlayerCommand(KeyInput.of('b'), 1));
        assertEquals(Optional.empty(), KeyBindings.toPlayerCommand(KeyInput.of('l'), 1)); // a player 2 key does nothing
    }

    @Test
    void withTwoPlayersEachPlayerHasOwnKeys() { // B04: different keys, so both can play at once
        assertEquals(Optional.of(new PlayerCommand(0, Command.MOVE_UP)), KeyBindings.toPlayerCommand(KeyInput.of('w'), 2));
        assertEquals(Optional.of(new PlayerCommand(0, Command.PLACE_BOMB)), KeyBindings.toPlayerCommand(KeyInput.of('B'), 2));
        assertEquals(Optional.of(new PlayerCommand(0, Command.DETONATE)), KeyBindings.toPlayerCommand(KeyInput.of('q'), 2));
        assertEquals(Optional.of(new PlayerCommand(1, Command.MOVE_LEFT)),
                KeyBindings.toPlayerCommand(KeyInput.of(KeyInput.Type.ARROW_LEFT), 2));
        assertEquals(Optional.of(new PlayerCommand(1, Command.PLACE_BOMB)), KeyBindings.toPlayerCommand(KeyInput.of('l'), 2));
        assertEquals(Optional.of(new PlayerCommand(1, Command.SELECT_NORMAL_BOMB)), KeyBindings.toPlayerCommand(KeyInput.of('j'), 2));
        assertEquals(Optional.of(new PlayerCommand(1, Command.SELECT_PUMPED_BOMB)), KeyBindings.toPlayerCommand(KeyInput.of('K'), 2));
        assertEquals(Optional.of(new PlayerCommand(1, Command.SELECT_REMOTE_BOMB)), KeyBindings.toPlayerCommand(KeyInput.of('i'), 2));
        assertEquals(Optional.of(new PlayerCommand(1, Command.DETONATE)), KeyBindings.toPlayerCommand(KeyInput.of('o'), 2));
        assertEquals(Optional.of(new PlayerCommand(0, Command.PAUSE)), KeyBindings.toPlayerCommand(KeyInput.of('p'), 2));
    }

    @Test
    void secondPlayerKeysAreTheArrowsAndJkilo() {
        assertTrue(KeyBindings.isSecondPlayerKey(KeyInput.of(KeyInput.Type.ARROW_DOWN)));
        assertTrue(KeyBindings.isSecondPlayerKey(KeyInput.of('L')));
        assertFalse(KeyBindings.isSecondPlayerKey(KeyInput.of('d')));
        assertFalse(KeyBindings.isSecondPlayerKey(KeyInput.of(KeyInput.Type.ENTER)));
    }

    @Test
    void onlyTwoPlayersExist() {
        assertThrows(IllegalArgumentException.class, () -> new PlayerCommand(2, Command.MOVE_UP));
    }
}
