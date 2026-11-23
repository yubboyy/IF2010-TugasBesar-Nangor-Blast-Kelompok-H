package com.nangorblast.view.gui;

/**
 * Where things go in the GUI. Everything is laid out for a 1024 x 576 reference window that is
 * scaled as a whole to the real window (doc/DESIGN.md, Layout), so the numbers live in one place:
 * the map on the left, the panel on the right, two lines of text below.
 */
final class GuiLayout {

    static final int WIDTH = 1024;
    static final int HEIGHT = 576;
    static final int CENTER_X = WIDTH / 2;
    static final int MARGIN = 16;

    /** Three times the 16 pixel sprites, so the pixel art stays crisp. */
    static final int TILE = 48;

    static final int MAP_X = MARGIN;
    static final int MAP_Y = 56;
    static final int MAP_WIDTH = 14 * TILE;
    static final int MAP_HEIGHT = 10 * TILE;

    static final int PANEL_X = MAP_X + MAP_WIDTH + MARGIN;
    static final int PANEL_Y = MAP_Y;
    static final int PANEL_WIDTH = WIDTH - PANEL_X - MARGIN;
    static final int PANEL_HEIGHT = MAP_HEIGHT;

    /** Distance between two lines of a panel. */
    static final int ROW = 24;

    /** The small game title in the top-left corner of the game and Map Maker screens. */
    static final int TITLE_CELL = 4;
    static final int TITLE_CENTER_X = 154;
    static final int TITLE_Y = 18;
    static final int NAME_X = 310;
    static final int NAME_Y = 20;

    /** The two lines under the map: the most urgent hint, then the keys. */
    static final int HINT_Y = 538;
    static final int KEYS_Y = 556;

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

    static int tileX(int x) {
        return MAP_X + x * TILE;
    }

    static int tileY(int y) {
        return MAP_Y + y * TILE;
    }
}
