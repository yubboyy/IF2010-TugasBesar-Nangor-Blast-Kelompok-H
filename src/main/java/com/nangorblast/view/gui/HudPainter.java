package com.nangorblast.view.gui;

import com.badlogic.gdx.math.MathUtils;
import com.nangorblast.core.BombType;
import com.nangorblast.core.GameConstants;
import com.nangorblast.engine.CheatStatus;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Hud;
import com.nangorblast.input.Command;
import com.nangorblast.input.PlayerCommand;
import com.nangorblast.rules.Cheat;
import com.nangorblast.rules.Difficulty;
import com.nangorblast.view.GameProgress;
import com.nangorblast.view.UiText;
import com.nangorblast.view.gui.GuiCanvas.Look;

import java.util.Locale;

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

    static final String CHEAT_BADGE = "CHEAT";
    static final String CHEAT_TITLE = "Cheat code";
    static final String CHEAT_KEYS = "Enter: use    Esc: cancel";
    /** The badge sits 12 px under the score card: the card starts at y 10, is 46 tall and has a 6 px 3D edge. */
    static final float CHEAT_BADGE_Y = 10 + 46 + 6 + 12;

    private static final float CHEAT_ROW = 26;

    private static final float CHIP_HEIGHT = 44;
    private static final float COOP_CARD_WIDTH = 380;
    /** B04: next to each player's detonate key in the co-op card. */
    static final String DETONATE_LABEL = "detonate";
    private static final float CHIP_Y = BOTTOM + 10;

    private HudPainter() {
    }

    /** @param hints false while the pause menu covers the game, so no hint shows through it */
    static void paint(GuiCanvas canvas, GameSnapshot snapshot, AvatarLook look, float time, boolean hints) {
        Hud hud = snapshot.hud();
        GameProgress progress = GameProgress.of(snapshot);
        CheatStatus cheat = snapshot.cheat();
        if (snapshot.secondPlayer().isPresent()) {
            players(canvas, hud, snapshot.secondPlayer().get(), look);
        } else {
            player(canvas, hud, look);
        }
        clock(canvas, progress, time);
        if (!hud.level().isEmpty()) {
            level(canvas, hud.level());
        }
        score(canvas, hud.score());
        if (snapshot.secondPlayer().isPresent()) {
            bombTypes(canvas, hud, snapshot.secondPlayer().get(), look);
        } else {
            bombTypes(canvas, hud);
        }
        goals(canvas, progress, hud, time);
        if (cheat.used()) {
            cheatBadge(canvas);
        }
        if (hints && !cheat.typing()) {
            if (cheat.message().isPresent()) {
                cheatMessage(canvas, cheat.message().get(), cheat.accepted());
            } else {
                progress.hint().ifPresent(hint -> hint(canvas, hint, time));
            }
        }
        if (cheat.typing()) {
            cheatBox(canvas, cheat.typed(), time);
        }
    }

    /** Mantis' health left, for example "5/8". */
    static String bossHealth(Hud hud) {
        return hud.bossHealth() + "/" + hud.bossMaxHealth();
    }

    /** X-05: the level being played, 12 px under the clock, in the colour of its button in the level menu. */
    private static void level(GuiCanvas canvas, String level) {
        int index = Difficulty.labels().indexOf(level);
        int colour = index < 0 ? GuiPalette.GRAPE : GuiPalette.BUTTONS[index % GuiPalette.BUTTONS.length];
        Widgets.pill(canvas, level.toUpperCase(Locale.ROOT), GuiLayout.CENTER_X, CHEAT_BADGE_Y, 15, colour,
                GuiPalette.WHITE);
    }

    /** X-05: once a cheat worked, a red CHEAT tag under the score says this game is not a fair run. */
    private static void cheatBadge(GuiCanvas canvas) {
        Widgets.pill(canvas, CHEAT_BADGE, GuiLayout.WIDTH - 60, CHEAT_BADGE_Y, 15, GuiPalette.CORAL, GuiPalette.WHITE);
    }

    /** The answer to a code: green when it worked, red for an unknown code, in words either way. */
    private static void cheatMessage(GuiCanvas canvas, String message, boolean accepted) {
        Widgets.pill(canvas, message, GuiLayout.CENTER_X, BOTTOM - 52, 18,
                accepted ? GuiPalette.MINT_SOFT : GuiPalette.CORAL_SOFT, accepted ? GuiPalette.FOREST : GuiPalette.CORAL);
    }

    /**
     * The cheat box over the frozen board: what is typed with a blinking cursor, every code with what it does
     * (the codes that still fit the typed letters stay dark, the rest fade), and the two keys that end it.
     */
    private static void cheatBox(GuiCanvas canvas, String typed, float time) {
        canvas.scrim(0.45f);
        float width = 560;
        float height = 370;
        float x = GuiLayout.CENTER_X - width / 2;
        float y = (TOP + BOTTOM) / 2f - height / 2;
        Widgets.card(canvas, x, y, width, height);
        canvas.centred(CHEAT_TITLE, GuiLayout.CENTER_X, y + 14, GuiPalette.INK, 24);

        float fieldY = y + 52;
        canvas.block(x + 30, fieldY, width - 60, 46, 14, GuiPalette.SUNNY_SOFT, 3, Look.RESTING);
        boolean cursorOn = (int) (time * 2) % 2 == 0;
        canvas.centred(typed + (cursorOn ? "_" : " "), GuiLayout.CENTER_X, Widgets.middle(fieldY + 23, 24),
                GuiPalette.INK, 24);

        float rowY = y + 116;
        for (Cheat cheat : Cheat.values()) {
            boolean fits = cheat.code().startsWith(typed);
            canvas.text(cheat.code(), x + 44, rowY, fits ? GuiPalette.INK : GuiPalette.LOCKED, 16);
            canvas.text(cheat.description(), x + 214, rowY, fits ? GuiPalette.MUTED : GuiPalette.LOCKED, 15);
            rowY += CHEAT_ROW;
        }
        canvas.centred(CHEAT_KEYS, GuiLayout.CENTER_X, y + height - 34, GuiPalette.MUTED, 16);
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

    /**
     * B04: the same card holds both players, one row each, so the board does not move. Player 2 wears the
     * next outfit, as on the board. Every key badge is read from KeyBindings for that player, so the card
     * shows which key places a bomb and which one fires the Remote Bombs for each of them.
     */
    private static void players(GuiCanvas canvas, Hud first, Hud second, AvatarLook look) {
        canvas.block(12, 10, COOP_CARD_WIDTH, 46, 23, GuiPalette.CARD, 6, Look.RESTING);
        playerRow(canvas, first, look, 22, PlayerCommand.FIRST);
        playerRow(canvas, second, look.step(1), 44, PlayerCommand.SECOND);
    }

    private static void playerRow(GuiCanvas canvas, Hud hud, AvatarLook look, float centreY, int player) {
        canvas.disc(28, centreY, 8, look.coat);
        for (int life = 0; life < GameConstants.PLAYER_MAX_LIVES; life++) {
            canvas.icon(life < hud.lives() ? Icon.HEART : Icon.HEART_EMPTY, 42 + life * 19, centreY - 10, 20);
        }
        Widgets.smallKey(canvas, 156, centreY, UiText.keysFor(player, Command.PLACE_BOMB), GuiPalette.INK);
        canvas.icon(Icon.BOMB, 167, centreY - 10, 20);
        canvas.text(hud.bombCapacity() + "/" + GameConstants.PLAYER_MAX_BOMB_CAPACITY, 190, Widgets.middle(centreY, 14),
                GuiPalette.INK, 14);
        canvas.icon(Icon.FLAME, 222, centreY - 10, 20);
        canvas.text(hud.blastRange() + "/" + GameConstants.PLAYER_MAX_BLAST_RANGE, 245, Widgets.middle(centreY, 14),
                GuiPalette.INK, 14);
        boolean remote = hud.remoteUnlocked();
        Widgets.smallKey(canvas, 292, centreY, UiText.keysFor(player, Command.DETONATE),
                remote ? GuiPalette.INK : GuiPalette.LOCKED);
        canvas.text(DETONATE_LABEL, 306, Widgets.middle(centreY, 13), remote ? GuiPalette.INK : GuiPalette.MUTED, 13);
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

    /**
     * B04: the same three chips, each with both players' keys. A key gets a ring in its player's outfit colour
     * when that player has picked this bomb, so both choices show at once; a chip stands up when anyone picked
     * it. Remote is grey for a player who has not found the Remote Detonator, and locked only when neither has.
     */
    private static void bombTypes(GuiCanvas canvas, Hud first, Hud second, AvatarLook look) {
        float width = 0;
        for (BombType type : BombType.values()) {
            width = Math.max(width, 92 + canvas.width(type.displayName(), 17) + 16);
        }
        float x = 12;
        for (BombType type : BombType.values()) {
            boolean firstChose = type == first.selectedBomb();
            boolean secondChose = type == second.selectedBomb();
            boolean firstLocked = type == BombType.REMOTE && !first.remoteUnlocked();
            boolean secondLocked = type == BombType.REMOTE && !second.remoteUnlocked();
            boolean chosen = firstChose || secondChose;
            boolean locked = firstLocked && secondLocked;
            Look shown = chosen ? Look.LIT : locked ? Look.OFF : Look.RESTING;
            canvas.block(x, CHIP_Y, width, CHIP_HEIGHT, 18, chosen ? GuiPalette.SUNNY_SOFT : GuiPalette.CARD, 6, shown); // soft, so the rings show
            float centreY = (chosen ? CHIP_Y - GuiCanvas.LIFT : CHIP_Y) + CHIP_HEIGHT / 2;
            if (firstChose) { // a ring in the outfit's colour; the key itself stays dark so its letter reads
                chosenRing(canvas, x + 21, centreY, look.coat);
            }
            Widgets.key(canvas, x + 21, centreY, keyOf(type, PlayerCommand.FIRST), firstLocked);
            if (secondChose) {
                chosenRing(canvas, x + 50, centreY, look.step(1).coat);
            }
            Widgets.key(canvas, x + 50, centreY, keyOf(type, PlayerCommand.SECOND), secondLocked);
            canvas.disc(x + 77, centreY, 9, locked ? GuiPalette.LOCKED : bombColour(type));
            canvas.disc(x + 74, centreY - 3, 3, 0xFFFFFFC0);
            canvas.text(type.displayName(), x + 92, Widgets.middle(centreY, 17), locked ? GuiPalette.MUTED : GuiPalette.INK, 17);
            if (locked) {
                canvas.icon(Icon.LOCK, x + 64, centreY - 13, 25);
            }
            x += width + 8;
        }
    }

    /**
     * The ring around a key that a player has picked, in that player's outfit colour. A white gap sits between
     * the ring and the dark key, so a dark outfit (the Penguin) still shows as a ring and not as a bigger key.
     */
    private static void chosenRing(GuiCanvas canvas, float centreX, float centreY, int coat) {
        canvas.disc(centreX, centreY, 17, coat);
        canvas.disc(centreX, centreY, 14.5f, GuiPalette.WHITE);
    }

    private static String keyOf(BombType type, int player) {
        return UiText.keysFor(player, selectCommand(type));
    }

    private static Command selectCommand(BombType type) {
        return switch (type) {
            case NORMAL -> Command.SELECT_NORMAL_BOMB;
            case PUMPED -> Command.SELECT_PUMPED_BOMB;
            case REMOTE -> Command.SELECT_REMOTE_BOMB;
        };
    }

    /** What is left: enemies, Mantis (its vulnerable window spelled out, F05.3.1) and the exit. */
    private static void goals(GuiCanvas canvas, GameProgress progress, Hud hud, float time) {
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
        if (progress.bossAlive() && hud.bossMaxHealth() > 0) { // X-05: health left, so every hit visibly counts
            boss = (vulnerable ? "Bomb Mantis! " : "Mantis ") + bossHealth(hud); // as short as before: no overlap
        }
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
