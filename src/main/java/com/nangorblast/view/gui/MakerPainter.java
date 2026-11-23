package com.nangorblast.view.gui;

import java.util.List;

import com.nangorblast.core.Position;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.UiText;

/**
 * The Map Maker's 2D layer (B03, G-06): the map's name at the top, a side card with the cursor, the tile under
 * it, the legend and every validation problem, the last message under the board, and the editor's menu as 3D
 * buttons. {@link Scene3d} draws the map itself in 3D on the left part of the window.
 */
final class MakerPainter {

    /** The share of the window's width the 3D map takes; the card fills the rest. */
    static final float BOARD_SHARE = 0.64f;
    /** The map stays between these rows, so the title and the message never cover it. */
    static final int TOP = 62;
    static final int BOTTOM = 500;
    static final float BOARD_TOP = 1 - 2f * TOP / GuiLayout.HEIGHT;
    static final float BOARD_BOTTOM = 1 - 2f * BOTTOM / GuiLayout.HEIGHT;

    private static final float CARD_X = GuiLayout.WIDTH * BOARD_SHARE + 8;
    private static final float CARD_WIDTH = GuiLayout.WIDTH - CARD_X - 12;
    private static final float LINE = 21;
    private static final int MAX_PROBLEM_LINES = 7;

    private MakerPainter() {
    }

    static void paint(GuiCanvas canvas, MapMakerFrame frame, int lit, float time, float age) {
        header(canvas, frame);
        sideCard(canvas, frame);
        message(canvas, frame);
        Widgets.pill(canvas, UiText.MAKER_KEYS.replace("Keys    ", ""), GuiLayout.WIDTH * BOARD_SHARE / 2, 542,
                Widgets.SMALL, GuiPalette.CARD, GuiPalette.INK);
        if (frame.isMenuOpen()) {
            menu(canvas, frame, lit, age);
        }
    }

    private static void header(GuiCanvas canvas, MapMakerFrame frame) {
        String title = "Map Maker: " + frame.mapName() + (frame.unsaved() ? " *" : "");
        float width = canvas.width(title, Widgets.LABEL) + 64;
        canvas.block(12, 10, width, 42, 21, GuiPalette.CARD, 6, GuiCanvas.Look.RESTING);
        canvas.icon(Icon.PENCIL, 22, 15, 32);
        canvas.text(title, 58, Widgets.middle(31, Widgets.LABEL), GuiPalette.INK, Widgets.LABEL);
    }

    /** The cursor, the tile under it, whether the map can be played, the legend and every problem (F00.3). */
    private static void sideCard(GuiCanvas canvas, MapMakerFrame frame) {
        float y = 12;
        float height = 504;
        canvas.block(CARD_X, y, CARD_WIDTH, height, 24, GuiPalette.CARD, 7, GuiCanvas.Look.RESTING);
        float left = CARD_X + 20;
        float row = y + 18;
        Position cursor = frame.cursor();
        canvas.text("Cursor", left, row, GuiPalette.MUTED, Widgets.BODY);
        canvas.text("row " + (cursor.y() + 1) + ", col " + (cursor.x() + 1), left + 92, row, GuiPalette.INK, Widgets.BODY);
        row += LINE + 4;
        char symbol = frame.rows().get(cursor.y()).charAt(cursor.x());
        String tile = MapSymbol.fromChar(symbol).map(UiText::symbolName).orElse("?");
        canvas.text("Tile", left, row, GuiPalette.MUTED, Widgets.BODY);
        Widgets.key(canvas, left + 104, row + 10, String.valueOf(symbol), false);
        canvas.text(tile, left + 124, row, GuiPalette.INK, Widgets.BODY);
        row += LINE + 6;
        boolean ready = frame.isPlayable();
        String status = ready ? UiText.MAKER_READY : UiText.problemCount(frame.problems().size());
        canvas.text("Status", left, row, GuiPalette.MUTED, Widgets.BODY);
        canvas.text(status, left + 92, row, ready ? GuiPalette.FOREST : GuiPalette.CORAL, Widgets.BODY);
        row += LINE + 14;

        canvas.text("LEGEND", left, row, GuiPalette.GRAPE, Widgets.BODY);
        row += LINE + 2;
        for (String line : UiText.MAKER_LEGEND) {
            canvas.text(line, left, row, GuiPalette.INK, Widgets.SMALL + 1);
            row += LINE - 2;
        }
        row += 12;
        canvas.text(ready ? "ALL GOOD" : "TO FIX", left, row, ready ? GuiPalette.FOREST : GuiPalette.CORAL, Widgets.BODY);
        row += LINE + 2;
        if (ready) {
            for (String line : Widgets.wrap(canvas, UiText.MAKER_NO_PROBLEMS, Widgets.SMALL + 1, CARD_WIDTH - 40)) {
                canvas.text(line, left, row, GuiPalette.INK, Widgets.SMALL + 1);
                row += LINE - 3;
            }
            return;
        }
        int lines = 0;
        for (String problem : frame.problems()) {
            List<String> pieces = Widgets.wrap(canvas, "- " + problem, Widgets.SMALL, CARD_WIDTH - 40);
            for (String piece : pieces) {
                if (lines == MAX_PROBLEM_LINES) {
                    canvas.text("...", left, row, GuiPalette.MUTED, Widgets.SMALL);
                    return;
                }
                canvas.text(piece, left, row, GuiPalette.CORAL, Widgets.SMALL);
                row += LINE - 4;
                lines++;
            }
        }
    }

    /** The answer to the last key, under the board: red when it was refused. */
    private static void message(GuiCanvas canvas, MapMakerFrame frame) {
        if (frame.message().isEmpty()) {
            return;
        }
        Widgets.pill(canvas, frame.message(), GuiLayout.WIDTH * BOARD_SHARE / 2, 498, Widgets.BODY,
                frame.failed() ? GuiPalette.CORAL : GuiPalette.SUNNY, frame.failed() ? GuiPalette.WHITE : GuiPalette.INK);
    }

    /** The editor's menu over the darkened map: its title, a 3D button per option, and how to leave it. */
    private static void menu(GuiCanvas canvas, MapMakerFrame frame, int lit, float age) {
        canvas.scrim(0.45f);
        List<String> options = frame.menuOptions();
        float height = 92 + options.size() * 56 + 64;
        float y = Math.max(16, (GuiLayout.HEIGHT - height) / 2 - 8) + Widgets.entrance(age);
        float width = 470;
        float x = GuiLayout.CENTER_X - width / 2;
        canvas.block(x, y, width, height, 30, GuiPalette.CARD, 8, GuiCanvas.Look.RESTING);
        canvas.centredOutlined(frame.menuTitle(), GuiLayout.CENTER_X, y + 22, GuiPalette.WHITE, GuiPalette.GRAPE,
                Widgets.TITLE);
        Widgets.buttons(canvas, options, x + 40, y + 84, width - 80, 46, 56, lit);
        canvas.centred(UiText.choiceHint(options.size()) + " " + UiText.ARROWS_HINT, GuiLayout.CENTER_X,
                y + height - 54, GuiPalette.MUTED, Widgets.SMALL + 1);
        canvas.centred(UiText.MAKER_ESCAPE_HINT, GuiLayout.CENTER_X, y + height - 32, GuiPalette.MUTED, Widgets.SMALL + 1);
    }
}
