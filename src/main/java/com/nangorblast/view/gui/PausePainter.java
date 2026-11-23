package com.nangorblast.view.gui;

import com.nangorblast.view.UiText;

/** The pause menu (F09.5) on top of the darkened game, so the player sees where everything stopped. */
final class PausePainter {

    private static final float SHADE = 0.7f;
    private static final int BOX_X = 252;
    private static final int BOX_Y = 112;
    private static final int BOX_WIDTH = 520;
    private static final int ROOM_ABOVE_OPTIONS = 100;
    private static final int ROOM_BELOW_OPTIONS = 84;
    private static final int TITLE_INSET = 24;
    private static final int TITLE_CELL = 8;
    private static final int OPTIONS_X = 402;
    private static final int OPTIONS_INSET = 96;
    private static final int HINT_GAP = 16;

    private PausePainter() {
    }

    static void paint(GuiCanvas canvas, GuiScreen.Pause pause, Animation animation) {
        pause.frozen().ifPresent(game -> {
            GamePainter.paint(canvas, game, animation);
            canvas.scrim(SHADE);
        });
        int options = pause.options().size();
        int boxHeight = ROOM_ABOVE_OPTIONS + options * Panels.OPTION_STEP + ROOM_BELOW_OPTIONS;
        canvas.fill(BOX_X, BOX_Y, BOX_WIDTH, boxHeight, Tint.BACKGROUND);
        canvas.frame(BOX_X, BOX_Y, BOX_WIDTH, boxHeight, Tint.FRAME);
        canvas.blockText(UiText.PAUSED_TITLE, GuiLayout.CENTER_X, BOX_Y + TITLE_INSET, TITLE_CELL, Tint.TITLE);
        Panels.options(canvas, pause.options(), OPTIONS_X, BOX_Y + OPTIONS_INSET);

        int hintY = BOX_Y + OPTIONS_INSET + options * Panels.OPTION_STEP + HINT_GAP;
        canvas.textCentered(UiText.choiceHint(options), GuiLayout.CENTER_X, hintY, Tint.DIM);
        canvas.textCentered(UiText.FROZEN_NOTE, GuiLayout.CENTER_X, hintY + GuiLayout.ROW, Tint.ACCENT);
    }
}
