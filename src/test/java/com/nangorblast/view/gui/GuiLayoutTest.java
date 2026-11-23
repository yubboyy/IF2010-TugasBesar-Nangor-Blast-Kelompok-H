package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** G-04: the window opens at a readable size, because LibGDX sizes it in physical pixels on Windows. */
class GuiLayoutTest {

    @Test
    void theWindowGrowsInHalfStepsOnAScreenWithRoomForIt() {
        assertEquals(new GuiLayout.Size(1024, 576), GuiLayout.windowSize(1366, 768));
        assertEquals(new GuiLayout.Size(1536, 864), GuiLayout.windowSize(1920, 1080));
        assertEquals(new GuiLayout.Size(2048, 1152), GuiLayout.windowSize(2880, 1800));
    }

    @Test
    void theWindowShrinksToFitASmallScreen() {
        GuiLayout.Size size = GuiLayout.windowSize(800, 600);

        assertEquals(new GuiLayout.Size(640, 360), size);
        assertTrue(size.width() < 800 && size.height() < 600);
    }
}
