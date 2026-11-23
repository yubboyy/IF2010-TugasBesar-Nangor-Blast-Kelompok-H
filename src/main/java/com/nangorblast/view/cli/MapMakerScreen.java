package com.nangorblast.view.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import com.nangorblast.core.Position;
import com.nangorblast.map.MapPositions;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.UiText;

/**
 * The Map Maker (B03) on the terminal: the map with a cursor, a panel that names the tile under the
 * cursor and explains the legend, the list of F00.3 problems, and the editor's menus on top.
 */
final class MapMakerScreen implements CliScreen {

    private static final int LEFT_MARGIN = 1;
    private static final int NAME_COLUMN = 15;
    private static final int PANEL_HEIGHT = 12;
    private static final int LEGEND_DIVIDER_ROW = Layout.BOX_TOP + 4;
    private static final int PROBLEMS_ROW = 15;
    private static final int PROBLEM_ROWS = 5;
    private static final int MESSAGE_ROW = 21;
    private static final int MESSAGE_ROWS = 2;
    private static final String BULLET = "- ";

    private static final int MENU_WIDTH = 50;
    private static final int MENU_TOP = 5;
    private static final int OPTION_INDENT = 9;
    private static final int LABEL_OFFSET = 5; // "[1]" plus two spaces

    private final MapMakerFrame frame;

    MapMakerScreen(MapMakerFrame frame) {
        this.frame = Objects.requireNonNull(frame, "frame");
    }

    @Override
    public void paint(TextCanvas canvas) {
        canvas.write(LEFT_MARGIN, Layout.TITLE_ROW, "NANGOR BLAST", Style.TITLE);
        canvas.write(NAME_COLUMN, Layout.TITLE_ROW,
                "-  MAP MAKER: " + frame.mapName() + (frame.unsaved() ? " *" : ""), Style.ACCENT);
        paintMap(canvas);
        paintPanel(canvas);
        paintProblems(canvas);
        canvas.write(LEFT_MARGIN, Layout.FOOTER_ROW, UiText.MAKER_KEYS, Style.HUD_LABEL);
        if (frame.isMenuOpen()) {
            paintMenu(canvas);
        } else if (!frame.message().isEmpty()) {
            List<String> lines = UiText.wrap("> " + frame.message(), canvas.width() - 2 * LEFT_MARGIN);
            for (int i = 0; i < Math.min(lines.size(), MESSAGE_ROWS); i++) {
                canvas.write(LEFT_MARGIN, MESSAGE_ROW + i, lines.get(i), Style.ACCENT);
            }
        }
    }

    private void paintMap(TextCanvas canvas) {
        List<String> rows = frame.rows();
        int width = rows.isEmpty() ? 0 : rows.get(0).length();
        canvas.frame(Layout.MAP_BOX_LEFT, Layout.BOX_TOP, width * Layout.TILE_WIDTH + 2, rows.size() + 2, "", Style.FRAME);
        for (int y = 0; y < rows.size(); y++) {
            for (int x = 0; x < rows.get(y).length(); x++) {
                int column = Layout.MAP_BOX_LEFT + 1 + x * Layout.TILE_WIDTH;
                int row = Layout.BOX_TOP + 1 + y;
                char symbol = rows.get(y).charAt(x);
                if (frame.cursor().equals(new Position(x, y))) {
                    canvas.write(column, row, "[" + symbol + "]", Style.SELECTED);
                } else {
                    TileLook look = lookOf(symbol);
                    char side = look.fillsTile() ? symbol : ' ';
                    canvas.write(column, row, "" + side + symbol + side, look.style());
                }
            }
        }
    }

    private void paintPanel(TextCanvas canvas) {
        int left = Layout.HUD_BOX_LEFT;
        int text = left + 2;
        int top = Layout.BOX_TOP;
        canvas.frame(left, top, Layout.HUD_BOX_WIDTH, PANEL_HEIGHT, "EDITOR", Style.FRAME);
        line(canvas, text, top + 1, "Cursor", MapPositions.describe(frame.cursor()), Style.HUD_VALUE);
        line(canvas, text, top + 2, "Tile", tileUnderCursor(), Style.HUD_VALUE);
        int problems = frame.problems().size();
        if (problems == 0) {
            line(canvas, text, top + 3, "Status", UiText.MAKER_READY, Style.VICTORY);
        } else {
            line(canvas, text, top + 3, "Status", UiText.problemCount(problems), Style.ERROR);
        }
        canvas.horizontalEdge(left, LEGEND_DIVIDER_ROW, Layout.HUD_BOX_WIDTH, "LEGEND", Style.FRAME);
        for (int i = 0; i < UiText.MAKER_LEGEND.size(); i++) {
            canvas.write(text, LEGEND_DIVIDER_ROW + 1 + i, UiText.MAKER_LEGEND.get(i), Style.HUD_LABEL);
        }
    }

    private String tileUnderCursor() {
        Position cursor = frame.cursor();
        if (cursor.y() < 0 || cursor.y() >= frame.rows().size() || cursor.x() < 0
                || cursor.x() >= frame.rows().get(cursor.y()).length()) {
            return "";
        }
        char symbol = frame.rows().get(cursor.y()).charAt(cursor.x());
        return symbol + "  " + MapSymbol.fromChar(symbol).map(UiText::symbolName).orElse("unknown");
    }

    private void paintProblems(TextCanvas canvas) {
        if (frame.problems().isEmpty()) {
            canvas.write(LEFT_MARGIN, PROBLEMS_ROW, UiText.MAKER_NO_PROBLEMS, Style.VICTORY);
            return;
        }
        int textWidth = canvas.width() - 2 * LEFT_MARGIN - BULLET.length();
        List<String> lines = new ArrayList<>();
        int shown = 0;
        for (String problem : frame.problems()) {
            List<String> pieces = UiText.wrap(problem, textWidth);
            boolean last = shown == frame.problems().size() - 1;
            int rowsAllowed = last ? PROBLEM_ROWS : PROBLEM_ROWS - 1; // keep a row for "... and N more"
            if (lines.size() + pieces.size() > rowsAllowed) {
                break;
            }
            for (int i = 0; i < pieces.size(); i++) {
                lines.add((i == 0 ? BULLET : " ".repeat(BULLET.length())) + pieces.get(i));
            }
            shown++;
        }
        for (int i = 0; i < lines.size(); i++) {
            canvas.write(LEFT_MARGIN, PROBLEMS_ROW + i, lines.get(i), Style.ERROR);
        }
        int hidden = frame.problems().size() - shown;
        if (hidden > 0) {
            canvas.write(LEFT_MARGIN, PROBLEMS_ROW + lines.size(), "... and " + hidden + " more", Style.DIM);
        }
    }

    private void paintMenu(TextCanvas canvas) {
        canvas.restyleAll(Style.DIM);
        List<String> options = frame.menuOptions();
        // Rows inside the box: a gap, the options, a gap, the key hint, the answer to a wrong key.
        int height = options.size() + 6;
        int left = (canvas.width() - MENU_WIDTH) / 2;
        canvas.fill(left, MENU_TOP, MENU_WIDTH, height, ' ', Style.TEXT);
        canvas.frame(left, MENU_TOP, MENU_WIDTH, height, frame.menuTitle(), Style.FRAME);
        for (int i = 0; i < options.size(); i++) {
            canvas.write(left + OPTION_INDENT, MENU_TOP + 2 + i, "[" + (i + 1) + "]", Style.ACCENT);
            canvas.write(left + OPTION_INDENT + LABEL_OFFSET, MENU_TOP + 2 + i, options.get(i), Style.TEXT);
        }
        int hintRow = MENU_TOP + options.size() + 3;
        canvas.writeCentered(hintRow, UiText.choiceHint(options.size()), Style.DIM);
        if (frame.message().isEmpty()) {
            canvas.writeCentered(hintRow + 1, UiText.MAKER_ESCAPE_HINT, Style.DIM);
        } else {
            canvas.writeCentered(hintRow + 1, frame.message(), Style.ERROR);
        }
    }

    private static TileLook lookOf(char symbol) {
        Optional<MapSymbol> legend = MapSymbol.fromChar(symbol);
        return legend.map(TileLooks::symbol).orElseGet(() -> new TileLook(symbol, Style.TEXT, false));
    }

    private static void line(TextCanvas canvas, int column, int row, String label, String value, Style style) {
        canvas.write(column, row, label, Style.HUD_LABEL);
        canvas.write(column + Layout.HUD_LABEL_WIDTH, row, value, style);
    }
}
