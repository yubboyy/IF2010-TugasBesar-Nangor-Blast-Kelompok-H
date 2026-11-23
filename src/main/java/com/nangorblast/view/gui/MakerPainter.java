package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.nangorblast.core.Position;
import com.nangorblast.map.MapPositions;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.UiText;

/** The Map Maker in the window (B03): the same frame the terminal's MapMakerScreen shows. */
final class MakerPainter {

    private static final float SHADE = 0.7f;

    private static final int TEXT_X = GuiLayout.PANEL_X + GuiLayout.MARGIN;
    private static final int VALUE_X = TEXT_X + 72;
    private static final int TEXT_WIDTH = GuiLayout.PANEL_WIDTH - 2 * GuiLayout.MARGIN;
    private static final int PANEL_BOTTOM = GuiLayout.PANEL_Y + GuiLayout.PANEL_HEIGHT;

    private static final int CURSOR_Y = GuiLayout.PANEL_Y + 16;
    private static final int TILE_Y = CURSOR_Y + GuiLayout.ROW;
    private static final int STATUS_Y = TILE_Y + GuiLayout.ROW;
    private static final int LEGEND_DIVIDER_Y = STATUS_Y + 36;
    private static final int LEGEND_Y = LEGEND_DIVIDER_Y + 16;
    private static final int LEGEND_STEP = 20;
    private static final int PROBLEMS_GAP = 16;
    private static final int PROBLEM_STEP = 18;
    private static final String BULLET = "- ";
    private static final int CONTINUATION_INDENT = 10;

    private static final int MENU_WIDTH = 480;
    private static final int MENU_PADDING_TOP = 28;
    private static final int MENU_ROOM = 112;
    private static final int MENU_OPTIONS_INDENT = 88;
    private static final int MENU_HINT_GAP = 8;
    private static final int MENU_MESSAGE_GAP = 26;

    private MakerPainter() {
    }

    static void paint(GuiCanvas canvas, MapMakerFrame frame) {
        Panels.header(canvas, "-  MAP MAKER: " + frame.mapName() + (frame.unsaved() ? " *" : ""));
        GamePainter.mapFrame(canvas);
        board(canvas, frame);
        panel(canvas, frame);
        canvas.text(UiText.MAKER_KEYS, GuiLayout.MARGIN, GuiLayout.KEYS_Y, Tint.HUD_LABEL);
        if (frame.isMenuOpen()) {
            menu(canvas, frame);
        } else if (!frame.message().isEmpty()) {
            canvas.text(Panels.fit(canvas, "> " + frame.message(), GuiLayout.WIDTH - 2 * GuiLayout.MARGIN),
                    GuiLayout.MARGIN, GuiLayout.HINT_Y, Tint.ACCENT);
        } else if (frame.isPlayable()) {
            canvas.text(UiText.MAKER_NO_PROBLEMS, GuiLayout.MARGIN, GuiLayout.HINT_Y, Tint.VICTORY);
        }
    }

    private static void board(GuiCanvas canvas, MapMakerFrame frame) {
        List<String> rows = frame.rows();
        for (int y = 0; y < rows.size(); y++) {
            for (int x = 0; x < rows.get(y).length(); x++) {
                MapSymbol symbol = MapSymbol.fromChar(rows.get(y).charAt(x)).orElse(MapSymbol.FLOOR);
                int left = GuiLayout.tileX(x);
                int top = GuiLayout.tileY(y);
                SpriteId ground = SpriteChooser.terrain(MapSymbol.forTerrain(symbol.ground()).symbol(), false);
                canvas.sprite(ground, left, top, GuiLayout.TILE);
                SpriteId onTop = SpriteChooser.symbol(symbol);
                if (onTop != ground) {
                    canvas.sprite(onTop, left, top, GuiLayout.TILE);
                }
            }
        }
        canvas.sprite(SpriteId.CURSOR, GuiLayout.tileX(frame.cursor().x()), GuiLayout.tileY(frame.cursor().y()),
                GuiLayout.TILE);
    }

    private static void panel(GuiCanvas canvas, MapMakerFrame frame) {
        Panels.titledFrame(canvas, GuiLayout.PANEL_X, GuiLayout.PANEL_Y, GuiLayout.PANEL_WIDTH, GuiLayout.PANEL_HEIGHT,
                "EDITOR");
        line(canvas, CURSOR_Y, "Cursor", MapPositions.describe(frame.cursor()), Tint.HUD_VALUE);
        symbolUnderCursor(frame).ifPresent(symbol ->
                line(canvas, TILE_Y, "Tile", symbol.symbol() + "  " + UiText.symbolName(symbol), Tint.HUD_VALUE));
        if (frame.isPlayable()) {
            line(canvas, STATUS_Y, "Status", UiText.MAKER_READY, Tint.VICTORY);
        } else {
            line(canvas, STATUS_Y, "Status", UiText.problemCount(frame.problems().size()), Tint.ERROR);
        }
        Panels.divider(canvas, GuiLayout.PANEL_X, LEGEND_DIVIDER_Y, GuiLayout.PANEL_WIDTH, "LEGEND");
        int y = LEGEND_Y;
        for (String legend : UiText.MAKER_LEGEND) {
            canvas.text(legend, TEXT_X, y, Tint.HUD_LABEL);
            y += LEGEND_STEP;
        }
        problems(canvas, frame.problems(), y + PROBLEMS_GAP);
    }

    private static Optional<MapSymbol> symbolUnderCursor(MapMakerFrame frame) {
        Position at = frame.cursor();
        if (at.y() < 0 || at.y() >= frame.rows().size() || at.x() < 0 || at.x() >= frame.rows().get(at.y()).length()) {
            return Optional.empty();
        }
        return MapSymbol.fromChar(frame.rows().get(at.y()).charAt(at.x()));
    }

    /** Whole problems only; whatever does not fit is counted in "... and N more". */
    private static void problems(GuiCanvas canvas, List<String> problems, int top) {
        int room = (PANEL_BOTTOM - top) / PROBLEM_STEP;
        List<String> lines = new ArrayList<>();
        int shown = 0;
        for (String problem : problems) {
            List<String> pieces = Panels.wrap(canvas, BULLET + problem, TEXT_WIDTH - CONTINUATION_INDENT);
            boolean last = shown == problems.size() - 1;
            if (lines.size() + pieces.size() > (last ? room : room - 1)) {
                break;
            }
            lines.addAll(pieces);
            shown++;
        }
        int y = top;
        for (String text : lines) {
            int indent = text.startsWith(BULLET) ? 0 : CONTINUATION_INDENT;
            canvas.text(text, TEXT_X + indent, y, Tint.ERROR);
            y += PROBLEM_STEP;
        }
        if (shown < problems.size()) {
            canvas.text("... and " + (problems.size() - shown) + " more", TEXT_X, y, Tint.DIM);
        }
    }

    private static void menu(GuiCanvas canvas, MapMakerFrame frame) {
        canvas.scrim(SHADE);
        int options = frame.menuOptions().size();
        int height = options * Panels.OPTION_STEP + MENU_ROOM;
        int left = GuiLayout.CENTER_X - MENU_WIDTH / 2;
        int top = (GuiLayout.HEIGHT - height) / 2;
        canvas.fill(left, top, MENU_WIDTH, height, Tint.BACKGROUND);
        Panels.titledFrame(canvas, left, top, MENU_WIDTH, height, frame.menuTitle());
        Panels.options(canvas, frame.menuOptions(), left + MENU_OPTIONS_INDENT, top + MENU_PADDING_TOP);

        int hintY = top + MENU_PADDING_TOP + options * Panels.OPTION_STEP + MENU_HINT_GAP;
        canvas.textCentered(UiText.choiceHint(options), GuiLayout.CENTER_X, hintY, Tint.DIM);
        boolean answered = !frame.message().isEmpty();
        String answer = answered ? frame.message() : UiText.MAKER_ESCAPE_HINT;
        canvas.textCentered(Panels.fit(canvas, answer, MENU_WIDTH - 2 * GuiLayout.MARGIN), GuiLayout.CENTER_X,
                hintY + MENU_MESSAGE_GAP, answered ? Tint.ERROR : Tint.DIM);
    }

    private static void line(GuiCanvas canvas, int y, String label, String value, Tint tint) {
        canvas.text(label, TEXT_X, y, Tint.HUD_LABEL);
        canvas.text(value, VALUE_X, y, tint);
    }
}
