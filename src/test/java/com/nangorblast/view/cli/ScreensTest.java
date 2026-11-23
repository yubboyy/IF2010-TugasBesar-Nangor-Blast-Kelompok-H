package com.nangorblast.view.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.ConfigException;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.view.BlockLetters;
import com.nangorblast.view.UiText;

/** F09.1 menu and How to Play, F09.5 pause, F09.4 game over, plus the too-small terminal hint. */
class ScreensTest {

    private static final List<String> MENU = List.of("Start Game", "How to Play", "Exit");

    @Test
    void menu_listsSpecOptionsWithNumbers() {
        TextCanvas canvas = paint(new MenuScreen(MENU, Optional.empty()));

        assertTrue(text(canvas).contains("[1]  Start Game"), text(canvas));
        assertTrue(text(canvas).contains("[2]  How to Play"));
        assertTrue(text(canvas).contains("[3]  Exit"));
        assertTrue(text(canvas).contains("Press 1, 2 or 3 to choose"));
    }

    @Test
    void menu_afterInvalidChoice_showsTheErrorInRed() {
        TextCanvas canvas = paint(new MenuScreen(MENU, Optional.of("'9' is not an option. Press 1, 2 or 3.")));

        int row = rowContaining(canvas, "'9' is not an option");
        assertEquals(Style.ERROR, canvas.styleAt(canvas.rowText(row).indexOf('\''), row));
    }

    @Test
    void choiceHint_wordsTheKeysForAnyCount() {
        assertEquals("Press 1 to choose", UiText.choiceHint(1));
        assertEquals("Press 1 or 2 to choose", UiText.choiceHint(2));
        assertEquals("Press 1, 2, 3 or 4 to choose", UiText.choiceHint(4));
    }

    @Test
    void menu_theRealFourOptionsAndTheirErrorStayClearOfTheCredits() {
        TextCanvas canvas = paint(new MenuScreen(List.of("Start Game", "How to Play", "Map Maker", "Exit"),
                Optional.of("'9' is not a menu option. Press 1-4.")));

        assertTrue(text(canvas).contains("[4]  Exit"));
        assertTrue(rowContaining(canvas, "'9' is not a menu option") < rowContaining(canvas, UiText.CREDITS));
    }

    @Test
    void howToPlay_headingDoesNotDependOnTheComputersLanguage() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));   // Turkish upper case of i is a dotted I
            assertTrue(paint(new HowToPlayScreen(List.of("## White Glacier"))).rowText(2).contains("WHITE GLACIER"));
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void howToPlay_headingIsUppercaseTitle() {
        TextCanvas canvas = paint(new HowToPlayScreen(List.of("## Goal", "Defeat everyone.")));

        assertTrue(canvas.rowText(2).contains("GOAL"));
        assertEquals(Style.TITLE, canvas.styleAt(2, 2));
        assertTrue(canvas.rowText(3).contains("Defeat everyone."));
        assertTrue(canvas.rowText(Layout.FOOTER_ROW).contains(UiText.BACK_TO_MENU_HINT));
    }

    @Test
    void howToPlay_tooManyLines_endsWithEllipsisInsteadOfOverflowing() {
        List<String> tooLong = Collections.nCopies(40, "line");

        TextCanvas canvas = paint(new HowToPlayScreen(tooLong));

        assertTrue(canvas.rowText(Layout.FOOTER_ROW - 2).startsWith("|"));
        assertTrue(canvas.rowText(Layout.FOOTER_ROW - 2).contains("..."));
    }

    @Test
    void howToPlay_realConfigText_fitsWithoutWrappingOrCutting() throws ConfigException {
        List<String> lines = HowToPlayText.load(Path.of("config", "how-to-play.txt"));

        TextCanvas canvas = paint(new HowToPlayScreen(lines));

        for (String line : lines) {
            assertTrue(line.length() <= Layout.WIDTH - 4, "too long to fit on one row: " + line);
        }
        assertTrue(lines.size() <= Layout.FOOTER_ROW - 3, "more lines than the page has rows: " + lines.size());
        assertFalse(text(canvas).contains("..."), "the page was cut off");
    }

    @Test
    void wrap_breaksBetweenWords() {
        assertEquals(List.of("ice is", "slippery"), UiText.wrap("ice is slippery", 8));
    }

    @Test
    void pause_showsOptionsOverTheGreyedOutGame() {
        CliScreen game = new GameScreen(TestSnapshots.whiteGlacierAtStart(), "White Glacier");

        TextCanvas canvas = paint(new PauseScreen(List.of("Resume", "Restart", "Main Menu"), Optional.of(game)));

        assertTrue(text(canvas).contains("[1]  Resume"));
        assertTrue(text(canvas).contains("[3]  Main Menu"));
        assertTrue(text(canvas).contains(UiText.FROZEN_NOTE));
        assertEquals('#', canvas.symbolAt(2, Layout.BOX_TOP + 1));
        assertEquals(Style.DIM, canvas.styleAt(2, Layout.BOX_TOP + 1));
    }

    @Test
    void gameOver_win_showsBannerAndFinalScore() {
        TextCanvas canvas = paint(new GameOverScreen(GameState.WIN, 1850));

        assertTrue(canvas.rowText(2).contains(BlockLetters.render("You win").get(0).trim()));
        assertTrue(canvas.rowText(13).contains(BlockLetters.render("1850").get(0).trim()));
        assertTrue(text(canvas).contains(UiText.END_SCREEN_HINT));
    }

    @Test
    void gameOver_lose_stillShowsTheScore() {
        TextCanvas canvas = paint(new GameOverScreen(GameState.LOSE, 300));

        assertTrue(canvas.rowText(2).contains(BlockLetters.render("Game over").get(0).trim()));
        assertTrue(canvas.rowText(13).contains(BlockLetters.render("300").get(0).trim()));
    }

    @Test
    void gameOver_whilePlaying_isAProgrammingError() {
        assertThrows(IllegalArgumentException.class, () -> new GameOverScreen(GameState.PLAYING, 0));
    }

    @Test
    void gameScreen_showsTitleLegendAndKeys() {
        TextCanvas canvas = paint(new GameScreen(TestSnapshots.whiteGlacierAtStart(), "White Glacier"));

        assertTrue(canvas.rowText(Layout.TITLE_ROW).contains("White Glacier"));
        assertTrue(canvas.rowText(Layout.LEGEND_ROW).startsWith(" Legend"));
        assertTrue(canvas.rowText(Layout.KEYS_ROW).contains("Q detonate"));
        assertEquals(" ".repeat(Layout.WIDTH), canvas.rowText(Layout.MESSAGE_ROW));
    }

    @Test
    void gameScreen_playerInAttackZone_showsTheHint() {
        GameSnapshot danger = TestSnapshots.whiteGlacier(List.of(), Set.of(), Set.of(new Position(1, 1)),
                TestSnapshots.startHud());

        TextCanvas canvas = paint(new GameScreen(danger, "White Glacier"));

        assertTrue(canvas.rowText(Layout.MESSAGE_ROW).contains(">> Mantis attack incoming - get off the ! tiles! <<"),
                canvas.rowText(Layout.MESSAGE_ROW));
    }

    @Test
    void tooSmall_tellsTheRequiredSize() {
        TextCanvas canvas = new TextCanvas(40, 10);

        new TooSmallScreen().paint(canvas);

        assertTrue(text(canvas).contains("needs at least 80 x 24"), text(canvas));
        assertTrue(text(canvas).contains("Now: 40 x 10."));
    }

    private static TextCanvas paint(CliScreen screen) {
        TextCanvas canvas = new TextCanvas(Layout.WIDTH, Layout.HEIGHT);
        screen.paint(canvas);
        return canvas;
    }

    private static String text(TextCanvas canvas) {
        StringBuilder all = new StringBuilder();
        for (int row = 0; row < canvas.height(); row++) {
            all.append(canvas.rowText(row)).append('\n');
        }
        return all.toString();
    }

    private static int rowContaining(TextCanvas canvas, String needle) {
        for (int row = 0; row < canvas.height(); row++) {
            if (canvas.rowText(row).contains(needle)) {
                return row;
            }
        }
        throw new AssertionError("no row contains " + needle);
    }
}
