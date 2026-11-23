package com.nangorblast.app;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppTest {

    @Test
    void noArgumentKeepsTheTerminalBecauseTheCliIsTheRequiredInterface() {
        assertEquals(Optional.of(App.Mode.TERMINAL), App.modeOf());
    }

    @Test
    void guiOpensTheWindow() {
        assertEquals(Optional.of(App.Mode.WINDOW), App.modeOf("--gui"));
    }

    @Test
    void anythingElseIsRefusedInsteadOfGuessed() {
        assertEquals(Optional.empty(), App.modeOf("--GUI"));
        assertEquals(Optional.empty(), App.modeOf("gui"));
        assertEquals(Optional.empty(), App.modeOf("--gui", "--gui"));
        assertEquals(Optional.empty(), App.modeOf(""));
    }
}
