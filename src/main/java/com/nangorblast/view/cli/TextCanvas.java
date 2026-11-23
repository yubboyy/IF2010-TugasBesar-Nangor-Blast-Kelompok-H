package com.nangorblast.view.cli;

import java.util.Arrays;
import java.util.List;

import com.nangorblast.view.BlockLetters;

/**
 * One frame of text being put together: a character and a {@link Style} per cell. Screens draw
 * into it, then {@link TerminalSession} copies it to the terminal in one refresh. Anything written
 * outside the canvas is cut off, so a long line can never break a frame.
 *
 * <p>Not thread-safe: each frame gets its own canvas, used by one thread.
 */
final class TextCanvas {

    private static final char BLANK = ' ';
    private static final char UNPRINTABLE = '?';

    private final int width;
    private final int height;
    private final char[][] symbols;
    private final Style[][] styles;

    TextCanvas(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Canvas size must be positive, got " + width + " x " + height);
        }
        this.width = width;
        this.height = height;
        this.symbols = new char[height][width];
        this.styles = new Style[height][width];
        for (int row = 0; row < height; row++) {
            Arrays.fill(symbols[row], BLANK);
            Arrays.fill(styles[row], Style.TEXT);
        }
    }

    int width() {
        return width;
    }

    int height() {
        return height;
    }

    void put(int column, int row, char symbol, Style style) {
        if (column < 0 || column >= width || row < 0 || row >= height) {
            return;
        }
        // Lanterna throws on control characters; typed keys and the text of broken files both end up here.
        symbols[row][column] = Character.isISOControl(symbol) ? UNPRINTABLE : symbol;
        styles[row][column] = style;
    }

    void write(int column, int row, String text, Style style) {
        for (int i = 0; i < text.length(); i++) {
            put(column + i, row, text.charAt(i), style);
        }
    }

    void writeCentered(int row, String text, Style style) {
        write((width - text.length()) / 2, row, text, style);
    }

    /** Big {@link BlockLetters} text, centred, with its first row at {@code top}. */
    void writeBlockLettersCentered(int top, String text, Style style) {
        List<String> lines = BlockLetters.render(text);
        for (int row = 0; row < lines.size(); row++) {
            writeCentered(top + row, lines.get(row), style);
        }
    }

    void fill(int column, int row, int columns, int rows, char symbol, Style style) {
        for (int r = row; r < row + rows; r++) {
            for (int c = column; c < column + columns; c++) {
                put(c, r, symbol, style);
            }
        }
    }

    /** An ASCII box (Windows terminals may not have box-drawing characters). The title sits on the top edge. */
    void frame(int column, int row, int columns, int rows, String title, Style style) {
        int right = column + columns - 1;
        int bottom = row + rows - 1;
        horizontalEdge(column, row, columns, title, style);
        horizontalEdge(column, bottom, columns, "", style);
        for (int r = row + 1; r < bottom; r++) {
            put(column, r, '|', style);
            put(right, r, '|', style);
        }
    }

    /** A "+- TITLE -----+" line; used for box edges and for dividers inside a box. */
    void horizontalEdge(int column, int row, int columns, String title, Style style) {
        put(column, row, '+', style);
        fill(column + 1, row, columns - 2, 1, '-', style);
        put(column + columns - 1, row, '+', style);
        if (!title.isEmpty()) {
            write(column + 2, row, " " + title + " ", Style.TITLE);
        }
    }

    /** Gives every cell the same style; the pause screen uses it to grey out the frozen game behind the menu. */
    void restyleAll(Style style) {
        for (Style[] row : styles) {
            Arrays.fill(row, style);
        }
    }

    char symbolAt(int column, int row) {
        return symbols[row][column];
    }

    Style styleAt(int column, int row) {
        return styles[row][column];
    }

    String rowText(int row) {
        return new String(symbols[row]);
    }
}
