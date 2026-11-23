package com.nangorblast.view.gui;

import com.nangorblast.core.GameState;
import com.nangorblast.view.UiText;

/** The end screen with the final score, for WIN and for LOSE (F09.4, F08.1.6). */
final class GameOverPainter {

    private static final int TITLE_Y = 72;
    private static final int BIG_CELL = 12;
    private static final int LINE_Y = 176;
    private static final int SCORE_LABEL_Y = 252;
    private static final int SCORE_Y = 288;
    private static final int BACK_HINT_Y = 520;
    private static final int AVATAR_SIZE = 6 * AvatarArt.SIZE;
    private static final int AVATAR_Y = 244;
    private static final int DEEPER_X = 64;
    private static final int MANTIS_X = GuiLayout.WIDTH - DEEPER_X - AVATAR_SIZE;

    private GameOverPainter() {
    }

    static void paint(GuiCanvas canvas, GuiScreen.GameOver over) {
        boolean won = over.result() == GameState.WIN;
        int center = GuiLayout.CENTER_X;
        canvas.blockText(won ? UiText.WIN_TITLE : UiText.LOSE_TITLE, center, TITLE_Y, BIG_CELL,
                won ? Tint.VICTORY : Tint.ERROR);
        canvas.textCentered(won ? UiText.WIN_LINE : UiText.LOSE_LINE, center, LINE_Y, Tint.TEXT);
        canvas.textCentered(UiText.FINAL_SCORE_LABEL, center, SCORE_LABEL_Y, Tint.DIM);
        canvas.blockText(String.valueOf(Math.max(0, over.finalScore())), center, SCORE_Y, BIG_CELL, Tint.ACCENT);
        canvas.avatar(won ? AvatarId.DEEPER_HAPPY : AvatarId.DEEPER_DOWN, DEEPER_X, AVATAR_Y, AVATAR_SIZE);
        canvas.avatar(won ? AvatarId.MANTIS_DEFEATED : AvatarId.MANTIS, MANTIS_X, AVATAR_Y, AVATAR_SIZE);
        canvas.textCentered(UiText.END_SCREEN_HINT, center, BACK_HINT_Y, Tint.ACCENT);
    }
}
