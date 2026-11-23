package com.nangorblast.view.gui;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.HdpiMode;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.nangorblast.core.BlockType;
import com.nangorblast.core.BombType;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.engine.GameSession;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Hud;
import com.nangorblast.engine.Sprite;
import com.nangorblast.map.MapSetup;
import com.nangorblast.map.TestMaps;
import com.nangorblast.map.loading.MapSetupLoader;
import com.nangorblast.map.maker.DraftValidator;
import com.nangorblast.map.maker.MapDraft;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.HowToPlayText;
import com.nangorblast.view.TestSnapshots;

/**
 * Run with {@code ./gradlew guiPreview}: every screen of the 3D window as PNG, line-ups of the 3D models, and every
 * sound as WAV, in {@code build/gui-preview}. It uses a hidden window, so it needs OpenGL and is not part of
 * {@code ./gradlew build}.
 */
final class GuiPreview {

    private static final Path OUT = Path.of("build", "gui-preview");
    private static final List<String> MENU = List.of("Start Game", "How to Play", "Map Maker", "Exit");

    private GuiPreview() {
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        Lwjgl3ApplicationConfiguration.useGlfwAsync();
        Files.createDirectories(OUT.resolve("sfx"));
        for (Sfx sfx : Sfx.values()) {
            Files.write(OUT.resolve("sfx").resolve(sfx.name().toLowerCase(Locale.ROOT) + ".wav"), SfxSynth.wav(sfx));
        }
        Lwjgl3ApplicationConfiguration settings = new Lwjgl3ApplicationConfiguration();
        settings.setInitialVisible(false);
        settings.disableAudio(true);
        settings.setWindowedMode(GuiLayout.WIDTH, GuiLayout.HEIGHT);
        new Lwjgl3Application(new ApplicationAdapter() {
            @Override
            public void create() {
                HdpiUtils.setMode(HdpiMode.Pixels); // draw into exactly the pixels of the requested size
                try {
                    shots();
                } catch (Exception failed) {
                    throw new IllegalStateException(failed);
                }
                Gdx.app.exit();
            }
        }, settings);
        System.out.println("Preview written to " + OUT.toAbsolutePath());
    }

    private static void shots() throws Exception {
        Scene3d scene = new Scene3d();
        GdxCanvas canvas = new GdxCanvas();
        Shooter shoot = new Shooter(scene, canvas);
        for (AvatarLook look : AvatarLook.values()) {
            shoot.take("01-menu-" + look.name().toLowerCase(Locale.ROOT), menu(Optional.empty()), look, 0, 1.3f, 1024, 576);
        }
        AvatarLook look = AvatarLook.GLACIER_SCOUT;
        shoot.take("01-menu", menu(Optional.empty()), look, 1, 1.0f, 1920, 1080);
        shoot.take("02-menu-error", menu(Optional.of("'9' is not a menu option. Press 1-4.")), look, 0, 0.4f, 1024, 576);
        shoot.take("03-how-to-play", new GuiScreen.HowToPlay(HowToPlayText.load(Path.of("config", "how-to-play.txt"))),
                look, -1, 0.4f, 1024, 576);

        MapSetup setup = new MapSetupLoader().load(Path.of("config", "white_glacier.properties"));
        GuiScreen start = new GuiScreen.Game(GameSession.start(setup, new Random(1)).snapshot(), "White Glacier");
        shoot.take("04-game-start", start, look, -1, 0.4f, 1024, 576);
        shoot.take("04-game-start", start, look, -1, 0.4f, 800, 600);
        GuiScreen.Game busy = new GuiScreen.Game(busyFrame(), "White Glacier");
        shoot.take("05-game-everything", busy, AvatarLook.ARCTIC_FOX, -1, 0.9f, 1024, 576);
        shoot.take("05-game-everything", busy, AvatarLook.ARCTIC_FOX, -1, 0.9f, 1920, 1080);
        shoot.take("06-game-exit-open", new GuiScreen.Game(TestSnapshots.snapshot(
                List.of(new Sprite(EntityKind.PLAYER, new Position(11, 1), "")), Set.of(), Set.of(),
                new Hud(4, 1500, 140, BombType.NORMAL, 2, 3, true)), "White Glacier"), AvatarLook.PENGUIN, -1, 0.4f, 1024, 576);
        shoot.take("07-pause", new GuiScreen.Pause(List.of("Resume", "Restart", "Back to main menu"), Optional.of(busy)),
                AvatarLook.ARCTIC_FOX, 0, 0.4f, 1024, 576);
        shoot.take("08-win", new GuiScreen.GameOver(GameState.WIN, 2450), AvatarLook.POLAR_BEAR, -1, 1.1f, 1024, 576);
        shoot.take("09-lose", new GuiScreen.GameOver(GameState.LOSE, 300), AvatarLook.POLAR_BEAR, -1, 1.1f, 1024, 576);

        MapDraft glacier = MapDraft.of(TestMaps.whiteGlacier());
        shoot.take("10-maker-ready", maker(glacier, "White Glacier (copy)", "", List.of()), look, -1, 0.5f, 1024, 576);
        shoot.take("11-maker-problems", maker(MapDraft.blank(), "New map", "'q' is not a legend symbol.", List.of()),
                look, -1, 0.5f, 1024, 576);
        shoot.take("12-maker-menu", maker(glacier, "Slot 2", "", List.of("Play this map", "Save to a slot",
                "Load from a slot", "Start from White Glacier", "New blank map", "Back to main menu")), look, 2, 0.5f,
                1024, 576);

        shoot.take("13-cast", lineUp(5, ".....", List.of(
                new Sprite(EntityKind.PLAYER, new Position(0, 1), ""),
                new Sprite(EntityKind.NORMAL_ENEMY, new Position(1, 1), ""),
                new Sprite(EntityKind.NORMAL_ENEMY, new Position(2, 1), Sprite.CHASE),
                new Sprite(EntityKind.NORMAL_ENEMY, new Position(3, 1), Sprite.HATCHLING),
                new Sprite(EntityKind.BOSS, new Position(4, 1), ""))), look, -1, 1.0f, 1024, 576);
        List<Sprite> items = new ArrayList<>();
        for (BombType type : BombType.values()) {
            items.add(new Sprite(EntityKind.BOMB, new Position(type.ordinal(), 1), type.name()));
        }
        for (PowerUpType type : PowerUpType.values()) {
            items.add(new Sprite(EntityKind.POWER_UP, new Position(3 + type.ordinal(), 1), type.name()));
        }
        shoot.take("14-items", lineUp(8, "........", items), look, -1, 1.0f, 1024, 576);
        scene.dispose();
        canvas.dispose();
    }

    /** Draws one screen at twice the size and halves it, which smooths edges like the window's multisampling. */
    private record Shooter(Scene3d scene, GdxCanvas canvas) {

        void take(String name, GuiScreen screen, AvatarLook look, int lit, float seconds, int width, int height) {
            int bigWidth = 2 * width;
            int bigHeight = 2 * height;
            Animation animation = new Animation();
            animation.advance(seconds, screen);
            if (screen instanceof GuiScreen.Game game && name.contains("everything")) { // show the short effects too
                animation.follow(game, game, List.of(Cue.at(Sfx.PICKUP, new Position(6, 1)),
                        Cue.at(Sfx.ENEMY_DOWN, new Position(4, 7)), Cue.at(Sfx.HURT, new Position(12, 3))));
                animation.advance(0.12f, screen);
            }
            FrameBuffer target = new FrameBuffer(Pixmap.Format.RGB888, bigWidth, bigHeight, true);
            target.begin();
            canvas.resize(bigWidth, bigHeight);
            GdxApp.draw(scene, canvas, screen, animation, look, lit, seconds, 1, true);
            Pixmap big = Pixmap.createFromFrameBuffer(0, 0, bigWidth, bigHeight);
            target.end();
            Pixmap shot = new Pixmap(width, height, big.getFormat());
            shot.setFilter(Pixmap.Filter.BiLinear);
            shot.drawPixmap(big, 0, 0, bigWidth, bigHeight, 0, 0, width, height);
            PixmapIO.writePNG(new FileHandle(OUT.resolve(name + "-" + width + "x" + height + ".png").toFile()), shot, -1,
                    true);
            big.dispose();
            shot.dispose();
            target.dispose();
        }
    }

    private static GuiScreen menu(Optional<String> error) {
        return new GuiScreen.Menu(MENU, error);
    }

    /** A short board with everything on its middle row, so the camera comes close: a sheet of the 3D models. */
    private static GuiScreen.Game lineUp(int columns, String middleRow, List<Sprite> sprites) {
        char[][] terrain = new char[3][columns];
        for (char[] row : terrain) {
            Arrays.fill(row, '.');
        }
        terrain[1] = middleRow.toCharArray();
        return new GuiScreen.Game(new GameSnapshot(terrain, sprites, Set.of(), Set.of(),
                new Hud(3, 0, 300, BombType.NORMAL, 1, 1, false), GameState.PLAYING), "Line-up");
    }

    private static GuiScreen maker(MapDraft draft, String name, String message, List<String> menu) {
        List<String> problems = new DraftValidator().check(draft, name).problems();
        return new GuiScreen.Maker(new MapMakerFrame(draft.rows(), new Position(4, 1), name, true, problems, message,
                !message.isEmpty(), menu.isEmpty() ? "" : "MAP MAKER", menu));
    }

    /** Every kind of thing the map can show, at once. */
    private static GameSnapshot busyFrame() {
        List<Sprite> sprites = new ArrayList<>(List.of(
                new Sprite(EntityKind.PLAYER, new Position(1, 2), Sprite.INVULNERABLE),
                new Sprite(EntityKind.NORMAL_ENEMY, new Position(11, 2), ""),
                new Sprite(EntityKind.NORMAL_ENEMY, new Position(3, 3), Sprite.CHASE),
                new Sprite(EntityKind.NORMAL_ENEMY, new Position(8, 7), Sprite.HATCHLING),
                new Sprite(EntityKind.NORMAL_ENEMY, new Position(10, 7), Sprite.HATCHLING),
                new Sprite(EntityKind.BOSS, new Position(9, 7), Sprite.VULNERABLE),
                new Sprite(EntityKind.BLOCK, new Position(1, 5), BlockType.DESTRUCTIBLE.name()),
                new Sprite(EntityKind.BLOCK, new Position(8, 5), BlockType.DESTRUCTIBLE.name()),
                new Sprite(EntityKind.BLOCK, new Position(2, 7), BlockType.REINFORCED.name()),
                new Sprite(EntityKind.BOMB, new Position(5, 3), BombType.NORMAL.name()),
                new Sprite(EntityKind.BOMB, new Position(6, 3), BombType.PUMPED.name()),
                new Sprite(EntityKind.BOMB, new Position(7, 3), BombType.REMOTE.name())));
        PowerUpType[] types = PowerUpType.values();
        for (int i = 0; i < types.length; i++) {
            sprites.add(new Sprite(EntityKind.POWER_UP, new Position(7 + i, 1), types[i].name()));
        }
        Set<Position> blast = Set.of(new Position(3, 5), new Position(4, 5), new Position(5, 5), new Position(3, 4),
                new Position(2, 5));
        Set<Position> warning = Set.of(new Position(8, 8), new Position(9, 8), new Position(10, 8), new Position(1, 2));
        return TestSnapshots.snapshot(sprites, blast, warning, new Hud(2, 700, 42, BombType.PUMPED, 2, 3, true));
    }
}
