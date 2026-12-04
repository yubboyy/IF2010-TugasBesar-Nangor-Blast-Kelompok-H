package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.nangorblast.core.GameState;
import com.nangorblast.view.UiText;

/**
 * Draws the 2D layer of whichever {@link GuiScreen} is showing (G-06): the HUD, the menus, How to Play and the end
 * screen, with the Map Maker's panels in {@link MakerPainter}. The 3D picture under it is {@link Scene3d}.
 *
 * <p>The switch over the sealed screen type is checked by the compiler, so a new screen without a painter does
 * not build. Painters only read the immutable screen (MVC).
 */
final class ScreenPainter {

    private static final float MENU_BUTTON_HEIGHT = 54;
    private static final float MENU_STEP = 66;
    /** X-05: the score of a game in which a cheat worked is marked, so nobody takes it for a fair run. */
    static final String CHEATED_SCORE = "Cheat used - no win bonus";

    /** The level menu (X-05): the same buttons, 10 px further apart. */
    static final float LEVEL_STEP = MENU_STEP + 10;

    private ScreenPainter() {
    }

    /**
     * @param lit the menu button the arrows point at, or -1
     * @param time seconds of the window's clock, which keeps running during Pause, for movement in the menus
     * @param age seconds since this screen appeared, for the entrance
     */
    static void paint(GuiCanvas canvas, GuiScreen screen, AvatarLook look, int lit, float time, float age,
            boolean soundOn) {
        switch (screen) {
            case GuiScreen.Game game -> HudPainter.paint(canvas, game.snapshot(), look, time, true);
            case GuiScreen.Pause pause -> pause(canvas, pause, look, lit, age, soundOn);
            case GuiScreen.Menu menu -> menu(canvas, menu, look, lit, time, age);
            case GuiScreen.HowToPlay howToPlay -> howToPlay(canvas, howToPlay, age);
            case GuiScreen.GameOver over -> gameOver(canvas, over, time, age);
            case GuiScreen.Maker maker -> MakerPainter.paint(canvas, maker.frame(), lit, time, age);
            case GuiScreen.Blank blank -> { }
        }
        if (screen instanceof GuiScreen.Menu || screen instanceof GuiScreen.HowToPlay
                || screen instanceof GuiScreen.GameOver) {
            String keys = Widgets.windowKeys(soundOn);
            canvas.outlined(keys, GuiLayout.WIDTH - 14 - canvas.width(keys, Widgets.SMALL), 554, GuiPalette.MUTED,
                    GuiPalette.WHITE, Widgets.SMALL);
        }
    }

    /** The main menu (F09.1): the title, a 3D button per option, and the outfit picker under Deeper's podium. */
    private static void menu(GuiCanvas canvas, GuiScreen.Menu menu, AvatarLook look, int lit, float time, float age) {
        canvas.bubbleText(UiText.GAME_TITLE, GuiLayout.CENTER_X, 20, 10.5f, GuiPalette.RAINBOW, time, 0.25f);
        Widgets.pill(canvas, UiText.MENU_SUBTITLE, GuiLayout.CENTER_X, 92, 15, GuiPalette.SKY, GuiPalette.WHITE);

        float drop = Widgets.entrance(age);
        int options = menu.options().size();
        float x = 600;
        float width = 360;
        float top = 150 + drop;
        float step = menu.spacious() ? LEVEL_STEP : MENU_STEP;
        Widgets.buttons(canvas, menu.options(), x, top, width, MENU_BUTTON_HEIGHT, step, lit);
        float centre = x + width / 2;
        float below = top + options * step;
        canvas.centredOutlined(UiText.choiceHint(options) + " " + UiText.ARROWS_HINT, centre, below, GuiPalette.INK,
                GuiPalette.WHITE, Widgets.BODY);
        menu.error().ifPresent(error ->
                Widgets.pill(canvas, error, centre, below + 28, Widgets.BODY, GuiPalette.CORAL, GuiPalette.WHITE));

        float pickerX = 268;
        float pickerWidth = 300;
        float nudge = 3 * (float) Math.sin(time * 5);
        canvas.centredOutlined(UiText.OUTFIT_HINT, pickerX, 456, GuiPalette.INK, GuiPalette.WHITE, Widgets.BODY);
        canvas.block(pickerX - pickerWidth / 2, 482, pickerWidth, 50, 25, GuiPalette.CARD, 7, GuiCanvas.Look.RESTING);
        canvas.disc(pickerX - pickerWidth / 2 + 28, 507, 16, look.coat);
        canvas.icon(Icon.ARROW_LEFT, pickerX - pickerWidth / 2 + 46 - nudge, 494, 26);
        canvas.icon(Icon.ARROW_RIGHT, pickerX + pickerWidth / 2 - 38 + nudge, 494, 26);
        canvas.centred(look.title, pickerX + 12, Widgets.middle(507, Widgets.LABEL), GuiPalette.INK, Widgets.LABEL);
        canvas.centredOutlined(UiText.CREDITS, GuiLayout.CENTER_X, 554, GuiPalette.MUTED, GuiPalette.WHITE, Widgets.SMALL);
    }

    /** The pause menu (F09.5) over the darkened, frozen game, with every key listed under it. */
    private static void pause(GuiCanvas canvas, GuiScreen.Pause pause, AvatarLook look, int lit, float age,
            boolean soundOn) {
        pause.frozen().ifPresent(game -> HudPainter.paint(canvas, game.snapshot(), look, 0, false));
        canvas.scrim(0.5f);
        int options = pause.options().size();
        float height = 108 + options * 60 + 70;
        float y = (GuiLayout.HEIGHT - height) / 2 - 24 + Widgets.entrance(age);
        canvas.block(292, y, 440, height, 30, GuiPalette.CARD, 8, GuiCanvas.Look.RESTING);
        canvas.bubbleText(UiText.PAUSED_TITLE, GuiLayout.CENTER_X, y + 24, 9, GuiPalette.RAINBOW, 0, 0);
        Widgets.buttons(canvas, pause.options(), 332, y + 100, 360, 48, 60, lit);
        canvas.centred(UiText.choiceHint(options) + " " + UiText.ARROWS_HINT, GuiLayout.CENTER_X, y + height - 60,
                GuiPalette.MUTED, Widgets.SMALL + 1);
        canvas.centred(UiText.FROZEN_NOTE, GuiLayout.CENTER_X, y + height - 36, GuiPalette.MUTED, Widgets.SMALL + 1);
        boolean coop = pause.frozen().filter(game -> game.snapshot().secondPlayer().isPresent()).isPresent();
        float below = y + height + 16;
        if (coop) { // B04: one line of keys per player
            canvas.centredOutlined(UiText.KEYS_FIRST_PLAYER, GuiLayout.CENTER_X, below, GuiPalette.WHITE,
                    GuiPalette.OUTLINE, Widgets.BODY);
            below += 26;
            canvas.centredOutlined(UiText.KEYS_SECOND_PLAYER, GuiLayout.CENTER_X, below, GuiPalette.WHITE,
                    GuiPalette.OUTLINE, Widgets.BODY);
        } else {
            canvas.centredOutlined(UiText.KEYS, GuiLayout.CENTER_X, below, GuiPalette.WHITE, GuiPalette.OUTLINE,
                    Widgets.BODY);
        }
        canvas.centredOutlined(Widgets.windowKeys(soundOn), GuiLayout.CENTER_X, below + 26, GuiPalette.WHITE,
                GuiPalette.OUTLINE, Widgets.SMALL);
    }

    /** How to Play (F09.1.1), from the same config/how-to-play.txt the game has always used. */
    private static void howToPlay(GuiCanvas canvas, GuiScreen.HowToPlay screen, float age) {
        float y = 18 + Widgets.entrance(age);
        canvas.block(44, y, 936, 484, 30, GuiPalette.CARD, 8, GuiCanvas.Look.RESTING);
        canvas.centredOutlined(UiText.HOW_TO_PLAY_TITLE, GuiLayout.CENTER_X, y + 14, GuiPalette.WHITE, GuiPalette.SKY,
                Widgets.TITLE);
        List<Row> rows = new ArrayList<>();
        for (String line : screen.lines()) {
            boolean heading = line.startsWith(UiText.HEADING_PREFIX);
            String text = heading ? line.substring(UiText.HEADING_PREFIX.length()).toUpperCase(Locale.ROOT) : line;
            for (String piece : Widgets.wrap(canvas, text, Widgets.BODY - 1, 860)) {
                rows.add(new Row(piece, heading));
            }
        }
        int fits = 19;
        for (int i = 0; i < Math.min(rows.size(), fits); i++) {
            Row row = rows.get(i);
            String shown = i == fits - 1 && rows.size() > fits ? "..." : row.text();
            canvas.text(shown, 78, y + 58 + i * 22, row.heading() ? GuiPalette.GRAPE : GuiPalette.INK, Widgets.BODY - 1);
        }
        Widgets.pill(canvas, UiText.BACK_TO_MENU_HINT, GuiLayout.CENTER_X, 516, Widgets.BODY, GuiPalette.SUNNY,
                GuiPalette.INK);
    }

    private record Row(String text, boolean heading) {
    }

    /** The end screen with the final score, for WIN and for LOSE (F09.4, F08.1.6). */
    private static void gameOver(GuiCanvas canvas, GuiScreen.GameOver over, float time, float age) {
        boolean won = over.result() == GameState.WIN;
        canvas.bubbleText(won ? UiText.WIN_TITLE : UiText.LOSE_TITLE, GuiLayout.CENTER_X, 22, 12,
                won ? GuiPalette.RAINBOW : new int[] {GuiPalette.SKY, GuiPalette.GRAPE}, time, won ? 0.3f : 0.08f);
        Widgets.pill(canvas, won ? UiText.WIN_LINE : UiText.LOSE_LINE, GuiLayout.CENTER_X, 100, Widgets.BODY,
                GuiPalette.CARD, GuiPalette.INK);

        String score = String.valueOf(Math.max(0, over.finalScore()));
        float width = Math.max(270, GuiCanvas.bubbleWidth(score, 8) + 90);
        float y = 392 + Widgets.entrance(age);
        canvas.block(GuiLayout.CENTER_X - width / 2, y, width, 100, 28, GuiPalette.CARD, 8, GuiCanvas.Look.RESTING);
        canvas.centred(UiText.FINAL_SCORE_LABEL, GuiLayout.CENTER_X, y + 12, GuiPalette.MUTED, Widgets.BODY);
        if (over.cheated()) {
            Widgets.pill(canvas, CHEATED_SCORE, GuiLayout.CENTER_X, y - 40, Widgets.BODY, GuiPalette.CORAL,
                    GuiPalette.WHITE);
        }
        canvas.bubbleText(score, GuiLayout.CENTER_X, y + 42, 8, new int[] {GuiPalette.ORANGE}, time, 0.1f);
        Widgets.pill(canvas, UiText.END_SCREEN_HINT, GuiLayout.CENTER_X, 512 - 3 * Math.abs((float) Math.sin(time * 4)),
                Widgets.BODY, GuiPalette.SUNNY, GuiPalette.INK);
    }
}
