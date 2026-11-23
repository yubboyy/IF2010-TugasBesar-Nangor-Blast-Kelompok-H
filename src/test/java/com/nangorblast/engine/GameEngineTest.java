package com.nangorblast.engine;

import com.nangorblast.core.GameState;
import com.nangorblast.input.InputSource;
import com.nangorblast.input.KeyInput;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.loading.MapSetupLoader;
import com.nangorblast.view.GameView;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {

    private final MapSetup setup = load();
    private final ScriptedInput input = new ScriptedInput();
    private final RecordingView view = new RecordingView();
    private final GameEngine engine = new GameEngine(() -> GameSession.start(setup, new Random(1)), view, input);

    private static MapSetup load() {
        try {
            return new MapSetupLoader().load(Path.of("config", "white_glacier.properties"));
        } catch (Exception broken) {
            throw new IllegalStateException(broken);
        }
    }

    @Test
    void closingTheTerminalStopsTheGameAndRendersOnTheRenderThread() throws Exception {
        input.after(300, KeyInput.of(KeyInput.Type.CLOSED));
        assertEquals(GameEngine.Exit.CLOSED, engine.run());
        assertTrue(view.renders.get() > 0, "the game was drawn");
        assertEquals(Set.of("nb-render"), view.threads, "only the render thread draws");
    }

    @Test
    void pauseShowsThePauseMenuAndOption3GoesBackToTheMenu() throws Exception {
        input.after(200, KeyInput.of('p'));
        input.after(300, KeyInput.of('3'));
        assertEquals(GameEngine.Exit.BACK_TO_MENU, engine.run());
        assertTrue(view.pauses.get() > 0);
    }

    @Test
    void engineCanBeRunAgainAfterReturningToTheMenu() throws Exception {
        input.after(150, KeyInput.of('p'));
        input.after(150, KeyInput.of('3'));
        assertEquals(GameEngine.Exit.BACK_TO_MENU, engine.run());
        input.after(150, KeyInput.of(KeyInput.Type.CLOSED));
        assertEquals(GameEngine.Exit.CLOSED, engine.run());
    }

    @Test
    void heldMoveKeysDoNotCloseTheEndScreen() throws Exception {
        for (int repeat = 0; repeat < 20; repeat++) {
            input.after(30, KeyInput.of('d'));   // what a terminal sends while D is held down
            input.after(5, KeyInput.of(KeyInput.Type.ARROW_RIGHT));
        }
        input.after(100, KeyInput.of(KeyInput.Type.CLOSED));
        assertEquals(GameEngine.Exit.CLOSED, lostGame().run(), "only closing the window ended it");
    }

    @Test
    void enterOrEscapeLeavesTheEndScreen() throws Exception {
        for (KeyInput.Type key : List.of(KeyInput.Type.ENTER, KeyInput.Type.ESCAPE)) {
            input.after(200, KeyInput.of(key));
            assertEquals(GameEngine.Exit.BACK_TO_MENU, lostGame().run(), key.name());
        }
    }

    private GameEngine lostGame() {
        return new GameEngine(() -> {
            GameSession over = GameSession.start(setup, new Random(1));
            over.world().setState(GameState.LOSE);
            return over;
        }, view, input);
    }

    /** Hands out each key once its delay (counted from the previous key) has passed. */
    private static final class ScriptedInput implements InputSource {
        private record Timed(long delayMillis, KeyInput key) { }
        private final ConcurrentLinkedQueue<Timed> script = new ConcurrentLinkedQueue<>();
        private long readyAt = -1;

        void after(long delayMillis, KeyInput key) {
            script.add(new Timed(delayMillis, key));
        }

        @Override
        public synchronized Optional<KeyInput> poll() {
            Timed next = script.peek();
            if (next == null) {
                return Optional.empty();
            }
            long now = System.currentTimeMillis();
            if (readyAt < 0) {
                readyAt = now + next.delayMillis();
            }
            if (now < readyAt) {
                return Optional.empty();
            }
            script.poll();
            readyAt = -1;
            return Optional.of(next.key());
        }
    }

    private static final class RecordingView implements GameView {
        final AtomicInteger renders = new AtomicInteger();
        final AtomicInteger pauses = new AtomicInteger();
        final Set<String> threads = ConcurrentHashMap.newKeySet();

        @Override public void showMenu(List<String> options, Optional<String> errorMessage) { }
        @Override public void showHowToPlay(List<String> lines) { }
        @Override public void render(GameSnapshot snapshot) {
            threads.add(Thread.currentThread().getName());
            renders.incrementAndGet();
        }
        @Override public void showPause(List<String> options) {
            threads.add(Thread.currentThread().getName());
            pauses.incrementAndGet();
        }
        @Override public void showGameOver(GameState result, int finalScore) {
            threads.add(Thread.currentThread().getName());
        }
        @Override public void close() { }
    }
}
