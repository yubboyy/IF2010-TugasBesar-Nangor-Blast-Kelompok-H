package com.nangorblast.view.gui;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Graphics.DisplayMode;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics;
import com.badlogic.gdx.graphics.Pixmap;

/**
 * The LibGDX side of the GUI (G-01), running on the main thread, which also owns OpenGL and the sound.
 *
 * <p>Every frame: take the latest immutable {@link GuiScreen}, compare it with the previous one for
 * sound and animation, send a held move key again, and paint. It never takes the world lock and it
 * never waits for a game thread.
 */
final class GdxApp extends ApplicationAdapter {

    private static final float LONGEST_FRAME = 0.1f; // after the window was dragged, don't skip ahead

    private final AtomicReference<GuiScreen> screen;
    private final GdxInputSource input = new GdxInputSource(this::toggleSound, this::toggleFullscreen);
    private final Animation animation = new Animation();
    private volatile boolean closeRequested; // set by the menu thread
    private boolean windowOpened;

    private GdxCanvas canvas;
    private GdxSounds sounds;
    private GuiScreen shown = new GuiScreen.Blank();

    GdxApp(AtomicReference<GuiScreen> screen) {
        this.screen = Objects.requireNonNull(screen, "screen");
    }

    GdxInputSource input() {
        return input;
    }

    /** Safe from any thread and before the window exists. The next frame closes it. */
    void requestClose() {
        closeRequested = true;
    }

    /** LibGDX cleans up after itself only once the window has opened. */
    boolean windowOpened() {
        return windowOpened;
    }

    @Override
    public void create() {
        windowOpened = true;
        canvas = new GdxCanvas();
        sounds = new GdxSounds();
        Gdx.input.setInputProcessor(input);
        setWindowIcon();
    }

    @Override
    public void resize(int width, int height) {
        canvas.resize(width, height);
    }

    @Override
    public void render() {
        if (closeRequested) {
            Gdx.app.exit();
            return;
        }
        float seconds = Math.min(Gdx.graphics.getDeltaTime(), LONGEST_FRAME);
        GuiScreen current = screen.get();
        animation.advance(seconds, current);
        if (current != shown) {
            List<Cue> cues = Cues.between(shown, current);
            animation.follow(shown, current, cues);
            sounds.play(cues);
            shown = current;
        }
        input.update(seconds, current);

        canvas.begin(animation.time());
        ScreenPainter.paint(canvas, current, animation);
        Panels.windowKeys(canvas, sounds.isOn());
        canvas.end();
    }

    @Override
    public void dispose() {
        input.close(); // the window is gone, so a running game and the menu stop
        if (sounds != null) {
            sounds.dispose();
        }
        if (canvas != null) {
            canvas.dispose();
        }
    }

    private void toggleSound() {
        sounds.toggle();
    }

    private void toggleFullscreen() {
        DisplayMode monitor = Gdx.graphics.getDisplayMode();
        if (Gdx.graphics.isFullscreen()) {
            GuiLayout.Size window = GuiLayout.windowSize(monitor.width, monitor.height);
            Gdx.graphics.setWindowedMode(window.width(), window.height());
        } else {
            Gdx.graphics.setFullscreenMode(monitor);
        }
    }

    private static void setWindowIcon() {
        if (Gdx.graphics instanceof Lwjgl3Graphics graphics) {
            Pixmap icon = new Pixmap(AvatarArt.SIZE, AvatarArt.SIZE, Pixmap.Format.RGBA8888);
            icon.setBlending(Pixmap.Blending.None);
            int[] pixels = AvatarArt.pixels(AvatarId.DEEPER);
            for (int y = 0; y < AvatarArt.SIZE; y++) {
                for (int x = 0; x < AvatarArt.SIZE; x++) {
                    icon.drawPixel(x, y, pixels[y * AvatarArt.SIZE + x]);
                }
            }
            graphics.getWindow().setIcon(icon);
            icon.dispose();
        }
    }
}
