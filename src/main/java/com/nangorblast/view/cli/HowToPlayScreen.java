package com.nangorblast.view.cli;

import java.util.ArrayList;
import java.util.List;

/**
 * The How to Play page (F09.1.1, M-06). Lines come from config/how-to-play.txt; a line starting with
 * "## " is a heading. Long lines are wrapped at word boundaries to fit the frame.
 */
final class HowToPlayScreen implements CliScreen {

    static final String HEADING_PREFIX = "## ";
    static final String BACK_HINT = "Press any key to go back to the main menu";

    private static final int MARGIN = 2;
    private static final int FIRST_TEXT_ROW = 2;
    private static final String MORE = "...";

    private final List<String> lines;

    HowToPlayScreen(List<String> lines) {
        this.lines = List.copyOf(lines);
    }

    @Override
    public void paint(TextCanvas canvas) {
        canvas.frame(0, 0, canvas.width(), Layout.FOOTER_ROW, "HOW TO PLAY", Style.FRAME);
        int textWidth = canvas.width() - 2 * MARGIN;
        int lastRow = Layout.FOOTER_ROW - 2;
        int row = FIRST_TEXT_ROW;
        for (String line : lines) {
            boolean heading = line.startsWith(HEADING_PREFIX);
            String text = heading ? line.substring(HEADING_PREFIX.length()).toUpperCase() : line;
            for (String piece : wrap(text, textWidth)) {
                if (row > lastRow) {
                    canvas.write(MARGIN, lastRow, MORE, Style.DIM);
                    canvas.writeCentered(Layout.FOOTER_ROW, BACK_HINT, Style.ACCENT);
                    return;
                }
                canvas.write(MARGIN, row, piece, heading ? Style.TITLE : Style.TEXT);
                row++;
            }
        }
        canvas.writeCentered(Layout.FOOTER_ROW, BACK_HINT, Style.ACCENT);
    }

    /** Splits {@code text} into lines of at most {@code width} characters, breaking between words. */
    static List<String> wrap(String text, int width) {
        List<String> wrapped = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.split(" ")) {
            if (current.length() > 0 && current.length() + 1 + word.length() > width) {
                wrapped.add(current.toString());
                current.setLength(0);
            }
            if (current.length() > 0) {
                current.append(' ');
            }
            current.append(word);
        }
        wrapped.add(current.toString());
        return wrapped;
    }
}
