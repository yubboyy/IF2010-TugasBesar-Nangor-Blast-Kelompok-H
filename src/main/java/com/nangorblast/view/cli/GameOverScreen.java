package com.nangorblast.view.cli;

import com.nangorblast.core.GameState;
import com.nangorblast.view.UiText;

/** The end screen with the final score (F09.4, F08: shown for both WIN and LOSE). */
final class GameOverScreen implements CliScreen {

    private static final int BANNER_TOP = 2;
    private static final int LINE_ROW = 9;
    private static final int SCORE_LABEL_ROW = 12;
    private static final int SCORE_TOP = 13;

    private final GameState result;
    private final int finalScore;

    GameOverScreen(GameState result, int finalScore) {
        if (result != GameState.WIN && result != GameState.LOSE) {
            throw new IllegalArgumentException("Game over needs WIN or LOSE, got " + result);
        }
        this.result = result;
        this.finalScore = finalScore;
    }

    @Override
    public void paint(TextCanvas canvas) {
        boolean won = result == GameState.WIN;
        canvas.writeBlockLettersCentered(BANNER_TOP, won ? UiText.WIN_TITLE : UiText.LOSE_TITLE,
                won ? Style.VICTORY : Style.ERROR);
        canvas.writeCentered(LINE_ROW, won ? UiText.WIN_LINE : UiText.LOSE_LINE, Style.TEXT);
        canvas.writeCentered(SCORE_LABEL_ROW, UiText.FINAL_SCORE_LABEL, Style.DIM);
        canvas.writeBlockLettersCentered(SCORE_TOP, String.valueOf(Math.max(0, finalScore)), Style.ACCENT);
        canvas.writeCentered(Layout.FOOTER_ROW - 1, UiText.END_SCREEN_HINT, Style.ACCENT);
    }
}
