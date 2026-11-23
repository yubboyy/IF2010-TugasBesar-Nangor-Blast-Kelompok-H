package com.nangorblast.view.gui;

/**
 * What a colour in the GUI means, independent of its value: the GUI's counterpart of the CLI's
 * {@code Style}. {@link GuiPalette} gives each tint its colour (doc/DESIGN.md).
 */
enum Tint {
    BACKGROUND,
    TEXT,
    DIM,
    TITLE,
    ACCENT,
    VICTORY,
    ERROR,
    FRAME,
    SELECTED,
    SELECTED_TEXT,
    HUD_LABEL,
    HUD_VALUE,
    BAR_FULL,
    BAR_LOW,
    BAR_EMPTY
}
