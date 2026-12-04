package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelCache;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.BlendingAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.PointLightsAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.environment.PointLight;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Quaternion;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.nangorblast.core.BlockType;
import com.nangorblast.core.BombType;
import com.nangorblast.core.Direction;
import com.nangorblast.core.EntityKind;
import com.nangorblast.core.GameState;
import com.nangorblast.core.Position;
import com.nangorblast.core.PowerUpType;
import com.nangorblast.engine.GameSnapshot;
import com.nangorblast.engine.Sprite;
import com.nangorblast.map.MapSymbol;
import com.nangorblast.map.TileType;
import com.nangorblast.map.maker.MapMakerFrame;
import com.nangorblast.view.GameProgress;

/**
 * The 3D half of the window (G-06): the board of a running or paused game, the map being edited in the Map Maker,
 * or a little snowy island behind the menus. It only reads the immutable screen and the animation clock and
 * decides nothing about the game (MVC). The 2D layer on top of it is drawn by {@link ScreenPainter}.
 *
 * <p>Speed, with ideas from the Delver engine: the floor, the walls and the exit never move, so they are merged
 * into one {@link ModelCache} that is rebuilt only when the map changes, and the blocks have a cache of their own
 * that is rebuilt only when one disappears. That turns about 300 draw calls into a handful. Whatever moves comes
 * from a pool of instances reused every frame, so drawing makes almost no garbage. Explosions and bomb sparks
 * light their surroundings with up to five point lights.
 *
 * <p>Everything that moves on its own is a function of {@link Animation#time()}, which stands still during Pause,
 * so the paused picture is frozen (F09.5). LibGDX thread only.
 */
final class Scene3d implements Disposable {

    private static final float BOARD_PITCH = 52f;
    private static final float EDITOR_PITCH = 60f; // steeper, so every tile is easy to aim at
    private static final float BOARD_FIELD_OF_VIEW = 30f;
    private static final float WORLD_FIELD_OF_VIEW = 36f;
    private static final float PLAYER_TURN = 14f;
    private static final float MANTIS_TURN = 5f;
    // Characters are drawn a little larger than a tile, so their faces read from the camera above the board.
    private static final float DEEPER_SIZE = 1.3f;
    private static final float ENEMY_SIZE = 1.15f;
    private static final float MANTIS_SIZE = 1.4f;
    private static final float PODIUM_X = -2.4f;
    private static final float PODIUM_Z = 0.7f;
    private static final float PODIUM_TOP = 0.37f;
    private static final float HERO_SIZE = 1.7f;
    private static final int LAMPS = 5; // the default shader has room for five point lights
    private static final int[] CONFETTI_COLOURS = {0xFF5A5FFF, 0xFFC93CFF, 0x2ED47AFF, 0x3FA9F5FF, 0x9B5DE5FF, 0xFF6FB5FF};

    private enum Mood { WAVE, CHEER, SAD }

    private final ModelBatch batch = new ModelBatch();
    private final Environment light = new Environment();
    private final PointLightsAttribute lamps = new PointLightsAttribute();
    private final PointLight[] spareLamps = new PointLight[LAMPS];
    private final PerspectiveCamera boardCamera =
            new PerspectiveCamera(BOARD_FIELD_OF_VIEW, GuiLayout.WIDTH, GuiLayout.HEIGHT);
    private final PerspectiveCamera editorCamera =
            new PerspectiveCamera(BOARD_FIELD_OF_VIEW, GuiLayout.WIDTH * MakerPainter.BOARD_SHARE, GuiLayout.HEIGHT);
    private final PerspectiveCamera worldCamera =
            new PerspectiveCamera(WORLD_FIELD_OF_VIEW, GuiLayout.WIDTH, GuiLayout.HEIGHT);
    private final Toys toys = new Toys();
    private final ModelCache ground = new ModelCache();
    private final ModelCache blocks = new ModelCache();
    private final Map<Model, List<ModelInstance>> pool = new IdentityHashMap<>();
    private final Map<Model, Integer> used = new IdentityHashMap<>();
    private final Array<ModelInstance> drawn = new Array<>();
    private final Quaternion turn = new Quaternion();
    private final Vector3 player = new Vector3();
    private char[][] groundTerrain = new char[0][];
    private boolean groundExitOpen;
    private Position exitTile;
    private List<Sprite> blockSprites = List.of();
    private boolean drawGround;
    private boolean drawBlocks;
    private int framedColumns = -1;
    private int framedRows = -1;
    private int framedEditorColumns = -1;
    private int framedEditorRows = -1;
    private float playerYaw;
    private float secondYaw;
    private float mantisYaw;
    private float lastTime;

    Scene3d() {
        light.set(ColorAttribute.createAmbientLight(0.56f, 0.6f, 0.7f, 1f));
        light.add(new DirectionalLight().set(0.64f, 0.62f, 0.56f, -0.4f, -1f, -0.55f));
        light.add(new DirectionalLight().set(0.16f, 0.2f, 0.3f, 0.6f, -0.35f, 0.5f));
        light.set(lamps);
        for (int i = 0; i < LAMPS; i++) {
            spareLamps[i] = new PointLight();
        }
        boardCamera.near = 0.5f;
        boardCamera.far = 150f;
        editorCamera.near = 0.5f;
        editorCamera.far = 150f;
        worldCamera.near = 0.3f;
        worldCamera.far = 60f;
    }

    /** Draws the 3D part of {@code screen} into the window area at {@code x, y} (window pixels, y up). */
    void render(GuiScreen screen, Animation animation, AvatarLook look, int x, int y, int width, int height) {
        boolean editing = screen instanceof GuiScreen.Maker;
        HdpiUtils.glViewport(x, y, editing ? Math.round(width * MakerPainter.BOARD_SHARE) : width, height);
        Gdx.gl.glClear(GL20.GL_DEPTH_BUFFER_BIT);
        used.clear();
        drawn.clear();
        lamps.lights.clear();
        drawGround = false;
        drawBlocks = false;
        float time = animation.time();
        float delta = MathUtils.clamp(time - lastTime, 0, 0.1f);
        lastTime = time;
        Camera camera = switch (screen) {
            case GuiScreen.Game game -> board(game.snapshot(), animation, look, time, delta);
            case GuiScreen.Pause pause when pause.frozen().isPresent() ->
                    board(pause.frozen().get().snapshot(), animation, look, time, delta);
            case GuiScreen.Maker maker -> editor(maker.frame(), look, time);
            case GuiScreen.GameOver over -> island(look, over.result() == GameState.WIN ? Mood.CHEER : Mood.SAD, time);
            default -> island(look, Mood.WAVE, time);
        };
        batch.begin(camera);
        if (drawGround) {
            batch.render(ground, light);
        }
        if (drawBlocks) {
            batch.render(blocks, light);
        }
        batch.render(drawn, light);
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        ground.dispose();
        blocks.dispose();
        toys.dispose();
    }

    // ---------------------------------------------------------------- the game board

    private Camera board(GameSnapshot snapshot, Animation animation, AvatarLook look, float time, float delta) {
        int columns = snapshot.width();
        int rows = snapshot.height();
        if (columns != framedColumns || rows != framedRows) {
            BoardCamera.frame(boardCamera, columns, rows, BOARD_PITCH, HudPainter.BOARD_TOP, HudPainter.BOARD_BOTTOM);
            framedColumns = columns;
            framedRows = rows;
        }
        GameProgress progress = GameProgress.of(snapshot);
        ground(snapshot.terrain(), progress.isExitOpen(), time);
        blocks(snapshot.sprites());
        for (Position tile : snapshot.explosionTiles()) { // first, so the explosions get the lights before bombs do
            fire(tile, time);
        }

        player.set(columns / 2f, 0, rows / 2f);
        MantisFocus.nearestPlayer(snapshot).ifPresent(sprite -> { // B04: Mantis faces the nearest player
            Animation.Motion motion = animation.motion(sprite);
            player.set(sprite.position().x() + 0.5f + motion.dx(), 0, sprite.position().y() + 0.5f + motion.dy());
        });
        boolean striking = !snapshot.warningTiles().isEmpty();
        for (Sprite sprite : snapshot.sprites()) {
            Animation.Motion motion = animation.motion(sprite);
            float x = sprite.position().x() + 0.5f + motion.dx();
            float z = sprite.position().y() + 0.5f + motion.dy();
            switch (sprite.kind()) {
                case BLOCK -> { } // in the block cache
                case POWER_UP -> powerUp(powerUpType(sprite.variant()), x, z, time);
                case BOMB -> bomb(bombType(sprite.variant()), x, 0, z, time);
                case NORMAL_ENEMY -> enemy(sprite.variant(), motion, x, z, time);
                case BOSS -> mantis(sprite.variant().equals(Sprite.VULNERABLE), striking, motion, x, z, time, delta);
                case PLAYER -> deeper(sprite.isSecondPlayer() ? look.step(1) : look, sprite.isSecondPlayer(),
                        sprite.isInvulnerablePlayer(), motion, animation.facing(sprite), x, z, time, delta);
            }
        }
        for (Position tile : snapshot.warningTiles()) {
            warning(tile, time);
        }
        for (Animation.Playing playing : animation.playing()) {
            effect(playing);
        }
        snow(0, columns, 0, rows, time, 45);
        return boardCamera;
    }

    /** The floor, walls and exit, from the cache; it is built again only when the map or the exit changes. */
    private void ground(char[][] terrain, boolean exitOpen, float time) {
        if (exitOpen != groundExitOpen || !Arrays.deepEquals(terrain, groundTerrain)) {
            buildGround(terrain, exitOpen);
        }
        drawGround = true;
        if (exitOpen && exitTile != null) { // "this way!"
            put(toys.arrow).transform.setToTranslation(exitTile.x() + 0.5f, 1.1f + 0.1f * MathUtils.sin(time * 4),
                    exitTile.y() + 0.5f).rotate(Vector3.Y, time * 90);
        }
    }

    private void buildGround(char[][] terrain, boolean exitOpen) {
        groundTerrain = terrain;
        groundExitOpen = exitOpen;
        exitTile = null;
        int rows = terrain.length;
        int columns = rows == 0 ? 0 : terrain[0].length;
        ground.begin();
        ModelInstance base = new ModelInstance(toys.base);
        base.transform.setToTranslationAndScaling(columns / 2f, -0.36f, rows / 2f, columns + 0.35f, 0.5f, rows + 0.35f);
        ground.add(base);
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < terrain[y].length; x++) {
                char symbol = terrain[y][x];
                float centreX = x + 0.5f;
                float centreZ = y + 0.5f;
                Model model;
                if (symbol == MapSymbol.WALL.symbol()) {
                    boolean edge = x == 0 || y == 0 || x == columns - 1 || y == rows - 1;
                    model = edge ? toys.border : toys.wall;
                } else {
                    model = symbol == MapSymbol.ICE.symbol() ? toys.ice : (x + y) % 2 == 0 ? toys.snowLight : toys.snowDark;
                }
                ground.add(new ModelInstance(model, centreX, 0, centreZ));
                if (symbol == MapSymbol.EXIT.symbol()) {
                    exitTile = new Position(x, y);
                    ground.add(new ModelInstance(exitOpen ? toys.iglooOpen : toys.iglooShut, centreX, 0, centreZ));
                }
            }
        }
        ground.end();
    }

    /** The blocks, from their own cache; it is built again only when a block disappears (F04). */
    private void blocks(List<Sprite> sprites) {
        List<Sprite> now = sprites.stream().filter(sprite -> sprite.kind() == EntityKind.BLOCK).toList();
        if (!now.equals(blockSprites)) {
            blockSprites = now;
            blocks.begin();
            for (Sprite block : now) {
                blocks.add(new ModelInstance(blockModel(blockType(block.variant())), block.position().x() + 0.5f, 0,
                        block.position().y() + 0.5f));
            }
            blocks.end();
        }
        drawBlocks = true;
    }

    private Model blockModel(BlockType type) {
        return switch (type) {
            case INDESTRUCTIBLE -> toys.wall;
            case REINFORCED -> toys.steel;
            case DESTRUCTIBLE -> toys.crate;
        };
    }

    // ---------------------------------------------------------------- the Map Maker's map

    /**
     * The map being edited (B03): the same tiles and models as in the game, read from the legend symbols, with a
     * glowing frame and a bobbing arrow on the cursor. Only the left part of the window shows it.
     */
    private Camera editor(MapMakerFrame frame, AvatarLook look, float time) {
        List<String> rows = frame.rows();
        int height = rows.size();
        int width = height == 0 ? 0 : rows.get(0).length();
        if (width != framedEditorColumns || height != framedEditorRows) {
            BoardCamera.frame(editorCamera, width, height, EDITOR_PITCH, MakerPainter.BOARD_TOP, MakerPainter.BOARD_BOTTOM);
            framedEditorColumns = width;
            framedEditorRows = height;
        }
        char[][] terrain = new char[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                terrain[y][x] = MapSymbol.forTerrain(symbolAt(rows, x, y).ground()).symbol();
            }
        }
        ground(terrain, false, time);
        player.set(width / 2f, 0, height + 8f); // Mantis looks towards the camera while the map is edited
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                MapSymbol symbol = symbolAt(rows, x, y);
                float centreX = x + 0.5f;
                float centreZ = y + 0.5f;
                symbol.block().filter(kind -> symbol.ground() != TileType.WALL)
                        .ifPresent(kind -> put(blockModel(kind)).transform.setToTranslation(centreX, 0, centreZ));
                symbol.powerUp().ifPresent(type -> powerUp(type, centreX, centreZ, time));
                symbol.spawn().ifPresent(spawn -> {
                    switch (spawn) {
                        case PLAYER -> deeper(look, false, false, Animation.Motion.STILL, Direction.DOWN, centreX, centreZ, time, 1);
                        case NORMAL_ENEMY -> enemy("", Animation.Motion.STILL, centreX, centreZ, time);
                        case BOSS -> mantis(false, false, Animation.Motion.STILL, centreX, centreZ, time, 1);
                    }
                });
            }
        }
        Position cursor = frame.cursor();
        MapSymbol under = symbolAt(rows, cursor.x(), cursor.y());
        float top = under.ground() == TileType.WALL ? 0.86f : under.block().isPresent() ? 0.82f : 0.02f;
        float pulse = 1 + 0.05f * MathUtils.sin(time * 6);
        put(toys.cursor).transform.setToTranslation(cursor.x() + 0.5f, top, cursor.y() + 0.5f).scale(pulse, 1, pulse);
        put(toys.arrow).transform.setToTranslation(cursor.x() + 0.5f, top + 1.2f + 0.15f * MathUtils.sin(time * 4),
                cursor.y() + 0.5f).rotate(Vector3.Y, time * 90).scale(1.6f, 1.6f, 1.6f);
        return editorCamera;
    }

    private static MapSymbol symbolAt(List<String> rows, int x, int y) {
        return MapSymbol.fromChar(rows.get(y).charAt(x)).orElse(MapSymbol.FLOOR);
    }

    /** Adds a point light this frame, unless all five are taken already. */
    private void lamp(float x, float y, float z, float red, float green, float blue, float intensity) {
        if (lamps.lights.size < LAMPS) {
            lamps.lights.add(spareLamps[lamps.lights.size].set(red, green, blue, x, y, z, intensity));
        }
    }

    private void powerUp(PowerUpType type, float x, float z, float time) {
        float phase = x * 1.7f + z * 0.9f;
        float bob = 0.06f * MathUtils.sin(time * 2.6f + phase);
        ModelInstance item = posed(toys.powerUp(type));
        item.transform.setToTranslation(x, 0, z);
        shift(item, "bubble", 0, bob, 0);
        shift(item, "icon", 0, bob, 0);
        rotate(item, "icon", time * 110 + phase * 30, 0, 0);
        item.calculateTransforms();
        shadow(x, 0, z, 0.42f, 0.6f);
    }

    private void bomb(BombType type, float x, float floor, float z, float time) {
        float pulse = 1 + 0.06f * MathUtils.sin(time * 9 + x);
        ModelInstance bomb = posed(toys.bomb(type));
        bomb.transform.setToTranslation(x, floor, z).scale(pulse, pulse, pulse);
        float spark = type == BombType.REMOTE ? ((int) (time * 3) % 2 == 0 ? 1.25f : 0.55f)
                : 0.75f + 0.45f * Math.abs(MathUtils.sin(time * 23 + z));
        stretch(bomb, "spark", spark, spark, spark);
        bomb.calculateTransforms();
        shadow(x, floor, z, 0.62f, 1);
        if (type == BombType.REMOTE) {
            if (spark > 1) {
                lamp(x + 0.08f, floor + 1, z, 1f, 0.15f, 0.2f, 0.35f);
            }
        } else {
            lamp(x + 0.06f, floor + 0.9f, z, 1f, 0.72f, 0.3f, 0.35f * spark);
        }
    }

    /** Normal Enemies hop from tile to tile; Hatchlings wobble in their eggshell. */
    private void enemy(String variant, Animation.Motion motion, float x, float z, float time) {
        boolean hatchling = variant.equals(Sprite.HATCHLING);
        Model model = hatchling ? toys.hatchling : variant.equals(Sprite.CHASE) ? toys.blobAngry : toys.blob;
        float arc = motion.moving() ? MathUtils.sin(motion.progress() * MathUtils.PI) : 0;
        float hop = motion.moving() ? arc * 0.16f : Math.abs(MathUtils.sin(time * 5 + x * 2)) * 0.03f;
        float stretch = 1 + arc * 0.14f;
        float stride = motion.moving() ? MathUtils.sin(motion.progress() * MathUtils.PI2) : 0;
        ModelInstance enemy = posed(model);
        float squeeze = ENEMY_SIZE * (1 - arc * 0.07f);
        enemy.transform.setToTranslation(x, hop, z).rotate(Vector3.Z, hatchling ? 6 * MathUtils.sin(time * 6 + z) : 0)
                .scale(squeeze, ENEMY_SIZE * stretch, squeeze);
        feet(enemy, stride);
        blink(enemy, time, x + z);
        enemy.calculateTransforms();
        shadow(x, 0, z, (hatchling ? 0.42f : 0.62f) * ENEMY_SIZE, 1 - hop);
    }

    /** Mantis turns to face the nearest player, raises its scythes before a strike and gets dizzy when vulnerable. */
    private void mantis(boolean vulnerable, boolean striking, Animation.Motion motion, float x, float z, float time,
            float delta) {
        float towardsPlayer = MathUtils.atan2(player.x - x, player.z - z) * MathUtils.radiansToDegrees;
        mantisYaw = approach(mantisYaw, towardsPlayer, delta * MANTIS_TURN);
        float jump = motion.moving() ? MathUtils.sin(motion.progress() * MathUtils.PI) * (0.25f + 0.3f * motion.tiles()) : 0;
        ModelInstance boss = posed(toys.mantis);
        boss.transform.setToTranslation(x, jump, z).rotate(Vector3.Y, mantisYaw)
                .scale(MANTIS_SIZE, MANTIS_SIZE, MANTIS_SIZE);
        if (vulnerable) {
            boss.transform.rotate(Vector3.X, 10 + 4 * MathUtils.sin(time * 3));
        }
        mantisPose(boss, vulnerable ? Mood.SAD : striking ? Mood.CHEER : Mood.WAVE, time);
        flash(boss, vulnerable ? 0.32f * (1 + MathUtils.sin(time * 10)) : 0);
        boss.calculateTransforms();
        shadow(x, 0, z, 0.75f * MANTIS_SIZE, 1 - jump * 0.3f);
        if (vulnerable) {
            dizzy(x, 1.35f * MANTIS_SIZE + jump, z, time);
        }
    }

    /** Arms and eyes of Mantis. WAVE: idle sway; CHEER: scythes up, about to strike; SAD: drooping and dizzy. */
    private void mantisPose(ModelInstance boss, Mood mood, float time) {
        float sway = MathUtils.sin(time * 2.2f);
        switch (mood) {
            case WAVE -> {
                rotate(boss, "armL", 0, sway * 10, 0);
                rotate(boss, "armR", 0, -sway * 10, 0);
                blink(boss, time, 0.7f);
            }
            case CHEER -> {
                rotate(boss, "armL", 0, -55 + 8 * MathUtils.sin(time * 14), 0);
                rotate(boss, "armR", 0, -55 - 8 * MathUtils.sin(time * 14), 0);
            }
            case SAD -> {
                rotate(boss, "armL", 0, 35, 0);
                rotate(boss, "armR", 0, 35, 0);
                stretch(boss, "eyes", 1, 0.3f, 1);
            }
        }
    }

    private void deeper(AvatarLook look, boolean second, boolean flashing, Animation.Motion motion, Direction facing,
            float x, float z, float time, float delta) {
        float turned;
        if (second) { // B04: player 2 wears the next outfit and turns on its own
            secondYaw = approach(secondYaw, yaw(facing), delta * PLAYER_TURN);
            turned = secondYaw;
        } else {
            playerYaw = approach(playerYaw, yaw(facing), delta * PLAYER_TURN);
            turned = playerYaw;
        }
        shadow(x, 0, z, 0.55f * DEEPER_SIZE, 1);
        if (flashing && (int) (time * 10) % 2 == 0) {
            return; // F01.2.4: Deeper blinks while it cannot be hurt
        }
        float arc = motion.moving() ? MathUtils.sin(motion.progress() * MathUtils.PI) : 0;
        float stride = motion.moving() ? MathUtils.sin(motion.progress() * MathUtils.PI2) : 0;
        ModelInstance kid = posed(toys.deeper(look));
        kid.transform.setToTranslation(x, arc * 0.07f, z).rotate(Vector3.Y, turned)
                .scale(DEEPER_SIZE, DEEPER_SIZE * (1 + 0.015f * MathUtils.sin(time * 3)), DEEPER_SIZE);
        feet(kid, stride);
        rotate(kid, "handL", 0, stride * 35, 0);
        rotate(kid, "handR", 0, -stride * 35, 0);
        blink(kid, time, 0.3f);
        kid.calculateTransforms();
    }

    private void warning(Position tile, float time) {
        ModelInstance mark = posed(toys.warning);
        mark.transform.setToTranslation(tile.x() + 0.5f, 0, tile.y() + 0.5f);
        shift(mark, "bang", 0, 0.06f * MathUtils.sin(time * 7 + tile.x()), 0);
        rotate(mark, "bang", time * 120, 0, 0);
        mark.calculateTransforms();
        opacity(mark, Toys.DECAL, 0.6f + 0.3f * MathUtils.sin(time * 12));
    }

    private void fire(Position tile, float time) {
        float pulse = 0.85f + 0.2f * MathUtils.sin(time * 22 + tile.x() * 1.3f + tile.y());
        lamp(tile.x() + 0.5f, 0.9f, tile.y() + 0.5f, 1f, 0.55f, 0.2f, 1.6f * pulse);
        put(toys.flame).transform.setToTranslation(tile.x() + 0.5f, 0, tile.y() + 0.5f)
                .rotate(Vector3.Y, (tile.x() * 47 + tile.y() * 31) % 360 + time * 60).scale(pulse, pulse, pulse);
    }

    /** The short effects of {@link Animation}: a puff of snow, rising sparkles, or a burst for a hit. */
    private void effect(Animation.Playing playing) {
        Position at = playing.effect().at();
        float progress = playing.progress();
        float x = at.x() + 0.5f;
        float z = at.y() + 0.5f;
        switch (playing.effect().kind()) {
            case PUFF -> {
                for (int i = 0; i < 6; i++) {
                    float angle = i * MathUtils.PI2 / 6;
                    float out = 0.12f + 0.38f * progress;
                    float size = 0.35f + 0.3f * progress;
                    ModelInstance cloud = put(toys.puff);
                    cloud.transform.setToTranslation(x + MathUtils.cos(angle) * out, 0.3f + 0.25f * progress,
                            z + MathUtils.sin(angle) * out).scale(size, size, size);
                    opacity(cloud, Toys.CLEAR, 0.9f * (1 - progress));
                }
            }
            case SPARKLE -> {
                for (int i = 0; i < 5; i++) {
                    float angle = i * MathUtils.PI2 / 5 + progress * 3;
                    float size = 1.4f * (1 - progress) + 0.3f;
                    put(toys.star).transform.setToTranslation(x + MathUtils.cos(angle) * 0.28f,
                            0.35f + 0.8f * progress + i * 0.05f, z + MathUtils.sin(angle) * 0.28f)
                            .rotate(Vector3.Y, progress * 360 + i * 72).scale(size, size, size);
                }
            }
            case IMPACT -> {
                float size = 0.6f + 1.2f * progress;
                put(toys.burst).transform.setToTranslation(x, 0.45f, z).rotate(Vector3.Y, progress * 90)
                        .scale(size, size, size);
            }
            default -> {
            }
        }
    }

    // ---------------------------------------------------------------- the menus' little world

    /** A snowy island with the cast: Deeper on a podium, two snow imps, a Hatchling and Mantis. */
    private Camera island(AvatarLook look, Mood mood, float time) {
        put(toys.island).transform.idt();
        tree(-4.4f, -1.2f, 1.1f);
        tree(-3.3f, -2.7f, 0.9f);
        tree(4.5f, -0.6f, 1.2f);
        tree(3.6f, -2.6f, 0.95f);
        tree(-4.7f, 1.7f, 0.8f);
        tree(1.9f, -3.1f, 0.85f);
        put(toys.wall).transform.setToTranslation(-1.2f, 0, -2.5f);
        put(toys.wall).transform.setToTranslation(-0.2f, 0, -2.6f);
        put(toys.crate).transform.setToTranslation(-2.6f, 0, -1.5f).rotate(Vector3.Y, 15);
        put(toys.steel).transform.setToTranslation(2.6f, 0, -1.6f).rotate(Vector3.Y, -10);
        put(toys.iglooOpen).transform.setToTranslation(3.3f, 0, 0.6f).rotate(Vector3.Y, -30).scale(1.5f, 1.5f, 1.5f);
        bomb(BombType.NORMAL, -1.25f, 0, 1.75f, time);
        powerUp(PowerUpType.HEART, -0.3f, 2.7f, time);
        powerUp(PowerUpType.FIRE_UP, -4.0f, 0.4f, time);

        put(toys.podium).transform.setToTranslation(PODIUM_X, 0, PODIUM_Z);
        hero(look, mood, time);
        for (int i = 0; i < 2; i++) {
            float angle = time * 0.7f + i * MathUtils.PI;
            float hopProgress = fraction(time * 1.6f + i * 0.5f);
            enemy(i == 0 ? "" : Sprite.CHASE, new Animation.Motion(0, 0, hopProgress, 1),
                    0.9f + MathUtils.cos(angle) * 1.1f, 0.9f + MathUtils.sin(angle) * 0.5f, time);
        }
        enemy(Sprite.HATCHLING, Animation.Motion.STILL, 1.5f, -0.9f, time);
        boss(mood, time);
        snow(-5.5f, 5.5f, -3.5f, 3.5f, time, 90);
        if (mood == Mood.CHEER) {
            confetti(time);
        }
        if (mood == Mood.WAVE) {
            aim(worldCamera, 0.45f, 3.3f, 9.4f, 0.45f, 0.95f, 0);
        } else { // the end screen: Deeper on the left, Mantis on the right, the score under them
            aim(worldCamera, PODIUM_X + 1.3f, 2.5f, PODIUM_Z + 6.6f, PODIUM_X + 1.3f, 1.25f, PODIUM_Z - 0.3f);
        }
        return worldCamera;
    }

    /** Deeper on the podium: waving on the menu, jumping for joy on WIN, sad under a rain cloud on LOSE. */
    private void hero(AvatarLook look, Mood mood, float time) {
        ModelInstance kid = posed(toys.deeper(look));
        switch (mood) {
            case WAVE -> {
                float bounce = Math.abs(MathUtils.sin(time * 3)) * 0.05f;
                kid.transform.setToTranslation(PODIUM_X, PODIUM_TOP + bounce, PODIUM_Z)
                        .rotate(Vector3.Y, 12 + 18 * MathUtils.sin(time * 0.7f)).scale(HERO_SIZE, HERO_SIZE, HERO_SIZE);
                rotate(kid, "handR", 0, 0, 140 + 25 * MathUtils.sin(time * 9));
                blink(kid, time, 0.2f);
            }
            case CHEER -> {
                float jump = Math.abs(MathUtils.sin(time * 4.5f)) * 0.55f;
                kid.transform.setToTranslation(PODIUM_X, PODIUM_TOP + jump, PODIUM_Z)
                        .rotate(Vector3.Y, 15 * MathUtils.sin(time * 2)).scale(HERO_SIZE, HERO_SIZE, HERO_SIZE);
                rotate(kid, "handL", 0, 0, -150 + 15 * MathUtils.sin(time * 12));
                rotate(kid, "handR", 0, 0, 150 - 15 * MathUtils.sin(time * 12));
                feet(kid, MathUtils.sin(time * 9));
                blink(kid, time, 0.2f);
            }
            case SAD -> {
                kid.transform.setToTranslation(PODIUM_X, PODIUM_TOP, PODIUM_Z).rotate(Vector3.X, 12)
                        .scale(HERO_SIZE, HERO_SIZE * 0.93f, HERO_SIZE);
                stretch(kid, "eyes", 1, 0.45f, 1);
                put(toys.cloud).transform.setToTranslation(PODIUM_X, PODIUM_TOP + 2.35f + 0.06f * MathUtils.sin(time * 2),
                        PODIUM_Z).scale(1.3f, 1.3f, 1.3f);
                for (int i = 0; i < 9; i++) {
                    float fall = fraction(time * 1.3f + i * 0.37f);
                    put(toys.drop).transform.setToTranslation(PODIUM_X - 0.45f + (i % 5) * 0.22f,
                            PODIUM_TOP + 2.1f - fall * 1.9f, PODIUM_Z - 0.2f + (i % 3) * 0.2f);
                }
            }
        }
        kid.calculateTransforms();
        shadow(PODIUM_X, PODIUM_TOP, PODIUM_Z, 0.9f, 1);
    }

    /** Mantis behind the podium: idle on the menu, knocked out after a WIN, laughing after a LOSE. */
    private void boss(Mood mood, float time) {
        float x = mood == Mood.WAVE ? 0.5f : PODIUM_X + 2.6f;
        float z = mood == Mood.WAVE ? -1.4f : PODIUM_Z - 0.6f;
        ModelInstance boss = posed(toys.mantis);
        switch (mood) {
            case WAVE -> {
                boss.transform.setToTranslation(x, 0, z).rotate(Vector3.Y, -12).scale(1.5f, 1.5f, 1.5f);
                mantisPose(boss, Mood.WAVE, time);
            }
            case CHEER -> {
                boss.transform.setToTranslation(x, 0.3f, z).rotate(Vector3.Z, 70).scale(1.5f, 1.5f, 1.5f);
                mantisPose(boss, Mood.SAD, time);
                dizzy(x + 0.6f, 0.9f, z, time);
            }
            case SAD -> {
                boss.transform.setToTranslation(x, Math.abs(MathUtils.sin(time * 8)) * 0.15f, z).rotate(Vector3.Y, -20)
                        .scale(1.5f, 1.5f, 1.5f);
                mantisPose(boss, Mood.CHEER, time);
            }
        }
        boss.calculateTransforms();
        shadow(x, 0, z, 1.1f, 1);
    }

    private void tree(float x, float z, float size) {
        put(toys.tree).transform.setToTranslation(x, 0, z).scale(size, size, size);
        shadow(x, 0, z, 0.9f * size, 0.8f);
    }

    private void confetti(float time) {
        for (int i = 0; i < 60; i++) {
            float a = fraction(i * 0.618034f);
            float b = fraction(i * 0.381966f + 0.2f);
            float c = fraction(i * 0.754878f + 0.4f);
            float y = 4.6f - fraction(time * (0.25f + 0.15f * c) + a) * 4.8f;
            float x = PODIUM_X - 2.6f + 5.4f * b + 0.3f * MathUtils.sin(time * 2 + i);
            float z = PODIUM_Z - 2.2f + 3.4f * a;
            ModelInstance bit = put(toys.confetti);
            bit.transform.setToTranslation(x, y, z).rotate(Vector3.X, time * 300 + i * 40).rotate(Vector3.Y, i * 57f)
                    .scale(1.6f, 1.6f, 1.6f);
            ColorAttribute diffuse = (ColorAttribute) bit.getMaterial(Toys.SOLID).get(ColorAttribute.Diffuse);
            diffuse.color.set(CONFETTI_COLOURS[i % CONFETTI_COLOURS.length]);
        }
    }

    private void dizzy(float x, float y, float z, float time) {
        for (int i = 0; i < 3; i++) {
            float angle = time * 4 + i * MathUtils.PI2 / 3;
            put(toys.star).transform.setToTranslation(x + MathUtils.cos(angle) * 0.38f, y, z + MathUtils.sin(angle) * 0.38f)
                    .rotate(Vector3.Y, time * 200).scale(1.3f, 1.3f, 1.3f);
        }
    }

    private void snow(float minX, float maxX, float minZ, float maxZ, float time, int flakes) {
        for (int i = 0; i < flakes; i++) {
            float a = fraction(i * 0.618034f);
            float b = fraction(i * 0.381966f + 0.17f);
            float c = fraction(i * 0.754878f + 0.33f);
            float y = 4.2f - fraction(time * (0.08f + 0.06f * c) + a) * 4.7f;
            float x = minX + (maxX - minX) * b + 0.25f * MathUtils.sin(time * 0.8f + i);
            float z = minZ + (maxZ - minZ) * fraction(a + c);
            put(toys.flake).transform.setToTranslation(x, y, z);
        }
    }

    // ---------------------------------------------------------------- small helpers

    private void shadow(float x, float floor, float z, float size, float strength) {
        ModelInstance spot = put(toys.shadow);
        spot.transform.setToTranslation(x, floor, z).scale(size, 1, size);
        opacity(spot, Toys.DECAL, MathUtils.clamp(strength, 0.2f, 1));
    }

    private void feet(ModelInstance character, float stride) {
        shift(character, "footL", 0, Math.max(0, stride) * 0.05f, stride * 0.07f);
        shift(character, "footR", 0, Math.max(0, -stride) * 0.05f, -stride * 0.07f);
    }

    /** Closes the eyes for a moment every three seconds or so; {@code seed} keeps characters out of step. */
    private void blink(ModelInstance character, float time, float seed) {
        if ((time + Math.abs(seed) * 1.37f) % 3.1f < 0.13f) {
            stretch(character, "eyes", 1, 0.12f, 1);
        }
    }

    private void flash(ModelInstance instance, float amount) {
        Material skin = instance.getMaterial(Toys.SOLID);
        if (amount > 0) {
            skin.set(ColorAttribute.createEmissive(amount, amount * 0.85f, 0, 1));
        } else {
            skin.remove(ColorAttribute.Emissive);
        }
    }

    private static void opacity(ModelInstance instance, String materialId, float opacity) {
        Material material = instance.getMaterial(materialId);
        if (material != null && material.get(BlendingAttribute.Type) instanceof BlendingAttribute blending) {
            blending.opacity = opacity;
        }
    }

    private void shift(ModelInstance instance, String id, float dx, float dy, float dz) {
        Node node = instance.getNode(id);
        if (node != null) {
            node.translation.add(dx, dy, dz);
        }
    }

    private void rotate(ModelInstance instance, String id, float yaw, float pitch, float roll) {
        Node node = instance.getNode(id);
        if (node != null) {
            node.rotation.mul(turn.setEulerAngles(yaw, pitch, roll));
        }
    }

    private void stretch(ModelInstance instance, String id, float x, float y, float z) {
        Node node = instance.getNode(id);
        if (node != null) {
            node.scale.scl(x, y, z);
        }
    }

    /** The next unused instance of {@code model} for this frame. */
    private ModelInstance put(Model model) {
        List<ModelInstance> spare = pool.computeIfAbsent(model, unused -> new ArrayList<>());
        int index = used.merge(model, 1, Integer::sum) - 1;
        if (index == spare.size()) {
            spare.add(new ModelInstance(model));
        }
        ModelInstance instance = spare.get(index);
        drawn.add(instance);
        return instance;
    }

    /** Like {@link #put}, with every moving part back where it was built, ready to be posed. */
    private ModelInstance posed(Model model) {
        ModelInstance instance = put(model);
        for (Node node : instance.nodes) {
            Node built = model.getNode(node.id);
            node.translation.set(built.translation);
            node.rotation.set(built.rotation);
            node.scale.set(built.scale);
        }
        return instance;
    }

    private static void aim(PerspectiveCamera camera, float x, float y, float z, float atX, float atY, float atZ) {
        camera.position.set(x, y, z);
        camera.up.set(Vector3.Y);
        camera.lookAt(atX, atY, atZ);
        camera.update();
    }

    /** Model angle that faces {@code facing}; models are built facing +z, which is DOWN on the map. */
    private static float yaw(Direction facing) {
        return switch (facing) {
            case DOWN -> 0;
            case RIGHT -> 90;
            case UP -> 180;
            case LEFT -> -90;
        };
    }

    /** Turns {@code current} part of the way to {@code target} along the shorter side of the circle. */
    private static float approach(float current, float target, float share) {
        float difference = ((target - current) % 360 + 540) % 360 - 180;
        return current + difference * Math.min(1, share);
    }

    private static float fraction(float value) {
        return value - MathUtils.floor(value);
    }

    private static BombType bombType(String variant) {
        for (BombType type : BombType.values()) {
            if (type.name().equals(variant)) {
                return type;
            }
        }
        return BombType.NORMAL;
    }

    private static PowerUpType powerUpType(String variant) {
        for (PowerUpType type : PowerUpType.values()) {
            if (type.name().equals(variant)) {
                return type;
            }
        }
        return PowerUpType.BOMB_UP;
    }

    private static BlockType blockType(String variant) {
        for (BlockType type : BlockType.values()) {
            if (type.name().equals(variant)) {
                return type;
            }
        }
        return BlockType.DESTRUCTIBLE;
    }
}
