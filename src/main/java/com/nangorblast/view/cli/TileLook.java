package com.nangorblast.view.cli;

/**
 * How one map tile is drawn: its symbol, its style, and whether the symbol fills the whole
 * three-character tile ("###" for a wall) or sits in the middle (" P ").
 */
record TileLook(char symbol, Style style, boolean fillsTile) {
}
