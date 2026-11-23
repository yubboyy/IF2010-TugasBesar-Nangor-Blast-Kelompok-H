package com.nangorblast.view.cli;

import com.nangorblast.view.UiText;

/** Shown instead of any other screen while the terminal is smaller than the 80 x 24 layout. */
final class TooSmallScreen implements CliScreen {

    @Override
    public void paint(TextCanvas canvas) {
        String[] lines = {
            "Nangor Blast needs at least " + Layout.WIDTH + " x " + Layout.HEIGHT + ".",
            "Now: " + canvas.width() + " x " + canvas.height() + ".",
            "Please make the window bigger."
        };
        int top = Math.max(0, (canvas.height() - lines.length) / 2);
        for (int i = 0; i < lines.length; i++) {
            for (String piece : UiText.wrap(lines[i], canvas.width())) {
                canvas.writeCentered(top++, piece, i == 0 ? Style.ERROR : Style.TEXT);
            }
        }
    }
}
