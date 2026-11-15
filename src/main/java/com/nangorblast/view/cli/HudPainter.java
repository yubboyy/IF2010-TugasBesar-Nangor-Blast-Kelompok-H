package com.nangorblast.view.cli;

import com.nangorblast.core.BombType;
import com.nangorblast.core.GameConstants;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Hud;

/**
 * Draws the HUD panel beside the map (C-03, F09.3): lives, score, time, selected bomb and the bomb
 * limits for Deeper, then Mantis's state and what is left before the exit opens. Every value is
 * written out in words or numbers as well as coloured.
 */
final class HudPainter {

    static final int HEIGHT = 12;

    private static final String BOSS_NAME = "MANTIS";
    private static final int TIME_BAR_CELLS = 12;
    private static final int SECONDS_PER_MINUTE = 60;
    private static final String HEART = "<3 ";
    private static final String NO_HEART = ".. ";

    private HudPainter() {
    }

    static void paint(TextCanvas canvas, int left, int top, GameSnapshot snapshot) {
        Hud hud = snapshot.hud();
        GameProgress progress = GameProgress.of(snapshot);
        int width = Layout.HUD_BOX_WIDTH;
        canvas.frame(left, top, width, HEIGHT, "DEEPER", Style.FRAME);
        int text = left + 2;
        lives(canvas, text, top + 1, hud);
        line(canvas, text, top + 2, "Score", String.format("%06d", hud.score()), Style.HUD_VALUE);
        time(canvas, text, top + 3, progress);
        bombType(canvas, text, top + 4, hud);
        line(canvas, text, top + 5, "Bombs", hud.bombCapacity() + " (max " + GameConstants.PLAYER_MAX_BOMB_CAPACITY
                + ")  Range " + hud.blastRange() + "/" + GameConstants.PLAYER_MAX_BLAST_RANGE, Style.HUD_VALUE);
        remote(canvas, text, top + 6, hud);
        canvas.horizontalEdge(left, top + 7, width, BOSS_NAME, Style.FRAME);
        boss(canvas, text, top + 8, progress);
        line(canvas, text, top + 9, "Enemy", progress.enemiesLeft() + " left", Style.HUD_VALUE);
        exit(canvas, text, top + 10, progress);
    }

    private static void lives(TextCanvas canvas, int column, int row, Hud hud) {
        label(canvas, column, row, "Lives");
        StringBuilder hearts = new StringBuilder();
        for (int life = 1; life <= GameConstants.PLAYER_MAX_LIVES; life++) {
            hearts.append(life <= hud.lives() ? HEART : NO_HEART);
        }
        canvas.write(column + Layout.HUD_LABEL_WIDTH, row, hearts.toString(), Style.ERROR);
        canvas.write(column + Layout.HUD_LABEL_WIDTH + hearts.length(), row,
                hud.lives() + "/" + GameConstants.PLAYER_MAX_LIVES, Style.HUD_VALUE);
    }

    private static void time(TextCanvas canvas, int column, int row, GameProgress progress) {
        int seconds = Math.max(0, progress.secondsLeft());
        String clock = String.format("%02d:%02d", seconds / SECONDS_PER_MINUTE, seconds % SECONDS_PER_MINUTE);
        line(canvas, column, row, "Time", clock, progress.isTimeLow() ? Style.ERROR : Style.HUD_VALUE);
        bar(canvas, column + Layout.HUD_LABEL_WIDTH + clock.length() + 1, row, seconds,
                progress.isTimeLow() ? Style.BAR_LOW : Style.BAR_FULL);
    }

    /** F02.3.3: the selected bomb type is always on screen; Remote is greyed out until it is unlocked. */
    private static void bombType(TextCanvas canvas, int column, int row, Hud hud) {
        label(canvas, column, row, "Type");
        int x = column + Layout.HUD_LABEL_WIDTH;
        for (BombType type : BombType.values()) {
            boolean selected = type == hud.selectedBomb();
            boolean locked = type == BombType.REMOTE && !hud.remoteUnlocked();
            String shown = selected ? "[" + type.displayName() + "]" : " " + type.displayName() + " ";
            canvas.write(x, row, shown, selected ? Style.SELECTED : locked ? Style.DIM : Style.HUD_VALUE);
            x += shown.length();
        }
    }

    private static void remote(TextCanvas canvas, int column, int row, Hud hud) {
        if (hud.remoteUnlocked()) {
            line(canvas, column, row, "Remote", "READY - Q detonates", Style.ACCENT);
        } else {
            line(canvas, column, row, "Remote", "locked (find an 'r')", Style.DIM);
        }
    }

    // F05.3.1: Mantis can only be hurt during its vulnerable window, so that state is spelled out.
    private static void boss(TextCanvas canvas, int column, int row, GameProgress progress) {
        if (!progress.bossAlive()) {
            line(canvas, column, row, "Mantis", "DEFEATED", Style.ACCENT);
        } else if (progress.bossVulnerable()) {
            line(canvas, column, row, "Mantis", "VULNERABLE - BOMB IT!", Style.BOSS_VULNERABLE);
        } else {
            line(canvas, column, row, "Mantis", "guarded", Style.DIM);
        }
    }

    private static void exit(TextCanvas canvas, int column, int row, GameProgress progress) {
        if (progress.isExitOpen()) {
            line(canvas, column, row, "Exit", "OPEN - reach the X!", Style.EXIT_OPEN);
        } else {
            line(canvas, column, row, "Exit", "locked", Style.DIM);
        }
    }

    private static void line(TextCanvas canvas, int column, int row, String label, String value, Style style) {
        label(canvas, column, row, label);
        canvas.write(column + Layout.HUD_LABEL_WIDTH, row, value, style);
    }

    private static void label(TextCanvas canvas, int column, int row, String label) {
        canvas.write(column, row, label, Style.HUD_LABEL);
    }

    /** "[######------]": how much of the 300 s game timer is left. */
    private static void bar(TextCanvas canvas, int column, int row, int secondsLeft, Style fill) {
        int max = GameConstants.GAME_DURATION_SECONDS;
        int filled = Math.round(TIME_BAR_CELLS * (float) Math.min(secondsLeft, max) / max);
        canvas.put(column, row, '[', Style.HUD_LABEL);
        for (int i = 0; i < TIME_BAR_CELLS; i++) {
            boolean full = i < filled;
            canvas.put(column + 1 + i, row, full ? '#' : '-', full ? fill : Style.BAR_EMPTY);
        }
        canvas.put(column + TIME_BAR_CELLS + 1, row, ']', Style.HUD_LABEL);
    }
}
