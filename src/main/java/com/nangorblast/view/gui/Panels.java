package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.List;

import com.nangorblast.view.UiText;

/** Pieces several screens share: framed boxes, numbered options, the small header, wrapped text. */
final class Panels {

    static final int OPTION_STEP = 32;

    private static final int TITLE_INSET = 16;
    private static final int TITLE_PADDING = 6;
    private static final int TITLE_RISE = 9;   // half a line of text, so the title sits on the edge
    private static final int LINE_HEIGHT = 18;
    private static final int LABEL_OFFSET = 44; // room for "[1]" and a gap
    private static final int DIVIDER_THICKNESS = 2;
    private static final String MORE = "...";
    private static final int WINDOW_KEYS_Y = 6;

    private Panels() {
    }

    /** A frame whose title sits on its top edge, like the CLI's "+- TITLE ----+". */
    static void titledFrame(GuiCanvas canvas, int x, int y, int width, int height, String title) {
        canvas.frame(x, y, width, height, Tint.FRAME);
        title(canvas, x, y, title);
    }

    /** A line across a panel with a title on it, like the CLI's "+- MANTIS ---+". */
    static void divider(GuiCanvas canvas, int x, int y, int width, String title) {
        canvas.fill(x, y, width, DIVIDER_THICKNESS, Tint.FRAME);
        title(canvas, x, y, title);
    }

    private static void title(GuiCanvas canvas, int x, int y, String title) {
        if (title.isEmpty()) {
            return;
        }
        int textX = x + TITLE_INSET;
        canvas.fill(textX - TITLE_PADDING, y - TITLE_RISE, canvas.textWidth(title) + 2 * TITLE_PADDING, LINE_HEIGHT,
                Tint.BACKGROUND);
        canvas.text(title, textX, y - TITLE_RISE, Tint.TITLE);
    }

    /** The keys of the window itself, top right on every screen. The sound's state is said in words. */
    static void windowKeys(GuiCanvas canvas, boolean soundOn) {
        String text = "M sound: " + (soundOn ? "on" : "off") + "   F11 fullscreen";
        canvas.text(text, GuiLayout.WIDTH - GuiLayout.MARGIN - canvas.textWidth(text), WINDOW_KEYS_Y, Tint.DIM);
    }

    /** "[1]  Start Game" and so on, one option per row. Options are always picked with number keys. */
    static void options(GuiCanvas canvas, List<String> options, int x, int y) {
        for (int i = 0; i < options.size(); i++) {
            canvas.text("[" + (i + 1) + "]", x, y + i * OPTION_STEP, Tint.ACCENT);
            canvas.text(options.get(i), x + LABEL_OFFSET, y + i * OPTION_STEP, Tint.TEXT);
        }
    }

    /** The small game title and what is on screen next to it: the level name or the Map Maker's map. */
    static void header(GuiCanvas canvas, String subtitle) {
        canvas.blockText(UiText.GAME_TITLE, GuiLayout.TITLE_CENTER_X, GuiLayout.TITLE_Y, GuiLayout.TITLE_CELL,
                Tint.TITLE);
        canvas.text(subtitle, GuiLayout.NAME_X, GuiLayout.NAME_Y, Tint.ACCENT);
    }

    /** The text, or as much of it as fits in {@code maxWidth} pixels followed by "...". */
    static String fit(GuiCanvas canvas, String text, int maxWidth) {
        if (canvas.textWidth(text) <= maxWidth) {
            return text;
        }
        int end = text.length();
        while (end > 0 && canvas.textWidth(text.substring(0, end) + MORE) > maxWidth) {
            end--;
        }
        return text.substring(0, end) + MORE;
    }

    /** Splits text into lines no wider than {@code maxWidth} pixels, breaking between words. */
    static List<String> wrap(GuiCanvas canvas, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = current.length() == 0 ? word : current + " " + word;
            if (current.length() > 0 && canvas.textWidth(candidate) > maxWidth) {
                lines.add(current.toString());
                current.setLength(0);
                current.append(word);
            } else {
                current.setLength(0);
                current.append(candidate);
            }
        }
        lines.add(current.toString());
        return lines;
    }
}
