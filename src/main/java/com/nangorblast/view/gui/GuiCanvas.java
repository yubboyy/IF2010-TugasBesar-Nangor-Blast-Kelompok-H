package com.nangorblast.view.gui;

/**
 * What a painter may draw. Coordinates are pixels of the 1024 x 576 reference window
 * ({@link GuiLayout}) with the origin at the top-left corner, like the CLI's {@code TextCanvas}.
 *
 * <p>Painters only know this interface. The LibGDX implementation is {@link GdxCanvas}; tests use a
 * canvas that records the calls, so no test needs an OpenGL window.
 */
interface GuiCanvas {

    void fill(int x, int y, int width, int height, Tint tint);

    /** Darkens everything drawn so far, for a menu that sits on top of the frozen game. */
    void scrim(float opacity);

    /** A 2 pixel outline, inside the given rectangle. */
    void frame(int x, int y, int width, int height, Tint tint);

    void sprite(SpriteId id, int x, int y, int size);

    /** A portrait. It has a method of its own, because it is not a tile. */
    void avatar(AvatarId id, int x, int y, int size);

    /** One line of text with its top-left corner at ({@code x}, {@code y}). */
    void text(String text, int x, int y, Tint tint);

    void textCentered(String text, int centerX, int y, Tint tint);

    /** Big {@code BlockLetters} text, centred on {@code centerX}; every '#' is a square of {@code cell} pixels. */
    void blockText(String text, int centerX, int y, int cell, Tint tint);

    /** How wide {@link #text} would draw these words, for wrapping and for boxes around words. */
    int textWidth(String text);
}
