package com.nangorblast.view.gui;

import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * The sixteen VGA colours of doc/DESIGN.md as {@code 0xRRGGBBAA}, and the colour of every
 * {@link Tint}. They are the colours Lanterna's terminal window shows, so the GUI and the CLI match.
 */
final class GuiPalette {

    static final int BLACK = 0x000000FF;
    static final int BLACK_BRIGHT = 0x555555FF;
    static final int RED = 0xAA0000FF;
    static final int RED_BRIGHT = 0xFF5555FF;
    static final int GREEN = 0x00AA00FF;
    static final int GREEN_BRIGHT = 0x55FF55FF;
    static final int YELLOW = 0xAA5500FF;
    static final int YELLOW_BRIGHT = 0xFFFF55FF;
    static final int BLUE = 0x0000AAFF;
    static final int BLUE_BRIGHT = 0x5555FFFF;
    static final int MAGENTA = 0xAA00AAFF;
    static final int MAGENTA_BRIGHT = 0xFF55FFFF;
    static final int CYAN = 0x00AAAAFF;
    static final int CYAN_BRIGHT = 0x55FFFFFF;
    static final int WHITE = 0xAAAAAAFF;
    static final int WHITE_BRIGHT = 0xFFFFFFFF;

    private static final Set<Integer> VGA = Set.of(BLACK, BLACK_BRIGHT, RED, RED_BRIGHT, GREEN, GREEN_BRIGHT,
            YELLOW, YELLOW_BRIGHT, BLUE, BLUE_BRIGHT, MAGENTA, MAGENTA_BRIGHT, CYAN, CYAN_BRIGHT, WHITE, WHITE_BRIGHT);

    private static final Map<Tint, Integer> TINTS = new EnumMap<>(Tint.class);

    static {
        TINTS.put(Tint.BACKGROUND, BLACK);
        TINTS.put(Tint.TEXT, WHITE);
        TINTS.put(Tint.DIM, BLACK_BRIGHT);
        TINTS.put(Tint.TITLE, CYAN_BRIGHT);
        TINTS.put(Tint.ACCENT, YELLOW_BRIGHT);
        TINTS.put(Tint.VICTORY, GREEN_BRIGHT);
        TINTS.put(Tint.ERROR, RED_BRIGHT);
        TINTS.put(Tint.FRAME, CYAN);
        TINTS.put(Tint.SELECTED, CYAN_BRIGHT);
        TINTS.put(Tint.SELECTED_TEXT, BLACK_BRIGHT);
        TINTS.put(Tint.HUD_LABEL, WHITE);
        TINTS.put(Tint.HUD_VALUE, WHITE_BRIGHT);
        TINTS.put(Tint.BAR_FULL, GREEN_BRIGHT);
        TINTS.put(Tint.BAR_LOW, RED_BRIGHT);
        TINTS.put(Tint.BAR_EMPTY, BLACK_BRIGHT);
        if (TINTS.size() != Tint.values().length) {
            throw new IllegalStateException("Every Tint needs a colour; missing some of " + TINTS.keySet());
        }
    }

    private GuiPalette() {
    }

    static Set<Integer> vgaColours() {
        return VGA;
    }

    static int rgba(Tint tint) {
        return TINTS.get(tint);
    }
}
