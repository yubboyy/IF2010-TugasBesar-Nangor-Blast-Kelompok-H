package com.nangorblast.view.gui;

import com.nangorblast.rules.Difficulty;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The level menu of X-05: plain level names, further apart than the main menu buttons. */
class LevelMenuTest {

    @Test
    void levelButtons_standFurtherApartThanMainMenuButtons() {
        float levels = gap(new GuiScreen.Menu(Difficulty.labels(), Optional.empty(), true), "Easy", "Medium");
        float main = gap(new GuiScreen.Menu(List.of("Start Game", "How to Play", "Map Maker", "Exit"),
                Optional.empty()), "Start Game", "How to Play");

        assertEquals(ScreenPainter.LEVEL_STEP, levels, 0.01);
        assertTrue(levels > main);
    }

    @Test
    void theWindow_showsTheLevelMenuAsTheSpaciousOne() {
        AtomicReference<GuiScreen> screen = new AtomicReference<>(new GuiScreen.Blank());
        GdxGameView view = new GdxGameView(screen, "White Glacier", () -> { });

        view.showLevelMenu(Difficulty.labels(), Optional.empty());
        assertTrue(((GuiScreen.Menu) screen.get()).spacious());

        view.showMenu(List.of("Start Game", "Exit"), Optional.empty());
        assertFalse(((GuiScreen.Menu) screen.get()).spacious());
    }

    private static float gap(GuiScreen.Menu menu, String first, String second) {
        RecordingCanvas canvas = new RecordingCanvas();
        ScreenPainter.paint(canvas, menu, AvatarLook.GLACIER_SCOUT, -1, 0, 5, true);
        return canvas.text(second).y() - canvas.text(first).y();
    }
}
