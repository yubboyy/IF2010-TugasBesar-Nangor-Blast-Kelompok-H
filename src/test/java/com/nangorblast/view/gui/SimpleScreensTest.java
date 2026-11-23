package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.ConfigException;
import com.nangorblast.core.GameState;
import com.nangorblast.view.UiText;
import com.nangorblast.view.cli.HowToPlayText;
import com.nangorblast.view.cli.TestSnapshots;
import com.nangorblast.view.gui.RecordingCanvas.Kind;
import com.nangorblast.view.gui.RecordingCanvas.Op;

/** G-03: main menu and How to Play (F09.1), pause (F09.5) and the end screen (F09.4) in the GUI. */
class SimpleScreensTest {

    private static final List<String> MENU = List.of("Start Game", "How to Play", "Map Maker", "Exit");
    private static final List<String> PAUSE = List.of("Resume", "Restart", "Back to main menu");

    // ---- main menu --------------------------------------------------------------------------------

    @Test
    void everyScreenStartsByClearingTheWindow() {
        Op first = paint(new GuiScreen.Menu(MENU, Optional.empty())).ops.get(0);

        assertEquals(new Op(Kind.FILL, "", null, 0, 0, GuiLayout.WIDTH, GuiLayout.HEIGHT, Tint.BACKGROUND), first);
    }

    @Test
    void menu_drawsTheGameTitleInBlockLetters() {
        Op title = paint(new GuiScreen.Menu(MENU, Optional.empty())).blockText(UiText.GAME_TITLE);

        assertEquals(Tint.TITLE, title.tint());
        assertEquals(GuiLayout.WIDTH / 2, title.x());
    }

    @Test
    void menu_listsEveryOptionWithItsNumberOnTheSameRow() {
        RecordingCanvas canvas = paint(new GuiScreen.Menu(MENU, Optional.empty()));

        int previousRow = -1;
        for (int i = 0; i < MENU.size(); i++) {
            Op number = canvas.text("[" + (i + 1) + "]");
            Op label = canvas.text(MENU.get(i));
            assertEquals(number.y(), label.y(), MENU.get(i));
            assertTrue(number.x() < label.x(), MENU.get(i));
            assertTrue(number.y() > previousRow, "options go down the screen");
            previousRow = number.y();
        }
    }

    @Test
    void menu_showsHowToChooseSubtitleAndCredits() {
        RecordingCanvas canvas = paint(new GuiScreen.Menu(MENU, Optional.empty()));

        assertEquals(Tint.DIM, canvas.text("Press 1, 2, 3 or 4 to choose").tint());
        assertTrue(canvas.hasText(UiText.MENU_SUBTITLE));
        assertTrue(canvas.hasText(UiText.MENU_TAGLINE));
        assertTrue(canvas.hasText(UiText.CREDITS));
    }

    @Test
    void menu_showsTheErrorInRedOnlyAfterAnInvalidChoice() {
        RecordingCanvas withError = paint(new GuiScreen.Menu(MENU, Optional.of("'9' is not a menu option. Press 1-4.")));
        RecordingCanvas without = paint(new GuiScreen.Menu(MENU, Optional.empty()));

        assertEquals(Tint.ERROR, withError.text("'9' is not a menu option. Press 1-4.").tint());
        assertTrue(without.ops.stream().noneMatch(op -> op.tint() == Tint.ERROR));
    }

    @Test
    void menu_staysInsideTheWindow() {
        paint(new GuiScreen.Menu(MENU, Optional.of("'9' is not a menu option. Press 1-4."))).assertInsideWindow();
    }

    @Test
    void menu_showsDeeperAndMantisEitherSideWithoutCoveringWords() {
        RecordingCanvas canvas = paint(new GuiScreen.Menu(MENU, Optional.of("'9' is not a menu option. Press 1-4.")));

        List<Op> portraits = canvas.ofKind(Kind.AVATAR);
        assertEquals(List.of(AvatarId.DEEPER, AvatarId.MANTIS), canvas.avatars());
        assertTrue(portraits.get(0).right() < GuiLayout.CENTER_X && portraits.get(1).left() > GuiLayout.CENTER_X);
        canvas.assertClearOfWords(portraits);
    }

    // ---- how to play ------------------------------------------------------------------------------

    @Test
    void howToPlay_headingsAreUppercaseTitlesAboveTheirText() {
        RecordingCanvas canvas = paint(new GuiScreen.HowToPlay(List.of("## Goal", "Defeat everyone.")));

        Op heading = canvas.text("GOAL");
        Op body = canvas.text("Defeat everyone.");
        assertEquals(Tint.TITLE, heading.tint());
        assertEquals(Tint.TEXT, body.tint());
        assertTrue(heading.y() < body.y());
        assertEquals(Tint.ACCENT, canvas.text(UiText.BACK_TO_MENU_HINT).tint());
        assertTrue(canvas.hasText(UiText.HOW_TO_PLAY_TITLE));
    }

    @Test
    void howToPlay_tooManyLinesEndWithAnEllipsisInsteadOfOverflowing() {
        RecordingCanvas canvas = paint(new GuiScreen.HowToPlay(Collections.nCopies(60, "line")));

        assertTrue(canvas.hasText("..."));
        canvas.assertInsideWindow();
        int hintRow = canvas.text(UiText.BACK_TO_MENU_HINT).y();
        assertTrue(canvas.ops.stream().filter(op -> op.text().equals("line")).allMatch(op -> op.y() < hintRow));
    }

    @Test
    void howToPlay_realConfigTextIsShownCompletely() throws ConfigException {
        List<String> lines = HowToPlayText.load(Path.of("config", "how-to-play.txt"));

        RecordingCanvas canvas = paint(new GuiScreen.HowToPlay(lines));

        assertFalse(canvas.hasText("..."), "the page was cut off");
        assertTrue(canvas.hasText("Defeat all 5 Normal Enemies and Mantis, then reach the exit X within 300 s."));
        canvas.assertInsideWindow();
    }

    @Test
    void howToPlay_thePictureGuideNamesWhatTheMapShowsWithoutCoveringTheText() throws ConfigException {
        RecordingCanvas canvas = paint(new GuiScreen.HowToPlay(HowToPlayText.load(Path.of("config", "how-to-play.txt"))));

        for (SpriteId id : List.of(SpriteId.PLAYER, SpriteId.ENEMY, SpriteId.ENEMY_CHASING, SpriteId.HATCHLING,
                SpriteId.BOSS, SpriteId.BOSS_VULNERABLE, SpriteId.WARNING, SpriteId.BOMB_NORMAL, SpriteId.BOMB_PUMPED,
                SpriteId.BOMB_REMOTE, SpriteId.BLOCK_DESTRUCTIBLE, SpriteId.BLOCK_REINFORCED, SpriteId.ICE,
                SpriteId.EXIT_OPEN, SpriteId.POWER_BOMB_UP, SpriteId.POWER_FIRE_UP, SpriteId.POWER_SPEED_UP,
                SpriteId.POWER_REMOTE, SpriteId.POWER_HEART)) {
            assertEquals(1, canvas.sprites(id).size(), id + " is not explained");
        }
        assertTrue(canvas.hasText("Hatchling") && canvas.hasText("Speed Up"), canvas.texts().toString());
        canvas.assertClearOfWords(canvas.ofKind(Kind.SPRITE));
        canvas.assertInsideWindow();
    }

    // ---- pause ------------------------------------------------------------------------------------

    @Test
    void pause_drawsTheFrozenGameThenDarkensItThenTheMenu() {
        GuiScreen.Game game = new GuiScreen.Game(TestSnapshots.whiteGlacierAtStart(), "White Glacier");

        RecordingCanvas canvas = paint(new GuiScreen.Pause(PAUSE, Optional.of(game)));

        int firstSprite = canvas.indexOf(canvas.ofKind(Kind.SPRITE).get(0));
        int scrim = canvas.indexOf(canvas.ofKind(Kind.SCRIM).get(0));
        int firstOption = canvas.indexOf(canvas.text("[1]"));
        assertTrue(firstSprite < scrim, "the frozen game is drawn before it is darkened");
        assertTrue(scrim < firstOption, "the menu is drawn on top of the darkened game");
        assertEquals(1, canvas.ofKind(Kind.SCRIM).size());
    }

    @Test
    void pause_withoutAFrameYetShowsOnlyTheMenu() {
        RecordingCanvas canvas = paint(new GuiScreen.Pause(PAUSE, Optional.empty()));

        assertEquals(List.of(), canvas.ofKind(Kind.SCRIM));
        assertEquals(List.of(), canvas.ofKind(Kind.SPRITE));
        assertTrue(canvas.hasText("Resume"));
    }

    @Test
    void pause_listsTheOptionsAndSaysTheGameIsFrozen() {
        RecordingCanvas canvas = paint(new GuiScreen.Pause(PAUSE, Optional.empty()));

        assertEquals(Tint.TITLE, canvas.blockText(UiText.PAUSED_TITLE).tint());
        for (int i = 0; i < PAUSE.size(); i++) {
            assertEquals(canvas.text("[" + (i + 1) + "]").y(), canvas.text(PAUSE.get(i)).y());
        }
        assertTrue(canvas.hasText("Press 1, 2 or 3 to choose"));
        assertEquals(Tint.ACCENT, canvas.text(UiText.FROZEN_NOTE).tint());
        canvas.assertInsideWindow();
    }

    // ---- game over --------------------------------------------------------------------------------

    @Test
    void gameOver_winShowsTheGreenBannerAndTheScore() {
        RecordingCanvas canvas = paint(new GuiScreen.GameOver(GameState.WIN, 1850));

        assertEquals(Tint.VICTORY, canvas.blockText(UiText.WIN_TITLE).tint());
        assertEquals(Tint.ACCENT, canvas.blockText("1850").tint());
        assertTrue(canvas.hasText(UiText.WIN_LINE));
        assertTrue(canvas.hasText(UiText.FINAL_SCORE_LABEL));
        assertEquals(Tint.ACCENT, canvas.text(UiText.END_SCREEN_HINT).tint());
    }

    @Test
    void gameOver_loseShowsTheRedBannerAndStillTheScore() {
        RecordingCanvas canvas = paint(new GuiScreen.GameOver(GameState.LOSE, 300));

        assertEquals(Tint.ERROR, canvas.blockText(UiText.LOSE_TITLE).tint());
        assertTrue(canvas.hasText(UiText.LOSE_LINE));
        assertEquals(Tint.ACCENT, canvas.blockText("300").tint());
    }

    @Test
    void gameOver_aNegativeScoreIsShownAsZero() {
        assertEquals(Tint.ACCENT, paint(new GuiScreen.GameOver(GameState.LOSE, -5)).blockText("0").tint());
    }

    @Test
    void gameOver_aSixDigitScoreStillFits() {
        paint(new GuiScreen.GameOver(GameState.WIN, 999_999)).assertInsideWindow();
        paint(new GuiScreen.GameOver(GameState.LOSE, 999_999)).assertInsideWindow();
    }

    @Test
    void gameOver_theAvatarsShowWhoWonWithoutCoveringTheScore() {
        RecordingCanvas won = paint(new GuiScreen.GameOver(GameState.WIN, 999_999));
        RecordingCanvas lost = paint(new GuiScreen.GameOver(GameState.LOSE, 999_999));

        assertEquals(List.of(AvatarId.DEEPER_HAPPY, AvatarId.MANTIS_DEFEATED), won.avatars());
        assertEquals(List.of(AvatarId.DEEPER_DOWN, AvatarId.MANTIS), lost.avatars());
        won.assertClearOfWords(won.ofKind(Kind.AVATAR));
        lost.assertClearOfWords(lost.ofKind(Kind.AVATAR));
    }

    // ---- sound status -----------------------------------------------------------------------------

    @Test
    void theSoundStatusSaysItsStateInWordsInTheTopRightCorner() {
        RecordingCanvas on = new RecordingCanvas();
        RecordingCanvas off = new RecordingCanvas();

        Panels.windowKeys(on, true);
        Panels.windowKeys(off, false);

        assertTrue(on.hasText("M sound: on   F11 fullscreen"), on.texts().toString());
        assertTrue(off.hasText("M sound: off   F11 fullscreen"), off.texts().toString());
        assertTrue(on.ops.get(0).right() == GuiLayout.WIDTH - GuiLayout.MARGIN && on.ops.get(0).y() < GuiLayout.MARGIN);
    }

    // ---- blank ------------------------------------------------------------------------------------

    @Test
    void blankScreenOnlyClearsTheWindow() {
        assertEquals(1, paint(new GuiScreen.Blank()).ops.size());
    }

    private static RecordingCanvas paint(GuiScreen screen) {
        RecordingCanvas canvas = new RecordingCanvas();
        ScreenPainter.paint(canvas, screen);
        return canvas;
    }
}
