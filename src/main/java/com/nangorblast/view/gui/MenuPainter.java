package com.nangorblast.view.gui;

import com.nangorblast.view.UiText;

/** The main menu (F09.1): title, numbered options, and the error after an invalid choice (F09.1.2.6). */
final class MenuPainter {

    private static final int TITLE_Y = 48;
    private static final int TITLE_CELL = 12;
    private static final int SUBTITLE_Y = 132;
    private static final int TAGLINE_Y = 158;
    private static final int BOX_X = 312;
    private static final int BOX_Y = 212;
    private static final int BOX_WIDTH = 400;
    private static final int BOX_PADDING = 40;
    private static final int OPTIONS_X = 408;
    private static final int OPTIONS_Y = 240;
    private static final int HINT_GAP = 16;
    private static final int ERROR_GAP = 26;
    private static final int CREDITS_Y = 540;
    private static final int AVATAR_SIZE = 5 * AvatarArt.SIZE;
    private static final int AVATAR_Y = 216;
    private static final int DEEPER_X = 104;
    private static final int MANTIS_X = GuiLayout.WIDTH - DEEPER_X - AVATAR_SIZE;

    private MenuPainter() {
    }

    static void paint(GuiCanvas canvas, GuiScreen.Menu menu) {
        int center = GuiLayout.CENTER_X;
        canvas.blockText(UiText.GAME_TITLE, center, TITLE_Y, TITLE_CELL, Tint.TITLE);
        canvas.textCentered(UiText.MENU_SUBTITLE, center, SUBTITLE_Y, Tint.TITLE);
        canvas.textCentered(UiText.MENU_TAGLINE, center, TAGLINE_Y, Tint.DIM);
        canvas.avatar(AvatarId.DEEPER, DEEPER_X, AVATAR_Y, AVATAR_SIZE);
        canvas.avatar(AvatarId.MANTIS, MANTIS_X, AVATAR_Y, AVATAR_SIZE);

        int boxHeight = menu.options().size() * Panels.OPTION_STEP + BOX_PADDING;
        Panels.titledFrame(canvas, BOX_X, BOX_Y, BOX_WIDTH, boxHeight, "MENU");
        Panels.options(canvas, menu.options(), OPTIONS_X, OPTIONS_Y);

        int hintY = BOX_Y + boxHeight + HINT_GAP;
        canvas.textCentered(UiText.choiceHint(menu.options().size()), center, hintY, Tint.DIM);
        menu.error().ifPresent(error -> canvas.textCentered(error, center, hintY + ERROR_GAP, Tint.ERROR));
        canvas.textCentered(UiText.CREDITS, center, CREDITS_Y, Tint.DIM);
    }
}
