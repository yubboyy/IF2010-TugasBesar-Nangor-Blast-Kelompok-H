package com.nangorblast.view.gui;

import com.badlogic.gdx.math.MathUtils;
import com.nangorblast.core.BombType;
import com.nangorblast.core.GameConstants;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Hud;
import com.nangorblast.input.Command;
import com.nangorblast.view.GameProgress;
import com.nangorblast.view.UiText;
import com.nangorblast.view.gui.GuiCanvas.Look;

/**
 * The HUD around the 3D board while playing (F09.3 "Print Map", F02.3.3): Deeper's card with hearts, bombs and
 * blast range at the top left, the clock in the middle, the score on the right, the three bomb types with their
 * keys at the bottom left, and what is left to do at the bottom right. Every state is said in words or shapes
 * as well as colour. It only reads the snapshot (MVC).
 */
final class HudPainter {

    /** The board stays between these rows of the reference window; {@link Scene3d} frames its camera to them. */
    static final int TOP = 64;
    static final int BOTTOM = 514;
    static final float BOARD_TOP = 1 - 2f * TOP / GuiLayout.HEIGHT;
    static final float BOARD_BOTTOM = 1 - 2f * BOTTOM / GuiLayout.HEIGHT;

    private static final float CHIP_HEIGHT = 44;
    private static final float CHIP_Y = BOTTOM + 10;

    private HudPainter() {
    }

    /** @param hints false while the pause menu covers the game, so no hint shows through it */
    static void paint(GuiCanvas canvas, GameSnapshot snapshot, AvatarLook look, float time, boolean hints) {
        Hud hud = snapshot.hud();
        GameProgress progress = GameProgress.of(snapshot);
        player(canvas, hud, look);
        clock(canvas, progress, time);
        score(canvas, hud.score());
        bombTypes(canvas, hud);
        goals(canvas, progress, time);
        if (hints) {
            progress.hint().ifPresent(hint -> hint(canvas, hint, time));
        }
    }

    /** Hearts for lives (a full and an empty heart differ in shape and brightness), bombs with their key, range. */
    private static void player(GuiCanvas canvas, Hud hud, AvatarLook look) {
        canvas.block(12, 10, 352, 46, 23, GuiPalette.CARD, 6, Look.RESTING);
        canvas.disc(32, 33, 13, look.coat);
        for (int life = 0; life < GameConstants.PLAYER_MAX_LIVES; life++) {
            canvas.icon(life < hud.lives() ? Icon.HEART : Icon.HEART_EMPTY, 48 + life * 27, 16, 34);
        }
        Widgets.key(canvas, 202, 33, UiText.keysFor(Command.PLACE_BOMB), false);
        canvas.icon(Icon.BOMB, 216, 16, 32);
        canvas.text(hud.bombCapacity() + "/" + GameConstants.PLAYER_MAX_BOMB_CAPACITY, 249, Widgets.middle(33, 18),
                GuiPalette.INK, 18);
        canvas.icon(Icon.FLAME, 290, 15, 32);
        canvas.text(hud.blastRange() + "/" + GameConstants.PLAYER_MAX_BLAST_RANGE, 322, Widgets.middle(33, 18),
                GuiPalette.INK, 18);
    }

    private static void clock(GuiCanvas canvas, GameProgress progress, float time) {
        boolean low = progress.isTimeLow();
        String shown = UiText.clock(progress.secondsLeft());
        float cell = 5f;
        float digits = GuiCanvas.bubbleWidth(shown, cell);
        float width = 54 + digits + 24;
        float x = GuiLayout.CENTER_X - width / 2;
        float hop = low ? 2 * Math.abs(MathUtils.sin(time * 6)) : 0;
        canvas.block(x, 8 - hop, width, 48, 24, low ? GuiPalette.CORAL_SOFT : GuiPalette.CARD, 6, Look.RESTING);
        canvas.icon(Icon.CLOCK, x + 9, 12 - hop, 40);
        canvas.roundText(shown, x + 54 + digits / 2, 19 - hop, cell, low ? GuiPalette.CORAL : GuiPalette.INK);
    }

    private static void score(GuiCanvas canvas, int score) {
        String digits = UiText.score(Math.max(0, score));
        float cell = 4.4f;
        float width = 56 + GuiCanvas.bubbleWidth(digits, cell) + 22;
        float x = GuiLayout.WIDTH - 12 - width;
        canvas.block(x, 10, width, 46, 23, GuiPalette.CARD, 6, Look.RESTING);
        canvas.icon(Icon.STAR, x + 8, 12, 42);
        canvas.roundText(digits, x + 56 + GuiCanvas.bubbleWidth(digits, cell) / 2, 22, cell, GuiPalette.ORANGE);
    }

    /** F02.3.3: the chosen type stands up and glows, each chip shows its key, Remote is locked until found. */
    private static void bombTypes(GuiCanvas canvas, Hud hud) {
        float width = 0;
        for (BombType type : BombType.values()) { // one width for all three, made for the longest name in this font
            width = Math.max(width, 62 + canvas.width(type.displayName(), 17) + 16);
        }
        float x = 12;
        for (BombType type : BombType.values()) {
            boolean chosen = type == hud.selectedBomb();
            boolean locked = type == BombType.REMOTE && !hud.remoteUnlocked();
            Look look = chosen ? Look.LIT : locked ? Look.OFF : Look.RESTING;
            canvas.block(x, CHIP_Y, width, CHIP_HEIGHT, 18, chosen ? GuiPalette.SUNNY : GuiPalette.CARD, 6, look);
            float centreY = (chosen ? CHIP_Y - GuiCanvas.LIFT : CHIP_Y) + CHIP_HEIGHT / 2;
            Widgets.key(canvas, x + 21, centreY, keyOf(type), locked);
            canvas.disc(x + 47, centreY, 9, locked ? GuiPalette.LOCKED : bombColour(type));
            canvas.disc(x + 44, centreY - 3, 3, 0xFFFFFFC0);
            canvas.text(type.displayName(), x + 62, Widgets.middle(centreY, 17), locked ? GuiPalette.MUTED : GuiPalette.INK, 17);
            if (locked) {
                canvas.icon(Icon.LOCK, x + 35, centreY - 13, 25);
            }
            x += width + 8;
        }
    }

    /** What is left: enemies, Mantis (its vulnerable window spelled out, F05.3.1) and the exit. */
    private static void goals(GuiCanvas canvas, GameProgress progress, float time) {
        float right = GuiLayout.WIDTH - 12;
        boolean open = progress.isExitOpen();
        String exit = open ? "Exit open!" : "Exit locked";
        float exitWidth = 48 + canvas.width(exit, 17) + 16;
        float exitX = right - exitWidth;
        canvas.block(exitX, CHIP_Y, exitWidth, CHIP_HEIGHT, 18, open ? GuiPalette.MINT_SOFT : GuiPalette.CARD, 6,
                open ? Look.LIT : Look.RESTING);
        float exitY = (open ? CHIP_Y - GuiCanvas.LIFT : CHIP_Y) + CHIP_HEIGHT / 2;
        canvas.icon(open ? Icon.DOOR_OPEN : Icon.DOOR, exitX + 8, exitY - 16, 32);
        canvas.text(exit, exitX + 48, Widgets.middle(exitY, 17), open ? GuiPalette.FOREST : GuiPalette.MUTED, 17);

        boolean vulnerable = progress.bossAlive() && progress.bossVulnerable();
        String boss = !progress.bossAlive() ? "Mantis beaten" : vulnerable ? "Bomb Mantis now!" : "Mantis guarded";
        float bossWidth = 48 + canvas.width(boss, 17) + 16;
        float bossX = exitX - 10 - bossWidth;
        float hop = vulnerable ? 3 * Math.abs(MathUtils.sin(time * 8)) : 0;
        canvas.block(bossX, CHIP_Y - hop, bossWidth, CHIP_HEIGHT, 18, vulnerable ? GuiPalette.SUNNY : GuiPalette.CARD, 6,
                Look.RESTING);
        float bossY = CHIP_Y - hop + CHIP_HEIGHT / 2;
        canvas.icon(Icon.CROWN, bossX + 8, bossY - 16, 32);
        canvas.text(boss, bossX + 48, Widgets.middle(bossY, 17), GuiPalette.INK, 17);

        String enemies = progress.enemiesLeft() + " left";
        float enemyWidth = 48 + canvas.width(enemies, 17) + 16;
        float enemyX = bossX - 10 - enemyWidth;
        canvas.block(enemyX, CHIP_Y, enemyWidth, CHIP_HEIGHT, 18, GuiPalette.CARD, 6, Look.RESTING);
        canvas.icon(Icon.BLOB, enemyX + 8, CHIP_Y + CHIP_HEIGHT / 2 - 16, 32);
        canvas.text(enemies, enemyX + 48, Widgets.middle(CHIP_Y + CHIP_HEIGHT / 2, 17), GuiPalette.INK, 17);
    }

    /** The most urgent hint, in a bouncing yellow pill above the chips. */
    private static void hint(GuiCanvas canvas, String hint, float time) {
        Widgets.pill(canvas, hint, GuiLayout.CENTER_X, BOTTOM - 52 - 3 * Math.abs(MathUtils.sin(time * 5)), 18,
                GuiPalette.SUNNY, GuiPalette.INK);
    }

    private static String keyOf(BombType type) {
        return UiText.keysFor(switch (type) {
            case NORMAL -> Command.SELECT_NORMAL_BOMB;
            case PUMPED -> Command.SELECT_PUMPED_BOMB;
            case REMOTE -> Command.SELECT_REMOTE_BOMB;
        });
    }

    private static int bombColour(BombType type) {
        return switch (type) {
            case NORMAL -> 0x2E3354FF;
            case PUMPED -> 0xF25C54FF;
            case REMOTE -> 0x3A86FFFF;
        };
    }
}
