package com.nangorblast.view.cli;

import com.nangorblast.core.GameState;

/** The end screen with the final score (F09.4, F08: shown for both WIN and LOSE). */
final class GameOverScreen implements CliScreen {

    static final String BACK_HINT = "Press any key to go back to the main menu";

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
        BlockLetters.drawCentered(canvas, BANNER_TOP, won ? "You win" : "Game over", won ? Style.VICTORY : Style.ERROR);
        canvas.writeCentered(LINE_ROW, won
                ? "Deeper cleared White Glacier and made it out. Paman Frod is proud!"
                : "Deeper ran out of lives or time. The glacier wins this round.", Style.TEXT);
        canvas.writeCentered(SCORE_LABEL_ROW, "F I N A L   S C O R E", Style.DIM);
        BlockLetters.drawCentered(canvas, SCORE_TOP, String.valueOf(Math.max(0, finalScore)), Style.ACCENT);
        canvas.writeCentered(Layout.FOOTER_ROW - 1, BACK_HINT, Style.ACCENT);
    }
}
