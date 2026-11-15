package com.nangorblast.view.cli;

/**
 * One whole CLI screen: menu, How to Play, the running game, pause or game over.
 *
 * <p>Pattern: Strategy. {@link CliGameView} draws any screen the same way (make a canvas, paint,
 * show), and each screen only knows its own layout.
 */
interface CliScreen {

    void paint(TextCanvas canvas);
}
