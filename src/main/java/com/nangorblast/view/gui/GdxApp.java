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
 * The LibGDX side of the GUI (G-01, G-06), running on the main thread, which also owns OpenGL and the sound.
 *
 * <p>Every frame: take the latest immutable {@link GuiScreen}, compare it with the previous one for sound and
 * animation, send a held move key again, then draw the sky, the 3D scene and the 2D layer on top. It never
 * takes the world lock and it never waits for a game thread.
 */
final class GdxApp extends ApplicationAdapter {

    private static final float LONGEST_FRAME = 0.1f; // after the window was dragged, don't skip ahead

    private final AtomicReference<GuiScreen> screen;
    private final GdxInputSource input = new GdxInputSource(this::toggleSound, this::toggleFullscreen, this::changeOutfit);
    private final Animation animation = new Animation();
    private volatile boolean closeRequested; // set by the menu thread
    private boolean windowOpened;

    private GdxCanvas canvas;
    private Scene3d scene;
    private GdxSounds sounds;
    private GuiScreen shown = new GuiScreen.Blank();
    private AvatarLook outfit = AvatarLook.GLACIER_SCOUT;
    private float uiTime; // unlike the animation clock it keeps running during Pause, for the menus' movement
    private float shownSince;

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
        scene = new Scene3d();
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
        uiTime += seconds;
        GuiScreen current = screen.get();
        animation.advance(seconds, current);
        if (current != shown) {
            List<Cue> cues = Cues.between(shown, current);
            animation.follow(shown, current, cues);
            sounds.play(cues);
            if (!kind(current).equals(kind(shown))) {
                shownSince = uiTime; // a new screen or menu: its panels slide in
            }
            shown = current;
        }
        input.update(seconds, current);
        draw(scene, canvas, current, animation, outfit, input.focus().lit(), uiTime, uiTime - shownSince, sounds.isOn());
    }

    /** Sky, then the 3D scene, then the 2D layer; {@code GuiPreview} draws its pictures the same way. */
    static void draw(Scene3d scene, GdxCanvas canvas, GuiScreen current, Animation animation, AvatarLook outfit, int lit,
            float uiTime, float age, boolean soundOn) {
        canvas.sky(GuiPalette.SKY_TOP, GuiPalette.SKY_BOTTOM);
        scene.render(current, animation, outfit, canvas.areaX(), canvas.areaY(), canvas.areaWidth(), canvas.areaHeight());
        canvas.begin(uiTime);
        ScreenPainter.paint(canvas, current, outfit, lit, uiTime, age, soundOn);
        canvas.end();
    }

    /** Screens of one kind replace each other many times a second; only a new kind (or menu) is "new". */
    private static String kind(GuiScreen screen) {
        return screen instanceof GuiScreen.Maker maker
                ? "Maker/" + maker.frame().menuTitle()
                : screen.getClass().getSimpleName();
    }

    @Override
    public void dispose() {
        input.close(); // the window is gone, so a running game and the menu stop
        if (sounds != null) {
            sounds.dispose();
        }
        if (scene != null) {
            scene.dispose();
        }
        if (canvas != null) {
            canvas.dispose();
        }
    }

    private void toggleSound() {
        sounds.toggle();
    }

    /** Left and right on the main menu: only the look changes, so this stays in the window (no model change). */
    private void changeOutfit(int step) {
        outfit = outfit.step(step);
        sounds.play(List.of(Cue.of(Sfx.CURSOR)));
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
            Pixmap icon = IconArt.pixmap(Icon.BOMB);
            graphics.getWindow().setIcon(icon);
            icon.dispose();
        }
    }
}
