package com.nangorblast.view.cli;

import java.util.List;
import java.util.Optional;

import com.nangorblast.view.BlockLetters;
import com.nangorblast.view.UiText;

/**
 * The pause menu (F09.5) drawn over the frozen game, which is greyed out behind it so the player can
 * still see where everything stopped.
 */
final class PauseScreen implements CliScreen {

    private static final int BOX_WIDTH = 50;
    private static final int BOX_TOP = 4;
    private static final int OPTION_INDENT = 17;
    private static final int LABEL_OFFSET = 5; // "[1]" plus two spaces

    private final List<String> options;
    private final Optional<CliScreen> frozenGame;

    PauseScreen(List<String> options, Optional<CliScreen> frozenGame) {
        this.options = List.copyOf(options);
        this.frozenGame = frozenGame;
    }

    @Override
    public void paint(TextCanvas canvas) {
        frozenGame.ifPresent(game -> {
            game.paint(canvas);
            canvas.restyleAll(Style.DIM);
        });
        // Rows inside the box: big title, a gap, the options, a gap, the key hint, the frozen note, a gap.
        int boxHeight = BlockLetters.HEIGHT + options.size() + 7;
        int left = (canvas.width() - BOX_WIDTH) / 2;
        canvas.fill(left, BOX_TOP, BOX_WIDTH, boxHeight, ' ', Style.TEXT);
        canvas.frame(left, BOX_TOP, BOX_WIDTH, boxHeight, "", Style.FRAME);
        canvas.writeBlockLettersCentered(BOX_TOP + 1, UiText.PAUSED_TITLE, Style.TITLE);
        int optionsTop = BOX_TOP + BlockLetters.HEIGHT + 2;
        for (int i = 0; i < options.size(); i++) {
            canvas.write(left + OPTION_INDENT, optionsTop + i, "[" + (i + 1) + "]", Style.ACCENT);
            canvas.write(left + OPTION_INDENT + LABEL_OFFSET, optionsTop + i, options.get(i), Style.TEXT);
        }
        int hintRow = optionsTop + options.size() + 1;
        canvas.writeCentered(hintRow, UiText.choiceHint(options.size()), Style.DIM);
        canvas.writeCentered(hintRow + 1, UiText.FROZEN_NOTE, Style.ACCENT);
    }
}
