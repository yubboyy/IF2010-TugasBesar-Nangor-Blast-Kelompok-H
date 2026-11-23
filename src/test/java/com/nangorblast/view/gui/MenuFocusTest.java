package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.Position;
import com.nangorblast.input.KeyInput;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.TestSnapshots;

/** G-06: the arrows light a menu button and Enter turns into its number, which every menu understands. */
class MenuFocusTest {

    private final MenuFocus focus = new MenuFocus();

    @Test
    void aMenuStartsAtItsFirstButtonAndTheArrowsWrapAround() {
        focus.follow(menu("Start Game", "How to Play", "Map Maker", "Exit"));
        assertEquals(0, focus.lit());

        focus.move(-1);
        assertEquals(3, focus.lit(), "up from the top goes to the bottom");
        focus.move(1);
        assertEquals(0, focus.lit());
    }

    @Test
    void enterPicksTheLitButtonByItsNumber() {
        focus.follow(menu("Resume", "Restart", "Back to main menu"));
        focus.move(1);
        focus.move(1);

        assertEquals(Optional.of(KeyInput.of('3')), focus.choose());
    }

    @Test
    void theSameMenuKeepsItsLitButtonAndANewOneStartsOver() {
        focus.follow(menu("A", "B", "C"));
        focus.move(1);
        focus.follow(menu("A", "B", "C"));
        assertEquals(1, focus.lit(), "a menu shown again after an error keeps its place");

        focus.follow(menu("Yes", "No"));
        assertEquals(0, focus.lit());
    }

    @Test
    void withoutAMenuThereIsNothingToSteer() {
        focus.follow(new GuiScreen.Game(TestSnapshots.whiteGlacierAtStart(), "White Glacier"));

        assertFalse(focus.active());
        assertEquals(-1, focus.lit());
        assertEquals(Optional.empty(), focus.choose());
    }

    @Test
    void theMapMakerIsSteeredOnlyWhileItsMenuIsOpen() {
        List<String> rows = List.of("#####", "#P..#", "#####");
        focus.follow(new GuiScreen.Maker(new MapMakerFrame(rows, new Position(1, 1), "New map", false, List.of(), "",
                false, "", List.of())));
        assertFalse(focus.active(), "while editing, the arrows move the cursor");

        focus.follow(new GuiScreen.Maker(new MapMakerFrame(rows, new Position(1, 1), "New map", false, List.of(), "",
                false, "MAP MAKER", List.of("Play this map", "Back to main menu"))));
        assertTrue(focus.active());
    }

    private static GuiScreen menu(String... options) {
        return new GuiScreen.Menu(List.of(options), Optional.empty());
    }
}
