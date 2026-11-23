package com.nangorblast.app;

import com.nangorblast.core.ConfigException;
import com.nangorblast.core.InvalidInputException;
import com.nangorblast.core.InvalidMapException;
import com.nangorblast.engine.GameEngine;
import com.nangorblast.engine.GameSession;
import com.nangorblast.input.InputSource;
import com.nangorblast.input.KeyInput;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.loading.MapSetupLoader;
import com.nangorblast.map.maker.CustomMapStore;
import com.nangorblast.map.maker.MapMaker;
import com.nangorblast.map.maker.MapMakerView;
import com.nangorblast.view.GameView;
import com.nangorblast.view.cli.CliGameView;
import com.nangorblast.view.cli.HowToPlayText;
import com.nangorblast.view.cli.LanternaInputSource;
import com.nangorblast.view.cli.TerminalSession;
import com.nangorblast.view.gui.GuiLauncher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Entry point (C-05) and main-menu flow (C-07, F09.1).
 *
 * <p>Wiring: the config is loaded and validated first, so a broken map stops the program with a message
 * before any terminal opens (F00.3.7). Then one {@link TerminalSession} is shared by the view (output) and
 * the input source; the engine only sees the {@link GameView} and {@link InputSource} interfaces (MVC,
 * Dependency Inversion).
 *
 * <p>{@code --gui} runs the very same flow in a LibGDX window (B01). Without it no LibGDX class is
 * loaded and no display is needed.
 *
 * <p>The Map Maker (B03) is reached from the main menu. A map made there is played by a second engine
 * over the same view and input, so the game on White Glacier is never affected by it.
 */
public final class App {

    private static final Logger log = LoggerFactory.getLogger(App.class);
    private static final Path MAP_CONFIG = Path.of("config", "white_glacier.properties");
    private static final Path HOW_TO_PLAY = Path.of("config", "how-to-play.txt");
    private static final Path CUSTOM_MAPS = Path.of("config", "custom");
    private static final String CUSTOM_LEVEL_NAME = "Custom Map";
    private static final long MENU_POLL_MILLIS = 20;
    private static final String GUI_OPTION = "--gui";
    private static final int USAGE_ERROR = 2;

    enum Mode { TERMINAL, WINDOW }

    private App() {
    }

    public static void main(String[] args) {
        Thread.currentThread().setName("main");
        Optional<Mode> mode = modeOf(args);
        if (mode.isEmpty()) {
            System.err.println("Usage: java -jar nangor-blast.jar [" + GUI_OPTION + "]");
            System.exit(USAGE_ERROR);
            return;
        }
        log.info("Nangor Blast starting");
        MapSetup setup;
        List<String> howToPlay;
        try {
            setup = new MapSetupLoader().load(MAP_CONFIG);
            howToPlay = HowToPlayText.load(HOW_TO_PLAY);
        } catch (InvalidMapException | ConfigException broken) {
            log.error("Cannot start: {}", broken.getMessage(), broken);
            System.err.println("Nangor Blast cannot start: " + broken.getMessage());
            System.err.println("Run it from the repository root so the config/ folder can be found.");
            System.exit(1);
            return;
        }

        if (mode.get() == Mode.WINDOW) {
            runInWindow(setup, howToPlay);
            return;
        }
        try (TerminalSession terminal = TerminalSession.open()) {
            CliGameView view = new CliGameView(terminal);
            InputSource input = new LanternaInputSource(terminal);
            play(view, new CliGameView(terminal, CUSTOM_LEVEL_NAME), view, input, setup, howToPlay);
            view.close();
        } catch (IOException terminalFailed) {
            log.error("Terminal failed", terminalFailed);
            System.err.println("Nangor Blast could not open the terminal: " + terminalFailed.getMessage());
            System.exit(1);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
        log.info("Nangor Blast stopped");
    }

    /** No argument is the terminal, {@code --gui} is the window, anything else is a mistake. */
    static Optional<Mode> modeOf(String... args) {
        if (args.length == 0) {
            return Optional.of(Mode.TERMINAL);
        }
        return args.length == 1 && args[0].equals(GUI_OPTION) ? Optional.of(Mode.WINDOW) : Optional.empty();
    }

    private static void runInWindow(MapSetup setup, List<String> howToPlay) {
        try {
            GuiLauncher.run(CliGameView.DEFAULT_LEVEL_NAME, CUSTOM_LEVEL_NAME,
                    (view, customMapView, makerView, input) -> play(view, customMapView, makerView, input, setup, howToPlay));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException | LinkageError guiFailed) { // no OpenGL, or natives missing for this system
            log.error("GUI failed", guiFailed);
            System.err.println("Nangor Blast GUI stopped: " + guiFailed.getMessage());
            System.err.println("Start it without " + GUI_OPTION + " to play in the terminal.");
            System.exit(1);
        }
        log.info("Nangor Blast stopped");
    }

    /**
     * Runs the menu, the game and the Map Maker over one view and one input source.
     *
     * @param customMapView draws a game on a map from the Map Maker (same screen, its own title)
     */
    private static void play(GameView view, GameView customMapView, MapMakerView makerView, InputSource input,
            MapSetup setup, List<String> howToPlay) throws InterruptedException {
        Random random = new Random();
        GameEngine engine = new GameEngine(() -> GameSession.start(setup, random), view, input);
        MapMaker mapMaker = new MapMaker(makerView, input, new CustomMapStore(CUSTOM_MAPS), setup.config().mapFile(),
                custom -> new GameEngine(() -> GameSession.start(custom, random), customMapView, input).run()
                        == GameEngine.Exit.CLOSED);
        runMenu(view, input, engine, mapMaker, howToPlay);
    }

    private static void runMenu(GameView view, InputSource input, GameEngine engine, MapMaker mapMaker,
            List<String> howToPlay) throws InterruptedException {
        Optional<String> error = Optional.empty();
        while (true) {
            view.showMenu(MainMenu.labels(), error);
            KeyInput key = waitForKey(input);
            if (key.type() == KeyInput.Type.CLOSED) {
                return;
            }
            MainMenu choice;
            try {
                choice = MainMenu.choose(key);
                error = Optional.empty();
            } catch (InvalidInputException invalid) {
                error = Optional.of(invalid.getMessage());
                continue;
            }
            switch (choice) {
                case START_GAME -> {
                    if (engine.run() == GameEngine.Exit.CLOSED) {
                        return;
                    }
                }
                case HOW_TO_PLAY -> {
                    view.showHowToPlay(howToPlay);
                    if (waitForKey(input).type() == KeyInput.Type.CLOSED) {
                        return;
                    }
                }
                case MAP_MAKER -> {
                    if (mapMaker.run() == MapMaker.Exit.CLOSED) {
                        return;
                    }
                }
                case EXIT -> {
                    return;
                }
            }
        }
    }

    private static KeyInput waitForKey(InputSource input) throws InterruptedException {
        while (true) {
            Optional<KeyInput> key = input.poll();
            if (key.isPresent()) {
                return key.get();
            }
            Thread.sleep(MENU_POLL_MILLIS);
        }
    }
}
