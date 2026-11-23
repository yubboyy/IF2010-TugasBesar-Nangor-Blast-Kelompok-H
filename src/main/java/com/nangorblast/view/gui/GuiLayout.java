package com.nangorblast.view.gui;

/**
 * The size everything in the window is laid out for. The picture is drawn for a 1024 x 576 reference
 * window and scaled as a whole to the real one with a fixed aspect ratio (doc/DESIGN.md, Layout).
 */
final class GuiLayout {

    static final int WIDTH = 1024;
    static final int HEIGHT = 576;
    static final int CENTER_X = WIDTH / 2;

    private static final float SCREEN_SHARE = 0.8f; // leaves room for the title bar and the task bar

    record Size(int width, int height) {
    }

    private GuiLayout() {
    }

    /**
     * The window for this screen: as many half steps of the reference size as fit, or smaller on a
     * small screen. LibGDX counts physical pixels on Windows, so 1024 x 576 alone is tiny on a dense screen.
     */
    static Size windowSize(int screenWidth, int screenHeight) {
        float fit = Math.min(screenWidth * SCREEN_SHARE / WIDTH, screenHeight * SCREEN_SHARE / HEIGHT);
        float scale = fit < 1 ? fit : (float) Math.floor(fit * 2) / 2;
        return new Size(Math.round(WIDTH * scale), Math.round(HEIGHT * scale));
    }
}
