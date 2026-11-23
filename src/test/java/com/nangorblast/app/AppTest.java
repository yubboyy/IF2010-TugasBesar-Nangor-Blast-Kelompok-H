package com.nangorblast.app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppTest {

    @Test
    void theGameStartsWithNoArgumentOrTheOldGuiOne() {
        assertTrue(App.acceptsArguments());
        assertTrue(App.acceptsArguments("--gui"));
    }

    @Test
    void anythingElseIsRefusedInsteadOfGuessed() {
        assertFalse(App.acceptsArguments("--cli"), "the terminal view is gone");
        assertFalse(App.acceptsArguments("--GUI"));
        assertFalse(App.acceptsArguments("gui"));
        assertFalse(App.acceptsArguments("--gui", "--gui"));
        assertFalse(App.acceptsArguments(""));
    }
}
