package com.nangorblast.view.gui;

/**
 * The colours of the window's 2D layer as {@code 0xRRGGBBAA}: bright, soft colours for children, with a navy
 * ink for text and outlines (doc/DESIGN.md). The 3D models keep their own palette in {@link Toys}.
 */
final class GuiPalette {

    static final int SKY_TOP = 0x63C1F7FF;
    static final int SKY_BOTTOM = 0xE6F7FFFF;

    static final int CARD = 0xFFFFFFFF;
    static final int INK = 0x1F2A44FF;
    static final int OUTLINE = 0x14213DFF;
    static final int MUTED = 0x5B6B8CFF;
    static final int WHITE = 0xFFFFFFFF;

    static final int SUNNY = 0xFFC93CFF;
    static final int SUNNY_SOFT = 0xFFF2C2FF;
    static final int AMBER = 0xB45309FF;
    static final int MINT = 0x2ED47AFF;
    static final int MINT_SOFT = 0xDDFBEAFF;
    static final int FOREST = 0x15803DFF;
    static final int CORAL = 0xFF5A5FFF;
    static final int CORAL_SOFT = 0xFFE1E1FF;
    static final int SKY = 0x3FA9F5FF;
    static final int GRAPE = 0x9B5DE5FF;
    static final int PINK = 0xFF6FB5FF;
    static final int ORANGE = 0xFF8C42FF;
    static final int LOCKED = 0xB9C3D6FF;

    /** Title letters take these in turn. */
    static final int[] RAINBOW = {CORAL, ORANGE, SUNNY, MINT, SKY, GRAPE, PINK};
    /** Menu buttons take these in turn, so every choice has its own colour. */
    static final int[] BUTTONS = {MINT, SKY, ORANGE, CORAL, GRAPE, PINK};

    private GuiPalette() {
    }

    /** {@code rgba} moved {@code amount} of the way towards {@code toward}, keeping its own alpha. */
    static int mix(int rgba, int toward, float amount) {
        int result = rgba & 0xFF;
        for (int shift = 8; shift <= 24; shift += 8) {
            int from = (rgba >>> shift) & 0xFF;
            int to = (toward >>> shift) & 0xFF;
            result |= Math.round(from + (to - from) * amount) << shift;
        }
        return result;
    }

    /** The same colour with another alpha, 0 to 255. */
    static int alpha(int rgba, int alpha) {
        return (rgba & 0xFFFFFF00) | (alpha & 0xFF);
    }
}
