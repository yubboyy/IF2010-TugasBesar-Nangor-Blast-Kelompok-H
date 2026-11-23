package com.nangorblast.map.maker;

/**
 * What a view must be able to do to host the Map Maker. The GUI view implements it next
 * to {@code GameView}, so the game's own view contract stays as it is.
 */
public interface MapMakerView {

    /** Draws the editor. Called after every key, from the thread that runs the Map Maker. */
    void showMapMaker(MapMakerFrame frame);
}
