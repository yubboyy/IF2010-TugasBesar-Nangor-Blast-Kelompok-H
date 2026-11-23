package com.nangorblast.view.cli;

import java.util.List;
import java.util.Locale;

import com.nangorblast.view.UiText;

/**
 * The How to Play page (F09.1.1, M-06). Lines come from config/how-to-play.txt; a line starting with
 * "## " is a heading. Long lines are wrapped at word boundaries to fit the frame.
 */
final class HowToPlayScreen implements CliScreen {

    private static final int MARGIN = 2;
    private static final int FIRST_TEXT_ROW = 2;
    private static final String MORE = "...";

    private final List<String> lines;

    HowToPlayScreen(List<String> lines) {
        this.lines = List.copyOf(lines);
    }

    @Override
    public void paint(TextCanvas canvas) {
        canvas.frame(0, 0, canvas.width(), Layout.FOOTER_ROW, UiText.HOW_TO_PLAY_TITLE, Style.FRAME);
        int textWidth = canvas.width() - 2 * MARGIN;
        int lastRow = Layout.FOOTER_ROW - 2;
        int row = FIRST_TEXT_ROW;
        for (String line : lines) {
            boolean heading = line.startsWith(UiText.HEADING_PREFIX);
            String text = heading ? line.substring(UiText.HEADING_PREFIX.length()).toUpperCase(Locale.ROOT) : line;
            for (String piece : UiText.wrap(text, textWidth)) {
                if (row > lastRow) {
                    canvas.write(MARGIN, lastRow, MORE, Style.DIM);
                    canvas.writeCentered(Layout.FOOTER_ROW, UiText.BACK_TO_MENU_HINT, Style.ACCENT);
                    return;
                }
                canvas.write(MARGIN, row, piece, heading ? Style.TITLE : Style.TEXT);
                row++;
            }
        }
        canvas.writeCentered(Layout.FOOTER_ROW, UiText.BACK_TO_MENU_HINT, Style.ACCENT);
    }
}
