package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.nangorblast.view.UiText;

/**
 * The How to Play page (F09.1.1), from the same config/how-to-play.txt as the terminal, with a
 * picture guide beside it: the GUI shows pictures where that text names symbols.
 */
final class HowToPlayPainter {

    private static final int BOX_X = 32;
    private static final int BOX_Y = 28;
    private static final int BOX_WIDTH = 960;
    private static final int BOX_HEIGHT = 496;
    private static final int PADDING = 24;
    private static final int FIRST_ROW_Y = 52;
    private static final int ROW_STEP = 22;
    private static final int MAX_ROWS = 21;
    private static final int BACK_HINT_Y = 540;
    private static final String MORE = "...";

    private static final int GUIDE_X = 688;
    private static final int GUIDE_Y = 60;
    private static final int GUIDE_COLUMN = 152;
    private static final int GUIDE_STEP = 44;
    private static final int GUIDE_ROWS = 10;
    private static final int ICON_SIZE = 2 * SpriteArt.SIZE;
    private static final int ICON_LABEL_X = 40;
    private static final int ICON_LABEL_Y = 7;
    private static final int TEXT_WIDTH = GUIDE_X - GuiLayout.MARGIN - BOX_X - PADDING;

    private record Entry(SpriteId sprite, String name) {
    }

    private static final List<Entry> GUIDE = List.of(
            new Entry(SpriteId.PLAYER, "Deeper"),
            new Entry(SpriteId.ENEMY, "Enemy"),
            new Entry(SpriteId.ENEMY_CHASING, "Chasing"),
            new Entry(SpriteId.HATCHLING, "Hatchling"),
            new Entry(SpriteId.BOSS, "Mantis"),
            new Entry(SpriteId.BOSS_VULNERABLE, "Vulnerable"),
            new Entry(SpriteId.WARNING, "Attack zone"),
            new Entry(SpriteId.BLOCK_DESTRUCTIBLE, "Block"),
            new Entry(SpriteId.BLOCK_REINFORCED, "Hard block"),
            new Entry(SpriteId.ICE, "Ice"),
            new Entry(SpriteId.EXIT_OPEN, "Open exit"),
            new Entry(SpriteId.BOMB_NORMAL, "Normal"),
            new Entry(SpriteId.BOMB_PUMPED, "Pumped"),
            new Entry(SpriteId.BOMB_REMOTE, "Remote"),
            new Entry(SpriteId.POWER_BOMB_UP, "Bomb Up"),
            new Entry(SpriteId.POWER_FIRE_UP, "Fire Up"),
            new Entry(SpriteId.POWER_SPEED_UP, "Speed Up"),
            new Entry(SpriteId.POWER_REMOTE, "Detonator"),
            new Entry(SpriteId.POWER_HEART, "Heart"));

    private HowToPlayPainter() {
    }

    private record Line(String text, Tint tint) {
    }

    static void paint(GuiCanvas canvas, GuiScreen.HowToPlay screen) {
        Panels.titledFrame(canvas, BOX_X, BOX_Y, BOX_WIDTH, BOX_HEIGHT, UiText.HOW_TO_PLAY_TITLE);
        List<Line> rows = new ArrayList<>();
        for (String line : screen.lines()) {
            boolean heading = line.startsWith(UiText.HEADING_PREFIX);
            String text = heading ? line.substring(UiText.HEADING_PREFIX.length()).toUpperCase(Locale.ROOT) : line;
            for (String piece : Panels.wrap(canvas, text, TEXT_WIDTH)) {
                rows.add(new Line(piece, heading ? Tint.TITLE : Tint.TEXT));
            }
        }
        boolean cut = rows.size() > MAX_ROWS;
        int shown = cut ? MAX_ROWS - 1 : rows.size();
        for (int i = 0; i < shown; i++) {
            canvas.text(rows.get(i).text(), BOX_X + PADDING, FIRST_ROW_Y + i * ROW_STEP, rows.get(i).tint());
        }
        if (cut) {
            canvas.text(MORE, BOX_X + PADDING, FIRST_ROW_Y + shown * ROW_STEP, Tint.DIM);
        }
        guide(canvas);
        canvas.textCentered(UiText.BACK_TO_MENU_HINT, GuiLayout.CENTER_X, BACK_HINT_Y, Tint.ACCENT);
    }

    private static void guide(GuiCanvas canvas) {
        for (int i = 0; i < GUIDE.size(); i++) {
            int x = GUIDE_X + i / GUIDE_ROWS * GUIDE_COLUMN;
            int y = GUIDE_Y + i % GUIDE_ROWS * GUIDE_STEP;
            canvas.sprite(GUIDE.get(i).sprite(), x, y, ICON_SIZE);
            canvas.text(GUIDE.get(i).name(), x + ICON_LABEL_X, y + ICON_LABEL_Y, Tint.TEXT);
        }
    }
}
