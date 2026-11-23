package com.nangorblast.view.cli;

import java.util.List;
import java.util.Optional;

import com.nangorblast.view.UiText;

/**
 * The main menu (F09.1): big title, numbered options, and the error line after an invalid choice
 * (F09.1.2). The view only shows the choice; the game flow reads the key and validates it.
 */
final class MenuScreen implements CliScreen {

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
        canvas.writeBlockLettersCentered(LOGO_TOP, UiText.GAME_TITLE, Style.TITLE);
        canvas.writeCentered(SUBTITLE_ROW, UiText.MENU_SUBTITLE, Style.ICE);
        canvas.writeCentered(SUBTITLE_ROW + 1, UiText.MENU_TAGLINE, Style.DIM);
        int boxLeft = (canvas.width() - BOX_WIDTH) / 2;
        int boxHeight = options.size() + 2;
        canvas.frame(boxLeft, BOX_TOP, BOX_WIDTH, boxHeight, "MENU", Style.FRAME);
        for (int i = 0; i < options.size(); i++) {
            canvas.write(boxLeft + NUMBER_INDENT, BOX_TOP + 1 + i, "[" + (i + 1) + "]", Style.ACCENT);
            canvas.write(boxLeft + LABEL_INDENT, BOX_TOP + 1 + i, options.get(i), Style.TEXT);
        }
        int hintRow = BOX_TOP + boxHeight + 1;
        canvas.writeCentered(hintRow, UiText.choiceHint(options.size()), Style.DIM);
        errorMessage.ifPresent(error -> canvas.writeCentered(hintRow + 1, error, Style.ERROR));
        canvas.writeCentered(Layout.FOOTER_ROW, UiText.CREDITS, Style.DIM);
    }
}
