package com.nangorblast.view.gui;

import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameConstants;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Hud;
import com.nangorblast.engine.Sprite;
import com.nangorblast.view.GameProgress;
import com.nangorblast.view.UiText;

/**
 * The panel beside the map (G-03, F09.3): the same values as the CLI's HUD, in the same order.
 * Every state is written in words as well as coloured (doc/DESIGN.md).
 */
final class HudPanel {

    static final int TIME_BAR_WIDTH = 128;

    private static final int LABEL_X = GuiLayout.PANEL_X + GuiLayout.MARGIN;
    private static final int VALUE_X = LABEL_X + 72;
    private static final int LINE_HEIGHT = 18;

    private static final int LIVES_Y = GuiLayout.PANEL_Y + 16;
    private static final int HEART_SIZE = 2 * SpriteArt.SIZE;
    private static final int HEART_STEP = 34;
    private static final int LIVES_TEXT_X = 966;
    private static final int BESIDE_HEARTS = (HEART_SIZE - LINE_HEIGHT) / 2;

    private static final int SCORE_Y = LIVES_Y + 40;
    private static final int TIME_Y = SCORE_Y + GuiLayout.ROW;
    private static final int TIME_BAR_X = VALUE_X + 56;
    private static final int TIME_BAR_HEIGHT = 12;
    private static final int TYPE_Y = TIME_Y + GuiLayout.ROW;
    private static final int TYPE_GAP = 16;
    private static final int HIGHLIGHT_PADDING = 4;
    private static final int BOMBS_Y = TYPE_Y + GuiLayout.ROW;
    private static final int REMOTE_Y = BOMBS_Y + GuiLayout.ROW;
    private static final int DIVIDER_Y = REMOTE_Y + 36;
    private static final int BOSS_Y = DIVIDER_Y + 16;
    private static final int ENEMY_Y = BOSS_Y + GuiLayout.ROW;
    private static final int EXIT_Y = ENEMY_Y + GuiLayout.ROW;
    private static final int AVATAR_SIZE = 4 * AvatarArt.SIZE;
    private static final int AVATARS_Y = EXIT_Y + 60;
    private static final int MANTIS_X = GuiLayout.PANEL_X + GuiLayout.PANEL_WIDTH - GuiLayout.MARGIN - AVATAR_SIZE;

    private HudPanel() {
    }

    static void paint(GuiCanvas canvas, GameSnapshot snapshot) {
        Hud hud = snapshot.hud();
        GameProgress progress = GameProgress.of(snapshot);
        Panels.titledFrame(canvas, GuiLayout.PANEL_X, GuiLayout.PANEL_Y, GuiLayout.PANEL_WIDTH, GuiLayout.PANEL_HEIGHT,
                "DEEPER");
        lives(canvas, hud);
        line(canvas, SCORE_Y, "Score", UiText.score(hud.score()), Tint.HUD_VALUE);
        time(canvas, progress);
        bombType(canvas, hud);
        line(canvas, BOMBS_Y, "Bombs", hud.bombCapacity() + " (max " + GameConstants.PLAYER_MAX_BOMB_CAPACITY
                + ")  Range " + hud.blastRange() + "/" + GameConstants.PLAYER_MAX_BLAST_RANGE, Tint.HUD_VALUE);
        line(canvas, REMOTE_Y, "Remote", hud.remoteUnlocked() ? UiText.REMOTE_READY : UiText.REMOTE_LOCKED,
                hud.remoteUnlocked() ? Tint.ACCENT : Tint.DIM);

        Panels.divider(canvas, GuiLayout.PANEL_X, DIVIDER_Y, GuiLayout.PANEL_WIDTH, "MANTIS");
        boss(canvas, progress);
        line(canvas, ENEMY_Y, "Enemy", progress.enemiesLeft() + " left", Tint.HUD_VALUE);
        line(canvas, EXIT_Y, "Exit", progress.isExitOpen() ? UiText.EXIT_OPEN : UiText.EXIT_LOCKED,
                progress.isExitOpen() ? Tint.VICTORY : Tint.DIM);
        canvas.avatar(deeperFace(snapshot), LABEL_X, AVATARS_Y, AVATAR_SIZE);
        canvas.avatar(mantisFace(progress), MANTIS_X, AVATARS_Y, AVATAR_SIZE);
    }

    private static AvatarId deeperFace(GameSnapshot snapshot) {
        if (snapshot.hud().lives() <= 0) {
            return AvatarId.DEEPER_DOWN;
        }
        boolean hurt = snapshot.sprites().stream().anyMatch(sprite ->
                sprite.kind() == EntityKind.PLAYER && sprite.variant().equals(Sprite.INVULNERABLE));
        return hurt ? AvatarId.DEEPER_HURT : AvatarId.DEEPER;
    }

    private static AvatarId mantisFace(GameProgress progress) {
        if (!progress.bossAlive()) {
            return AvatarId.MANTIS_DEFEATED;
        }
        return progress.bossVulnerable() ? AvatarId.MANTIS_VULNERABLE : AvatarId.MANTIS;
    }

    private static void lives(GuiCanvas canvas, Hud hud) {
        canvas.text("Lives", LABEL_X, LIVES_Y + BESIDE_HEARTS, Tint.HUD_LABEL);
        for (int life = 0; life < GameConstants.PLAYER_MAX_LIVES; life++) {
            canvas.sprite(life < hud.lives() ? SpriteId.HEART_FULL : SpriteId.HEART_EMPTY,
                    VALUE_X + life * HEART_STEP, LIVES_Y, HEART_SIZE);
        }
        canvas.text(hud.lives() + "/" + GameConstants.PLAYER_MAX_LIVES, LIVES_TEXT_X, LIVES_Y + BESIDE_HEARTS,
                Tint.HUD_VALUE);
    }

    private static void time(GuiCanvas canvas, GameProgress progress) {
        int seconds = Math.max(0, progress.secondsLeft());
        boolean low = progress.isTimeLow();
        line(canvas, TIME_Y, "Time", UiText.clock(seconds), low ? Tint.ERROR : Tint.HUD_VALUE);
        int barY = TIME_Y + (LINE_HEIGHT - TIME_BAR_HEIGHT) / 2;
        canvas.fill(TIME_BAR_X, barY, TIME_BAR_WIDTH, TIME_BAR_HEIGHT, Tint.BAR_EMPTY);
        int full = GameConstants.GAME_DURATION_SECONDS;
        int filled = TIME_BAR_WIDTH * Math.min(seconds, full) / full;
        if (filled > 0) {
            canvas.fill(TIME_BAR_X, barY, filled, TIME_BAR_HEIGHT, low ? Tint.BAR_LOW : Tint.BAR_FULL);
        }
    }

    /** F02.3.3: the selected type is always visible; Remote is greyed out until it is unlocked. */
    private static void bombType(GuiCanvas canvas, Hud hud) {
        canvas.text("Type", LABEL_X, TYPE_Y, Tint.HUD_LABEL);
        int x = VALUE_X;
        for (BombType type : BombType.values()) {
            String name = type.displayName();
            int width = canvas.textWidth(name);
            boolean locked = type == BombType.REMOTE && !hud.remoteUnlocked();
            Tint tint = locked ? Tint.DIM : Tint.HUD_VALUE;
            if (type == hud.selectedBomb()) {
                canvas.fill(x - HIGHLIGHT_PADDING, TYPE_Y, width + 2 * HIGHLIGHT_PADDING, LINE_HEIGHT, Tint.SELECTED);
                tint = Tint.SELECTED_TEXT;
            }
            canvas.text(name, x, TYPE_Y, tint);
            x += width + TYPE_GAP;
        }
    }

    // F05.3.1: Mantis can only be hurt during its vulnerable window, so that state is spelled out.
    private static void boss(GuiCanvas canvas, GameProgress progress) {
        if (!progress.bossAlive()) {
            line(canvas, BOSS_Y, "Mantis", UiText.BOSS_DEFEATED, Tint.ACCENT);
        } else if (progress.bossVulnerable()) {
            line(canvas, BOSS_Y, "Mantis", UiText.BOSS_VULNERABLE, Tint.ACCENT);
        } else {
            line(canvas, BOSS_Y, "Mantis", UiText.BOSS_GUARDED, Tint.DIM);
        }
    }

    private static void line(GuiCanvas canvas, int y, String label, String value, Tint tint) {
        canvas.text(label, LABEL_X, y, Tint.HUD_LABEL);
        canvas.text(value, VALUE_X, y, tint);
    }
}
