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
import com.nangorblast.rules.Difficulty;
import com.nangorblast.view.GameView;
import com.nangorblast.view.HowToPlayText;
import com.nangorblast.view.gui.GuiLauncher;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.BiFunction;

/**
 * Entry point (C-05) and main-menu flow (C-07, F09.1).
 *
 * <p>Wiring: the config is loaded and validated first, so a broken map stops the program with a message
 * before any window opens (F00.3.7). The game then runs in a LibGDX window (B01); the engine only sees the
 * {@link GameView} and {@link InputSource} interfaces (MVC, Dependency Inversion). Since 23 November 2026
 * the window is the only view: the assistant agreed that the team drops the terminal view.
 *
 * <p>The Map Maker (B03) is reached from the main menu. A map made there is played by a second engine
 * over the same view and input, so the game on White Glacier is never affected by it.
 */
public final class App {

    private static final Logger log = LoggerFactory.getLogger(App.class);
    private static final Path MAP_CONFIG = Path.of("config", "white_glacier.properties");
    private static final Path HOW_TO_PLAY = Path.of("config", "how-to-play.txt");
    private static final Path CUSTOM_MAPS = Path.of("config", "custom");
    private static final String LEVEL_NAME = "White Glacier";
    private static final String CUSTOM_LEVEL_NAME = "Custom Map";
    private static final long MENU_POLL_MILLIS = 20;
    private static final String GUI_OPTION = "--gui"; // still accepted, so older commands keep working
    private static final int USAGE_ERROR = 2;

    private App() {
    }

    public static void main(String[] args) {
        Thread.currentThread().setName("main");
        if (!acceptsArguments(args)) {
            System.err.println("Usage: java -jar nangor-blast.jar");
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
        runInWindow(setup, howToPlay);
    }

    /** Nothing, or the old {@code --gui}; anything else is refused instead of guessed. */
    static boolean acceptsArguments(String... args) {
        return args.length == 0 || args.length == 1 && args[0].equals(GUI_OPTION);
    }

    private static void runInWindow(MapSetup setup, List<String> howToPlay) {
        try {
            GuiLauncher.run(LEVEL_NAME, CUSTOM_LEVEL_NAME,
                    (view, customMapView, makerView, input) -> play(view, customMapView, makerView, input, setup, howToPlay));
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        } catch (RuntimeException | LinkageError guiFailed) { // no OpenGL, or natives missing for this system
            log.error("GUI failed", guiFailed);
            System.err.println("Nangor Blast could not open its window: " + guiFailed.getMessage());
            System.err.println("It needs a display that supports OpenGL 2.0 or newer.");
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
        BiFunction<Difficulty, Integer, GameEngine> newGame = (level, players) ->
                new GameEngine(() -> GameSession.start(setup, random, level, players), view, input);
        MapMaker mapMaker = new MapMaker(makerView, input, new CustomMapStore(CUSTOM_MAPS), setup.config().mapFile(),
                custom -> new GameEngine(() -> GameSession.start(custom, random), customMapView, input).run()
                        == GameEngine.Exit.CLOSED);
        runMenu(view, input, newGame, mapMaker, howToPlay);
    }

    private static void runMenu(GameView view, InputSource input, BiFunction<Difficulty, Integer, GameEngine> newGame,
            MapMaker mapMaker, List<String> howToPlay) throws InterruptedException {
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
                case START_GAME, TWO_PLAYERS -> {
                    int players = choice == MainMenu.TWO_PLAYERS ? 2 : 1; // B04 Local Multiplayer
                    LevelChoice level = chooseLevel(view, input);
                    if (level.windowClosed()) {
                        return;
                    }
                    if (level.level().isPresent()
                            && newGame.apply(level.level().get(), players).run() == GameEngine.Exit.CLOSED) {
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

    /** What the level menu ended with: a level, Esc back to the main menu (no level), or a closed window. */
    private record LevelChoice(Optional<Difficulty> level, boolean windowClosed) {
    }

    /** The level menu after Start Game (X-05): Easy, Medium or Hard with the number keys, Esc goes back. */
    private static LevelChoice chooseLevel(GameView view, InputSource input) throws InterruptedException {
        Optional<String> error = Optional.empty();
        while (true) {
            view.showLevelMenu(Difficulty.labels(), error);
            KeyInput key = waitForKey(input);
            if (key.type() == KeyInput.Type.CLOSED) {
                return new LevelChoice(Optional.empty(), true);
            }
            if (key.type() == KeyInput.Type.ESCAPE) {
                return new LevelChoice(Optional.empty(), false);
            }
            try {
                return new LevelChoice(Optional.of(Difficulty.choose(key)), false);
            } catch (InvalidInputException invalid) {
                error = Optional.of(invalid.getMessage());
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
