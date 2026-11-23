package com.nangorblast.view.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.nangorblast.core.GameState;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.map.TestMaps;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.cli.TestSnapshots;

/** G-01: the GUI is one more GameView. Each call only hands over an immutable screen (MVC). */
class GdxGameViewTest {

    private final AtomicReference<GuiScreen> screen = new AtomicReference<>(new GuiScreen.Blank());
    private final AtomicInteger closes = new AtomicInteger();
    private final GdxGameView view = new GdxGameView(screen, "Custom Map", closes::incrementAndGet);

    @Test
    void showMenuHandsOverTheOptionsAndTheError() {
        view.showMenu(List.of("Start Game"), Optional.of("no"));

        assertEquals(new GuiScreen.Menu(List.of("Start Game"), Optional.of("no")), screen.get());
    }

    @Test
    void showHowToPlayHandsOverTheLines() {
        view.showHowToPlay(List.of("## Goal"));

        assertEquals(new GuiScreen.HowToPlay(List.of("## Goal")), screen.get());
    }

    @Test
    void renderHandsOverTheSnapshotUnderTheLevelName() {
        GameSnapshot snapshot = TestSnapshots.whiteGlacierAtStart();

        view.render(snapshot);

        assertEquals(new GuiScreen.Game(snapshot, "Custom Map"), screen.get());
    }

    @Test
    void pauseCarriesTheLastFrameOfTheGame() {
        GameSnapshot snapshot = TestSnapshots.whiteGlacierAtStart();
        view.render(snapshot);

        view.showPause(List.of("Resume"));

        assertEquals(new GuiScreen.Pause(List.of("Resume"), Optional.of(new GuiScreen.Game(snapshot, "Custom Map"))),
                screen.get());
    }

    @Test
    void pauseBeforeAnyFrameStillWorks() {
        view.showPause(List.of("Resume"));

        assertEquals(new GuiScreen.Pause(List.of("Resume"), Optional.empty()), screen.get());
    }

    @Test
    void gameOverAndMapMakerHandOverTheirScreens() {
        view.showGameOver(GameState.WIN, 1850);
        assertEquals(new GuiScreen.GameOver(GameState.WIN, 1850), screen.get());

        MapMakerFrame frame = new MapMakerFrame(TestMaps.WHITE_GLACIER, TestMaps.at(1, 1), "New map", false, List.of(),
                "", false, "", List.of());
        view.showMapMaker(frame);
        assertEquals(new GuiScreen.Maker(frame), screen.get());
    }

    @Test
    void closeAsksTheWindowToClose() {
        view.close();

        assertEquals(1, closes.get());
    }
}
