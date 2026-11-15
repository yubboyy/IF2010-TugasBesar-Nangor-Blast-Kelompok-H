package com.nangorblast.view.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Big five-row letters for screen titles (NANGOR BLAST, YOU WIN, GAME OVER, PAUSED) and the final
 * score. Plain ASCII so they show on every Windows terminal.
 */
final class BlockLetters {

    static final int HEIGHT = 5;

    private static final String LETTER_GAP = " ";

    private static final Map<Character, List<String>> FONT = Map.ofEntries(
            glyph('A', " ### ", "#   #", "#####", "#   #", "#   #"),
            glyph('B', "#### ", "#   #", "#### ", "#   #", "#### "),
            glyph('D', "#### ", "#   #", "#   #", "#   #", "#### "),
            glyph('E', "#####", "#    ", "#### ", "#    ", "#####"),
            glyph('G', " ####", "#    ", "#  ##", "#   #", " ### "),
            glyph('I', "#####", "  #  ", "  #  ", "  #  ", "#####"),
            glyph('L', "#    ", "#    ", "#    ", "#    ", "#####"),
            glyph('M', "#   #", "## ##", "# # #", "#   #", "#   #"),
            glyph('N', "#   #", "##  #", "# # #", "#  ##", "#   #"),
            glyph('O', " ### ", "#   #", "#   #", "#   #", " ### "),
            glyph('P', "#### ", "#   #", "#### ", "#    ", "#    "),
            glyph('R', "#### ", "#   #", "#### ", "#  # ", "#   #"),
            glyph('S', " ####", "#    ", " ### ", "    #", "#### "),
            glyph('T', "#####", "  #  ", "  #  ", "  #  ", "  #  "),
            glyph('U', "#   #", "#   #", "#   #", "#   #", " ### "),
            glyph('V', "#   #", "#   #", "#   #", " # # ", "  #  "),
            glyph('W', "#   #", "#   #", "# # #", "## ##", "#   #"),
            glyph('Y', "#   #", " # # ", "  #  ", "  #  ", "  #  "),
            glyph('0', " ### ", "#  ##", "# # #", "##  #", " ### "),
            glyph('1', "  #  ", " ##  ", "  #  ", "  #  ", " ### "),
            glyph('2', " ### ", "#   #", "  ## ", " #   ", "#####"),
            glyph('3', "#### ", "    #", " ### ", "    #", "#### "),
            glyph('4', "#   #", "#   #", "#####", "    #", "    #"),
            glyph('5', "#####", "#    ", "#### ", "    #", "#### "),
            glyph('6', " ### ", "#    ", "#### ", "#   #", " ### "),
            glyph('7', "#####", "    #", "   # ", "  #  ", "  #  "),
            glyph('8', " ### ", "#   #", " ### ", "#   #", " ### "),
            glyph('9', " ### ", "#   #", " ####", "    #", " ### "),
            glyph(' ', "   ", "   ", "   ", "   ", "   "));

    private BlockLetters() {
    }

    /** The text as five lines of '#' art. Letters are case-insensitive; other characters are refused. */
    static List<String> render(String text) {
        List<StringBuilder> lines = new ArrayList<>();
        for (int row = 0; row < HEIGHT; row++) {
            lines.add(new StringBuilder());
        }
        String upper = text.toUpperCase(Locale.ROOT);
        for (int i = 0; i < upper.length(); i++) {
            List<String> glyph = glyphFor(upper.charAt(i));
            for (int row = 0; row < HEIGHT; row++) {
                if (i > 0) {
                    lines.get(row).append(LETTER_GAP);
                }
                lines.get(row).append(glyph.get(row));
            }
        }
        List<String> rendered = new ArrayList<>();
        for (StringBuilder line : lines) {
            rendered.add(line.toString());
        }
        return rendered;
    }

    /** Draws the big text centred on the canvas, starting at {@code top}. */
    static void drawCentered(TextCanvas canvas, int top, String text, Style style) {
        List<String> lines = render(text);
        for (int row = 0; row < lines.size(); row++) {
            canvas.writeCentered(top + row, lines.get(row), style);
        }
    }

    private static List<String> glyphFor(char letter) {
        List<String> glyph = FONT.get(letter);
        if (glyph == null) {
            throw new IllegalArgumentException("No block letter for '" + letter + "'");
        }
        return glyph;
    }

    private static Map.Entry<Character, List<String>> glyph(char letter, String... rows) {
        return Map.entry(letter, List.of(rows));
    }
}
