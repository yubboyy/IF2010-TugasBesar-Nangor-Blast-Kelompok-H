package com.nangorblast.view.cli;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.virtual.DefaultVirtualTerminal;
import com.nangorblast.core.GameState;
import com.nangorblast.view.BlockLetters;
import com.nangorblast.view.UiText;

/** C-03 end to end on Lanterna's headless virtual terminal: what really reaches the terminal (D-20). */
class CliGameViewTest {

    private DefaultVirtualTerminal terminal;
    private TerminalSession session;

    @AfterEach
    void closeSession() {
        if (session != null) {
            session.close();
        }
    }

    @Test
    void render_whiteGlacier_drawsTheMapOnTheTerminal() throws IOException {
        CliGameView view = openView(Layout.WIDTH, Layout.HEIGHT);

        view.render(TestSnapshots.whiteGlacierAtStart());

        int firstMapRow = Layout.BOX_TOP + 1;
        int firstMapColumn = Layout.MAP_BOX_LEFT + 1;
        assertEquals("#".repeat(42), terminalRow(firstMapRow).substring(firstMapColumn, firstMapColumn + 42));
        assertEquals("### P  .  .  I  .  .  .  D  .  .  .  X ###",
                terminalRow(firstMapRow + 1).substring(firstMapColumn, firstMapColumn + 42));
    }

    @Test
    void render_biggerTerminal_centresTheFrame() throws IOException {
        CliGameView view = openView(Layout.WIDTH + 20, Layout.HEIGHT + 6);

        view.render(TestSnapshots.whiteGlacierAtStart());

        int left = 10;
        int top = 3;
        assertTrue(terminalRow(top + Layout.BOX_TOP + 2).startsWith("### P ", left + Layout.MAP_BOX_LEFT + 1),
                terminalRow(top + Layout.BOX_TOP + 2));
    }

    @Test
    void showMenu_invalidChoice_showsTheError() throws IOException {
        CliGameView view = openView(Layout.WIDTH, Layout.HEIGHT);

        view.showMenu(List.of("Start Game", "How to Play", "Exit"), Optional.of("Invalid choice, press 1, 2 or 3"));

        assertTrue(screenText().contains("[1]  Start Game"));
        assertTrue(screenText().contains("Invalid choice, press 1, 2 or 3"));
    }

    @Test
    void anyScreen_terminalTooSmall_asksForABiggerWindow() throws IOException {
        CliGameView view = openView(60, 20);

        view.render(TestSnapshots.whiteGlacierAtStart());

        assertTrue(screenText().contains("needs at least 80 x 24"), screenText());
    }

    @Test
    void showPause_afterAFrame_keepsTheFrozenMapBehindTheMenu() throws IOException {
        CliGameView view = openView(Layout.WIDTH, Layout.HEIGHT);
        view.render(TestSnapshots.whiteGlacierAtStart());

        view.showPause(List.of("Resume", "Restart", "Main Menu"));

        assertTrue(screenText().contains("[2]  Restart"));
        assertTrue(screenText().contains(UiText.FROZEN_NOTE));
        assertTrue(terminalRow(Layout.BOX_TOP + 1).startsWith("###", Layout.MAP_BOX_LEFT + 1));
    }

    @Test
    void showGameOver_showsFinalScore() throws IOException {
        CliGameView view = openView(Layout.WIDTH, Layout.HEIGHT);

        view.showGameOver(GameState.LOSE, 700);

        assertTrue(screenText().contains(BlockLetters.render("700").get(0).trim()));
        assertTrue(screenText().contains(UiText.END_SCREEN_HINT));
    }

    @Test
    void close_twice_isSafe() throws IOException {
        CliGameView view = openView(Layout.WIDTH, Layout.HEIGHT);

        view.close();

        assertDoesNotThrow(view::close);
    }

    @Test
    void render_afterClose_drawsNothingAndDoesNotFail() throws IOException {
        CliGameView view = openView(Layout.WIDTH, Layout.HEIGHT);
        view.close();

        assertDoesNotThrow(() -> view.render(TestSnapshots.whiteGlacierAtStart()));
    }

    private CliGameView openView(int columns, int rows) throws IOException {
        terminal = new DefaultVirtualTerminal(new TerminalSize(columns, rows));
        session = new TerminalSession(new TerminalScreen(terminal));
        return new CliGameView(session);
    }

    private String terminalRow(int row) {
        StringBuilder text = new StringBuilder();
        for (int column = 0; column < terminal.getTerminalSize().getColumns(); column++) {
            text.append(terminal.getCharacter(column, row).getCharacterString());
        }
        return text.toString();
    }

    private String screenText() {
        StringBuilder all = new StringBuilder();
        for (int row = 0; row < terminal.getTerminalSize().getRows(); row++) {
            all.append(terminalRow(row)).append('\n');
        }
        return all.toString();
    }
}
