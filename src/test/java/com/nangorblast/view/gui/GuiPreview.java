package com.nangorblast.view.gui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import javax.imageio.ImageIO;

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
import com.nangorblast.view.cli.HowToPlayText;
import com.nangorblast.view.cli.TestSnapshots;

/**
 * G-04, run with {@code ./gradlew guiPreview}: every screen at three window sizes as PNG, the art as
 * contact sheets and every sound as WAV, in {@code build/gui-preview}. It uses a hidden window, so it
 * needs OpenGL and is not part of {@code ./gradlew build}.
 */
final class GuiPreview {

    private static final Path OUT = Path.of("build", "gui-preview");
    private static final int[][] SIZES = {{1024, 576}, {800, 600}, {1920, 1080}};
    private static final int SHEET_COLUMNS = 10;
    private static final int SHEET_SCALE = 4;
    private static final int SHEET_GAP = 8;

    private GuiPreview() {
    }

    public static void main(String[] args) throws Exception {
        Lwjgl3ApplicationConfiguration.useGlfwAsync();
        Files.createDirectories(OUT.resolve("sfx"));
        for (Sfx sfx : Sfx.values()) {
            Files.write(OUT.resolve("sfx").resolve(sfx.name().toLowerCase(java.util.Locale.ROOT) + ".wav"),
                    SfxSynth.wav(sfx));
        }
        writeArtSheets();

        Map<String, GuiScreen> screens = screens();
        Lwjgl3ApplicationConfiguration settings = new Lwjgl3ApplicationConfiguration();
        settings.setInitialVisible(false);
        settings.disableAudio(true);
        settings.setWindowedMode(GuiLayout.WIDTH, GuiLayout.HEIGHT);
        new Lwjgl3Application(new ApplicationAdapter() {
            @Override
            public void create() {
                HdpiUtils.setMode(HdpiMode.Pixels); // draw into exactly the pixels of the requested size
                GdxCanvas canvas = new GdxCanvas();
                for (int[] size : SIZES) {
                    screens.forEach((name, screen) -> screenshot(canvas, size[0], size[1], name, screen));
                }
                canvas.dispose();
                Gdx.app.exit();
            }
        }, settings);
        System.out.println("Preview written to " + OUT.toAbsolutePath());
    }

    private static void screenshot(GdxCanvas canvas,int width, int height, String name, GuiScreen screen) {
        FrameBuffer target = new FrameBuffer(Pixmap.Format.RGB888, width, height, false);
        target.begin();
        canvas.resize(width, height);
        canvas.begin(0);
        ScreenPainter.paint(canvas, screen);
        Panels.windowKeys(canvas, true);
        canvas.end();
        Pixmap shot = Pixmap.createFromFrameBuffer(0, 0, width, height);
        target.end();
        PixmapIO.writePNG(new FileHandle(OUT.resolve(name + "-" + width + "x" + height + ".png").toFile()), shot, -1, true);
        shot.dispose();
        target.dispose();
    }

    private static Map<String, GuiScreen> screens() throws Exception {
        Map<String, GuiScreen> screens = new LinkedHashMap<>();
        List<String> menu = List.of("Start Game", "How to Play", "Map Maker", "Exit");
        screens.put("01-menu", new GuiScreen.Menu(menu, Optional.empty()));
        screens.put("02-menu-error", new GuiScreen.Menu(menu, Optional.of("'9' is not a menu option. Press 1-4.")));
        screens.put("03-how-to-play", new GuiScreen.HowToPlay(HowToPlayText.load(Path.of("config", "how-to-play.txt"))));

        MapSetup setup = new MapSetupLoader().load(Path.of("config", "white_glacier.properties"));
        GameSnapshot start = GameSession.start(setup, new Random(1)).snapshot(); // exactly what the engine sends
        screens.put("04-game-start", new GuiScreen.Game(start, "White Glacier"));

        GuiScreen.Game busy = new GuiScreen.Game(busyFrame(), "White Glacier");
        screens.put("05-game-everything", busy);
        screens.put("06-game-exit-open", new GuiScreen.Game(TestSnapshots.snapshot(
                List.of(new Sprite(EntityKind.PLAYER, new Position(11, 1), "")), Set.of(), Set.of(),
                new Hud(4, 1500, 140, BombType.NORMAL, 2, 3, true)), "White Glacier"));
        screens.put("07-pause", new GuiScreen.Pause(List.of("Resume", "Restart", "Back to main menu"), Optional.of(busy)));
        screens.put("08-win", new GuiScreen.GameOver(GameState.WIN, 2450));
        screens.put("09-lose", new GuiScreen.GameOver(GameState.LOSE, 300));

        MapDraft glacier = MapDraft.of(TestMaps.whiteGlacier());
        screens.put("10-maker-ready", maker(glacier, "White Glacier (copy)", "", List.of()));
        screens.put("11-maker-problems", maker(MapDraft.blank(), "New map", "'q' is not a legend symbol.", List.of()));
        screens.put("12-maker-menu", maker(glacier, "Slot 2", "", List.of("Play this map", "Save to a slot",
                "Load from a slot", "Start from White Glacier", "New blank map", "Back to main menu")));
        return screens;
    }

    private static GuiScreen maker(MapDraft draft, String name, String message, List<String> menu) {
        List<String> problems = new DraftValidator().check(draft, name).problems();
        return new GuiScreen.Maker(new MapMakerFrame(draft.rows(), new Position(4, 1), name, true, problems, message,
                false, menu.isEmpty() ? "" : "MAP MAKER", menu));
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

    private static void writeArtSheets() throws IOException {
        List<int[]> sprites = new ArrayList<>();
        for (SpriteId id : SpriteId.values()) {
            sprites.addAll(SpriteArt.frames(id));
        }
        writeSheet(sprites, SpriteArt.SIZE, OUT.resolve("sprites.png"));
        List<int[]> avatars = new ArrayList<>();
        for (AvatarId id : AvatarId.values()) {
            avatars.add(AvatarArt.pixels(id));
        }
        writeSheet(avatars, AvatarArt.SIZE, OUT.resolve("avatars.png"));
    }

    private static void writeSheet(List<int[]> pictures, int size, Path file) throws IOException {
        int cell = size * SHEET_SCALE + SHEET_GAP;
        int rows = (pictures.size() + SHEET_COLUMNS - 1) / SHEET_COLUMNS;
        BufferedImage sheet = new BufferedImage(SHEET_COLUMNS * cell, rows * cell, BufferedImage.TYPE_INT_ARGB);
        for (int i = 0; i < pictures.size(); i++) {
            for (int y = 0; y < size * SHEET_SCALE; y++) {
                for (int x = 0; x < size * SHEET_SCALE; x++) {
                    int rgba = pictures.get(i)[y / SHEET_SCALE * size + x / SHEET_SCALE];
                    sheet.setRGB(i % SHEET_COLUMNS * cell + x, i / SHEET_COLUMNS * cell + y, (rgba >>> 8) | (rgba << 24));
                }
            }
        }
        ImageIO.write(sheet, "png", file.toFile());
    }
}
