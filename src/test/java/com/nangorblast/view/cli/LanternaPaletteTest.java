package com.nangorblast.view.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor.ANSI;

class LanternaPaletteTest {

    private final LanternaPalette palette = new LanternaPalette();

    @ParameterizedTest
    @EnumSource(Style.class)
    void toCharacter_everyStyleHasColours(Style style) {
        assertEquals("X", palette.toCharacter('X', style).getCharacterString());
    }

    @Test
    void toCharacter_mechanicColoursFollowTheRoleGuide() {
        TextCharacter ice = palette.toCharacter('I', Style.ICE);
        TextCharacter blast = palette.toCharacter('*', Style.EXPLOSION);
        TextCharacter warning = palette.toCharacter('!', Style.WARNING);

        assertEquals(ANSI.CYAN_BRIGHT, ice.getBackgroundColor());
        assertEquals(ANSI.RED, blast.getBackgroundColor());
        assertEquals(ANSI.MAGENTA, warning.getBackgroundColor());
    }
}
