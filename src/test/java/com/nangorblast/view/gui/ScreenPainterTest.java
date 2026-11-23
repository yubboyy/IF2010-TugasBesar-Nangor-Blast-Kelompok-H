package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.ConfigException;
import com.nangorblast.core.GameState;
import com.nangorblast.view.HowToPlayText;
import com.nangorblast.view.TestSnapshots;
import com.nangorblast.view.UiText;
import com.nangorblast.view.gui.GuiCanvas.Look;

/** G-06: menus, pause, How to Play and the end screen show what their screen holds. */
class ScreenPainterTest {

    private static final List<String> MENU = List.of("Start Game", "How to Play", "Map Maker", "Exit");

    private final RecordingCanvas canvas = new RecordingCanvas();

    @Test
    void theMainMenuHasTheTitleAndOneButtonPerOption() {
        paint(new GuiScreen.Menu(MENU, Optional.empty()), 2);

        assertTrue(canvas.shows(UiText.GAME_TITLE));
        MENU.forEach(option -> assertTrue(canvas.shows(option), option));
        List<RecordingCanvas.Block> lit = canvas.blocksLooking(Look.LIT);
        assertEquals(1, lit.size(), "only the button the arrows point at is lit");
        assertTrue(lit.get(0).y() > canvas.text("How to Play").y(), "and it is the third one, Map Maker");
    }

    @Test
    void anInvalidChoiceIsAnsweredOnTheMenu() {
        paint(new GuiScreen.Menu(MENU, Optional.of("'9' is not a menu option. Press 1-4.")), 0);

        assertTrue(canvas.shows("'9' is not a menu option. Press 1-4."), "F09.1.2.6");
    }

    @Test
    void theOutfitPickerNamesTheChosenOutfit() {
        ScreenPainter.paint(canvas, new GuiScreen.Menu(MENU, Optional.empty()), AvatarLook.ARCTIC_FOX, 0, 0, 1, true);

        assertTrue(canvas.shows("Arctic Fox"));
        assertTrue(canvas.shows(UiText.OUTFIT_HINT));
    }

    @Test
    void pauseListsItsOptionsOverTheDarkenedGameWithEveryKey() {
        GuiScreen.Game game = new GuiScreen.Game(TestSnapshots.whiteGlacierAtStart(), "White Glacier");
        paint(new GuiScreen.Pause(List.of("Resume", "Restart", "Back to main menu"), Optional.of(game)), 0);

        assertTrue(canvas.shows(UiText.PAUSED_TITLE));
        assertTrue(canvas.shows("Resume") && canvas.shows("Restart") && canvas.shows("Back to main menu"));
        assertTrue(canvas.shows(UiText.KEYS), "every key, since the HUD has no room for them");
        assertTrue(canvas.scrim > 0, "F09.5: the frozen game stays visible behind the menu");
        assertTrue(canvas.shows("5 left"), "the HUD of the frozen game is still there");
    }

    @Test
    void theEndScreenShowsTheFinalScoreForWinAndLose() {
        paint(new GuiScreen.GameOver(GameState.WIN, 2450), -1);
        assertTrue(canvas.shows(UiText.WIN_TITLE));
        assertTrue(canvas.shows("2450"), "F08.1.6");
        assertTrue(canvas.shows(UiText.END_SCREEN_HINT));

        RecordingCanvas lost = new RecordingCanvas();
        ScreenPainter.paint(lost, new GuiScreen.GameOver(GameState.LOSE, 300), AvatarLook.GLACIER_SCOUT, -1, 0, 1, true);
        assertTrue(lost.shows(UiText.LOSE_TITLE));
        assertTrue(lost.shows("300"));
    }

    @Test
    void howToPlayShowsTheLinesOfItsFile() {
        paint(new GuiScreen.HowToPlay(List.of("## Goal", "Defeat every enemy, then reach the exit.")), -1);

        assertTrue(canvas.shows("GOAL"), "headings are shown in capitals");
        assertTrue(canvas.shows("Defeat every enemy, then reach the exit."));
        assertTrue(canvas.shows(UiText.BACK_TO_MENU_HINT));
    }

    @Test
    void theRealHowToPlayFileFitsTheCardWithNothingCutOff() throws ConfigException {
        paint(new GuiScreen.HowToPlay(HowToPlayText.load(Path.of("config", "how-to-play.txt"))), -1);

        assertTrue(canvas.shows("GOAL"));
        assertFalse(canvas.shows("..."), "F09.1.1: every line of config/how-to-play.txt is on the page");
    }

    @Test
    void theWindowKeysAreSaidInWords() {
        ScreenPainter.paint(canvas, new GuiScreen.Menu(MENU, Optional.empty()), AvatarLook.GLACIER_SCOUT, 0, 0, 1, false);

        assertTrue(canvas.showsPart("M sound: off"));
    }

    private void paint(GuiScreen screen, int lit) {
        ScreenPainter.paint(canvas, screen, AvatarLook.GLACIER_SCOUT, lit, 0, 1, true);
    }
}
