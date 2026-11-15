package com.nangorblast.view.cli;

import java.util.List;
import java.util.Optional;

/**
 * The main menu (F09.1): big title, numbered options, and the error line after an invalid choice
 * (F09.1.2). The view only shows the choice; the game flow reads the key and validates it.
 */
final class MenuScreen implements CliScreen {

    static final String CREDITS = "IF2010 Tugas Besar 2026  -  Kelompok K2-H";

    private static final int LOGO_TOP = 1;
    private static final int SUBTITLE_ROW = 7;
    private static final int BOX_TOP = 10;
    private static final int BOX_WIDTH = 34;
    private static final int NUMBER_INDENT = 3;
    private static final int LABEL_INDENT = 8;

    private final List<String> options;
    private final Optional<String> errorMessage;

    MenuScreen(List<String> options, Optional<String> errorMessage) {
        this.options = List.copyOf(options);
        this.errorMessage = errorMessage;
    }

    @Override
    public void paint(TextCanvas canvas) {
        BlockLetters.drawCentered(canvas, LOGO_TOP, "Nangor Blast", Style.TITLE);
        canvas.writeCentered(SUBTITLE_ROW, "~  W H I T E   G L A C I E R  ~", Style.ICE);
        canvas.writeCentered(SUBTITLE_ROW + 1, "Map D  |  Boss: Mantis  |  Watch out, the ice is slippery", Style.DIM);
        int boxLeft = (canvas.width() - BOX_WIDTH) / 2;
        int boxHeight = options.size() + 2;
        canvas.frame(boxLeft, BOX_TOP, BOX_WIDTH, boxHeight, "MENU", Style.FRAME);
        for (int i = 0; i < options.size(); i++) {
            canvas.write(boxLeft + NUMBER_INDENT, BOX_TOP + 1 + i, "[" + (i + 1) + "]", Style.ACCENT);
            canvas.write(boxLeft + LABEL_INDENT, BOX_TOP + 1 + i, options.get(i), Style.TEXT);
        }
        int hintRow = BOX_TOP + boxHeight + 1;
        canvas.writeCentered(hintRow, choiceHint(options.size()), Style.DIM);
        errorMessage.ifPresent(error -> canvas.writeCentered(hintRow + 1, error, Style.ERROR));
        canvas.writeCentered(Layout.FOOTER_ROW, CREDITS, Style.DIM);
    }

    /** "Press 1, 2 or 3 to choose", worded for however many options there are. */
    static String choiceHint(int optionCount) {
        if (optionCount <= 1) {
            return "Press 1 to choose";
        }
        StringBuilder keys = new StringBuilder();
        for (int key = 1; key < optionCount; key++) {
            keys.append(key).append(key < optionCount - 1 ? ", " : "");
        }
        return "Press " + keys + " or " + optionCount + " to choose";
    }
}
