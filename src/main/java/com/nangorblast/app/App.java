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
import com.nangorblast.view.GameView;
import com.nangorblast.view.cli.CliGameView;
import com.nangorblast.view.cli.HowToPlayText;
import com.nangorblast.view.cli.LanternaInputSource;
import com.nangorblast.view.cli.TerminalSession;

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
 */
public final class App {

    private static final Logger log = LoggerFactory.getLogger(App.class);
    private static final Path MAP_CONFIG = Path.of("config", "white_glacier.properties");
    private static final Path HOW_TO_PLAY = Path.of("config", "how-to-play.txt");
    private static final long MENU_POLL_MILLIS = 20;

    private App() {
    }

    public static void main(String[] args) {
        Thread.currentThread().setName("main");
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

        try (TerminalSession terminal = TerminalSession.open()) {
            GameView view = new CliGameView(terminal);
            InputSource input = new LanternaInputSource(terminal);
            Random random = new Random();
            GameEngine engine = new GameEngine(() -> GameSession.start(setup, random), view, input);
            runMenu(view, input, engine, howToPlay);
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

    private static void runMenu(GameView view, InputSource input, GameEngine engine, List<String> howToPlay)
            throws InterruptedException {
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
