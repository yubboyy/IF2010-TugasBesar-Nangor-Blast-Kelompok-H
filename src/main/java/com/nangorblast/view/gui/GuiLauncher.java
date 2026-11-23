package com.nangorblast.view.gui;

import java.util.Objects;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3WindowAdapter;
import com.badlogic.gdx.utils.Disposable;
import com.nangorblast.input.InputSource;
import com.nangorblast.map.maker.MapMakerView;
import com.nangorblast.view.GameView;

/**
 * Opens the window and runs the game's menu flow in it (G-01, B01, G-06).
 *
 * <p>Threads: LibGDX must own the main thread, so the menu flow (which waits for keys, and for a
 * game to end) runs on {@code nb-menu}, and the engine starts its five threads from there as usual.
 * When the flow ends, the window closes. When the window closes, the input answers CLOSED and the
 * flow ends. When the process is told to stop (Ctrl+C), {@code nb-exit} closes the window first.
 */
public final class GuiLauncher {

    /** What runs in the window; the app passes its menu, game and Map Maker flow. */
    @FunctionalInterface
    public interface Flow {
        void play(GameView view, GameView customMapView, MapMakerView makerView, InputSource input)
                throws InterruptedException;
    }

    private static final Logger log = LoggerFactory.getLogger(GuiLauncher.class);
    private static final String TITLE = "Nangor Blast";
    private static final int FRAMES_PER_SECOND = 60;
    private static final long STOP_TIMEOUT_MILLIS = 5_000;

    private GuiLauncher() {
    }

    /**
     * Returns when the window has closed.
     *
     * @throws IllegalStateException when the flow failed; a window that cannot open throws LibGDX's own exception
     */
    public static void run(String levelName, String customLevelName, Flow flow) throws InterruptedException {
        Objects.requireNonNull(flow, "flow");
        System.setProperty("java.awt.headless", "true"); // TextImages draws letters with AWT, which must not open windows
        Lwjgl3ApplicationConfiguration.useGlfwAsync(); // macOS only: no -XstartOnFirstThread needed
        AtomicReference<GuiScreen> screen = new AtomicReference<>(new GuiScreen.Blank());
        GdxApp app = new GdxApp(screen);
        GdxInputSource input = app.input();
        GdxGameView view = new GdxGameView(screen, levelName, app::requestClose);
        GdxGameView customMapView = new GdxGameView(screen, customLevelName, app::requestClose);

        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread menu = new Thread(() -> {
            try {
                flow.play(view, customMapView, view, input);
            } catch (InterruptedException stopped) {
                Thread.currentThread().interrupt();
            } catch (RuntimeException | Error failed) {
                failure.set(failed);
            } finally {
                view.close();
            }
        }, "nb-menu");
        menu.setDaemon(true);
        menu.start();

        CountDownLatch windowGone = new CountDownLatch(1);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> closeBeforeExit(app, windowGone), "nb-exit"));
        try {
            log.info("Opening the GUI window");
            new Lwjgl3Application(app, windowSettings(input)); // returns when the window has closed
        } catch (RuntimeException | LinkageError failed) {
            // If no window could be made, LibGDX leaves the audio device open and the JVM then aborts on exit.
            if (!app.windowOpened() && Gdx.audio instanceof Disposable audio) {
                audio.dispose();
            }
            throw failed;
        } finally {
            windowGone.countDown();
            input.close();
            menu.join(STOP_TIMEOUT_MILLIS);
        }
        if (failure.get() != null) {
            throw new IllegalStateException("The game stopped unexpectedly: " + failure.get(), failure.get());
        }
        log.info("GUI window closed");
    }

    /** The JVM aborts if it exits while the audio device is open, and only the LibGDX thread can close it. */
    private static void closeBeforeExit(GdxApp app, CountDownLatch windowGone) {
        app.requestClose();
        try {
            windowGone.await(STOP_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
        }
    }

    private static Lwjgl3ApplicationConfiguration windowSettings(GdxInputSource input) {
        Lwjgl3ApplicationConfiguration settings = new Lwjgl3ApplicationConfiguration();
        settings.setTitle(TITLE);
        DisplayMode monitor = Lwjgl3ApplicationConfiguration.getDisplayMode();
        GuiLayout.Size window = GuiLayout.windowSize(monitor.width, monitor.height);
        settings.setWindowedMode(window.width(), window.height());
        settings.setBackBufferConfig(8, 8, 8, 8, 16, 0, 4); // 4x multisampling smooths the 3D edges; ignored where unsupported
        settings.useVsync(true);
        settings.setForegroundFPS(FRAMES_PER_SECOND);
        settings.setWindowListener(new Lwjgl3WindowAdapter() {
            @Override
            public void focusLost() {
                input.releaseAll();
            }
        });
        return settings;
    }
}
