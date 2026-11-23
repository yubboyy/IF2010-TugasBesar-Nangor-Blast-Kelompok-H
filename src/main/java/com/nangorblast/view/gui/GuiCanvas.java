package com.nangorblast.view.gui;

import java.util.List;
import java.util.Locale;

import com.nangorblast.view.BlockLetters;

/**
 * What a painter may draw on the window's 2D layer, on top of the 3D scene. Coordinates are pixels of the
 * 1024 x 576 reference window ({@link GuiLayout}) with the origin at the top-left corner, text sizes are font
 * sizes in those pixels, and colours are {@code 0xRRGGBBAA} ({@link GuiPalette}).
 *
 * <p>Painters only know this interface. The window draws with {@link GdxCanvas}; tests use a canvas that
 * records the calls, so no test needs OpenGL.
 */
interface GuiCanvas {

    /** How a raised block looks. A menu button is LIT while the arrows point at it, a locked choice is OFF. */
    enum Look { RESTING, LIT, OFF }

    /** How many pixels a LIT block stands up higher, so whatever is drawn on it moves up by the same. */
    float LIFT = 4;

    /**
     * A raised 3D block, like a toy key: its rounded front face covers exactly the given rectangle, so text
     * and icons drawn after it line up, and a darker side {@code lip} pixels deep shows below it, with a dark
     * outline and a soft shadow.
     */
    void block(float x, float y, float width, float height, float radius, int colour, float lip, Look look);

    void disc(float centreX, float centreY, float radius, int rgba);

    void icon(Icon icon, float x, float y, float size);

    /** One line of bold rounded text with its top-left corner at ({@code x}, {@code y}). */
    void text(String text, float x, float y, int rgba, float size);

    /** The same with a dark outline around every letter, readable on snow, sky and the board alike. */
    void outlined(String text, float x, float y, int fill, int outline, float size);

    float width(String text, float size);

    default void centred(String text, float centreX, float y, int rgba, float size) {
        text(text, centreX - width(text, size) / 2, y, rgba, size);
    }

    default void centredOutlined(String text, float centreX, float y, int fill, int outline, float size) {
        outlined(text, centreX - width(text, size) / 2, y, fill, outline, size);
    }

    /**
     * Big glossy bubble letters from {@link BlockLetters}, centred on {@code centreX}. Letters take their colour
     * in turn from {@code colours} and bob by {@code bounce} cells with {@code time}.
     */
    void bubbleText(String text, float centreX, float top, float cell, int[] colours, float time, float bounce);

    /** The same letters without shine, for numbers in the HUD. A ':' is two dots, for the clock. */
    void roundText(String text, float centreX, float top, float cell, int rgba);

    /** Darkens everything drawn so far, for a menu on top of the frozen game. */
    void scrim(float opacity);

    /** How wide {@link #bubbleText} and {@link #roundText} draw {@code text}: five-cell letters, one-cell gaps. */
    static float bubbleWidth(String text, float cell) {
        float cells = -1;
        for (char c : text.toUpperCase(Locale.ROOT).toCharArray()) {
            cells += glyph(c).get(0).length() + 1;
        }
        return cells * cell;
    }

    /** The rows of one letter; a ':' is two dots, for the clock. */
    static List<String> glyph(char c) {
        return c == ':' ? List.of(" ", "#", " ", "#", " ") : BlockLetters.render(String.valueOf(c));
    }
}
