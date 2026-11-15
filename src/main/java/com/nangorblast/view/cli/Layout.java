package com.nangorblast.view.cli;

/**
 * Where things go on the 80 x 24 CLI screen. Every screen is laid out for exactly this size and
 * {@link TerminalSession} centres it in bigger terminals, so the numbers live in one place.
 */
final class Layout {

    static final int WIDTH = 80;
    static final int HEIGHT = 24;

    /** Each map tile is three characters wide (" P "), so the 14 x 10 map is 42 x 10 characters. */
    static final int TILE_WIDTH = 3;

    static final int TITLE_ROW = 0;
    static final int MAP_BOX_LEFT = 1;
    static final int BOX_TOP = 2;
    static final int HUD_BOX_LEFT = 46;
    static final int HUD_BOX_WIDTH = 34;
    static final int HUD_LABEL_WIDTH = 7;
    static final int LEGEND_ROW = 15;
    static final int KEYS_ROW = 18;
    static final int MESSAGE_ROW = 20;
    static final int FOOTER_ROW = 23;

    private Layout() {
    }
}
