package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** G-02: the GUI uses the sixteen VGA colours of doc/DESIGN.md and nothing else. */
class GuiPaletteTest {

    @Test
    void paletteIsTheSixteenVgaColoursOfTheDesign() {
        assertEquals(16, GuiPalette.vgaColours().size());
        assertEquals(0x000000FF, GuiPalette.BLACK);
        assertEquals(0x555555FF, GuiPalette.BLACK_BRIGHT);
        assertEquals(0xAA0000FF, GuiPalette.RED);
        assertEquals(0xFF5555FF, GuiPalette.RED_BRIGHT);
        assertEquals(0x00AA00FF, GuiPalette.GREEN);
        assertEquals(0x55FF55FF, GuiPalette.GREEN_BRIGHT);
        assertEquals(0xAA5500FF, GuiPalette.YELLOW);
        assertEquals(0xFFFF55FF, GuiPalette.YELLOW_BRIGHT);
        assertEquals(0x0000AAFF, GuiPalette.BLUE);
        assertEquals(0x5555FFFF, GuiPalette.BLUE_BRIGHT);
        assertEquals(0xAA00AAFF, GuiPalette.MAGENTA);
        assertEquals(0xFF55FFFF, GuiPalette.MAGENTA_BRIGHT);
        assertEquals(0x00AAAAFF, GuiPalette.CYAN);
        assertEquals(0x55FFFFFF, GuiPalette.CYAN_BRIGHT);
        assertEquals(0xAAAAAAFF, GuiPalette.WHITE);
        assertEquals(0xFFFFFFFF, GuiPalette.WHITE_BRIGHT);
    }

    @Test
    void everyTintHasAColourFromThePalette() {
        for (Tint tint : Tint.values()) {
            assertTrue(GuiPalette.vgaColours().contains(GuiPalette.rgba(tint)), tint.name());
        }
    }

    @Test
    void tintsFollowTheRolesOfTheDesign() {
        assertEquals(GuiPalette.BLACK, GuiPalette.rgba(Tint.BACKGROUND));
        assertEquals(GuiPalette.WHITE, GuiPalette.rgba(Tint.TEXT));
        assertEquals(GuiPalette.BLACK_BRIGHT, GuiPalette.rgba(Tint.DIM));
        assertEquals(GuiPalette.CYAN_BRIGHT, GuiPalette.rgba(Tint.TITLE));
        assertEquals(GuiPalette.YELLOW_BRIGHT, GuiPalette.rgba(Tint.ACCENT));
        assertEquals(GuiPalette.GREEN_BRIGHT, GuiPalette.rgba(Tint.VICTORY));
        assertEquals(GuiPalette.RED_BRIGHT, GuiPalette.rgba(Tint.ERROR));
        assertEquals(GuiPalette.CYAN, GuiPalette.rgba(Tint.FRAME));
        assertEquals(GuiPalette.CYAN_BRIGHT, GuiPalette.rgba(Tint.SELECTED));
        assertEquals(GuiPalette.BLACK_BRIGHT, GuiPalette.rgba(Tint.SELECTED_TEXT));
        assertEquals(GuiPalette.WHITE, GuiPalette.rgba(Tint.HUD_LABEL));
        assertEquals(GuiPalette.WHITE_BRIGHT, GuiPalette.rgba(Tint.HUD_VALUE));
        assertEquals(GuiPalette.GREEN_BRIGHT, GuiPalette.rgba(Tint.BAR_FULL));
        assertEquals(GuiPalette.RED_BRIGHT, GuiPalette.rgba(Tint.BAR_LOW));
        assertEquals(GuiPalette.BLACK_BRIGHT, GuiPalette.rgba(Tint.BAR_EMPTY));
    }
}
