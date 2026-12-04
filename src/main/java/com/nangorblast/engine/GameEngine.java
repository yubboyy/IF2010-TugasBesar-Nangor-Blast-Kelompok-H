package com.nangorblast.engine;

import com.nangorblast.core.GameConstants;
import com.nangorblast.core.GameState;
import com.nangorblast.input.Command;
import com.nangorblast.input.InputSource;
import com.nangorblast.input.KeyBindings;
import com.nangorblast.input.KeyInput;
import com.nangorblast.view.GameView;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.Supplier;

/**
 * Runs one game from start to game over with five named threads (C-02, F09.3, F09.5).
 *
 * <pre>
 *   nb-input     keys from the window    -> key queue          (no world lock)
 *   nb-logic     keys, timer, player, win/lose, snapshot        (world lock)
 *   nb-enemy     Normal Enemies, Hatchlings, Mantis             (world lock)
 *   nb-bomb-map  bomb fuses and explosions                      (world lock)
 *   nb-render    draws the latest immutable GameSnapshot        (no world lock)
 * </pre>
 *
 * <p><b>Why this is free of deadlocks and races.</b>
 * <ul>
 *   <li>One lock per world, and no thread ever waits for another lock while holding it, so there is no
 *       lock-ordering cycle. Event listeners run synchronously under that lock and must not block.</li>
 *   <li>Input and logic meet only in a {@link LinkedBlockingQueue} (thread-safe); render and logic meet only
 *       in an {@link AtomicReference} holding an immutable {@link GameSnapshot}.</li>
 *   <li>The window never takes the world lock: it only reads the latest screen from an {@code AtomicReference}
 *       and puts keys in a concurrent queue.</li>
 *   <li>Restart builds the new session after the old lock is released, so two world locks are never held
 *       together.</li>
 * </ul>
 * Pause sets the state to PAUSED; every tick method returns early unless PLAYING, so the timer, fuses,
 * enemies, Mantis and ice slides all freeze.
 */
public final class GameEngine {

    /** How {@link #run()} ended. */
    public enum Exit { BACK_TO_MENU, CLOSED }

    /** Pause menu (F09.5): number keys 1–3. */
    public static final List<String> PAUSE_OPTIONS = List.of("Resume", "Restart", "Back to main menu");

    private static final Logger log = LoggerFactory.getLogger(GameEngine.class);
    private static final long INPUT_POLL_MILLIS = 10;
    private static final long JOIN_TIMEOUT_MILLIS = 2_000;

    private final Supplier<GameSession> newSession;
    private final GameView view;
    private final InputSource input;

    private final BlockingQueue<KeyInput> keys = new LinkedBlockingQueue<>();
    private final AtomicReference<GameSession> session = new AtomicReference<>();
    private final AtomicReference<GameSnapshot> latest = new AtomicReference<>();
    private final AtomicBoolean running = new AtomicBoolean();
    private final AtomicBoolean restartRequested = new AtomicBoolean();
    private final AtomicReference<Exit> exit = new AtomicReference<>();
    private CountDownLatch finished;

    public GameEngine(Supplier<GameSession> newSession, GameView view, InputSource input) {
        this.newSession = Objects.requireNonNull(newSession, "newSession");
        this.view = Objects.requireNonNull(view, "view");
        this.input = Objects.requireNonNull(input, "input");
    }

    /** Plays one game and blocks until the player goes back to the menu or closes the window. */
    public Exit run() throws InterruptedException {
        keys.clear();
        exit.set(null);
        finished = new CountDownLatch(1);
        restartRequested.set(false);
        session.set(newSession.get());
        latest.set(null);
        running.set(true);

        List<Thread> threads = new ArrayList<>();
        threads.add(start("nb-input", INPUT_POLL_MILLIS, dt -> readInput()));
        threads.add(start("nb-logic", GameConstants.LOGIC_TICK_MILLIS, this::logicStep));
        threads.add(start("nb-enemy", GameConstants.LOGIC_TICK_MILLIS, dt -> locked(s -> s.tickEnemies(dt))));
        threads.add(start("nb-bomb-map", GameConstants.LOGIC_TICK_MILLIS, dt -> locked(s -> s.tickBombsAndMap(dt))));
        threads.add(start("nb-render", GameConstants.RENDER_TICK_MILLIS, dt -> renderStep()));
        log.info("Game started with {} threads", threads.size());

        try {
            finished.await();
        } finally {
            running.set(false);
            for (Thread thread : threads) {
                thread.join(JOIN_TIMEOUT_MILLIS);
            }
        }
        Exit result = Optional.ofNullable(exit.get()).orElse(Exit.BACK_TO_MENU);
        log.info("Game ended: {}", result);
        return result;
    }

    private Thread start(String name, long periodMillis, DoubleConsumer step) {
        Thread thread = new Thread(new TickLoop(periodMillis, running, step, () -> finish(Exit.BACK_TO_MENU)), name);
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    private void finish(Exit result) {
        exit.compareAndSet(null, result);
        finished.countDown();
    }

    // ---- nb-input -------------------------------------------------------------------------------

    private void readInput() {
        for (Optional<KeyInput> key = input.poll(); key.isPresent(); key = input.poll()) {
            if (key.get().type() == KeyInput.Type.CLOSED) {
                finish(Exit.CLOSED);
                return;
            }
            keys.offer(key.get());
        }
    }

    // ---- nb-logic -------------------------------------------------------------------------------

    private void logicStep(double deltaSeconds) {
        locked(current -> {
            for (KeyInput key = keys.poll(); key != null; key = keys.poll()) {
                applyKey(current, key);
            }
            current.tickLogic(deltaSeconds);
            latest.set(current.snapshot());
        });
        if (restartRequested.compareAndSet(true, false)) {   // old lock is released by now
            keys.clear();
            session.set(newSession.get());
            log.info("Game restarted");
        }
    }

    /** Runs under the world lock. What a key means depends on the state (F09.1, F09.5). */
    private void applyKey(GameSession current, KeyInput key) {
        GameState state = current.world().state();
        switch (state) {
            case PLAYING -> {
                if (current.handleCheatKey(key)) {
                    return; // X-05: the secret code and the cheat number keys are never game commands
                }
                // B04: with two players the key also says whose command it is
                KeyBindings.toPlayerCommand(key, current.playerCount()).ifPresent(command -> {
                    if (command.command() == Command.PAUSE) {
                        current.pause();
                        log.info("Paused");
                    } else {
                        current.handle(command);
                    }
                });
            }
            case PAUSED -> {
                if (key.type() == KeyInput.Type.ESCAPE || isChar(key, 'p') || isChar(key, '1')) {
                    current.resume();
                    log.info("Resumed");
                } else if (isChar(key, '2')) {
                    restartRequested.set(true);
                } else if (isChar(key, '3')) {
                    finish(Exit.BACK_TO_MENU);
                }
            }
            case WIN, LOSE -> {
                // Not "any key": a held move key keeps repeating and would close the screen at once.
                if (key.type() == KeyInput.Type.ENTER || key.type() == KeyInput.Type.ESCAPE) {
                    finish(Exit.BACK_TO_MENU);
                }
            }
            case MENU -> { }
        }
    }

    private static boolean isChar(KeyInput key, char wanted) {
        return key.type() == KeyInput.Type.CHARACTER && Character.toLowerCase(key.character()) == wanted;
    }

    /** Locks the current session's world, runs the action, and always unlocks. */
    private void locked(Consumer<GameSession> action) {
        GameSession current = session.get();
        ReentrantLock lock = current.world().lock();
        lock.lock();
        try {
            action.accept(current);
        } finally {
            lock.unlock();
        }
    }

    // ---- nb-render ------------------------------------------------------------------------------

    private GameSnapshot lastDrawn;

    private void renderStep() {
        GameSnapshot snapshot = latest.get();
        if (snapshot == null || snapshot == lastDrawn) {
            return;
        }
        lastDrawn = snapshot;
        switch (snapshot.state()) {
            case PLAYING -> view.render(snapshot);
            case PAUSED -> view.showPause(PAUSE_OPTIONS);
            case WIN, LOSE -> view.showGameOver(snapshot.state(), snapshot.hud().score(), snapshot.cheat().used());
            case MENU -> { }
        }
    }
}
