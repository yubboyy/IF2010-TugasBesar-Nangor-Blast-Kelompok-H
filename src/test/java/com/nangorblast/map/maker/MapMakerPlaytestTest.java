package com.nangorblast.map.maker;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.nangorblast.core.GameState;
import com.nangorblast.engine.GameEngine;
import com.nangorblast.engine.GameSession;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.input.InputSource;
import com.nangorblast.input.KeyInput;
import com.nangorblast.map.TestMaps;
import com.nangorblast.view.GameView;

/**
 * X-03 with the real engine: a map that the Map Maker calls playable starts a real game (B03
 * "agar dapat dimainkan"), wired the way {@code App} wires it, and the editor carries on afterwards.
 */
class MapMakerPlaytestTest {

    private static final KeyInput ENTER = KeyInput.of(KeyInput.Type.ENTER);

    @TempDir
    Path folder;

    private final TimedKeys keys = new TimedKeys();
    private final RecordingGameView gameView = new RecordingGameView();
    private final AtomicInteger editorFrames = new AtomicInteger();

    @Test
    void aValidMapIsPlayedByTheRealEngineAndTheEditorContinuesAfterwards() throws Exception {
        MapMaker maker = newMaker();
        keys.now(ENTER, KeyInput.of('4'));          // start from White Glacier
        keys.now(ENTER, KeyInput.of('1'));          // play this map
        keys.after(250, KeyInput.of('p'));          // pause the running game
        keys.after(250, KeyInput.of('3'));          // back to "main menu": here, back to the editor
        keys.after(100, ENTER);
        keys.now(KeyInput.of('6'));                 // leave the Map Maker

        assertEquals(MapMaker.Exit.BACK_TO_MENU, maker.run());

        assertTrue(gameView.renders.get() > 0, "the game on the custom map was drawn");
        assertTrue(gameView.pauses.get() > 0, "the engine reacted to the pause key");
        GameSnapshot drawn = gameView.lastSnapshot.get();
        assertNotNull(drawn);
        assertArrayEquals(TestMaps.whiteGlacier().map().terrainSymbols(), drawn.terrain());
        assertTrue(editorFrames.get() >= 6, "the editor drew before every key: " + editorFrames.get());
    }

    @Test
    void closingTheWindowDuringTheTestGameEndsTheMapMaker() throws Exception {
        MapMaker maker = newMaker();
        keys.now(ENTER, KeyInput.of('4'));
        keys.now(ENTER, KeyInput.of('1'));
        keys.after(250, KeyInput.of(KeyInput.Type.CLOSED));

        assertEquals(MapMaker.Exit.CLOSED, maker.run());
    }

    private MapMaker newMaker() throws Exception {
        Path official = folder.resolve("white_glacier.txt");
        java.nio.file.Files.write(official, TestMaps.WHITE_GLACIER);
        Random random = new Random(1);
        return new MapMaker(frame -> editorFrames.incrementAndGet(), keys, new CustomMapStore(folder.resolve("custom")),
                official,
                setup -> new GameEngine(() -> GameSession.start(setup, random), gameView, keys).run()
                        == GameEngine.Exit.CLOSED);
    }

    /** Hands out each key once its delay, counted from the previous key, has passed. */
    private static final class TimedKeys implements InputSource {

        private record Timed(long delayMillis, KeyInput key) {
        }

        private final ConcurrentLinkedQueue<Timed> script = new ConcurrentLinkedQueue<>();
        private long readyAt = -1;

        void now(KeyInput... pressed) {
            for (KeyInput key : pressed) {
                script.add(new Timed(0, key));
            }
        }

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

    private static final class RecordingGameView implements GameView {

        final AtomicInteger renders = new AtomicInteger();
        final AtomicInteger pauses = new AtomicInteger();
        final AtomicReference<GameSnapshot> lastSnapshot = new AtomicReference<>();

        @Override
        public void showMenu(List<String> options, Optional<String> errorMessage) {
        }

        @Override
        public void showHowToPlay(List<String> lines) {
        }

        @Override
        public void render(GameSnapshot snapshot) {
            lastSnapshot.set(snapshot);
            renders.incrementAndGet();
        }

        @Override
        public void showPause(List<String> options) {
            pauses.incrementAndGet();
        }

        @Override
        public void showGameOver(GameState result, int finalScore) {
        }

        @Override
        public void close() {
        }
    }
}
