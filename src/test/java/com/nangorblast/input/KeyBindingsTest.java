package com.nangorblast.input;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
