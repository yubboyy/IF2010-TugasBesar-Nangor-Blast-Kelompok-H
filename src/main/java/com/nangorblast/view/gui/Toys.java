package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.attributes.BlendingAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.DepthTestAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.FloatAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.IntAttribute;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.g3d.utils.shapebuilders.CapsuleShapeBuilder;
import com.badlogic.gdx.graphics.g3d.utils.shapebuilders.ConeShapeBuilder;
import com.badlogic.gdx.graphics.g3d.utils.shapebuilders.CylinderShapeBuilder;
import com.badlogic.gdx.graphics.g3d.utils.shapebuilders.SphereShapeBuilder;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;
import com.nangorblast.core.BombType;
import com.nangorblast.core.PowerUpType;

/**
 * Every 3D model of the window, built in code from balls, cones, cylinders and rounded boxes, so there
 * is no model or image file (doc/WORKFLOW.md). One tile is one unit, y points up, and a character
 * faces +z, toward the camera. Parts are coloured per vertex, so a whole character needs one material.
 *
 * <p>Parts that move on their own (eyes that blink, feet, hands, a bomb's spark) are separate nodes
 * with fixed names, which {@link Scene3d} turns every frame. Needs OpenGL: build it on the LibGDX thread.
 */
final class Toys implements Disposable {

    static final String SOLID = "solid";
    static final String SHINY = "shiny";
    static final String GLOW = "glow";
    static final String CLEAR = "clear";
    static final String DECAL = "decal";

    // The 3D palette: soft, bright colours that read well on snow, as 0xRRGGBBAA.
    private static final int SNOW = 0xF8FBFFFF;
    private static final int FLOOR = 0xE9F3FEFF;
    private static final int FLOOR_SHADE = 0xD5E5F7FF;
    private static final int BOARD_SIDE = 0x8FA9CCFF;
    private static final int ICE = 0x8FE3F7FF;
    private static final int ICE_STREAK = 0xE9FDFFFF;
    private static final int STONE = 0x7F9CC6FF;
    private static final int STONE_DARK = 0x6079B2FF;
    private static final int WOOD = 0xEFA95FFF;
    private static final int WOOD_DARK = 0xB4692DFF;
    private static final int STEEL = 0x6F84B3FF;
    private static final int STEEL_DARK = 0x4A5B86FF;
    private static final int RIVET = 0xDCE4F4FF;
    private static final int IGLOO = 0xEEF6FFFF;
    private static final int IGLOO_SHADE = 0xD6E6F7FF;
    private static final int DOOR_SHUT = 0x9C6B3CFF;
    private static final int DOOR_OPEN = 0x2EE88AFF;
    private static final int GOLD = 0xFFC83DFF;
    private static final int MINT = 0x2ED47AFF;
    private static final int INK = 0x1F2A44FF;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int SKIN = 0xC68642FF;
    private static final int CHEEK = 0xFF8FA3FF;
    private static final int MOUTH = 0x7A2E2EFF;
    private static final int BACKPACK = 0x9C6B3CFF;
    private static final int LENS = 0x7FDBFFFF;
    private static final int EAR_PINK = 0xFFB3C1FF;
    private static final int SCARF = 0xE63946FF;
    private static final int BOMB_NORMAL = 0x2E3354FF;
    private static final int BOMB_PUMPED = 0xF25C54FF;
    private static final int BOMB_REMOTE = 0x3A86FFFF;
    private static final int CAP = 0x9AA5B8FF;
    private static final int FUSE = 0xC9A27EFF;
    private static final int SPARK = 0xFFD23FFF;
    private static final int ALARM = 0xFF3B5CFF;
    private static final int FIRE = 0xFF6A00FF;
    private static final int FIRE_YELLOW = 0xFFC21AFF;
    private static final int FIRE_CORE = 0xFFF6C8FF;
    private static final int WARNING = 0xFF3D6E8C;
    private static final int BANG = 0xFF2E63FF;
    private static final int BUBBLE = 0xE8F7FF55;
    private static final int SHINE = 0xFFFFFFB0;
    private static final int BLOB = 0xFF6B6BFF;
    private static final int BLOB_ANGRY = 0xFF3030FF;
    private static final int BLOB_BELLY = 0xFFD5D5FF;
    private static final int BLOB_FEET = 0xD94A4AFF;
    private static final int HORN = 0xFFE66DFF;
    private static final int GRIN = 0x7A1F2BFF;
    private static final int EGG = 0xFFF4DCFF;
    private static final int HATCHLING = 0xE86BD4FF;
    private static final int MANTIS = 0xC45BD8FF;
    private static final int MANTIS_DARK = 0x8E3BA8FF;
    private static final int MANTIS_LIGHT = 0xF3A6F0FF;
    private static final int MANTIS_EYE = 0xFFE066FF;
    private static final int SCYTHE = 0xF4F6FBFF;
    private static final int RUBY = 0xFF3B5CFF;
    private static final int ISLAND = 0xA9C4E6FF;
    private static final int SUNNY = 0xFFC93CFF;
    private static final int TRUNK = 0x8B5A2BFF;
    private static final int PINE = 0x2E9E5BFF;
    private static final int PINE_LIGHT = 0x45B86FFF;
    private static final int CLOUD = 0x8C96A8FF;
    private static final int RAIN = 0x6FB7FFFF;

    private static final long VERTEX = Usage.Position | Usage.Normal | Usage.ColorUnpacked;
    private static final int ROUND_STEPS = 3;
    private static final int SEGMENTS = 20;
    private static final int RINGS = 14;
    private static final float HEAD_TILT = -12f; // faces look up a little, toward the camera above the board

    private final ModelBuilder builder = new ModelBuilder();
    private final List<Model> made = new ArrayList<>();
    private final Map<String, Material> materials = new HashMap<>();
    private final Matrix4 frame = new Matrix4(); // moves a group of parts together, like a tilted head
    private final Matrix4 at = new Matrix4();
    private final Matrix4 headTilt = new Matrix4().setToTranslation(0, 0.48f, 0).rotate(1, 0, 0, HEAD_TILT)
            .translate(0, -0.48f, 0);
    private final Color colour = new Color();
    private final Color glow = new Color();
    private final Vector3 position = new Vector3();
    private final Vector3 normal = new Vector3();
    private MeshPartBuilder part;
    private int parts;

    final Model base;
    final Model snowLight;
    final Model snowDark;
    final Model ice;
    final Model wall;
    final Model border;
    final Model crate;
    final Model steel;
    final Model iglooShut;
    final Model iglooOpen;
    final Model arrow;
    final Model flame;
    final Model warning;
    final Model shadow;
    final Model puff;
    final Model star;
    final Model burst;
    final Model flake;
    final Model confetti;
    final Model blob;
    final Model blobAngry;
    final Model hatchling;
    final Model mantis;
    final Model island;
    final Model podium;
    final Model tree;
    final Model cloud;
    final Model drop;
    final Model cursor;
    private final Map<BombType, Model> bombs = new EnumMap<>(BombType.class);
    private final Map<PowerUpType, Model> powerUps = new EnumMap<>(PowerUpType.class);
    private final Map<AvatarLook, Model> deepers = new EnumMap<>(AvatarLook.class);

    Toys() {
        base = plainBlock(BOARD_SIDE);
        snowLight = tile(FLOOR, false);
        snowDark = tile(FLOOR_SHADE, false);
        ice = tile(ICE, true);
        wall = wall(STONE);
        border = wall(STONE_DARK);
        crate = crate();
        steel = steel();
        iglooShut = igloo(false);
        iglooOpen = igloo(true);
        arrow = arrow();
        bombs.put(BombType.NORMAL, bomb(BOMB_NORMAL, 0.6f, BombType.NORMAL));
        bombs.put(BombType.PUMPED, bomb(BOMB_PUMPED, 0.7f, BombType.PUMPED));
        bombs.put(BombType.REMOTE, bomb(BOMB_REMOTE, 0.6f, BombType.REMOTE));
        for (PowerUpType type : PowerUpType.values()) {
            powerUps.put(type, makePowerUp(type));
        }
        flame = flame();
        warning = warning();
        shadow = shadow();
        puff = puff();
        star = star();
        burst = burst();
        flake = flake();
        confetti = confetti();
        for (AvatarLook look : AvatarLook.values()) {
            deepers.put(look, makeDeeper(look));
        }
        blob = blob(false);
        blobAngry = blob(true);
        hatchling = hatchling();
        mantis = mantis();
        island = island();
        podium = podium();
        tree = tree();
        cloud = cloud();
        drop = drop();
        cursor = cursor();
    }

    Model bomb(BombType type) {
        return bombs.get(type);
    }

    Model powerUp(PowerUpType type) {
        return powerUps.get(type);
    }

    Model deeper(AvatarLook look) {
        return deepers.get(look);
    }

    @Override
    public void dispose() {
        made.forEach(Model::dispose);
        made.clear();
    }

    // ---------------------------------------------------------------- the board

    /** A unit block, stretched under the whole board so the gaps between tiles look like grout. */
    private Model plainBlock(int rgba) {
        start();
        node("block", 0, 0, 0);
        paint(SOLID);
        box(rgba, 0, 0, 0, 1, 1, 1, 0.02f);
        return finish();
    }

    /** One floor tile; its top is at y = 0. */
    private Model tile(int rgba, boolean slippery) {
        start();
        node("tile", 0, 0, 0);
        paint(slippery ? SHINY : SOLID);
        box(rgba, 0, -0.1f, 0, 0.97f, 0.2f, 0.97f, 0.05f);
        if (slippery) { // two light streaks, so ice reads as ice even without its shine
            box(ICE_STREAK, tilt(-0.1f, 0.003f, 0.08f, 0, 1, 0, 35), 0.44f, 0.012f, 0.05f, 0.005f);
            box(ICE_STREAK, tilt(0.15f, 0.003f, -0.15f, 0, 1, 0, 35), 0.26f, 0.012f, 0.04f, 0.005f);
        }
        return finish();
    }

    /** A '#' tile: a rounded stone with a cap of snow that leaves its blue rim showing, so walls stand out from the floor. */
    private Model wall(int stone) {
        start();
        node("wall", 0, 0, 0);
        paint(SOLID);
        box(stone, 0, 0.36f, 0, 0.94f, 0.72f, 0.94f, 0.15f);
        box(SNOW, 0, 0.73f, 0, 0.72f, 0.12f, 0.72f, 0.06f);
        ball(SNOW, 0.1f, 0.78f, 0.08f, 0.32f, 0.1f, 0.28f);
        return finish();
    }

    /** Destructible Block: a wrapped wooden crate, the thing bombs are for. */
    private Model crate() {
        start();
        node("crate", 0, 0, 0);
        paint(SOLID);
        box(WOOD, 0, 0.37f, 0, 0.84f, 0.74f, 0.84f, 0.1f);
        box(WOOD_DARK, 0, 0.37f, 0, 0.87f, 0.13f, 0.87f, 0.05f);
        box(WOOD_DARK, 0, 0.37f, 0, 0.16f, 0.77f, 0.87f, 0.05f);
        ball(SNOW, -0.2f, 0.75f, -0.19f, 0.3f, 0.1f, 0.28f);
        return finish();
    }

    /** Reinforced Block: a riveted steel safe, so it looks harder than the crate (F04.2.3). */
    private Model steel() {
        start();
        node("steel", 0, 0, 0);
        paint(SHINY);
        box(STEEL, 0, 0.4f, 0, 0.88f, 0.8f, 0.88f, 0.12f);
        box(STEEL_DARK, 0, 0.4f, 0, 0.91f, 0.12f, 0.91f, 0.05f);
        box(STEEL_DARK, 0, 0.805f, 0, 0.5f, 0.03f, 0.5f, 0.015f);
        for (int corner = 0; corner < 4; corner++) {
            ball(RIVET, (corner % 2 == 0 ? -1 : 1) * 0.3f, 0.8f, (corner < 2 ? -1 : 1) * 0.3f, 0.08f, 0.05f, 0.08f);
        }
        for (int side = -1; side <= 1; side += 2) {
            for (int level = 0; level < 2; level++) {
                float y = level == 0 ? 0.16f : 0.64f;
                ball(RIVET, side * 0.3f, y, 0.445f, 0.08f, 0.08f, 0.04f);
                ball(RIVET, side * 0.3f, y, -0.445f, 0.08f, 0.08f, 0.04f);
                ball(RIVET, 0.445f, y, side * 0.3f, 0.04f, 0.08f, 0.08f);
                ball(RIVET, -0.445f, y, side * 0.3f, 0.04f, 0.08f, 0.08f);
            }
        }
        return finish();
    }

    /** The exit: an igloo. Its door is wooden and locked until everyone is defeated, then it glows. */
    private Model igloo(boolean open) {
        start();
        node("igloo", 0, 0, 0);
        paint(SOLID);
        hemisphere(IGLOO, place(0, 0, -0.05f), 0.92f, 1.04f, 0.92f, false);
        box(IGLOO_SHADE, 0, 0.17f, 0.33f, 0.46f, 0.34f, 0.32f, 0.14f);
        ring(IGLOO_SHADE, 0.405f, 0.27f, -0.05f, 0.025f);
        if (open) {
            glow.set(0.05f, 0.45f, 0.2f, 1f);
            paint(GLOW);
            box(DOOR_OPEN, 0, 0.15f, 0.49f, 0.25f, 0.25f, 0.05f, 0.09f);
        } else {
            box(DOOR_SHUT, 0, 0.15f, 0.49f, 0.25f, 0.25f, 0.05f, 0.09f);
            box(GOLD, 0, 0.16f, 0.525f, 0.1f, 0.08f, 0.04f, 0.02f);
            ball(CAP, 0, 0.215f, 0.525f, 0.07f, 0.07f, 0.03f);
        }
        return finish();
    }

    /** Bobs above the open exit: "this way!" */
    private Model arrow() {
        start();
        node("arrow", 0, 0, 0);
        glow.set(0.05f, 0.4f, 0.18f, 1f);
        paint(GLOW);
        cone(MINT, tilt(0, 0, 0, 1, 0, 0, 180), 0.3f, 0.26f, 0.3f);
        cylinder(MINT, place(0, 0.22f, 0), 0.12f, 0.22f, 0.12f);
        return finish();
    }

    // ---------------------------------------------------------------- bombs and items

    /** Each bomb type has its own colour and shape (F02.3.10): Pumped is bigger and striped, Remote has an antenna. */
    private Model bomb(int body, float size, BombType type) {
        float radius = size / 2;
        start();
        node("bomb", 0, 0, 0);
        paint(SHINY);
        ball(body, 0, radius, 0, size, size, size);
        ball(WHITE, -radius * 0.38f, radius * 1.45f, radius * 0.5f, size * 0.24f, size * 0.15f, size * 0.12f);
        cylinder(CAP, place(0, size * 0.97f, 0), 0.18f, 0.08f, 0.18f);
        if (type == BombType.PUMPED) {
            cylinder(WHITE, place(0, radius, 0), size * 1.02f, size * 0.14f, size * 1.02f);
            box(WHITE, 0, radius * 1.4f, radius * 0.86f, 0.06f, 0.2f, 0.06f, 0.02f);
            box(WHITE, 0, radius * 1.4f, radius * 0.86f, 0.2f, 0.06f, 0.06f, 0.02f);
        }
        if (type == BombType.REMOTE) {
            box(INK, 0, radius * 1.05f, radius * 0.93f, 0.24f, 0.15f, 0.05f, 0.03f);
            box(LENS, 0, radius * 1.05f, radius * 0.93f + 0.026f, 0.17f, 0.09f, 0.02f, 0.01f);
            cylinder(CAP, place(0.08f, size + 0.12f, 0), 0.03f, 0.26f, 0.03f);
            node("spark", 0.08f, size + 0.27f, 0);
            glow.set(0.6f, 0.05f, 0.1f, 1f);
            paint(GLOW);
            ball(ALARM, 0, 0, 0, 0.1f, 0.1f, 0.1f);
        } else {
            cylinder(FUSE, tilt(0.03f, size + 0.07f, 0, 0, 0, 1, -22), 0.04f, 0.14f, 0.04f);
            node("spark", 0.06f, size + 0.15f, 0);
            glow.set(0.6f, 0.45f, 0.05f, 1f);
            paint(GLOW);
            ball(SPARK, 0, 0, 0, 0.14f, 0.14f, 0.14f);
            ball(WHITE, 0, 0, 0.03f, 0.06f, 0.06f, 0.06f);
        }
        return finish();
    }

    /** A Power-Up floats in a soap bubble over a coloured ring, with its own little 3D icon. */
    private Model makePowerUp(PowerUpType type) {
        start();
        node("base", 0, 0, 0);
        paint(DECAL);
        cylinder(ringColour(type), place(0, 0.012f, 0), 0.66f, 0.012f, 0.66f);
        node("icon", 0, 0.48f, 0);
        paint(SHINY);
        frame.setToScaling(1.45f, 1.45f, 1.45f); // the icons are drawn small and grown here, so they read from above
        switch (type) {
            case BOMB_UP -> {
                ball(BOMB_NORMAL, -0.04f, -0.02f, 0, 0.24f, 0.24f, 0.24f);
                cylinder(FUSE, place(-0.04f, 0.12f, 0), 0.03f, 0.07f, 0.03f);
                box(MINT, 0.1f, 0.08f, 0.07f, 0.15f, 0.05f, 0.05f, 0.015f);
                box(MINT, 0.1f, 0.08f, 0.07f, 0.05f, 0.15f, 0.05f, 0.015f);
            }
            case FIRE_UP -> {
                ball(FIRE, 0, -0.06f, 0, 0.24f, 0.22f, 0.24f);
                cone(FIRE, place(0, 0.08f, 0), 0.22f, 0.3f, 0.22f);
                ball(FIRE_YELLOW, 0, -0.06f, 0.06f, 0.13f, 0.12f, 0.13f);
                cone(FIRE_YELLOW, place(0, 0.02f, 0.06f), 0.12f, 0.18f, 0.12f);
            }
            case SPEED_UP -> {
                box(SPARK, tilt(0.045f, 0.1f, 0, 0, 0, 1, -30), 0.12f, 0.23f, 0.08f, 0.025f);
                box(SPARK, 0, 0, 0, 0.22f, 0.09f, 0.08f, 0.025f);
                box(SPARK, tilt(-0.045f, -0.1f, 0, 0, 0, 1, -30), 0.12f, 0.23f, 0.08f, 0.025f);
            }
            case REMOTE_DETONATOR -> {
                box(SCARF, 0, -0.02f, 0, 0.17f, 0.25f, 0.08f, 0.03f);
                ball(SPARK, 0, 0.03f, 0.045f, 0.08f, 0.08f, 0.03f);
                cylinder(CAP, place(0.05f, 0.16f, 0), 0.02f, 0.14f, 0.02f);
                ball(ALARM, 0.05f, 0.24f, 0, 0.05f, 0.05f, 0.05f);
            }
            case HEART -> {
                ball(BLOB, -0.055f, 0.04f, 0, 0.16f, 0.16f, 0.12f);
                ball(BLOB, 0.055f, 0.04f, 0, 0.16f, 0.16f, 0.12f);
                cone(BLOB, tilt(0, -0.075f, 0, 0, 0, 1, 180), 0.25f, 0.2f, 0.12f);
            }
        }
        frame.idt();
        node("bubble", 0, 0.48f, 0);
        paint(CLEAR);
        ball(BUBBLE, 0, 0, 0, 0.74f, 0.74f, 0.74f);
        ball(SHINE, -0.15f, 0.17f, 0.27f, 0.15f, 0.08f, 0.05f);
        return finish();
    }

    private static int ringColour(PowerUpType type) {
        return switch (type) {
            case BOMB_UP -> 0x3A86FF99;
            case FIRE_UP -> 0xFF7F1199;
            case SPEED_UP -> 0xFFD23F99;
            case REMOTE_DETONATOR -> 0xE6394699;
            case HEART -> 0xFF4D8899;
        };
    }

    // ---------------------------------------------------------------- markers and effects

    /** One tile of an explosion: a puffy cartoon fire cloud. */
    private Model flame() {
        start();
        node("fire", 0, 0, 0);
        glow.set(0.55f, 0.25f, 0.02f, 1f);
        paint(GLOW);
        for (int i = 0; i < 5; i++) {
            float angle = i * MathUtils.PI2 / 5;
            ball(FIRE, MathUtils.cos(angle) * 0.2f, 0.25f, MathUtils.sin(angle) * 0.2f, 0.44f, 0.4f, 0.44f);
        }
        for (int i = 0; i < 3; i++) {
            float angle = i * MathUtils.PI2 / 3 + 0.5f;
            ball(FIRE_YELLOW, MathUtils.cos(angle) * 0.1f, 0.46f, MathUtils.sin(angle) * 0.1f, 0.34f, 0.32f, 0.34f);
        }
        ball(FIRE_CORE, 0, 0.62f, 0, 0.22f, 0.22f, 0.22f);
        return finish();
    }

    /** A tile Mantis is about to hit (F05.3.1.4): a red plate and a floating "!". */
    private Model warning() {
        start();
        node("plate", 0, 0, 0);
        paint(DECAL);
        box(WARNING, 0, 0.018f, 0, 0.9f, 0.03f, 0.9f, 0.1f);
        node("bang", 0, 0.6f, 0);
        glow.set(0.6f, 0.05f, 0.15f, 1f);
        paint(GLOW);
        capsule(BANG, place(0, 0.12f, 0), 0.055f, 0.26f);
        ball(BANG, 0, -0.1f, 0, 0.11f, 0.11f, 0.11f);
        return finish();
    }

    /** A soft dark spot under whatever stands or floats on a tile. */
    private Model shadow() {
        start();
        node("shadow", 0, 0, 0);
        paint(DECAL);
        softDisc(0.5f, 0.32f);
        return finish();
    }

    private Model puff() {
        start();
        node("puff", 0, 0, 0);
        paint(CLEAR);
        ball(WHITE, 0, 0, 0, 1, 1, 1);
        return finish();
    }

    private Model star() {
        start();
        node("star", 0, 0, 0);
        glow.set(0.6f, 0.5f, 0.1f, 1f);
        paint(GLOW);
        box(SPARK, tilt(0, 0, 0, 0, 0, 1, 45), 0.12f, 0.12f, 0.05f, 0.02f);
        box(SPARK, 0, 0, 0, 0.05f, 0.24f, 0.05f, 0.02f);
        box(SPARK, 0, 0, 0, 0.24f, 0.05f, 0.05f, 0.02f);
        return finish();
    }

    /** A ring of spikes for a hit. */
    private Model burst() {
        start();
        node("burst", 0, 0, 0);
        glow.set(0.6f, 0.3f, 0.05f, 1f);
        paint(GLOW);
        for (int i = 0; i < 8; i++) {
            float angle = i * 360f / 8;
            at.set(frame).translate(MathUtils.cosDeg(angle) * 0.28f, 0, MathUtils.sinDeg(angle) * 0.28f)
                    .rotate(0, 1, 0, -angle).rotate(0, 0, 1, -90);
            cone(FIRE_YELLOW, at, 0.12f, 0.22f, 0.12f);
        }
        return finish();
    }

    private Model flake() {
        start();
        node("flake", 0, 0, 0);
        glow.set(0.45f, 0.45f, 0.5f, 1f);
        paint(GLOW);
        ball(WHITE, 0, 0, 0, 0.07f, 0.07f, 0.07f);
        return finish();
    }

    /** One scrap of confetti; {@link Scene3d} gives every piece its own colour. */
    private Model confetti() {
        start();
        node("confetti", 0, 0, 0);
        paint(SOLID);
        box(WHITE, 0, 0, 0, 0.1f, 0.02f, 0.07f, 0.008f);
        return finish();
    }

    // ---------------------------------------------------------------- characters

    /** Deeper in the chosen outfit: a round kid in a puffy coat and hood, about one tile tall. */
    private Model makeDeeper(AvatarLook look) {
        start();
        node("body", 0, 0, 0);
        paint(SOLID);
        ball(look.coat, 0, 0.29f, 0, 0.46f, 0.44f, 0.4f);
        ball(look.trim, 0, 0.12f, 0, 0.47f, 0.11f, 0.41f);
        switch (look) {
            case GLACIER_SCOUT -> box(BACKPACK, 0, 0.33f, -0.21f, 0.3f, 0.3f, 0.14f, 0.06f);
            case PENGUIN -> {
                ball(WHITE, 0, 0.26f, 0.12f, 0.3f, 0.32f, 0.2f);
                for (int i = 0; i < 14; i++) {
                    float angle = i * MathUtils.PI2 / 14;
                    ball(SCARF, MathUtils.cos(angle) * 0.19f, 0.47f, MathUtils.sin(angle) * 0.18f, 0.12f, 0.1f, 0.12f);
                }
                box(SCARF, 0.11f, 0.36f, 0.19f, 0.08f, 0.2f, 0.04f, 0.03f);
            }
            case ARCTIC_FOX -> {
                ball(look.coat, tilt(0, 0.22f, -0.3f, 1, 0, 0, 35), 0.2f, 0.2f, 0.42f);
                ball(WHITE, 0, 0.34f, -0.47f, 0.15f, 0.15f, 0.17f);
            }
            case POLAR_BEAR -> ball(WHITE, 0, 0.27f, 0.13f, 0.26f, 0.26f, 0.18f);
        }

        frame.set(headTilt);
        ball(look.hood, 0, 0.71f, -0.07f, 0.6f, 0.56f, 0.54f);
        ball(SKIN, 0, 0.68f, 0.02f, 0.46f, 0.44f, 0.42f);
        for (int i = 0; i < 16; i++) { // the fur around the face
            float angle = i * MathUtils.PI2 / 16;
            ball(look.trim, MathUtils.cos(angle) * 0.215f, 0.68f + MathUtils.sin(angle) * 0.205f, 0.15f, 0.1f, 0.1f, 0.08f);
        }
        ball(CHEEK, -0.13f, 0.61f, 0.2f, 0.07f, 0.04f, 0.03f);
        ball(CHEEK, 0.13f, 0.61f, 0.2f, 0.07f, 0.04f, 0.03f);
        ball(MOUTH, 0, 0.6f, 0.225f, 0.07f, 0.03f, 0.02f);
        switch (look) {
            case GLACIER_SCOUT -> {
                for (int side = -1; side <= 1; side += 2) {
                    ball(INK, side * 0.075f, 0.92f, 0.1f, 0.13f, 0.11f, 0.06f);
                    ball(LENS, side * 0.075f, 0.925f, 0.125f, 0.09f, 0.075f, 0.04f);
                }
            }
            case POLAR_BEAR -> {
                for (int side = -1; side <= 1; side += 2) {
                    ball(look.hood, side * 0.19f, 0.95f, -0.05f, 0.17f, 0.17f, 0.12f);
                    ball(EAR_PINK, side * 0.19f, 0.95f, 0.005f, 0.09f, 0.09f, 0.04f);
                }
            }
            case PENGUIN -> cone(0xFF9F1CFF, tilt(0, 0.9f, 0.14f, 1, 0, 0, 90), 0.11f, 0.13f, 0.07f);
            case ARCTIC_FOX -> {
                for (int side = -1; side <= 1; side += 2) {
                    cone(look.hood, tilt(side * 0.16f, 0.98f, -0.05f, 0, 0, 1, -side * 18f), 0.15f, 0.22f, 0.1f);
                    cone(WHITE, tilt(side * 0.182f, 1.047f, -0.05f, 0, 0, 1, -side * 18f), 0.07f, 0.08f, 0.05f);
                }
            }
        }
        frame.idt();

        Node eyes = node("eyes", 0, 0, 0);
        eyes.translation.set(0, 0.69f, 0.205f).mul(headTilt);
        eyes.rotation.setEulerAngles(0, HEAD_TILT, 0);
        paint(SOLID);
        for (int side = -1; side <= 1; side += 2) {
            ball(INK, side * 0.08f, 0, 0, 0.065f, 0.095f, 0.05f);
            ball(WHITE, side * 0.08f + 0.012f, 0.022f, 0.022f, 0.025f, 0.025f, 0.015f);
        }
        limbs(look.boots, look.mittens);
        return finish();
    }

    /** Feet and mittens, as separate nodes so they can swing while walking and wave. */
    private void limbs(int boots, int mittens) {
        for (int side = -1; side <= 1; side += 2) {
            node(side < 0 ? "footL" : "footR", side * 0.1f, 0.05f, 0.03f);
            paint(SOLID);
            ball(boots, 0, 0, 0, 0.15f, 0.1f, 0.21f);
            node(side < 0 ? "handL" : "handR", side * 0.21f, 0.37f, 0);
            paint(SOLID);
            ball(mittens, side * 0.035f, -0.09f, 0.05f, 0.12f, 0.12f, 0.12f);
        }
    }

    /** A Normal Enemy: a round snow imp with tiny horns. Chasing, it turns redder and frowns. */
    private Model blob(boolean angry) {
        start();
        node("body", 0, 0, 0);
        paint(SOLID);
        ball(angry ? BLOB_ANGRY : BLOB, 0, 0.27f, 0, 0.66f, 0.52f, 0.6f);
        ball(BLOB_BELLY, 0, 0.13f, 0.16f, 0.36f, 0.2f, 0.28f);
        for (int side = -1; side <= 1; side += 2) {
            cone(HORN, tilt(side * 0.14f, 0.54f, -0.02f, 0, 0, 1, -side * 22f), 0.1f, 0.16f, 0.1f);
            if (angry) {
                box(INK, tilt(side * 0.11f, 0.47f, 0.25f, 0, 0, 1, side * 20f), 0.15f, 0.035f, 0.04f, 0.012f);
            }
        }
        ball(GRIN, 0, 0.2f, 0.28f, 0.16f, 0.06f, 0.04f);
        box(WHITE, 0.03f, 0.216f, 0.297f, 0.035f, 0.035f, 0.02f, 0.008f);
        node("eyes", 0, 0.36f, 0.23f);
        paint(SOLID);
        for (int side = -1; side <= 1; side += 2) {
            ball(WHITE, side * 0.11f, 0, 0, 0.15f, 0.17f, 0.08f);
            ball(INK, side * 0.1f, -0.01f, 0.035f, 0.07f, 0.09f, 0.04f);
            ball(WHITE, side * 0.1f + 0.015f, 0.02f, 0.055f, 0.025f, 0.025f, 0.012f);
        }
        for (int side = -1; side <= 1; side += 2) {
            node(side < 0 ? "footL" : "footR", side * 0.15f, 0.04f, 0.06f);
            paint(SOLID);
            ball(BLOB_FEET, 0, 0, 0, 0.15f, 0.08f, 0.17f);
        }
        return finish();
    }

    /** A Hatchling, still wearing the bottom of the egg Mantis called it from. */
    private Model hatchling() {
        start();
        node("body", 0, 0, 0);
        paint(SOLID);
        hemisphere(EGG, place(0, 0.2f, 0), 0.46f, 0.42f, 0.46f, true);
        for (int i = 0; i < 9; i++) {
            float angle = i * MathUtils.PI2 / 9;
            cone(EGG, place(MathUtils.cos(angle) * 0.205f, 0.235f, MathUtils.sin(angle) * 0.205f), 0.1f, 0.09f, 0.06f);
        }
        ball(HATCHLING, 0, 0.33f, 0, 0.38f, 0.36f, 0.36f);
        for (int side = -1; side <= 1; side += 2) {
            cylinder(MANTIS_DARK, tilt(side * 0.07f, 0.56f, 0.02f, 0, 0, 1, -side * 22f), 0.025f, 0.17f, 0.025f);
            ball(MANTIS_EYE, side * 0.105f, 0.64f, 0.02f, 0.06f, 0.06f, 0.06f);
        }
        ball(GRIN, 0, 0.26f, 0.17f, 0.07f, 0.025f, 0.02f);
        node("eyes", 0, 0.37f, 0.14f);
        paint(SOLID);
        for (int side = -1; side <= 1; side += 2) {
            ball(WHITE, side * 0.075f, 0, 0, 0.11f, 0.13f, 0.06f);
            ball(INK, side * 0.07f, -0.01f, 0.027f, 0.055f, 0.07f, 0.03f);
            ball(WHITE, side * 0.07f + 0.012f, 0.015f, 0.04f, 0.02f, 0.02f, 0.01f);
        }
        return finish();
    }

    /**
     * Mantis, the boss: a round, friendly-looking praying mantis with a big head, a little crown and two
     * hook-shaped scythes held up in front, about the height of one and a half tiles once scaled.
     */
    private Model mantis() {
        start();
        node("body", 0, 0, 0);
        paint(SOLID);
        for (int side = -1; side <= 1; side += 2) {
            for (int pair = 0; pair < 2; pair++) {
                float z = pair == 0 ? 0.06f : -0.26f;
                capsule(MANTIS_DARK, tilt(side * 0.17f, 0.15f, z, 0, 0, 1, side * 30f), 0.045f, 0.32f);
                ball(MANTIS_DARK, side * 0.25f, 0.03f, z, 0.11f, 0.06f, 0.13f);
            }
            ball(MANTIS_LIGHT, tilt(side * 0.09f, 0.52f, -0.32f, 1, 0, 0, -14), 0.2f, 0.05f, 0.46f);
        }
        ball(MANTIS, tilt(0, 0.36f, -0.28f, 1, 0, 0, -18), 0.44f, 0.4f, 0.64f);
        ball(MANTIS, 0, 0.62f, 0.02f, 0.34f, 0.46f, 0.32f);
        ball(MANTIS_LIGHT, 0, 0.6f, 0.13f, 0.2f, 0.3f, 0.14f);
        ball(MANTIS, 0, 0.98f, 0.08f, 0.52f, 0.42f, 0.42f);
        ball(MANTIS_LIGHT, 0, 0.86f, 0.26f, 0.14f, 0.07f, 0.06f);
        ball(CHEEK, -0.16f, 0.9f, 0.24f, 0.07f, 0.04f, 0.03f);
        ball(CHEEK, 0.16f, 0.9f, 0.24f, 0.07f, 0.04f, 0.03f);
        cylinder(GOLD, place(0, 1.2f, 0.06f), 0.22f, 0.07f, 0.22f);
        for (int i = -1; i <= 1; i++) {
            cone(GOLD, place(i * 0.07f, 1.27f, 0.06f), 0.07f, 0.1f, 0.07f);
        }
        ball(RUBY, 0, 1.205f, 0.17f, 0.05f, 0.05f, 0.03f);
        for (int side = -1; side <= 1; side += 2) {
            cylinder(MANTIS_DARK, tilt(side * 0.09f, 1.3f, 0.04f, 0, 0, 1, -side * 28f), 0.025f, 0.3f, 0.025f);
            ball(GOLD, side * 0.165f, 1.43f, 0.04f, 0.06f, 0.06f, 0.06f);
        }
        node("eyes", 0, 1.02f, 0.14f);
        paint(SOLID);
        for (int side = -1; side <= 1; side += 2) {
            ball(MANTIS_EYE, side * 0.19f, 0, 0, 0.2f, 0.2f, 0.18f);
            ball(INK, side * 0.2f, 0, 0.08f, 0.08f, 0.1f, 0.04f);
            ball(WHITE, side * 0.21f, 0.03f, 0.095f, 0.03f, 0.03f, 0.012f);
        }
        for (int side = -1; side <= 1; side += 2) {
            node(side < 0 ? "armL" : "armR", side * 0.15f, 0.74f, 0.13f);
            paint(SOLID);
            capsule(MANTIS, tilt(0, -0.05f, 0.1f, 1, 0, 0, 60), 0.05f, 0.26f);
            for (int i = 0; i < 10; i++) { // the scythe: a hook of shrinking balls, curling up and back
                float angle = (-60 + i * 27) * MathUtils.degreesToRadians;
                float size = 0.115f - i * 0.0065f;
                ball(SCYTHE, 0, -0.02f + MathUtils.sin(angle) * 0.12f, 0.24f + MathUtils.cos(angle) * 0.12f,
                        size, size, size);
            }
        }
        return finish();
    }

    // ---------------------------------------------------------------- the menu's little world

    private Model island() {
        start();
        node("island", 0, 0, 0);
        paint(SOLID);
        cylinder(ISLAND, place(0, -0.45f, 0), 11f, 0.8f, 8.4f, 56);
        cylinder(SNOW, place(0, -0.04f, 0), 11.2f, 0.08f, 8.6f, 56);
        paint(SHINY);
        cylinder(ICE, place(-0.4f, 0.005f, 2.3f), 2.2f, 0.02f, 1.1f, 32);
        cylinder(ICE, place(3.2f, 0.005f, 1.2f), 1.4f, 0.02f, 0.8f, 32);
        return finish();
    }

    private Model podium() {
        start();
        node("podium", 0, 0, 0);
        paint(SOLID);
        cylinder(SUNNY, place(0, 0.16f, 0), 1.2f, 0.32f, 1.2f, 40);
        cylinder(WHITE, place(0, 0.34f, 0), 1.28f, 0.06f, 1.28f, 40);
        return finish();
    }

    private Model tree() {
        start();
        node("tree", 0, 0, 0);
        paint(SOLID);
        cylinder(TRUNK, place(0, 0.15f, 0), 0.16f, 0.3f, 0.16f);
        cone(PINE, place(0, 0.58f, 0), 0.95f, 0.62f, 0.95f);
        cone(PINE_LIGHT, place(0, 0.95f, 0), 0.74f, 0.52f, 0.74f);
        cone(PINE, place(0, 1.27f, 0), 0.5f, 0.44f, 0.5f);
        cone(SNOW, place(0, 1.42f, 0), 0.24f, 0.16f, 0.24f);
        ball(SNOW, 0.22f, 0.66f, 0.18f, 0.2f, 0.08f, 0.2f);
        ball(SNOW, -0.18f, 1.02f, 0.14f, 0.16f, 0.07f, 0.16f);
        return finish();
    }

    private Model cloud() {
        start();
        node("cloud", 0, 0, 0);
        paint(SOLID);
        ball(CLOUD, 0, 0, 0, 0.72f, 0.46f, 0.5f);
        ball(CLOUD, -0.36f, -0.06f, 0, 0.5f, 0.38f, 0.42f);
        ball(CLOUD, 0.36f, -0.07f, 0, 0.52f, 0.36f, 0.42f);
        return finish();
    }

    /** The Map Maker's cursor: a see-through yellow tile inside a thick glowing frame, with a bead on every corner. */
    private Model cursor() {
        start();
        node("cursor", 0, 0, 0);
        paint(DECAL);
        box(0xFFD23F70, 0, 0.02f, 0, 0.9f, 0.03f, 0.9f, 0.1f);
        glow.set(0.6f, 0.48f, 0.05f, 1f);
        paint(GLOW);
        for (int side = -1; side <= 1; side += 2) {
            box(SPARK, 0, 0.05f, side * 0.48f, 1.06f, 0.1f, 0.14f, 0.04f);
            box(SPARK, side * 0.48f, 0.05f, 0, 0.14f, 0.1f, 1.06f, 0.04f);
            for (int other = -1; other <= 1; other += 2) {
                ball(WHITE, side * 0.48f, 0.1f, other * 0.48f, 0.2f, 0.2f, 0.2f);
            }
        }
        return finish();
    }

    private Model drop() {
        start();
        node("drop", 0, 0, 0);
        paint(SHINY);
        ball(RAIN, 0, 0, 0, 0.05f, 0.13f, 0.05f);
        return finish();
    }

    // ---------------------------------------------------------------- building blocks

    private void start() {
        builder.begin();
        materials.clear();
        frame.idt();
    }

    private Model finish() {
        Model model = builder.end();
        made.add(model);
        return model;
    }

    private Node node(String id, float x, float y, float z) {
        Node node = builder.node();
        node.id = id;
        node.translation.set(x, y, z);
        return node;
    }

    /** Starts a new part of the current node in one of the materials. */
    private void paint(String materialId) {
        part = builder.part("part" + parts++, GL20.GL_TRIANGLES, VERTEX, material(materialId));
    }

    private Material material(String id) {
        return materials.computeIfAbsent(id, name -> switch (name) {
            case SHINY -> new Material(name, ColorAttribute.createDiffuse(Color.WHITE),
                    ColorAttribute.createSpecular(0.55f, 0.55f, 0.55f, 1f), FloatAttribute.createShininess(28f));
            case GLOW -> new Material(name, ColorAttribute.createDiffuse(Color.WHITE),
                    ColorAttribute.createEmissive(glow));
            case CLEAR -> new Material(name, ColorAttribute.createDiffuse(Color.WHITE),
                    ColorAttribute.createSpecular(0.6f, 0.6f, 0.6f, 1f), FloatAttribute.createShininess(30f),
                    new BlendingAttribute(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 1f),
                    new DepthTestAttribute(GL20.GL_LEQUAL, false));
            case DECAL -> new Material(name, ColorAttribute.createDiffuse(Color.WHITE),
                    new BlendingAttribute(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 1f),
                    new DepthTestAttribute(GL20.GL_LEQUAL, false), IntAttribute.createCullFace(GL20.GL_NONE));
            default -> new Material(name, ColorAttribute.createDiffuse(Color.WHITE),
                    ColorAttribute.createSpecular(0.12f, 0.12f, 0.12f, 1f), FloatAttribute.createShininess(10f));
        });
    }

    private void colour(int rgba) {
        part.setColor(colour.set(rgba));
    }

    private Matrix4 place(float x, float y, float z) {
        return at.set(frame).translate(x, y, z);
    }

    private Matrix4 tilt(float x, float y, float z, float axisX, float axisY, float axisZ, float degrees) {
        return place(x, y, z).rotate(axisX, axisY, axisZ, degrees);
    }

    /** An ellipsoid; width, height and depth are its full sizes. */
    private void ball(int rgba, float x, float y, float z, float width, float height, float depth) {
        ball(rgba, place(x, y, z), width, height, depth);
    }

    private void ball(int rgba, Matrix4 where, float width, float height, float depth) {
        colour(rgba);
        part.setVertexTransform(where);
        SphereShapeBuilder.build(part, width, height, depth, SEGMENTS, RINGS);
    }

    /** The top half of a ball, or the bottom half for an eggshell. */
    private void hemisphere(int rgba, Matrix4 where, float width, float height, float depth, boolean bottom) {
        colour(rgba);
        part.setVertexTransform(where);
        SphereShapeBuilder.build(part, width, height, depth, 24, 10, 0, 360, bottom ? 90 : 0, bottom ? 180 : 90);
    }

    private void cone(int rgba, Matrix4 where, float width, float height, float depth) {
        colour(rgba);
        part.setVertexTransform(where);
        ConeShapeBuilder.build(part, width, height, depth, SEGMENTS);
    }

    private void cylinder(int rgba, Matrix4 where, float width, float height, float depth) {
        cylinder(rgba, where, width, height, depth, SEGMENTS);
    }

    private void cylinder(int rgba, Matrix4 where, float width, float height, float depth, int segments) {
        colour(rgba);
        part.setVertexTransform(where);
        CylinderShapeBuilder.build(part, width, height, depth, segments);
    }

    private void capsule(int rgba, Matrix4 where, float radius, float height) {
        colour(rgba);
        part.setVertexTransform(where);
        CapsuleShapeBuilder.build(part, radius, height, SEGMENTS);
    }

    /** A band of small bumps around the y axis, like the line between two rows of an igloo's snow bricks. */
    private void ring(int rgba, float radius, float y, float centreZ, float thickness) {
        for (int i = 0; i < 28; i++) {
            float angle = i * MathUtils.PI2 / 28;
            if (MathUtils.sin(angle) > 0.55f) {
                continue; // leave the doorway free
            }
            ball(rgba, MathUtils.cos(angle) * radius, y, centreZ + MathUtils.sin(angle) * radius,
                    thickness * 2, thickness, thickness * 2);
        }
    }

    /** A dark disc that fades to nothing at its edge. */
    private void softDisc(float radius, float centreAlpha) {
        part.setColor(Color.WHITE);
        part.setVertexTransform(at.idt());
        normal.set(0, 1, 0);
        short centre = part.vertex(position.set(0, 0.012f, 0), normal, colour.set(0, 0, 0, centreAlpha), null);
        short previous = -1;
        for (int i = 0; i <= 32; i++) {
            float angle = i * MathUtils.PI2 / 32;
            short rim = part.vertex(position.set(MathUtils.cos(angle) * radius, 0.012f, MathUtils.sin(angle) * radius),
                    normal, colour.set(0, 0, 0, 0), null);
            if (i > 0) {
                part.triangle(centre, previous, rim);
            }
            previous = rim;
        }
    }

    private void box(int rgba, float x, float y, float z, float width, float height, float depth, float radius) {
        box(rgba, place(x, y, z), width, height, depth, radius);
    }

    /**
     * A box with rounded edges and corners, which makes blocks look like toys. Every point of a plain box
     * is pulled onto a ball of the corner radius around the nearest point of a smaller inner box; points
     * in the middle of a face stay where they are.
     */
    private void box(int rgba, Matrix4 where, float width, float height, float depth, float radius) {
        colour(rgba);
        part.setVertexTransform(where);
        float[] half = {width / 2, height / 2, depth / 2};
        float round = Math.max(0.001f, Math.min(radius, Math.min(half[0], Math.min(half[1], half[2]))));
        float[][] steps = {rim(half[0], round), rim(half[1], round), rim(half[2], round)};
        float[] point = new float[3];
        for (int fixed = 0; fixed < 3; fixed++) {
            int u = (fixed + 1) % 3;
            int v = (fixed + 2) % 3;
            for (int sign = -1; sign <= 1; sign += 2) {
                short[][] index = new short[steps[u].length][steps[v].length];
                for (int i = 0; i < steps[u].length; i++) {
                    for (int j = 0; j < steps[v].length; j++) {
                        point[fixed] = sign * half[fixed];
                        point[u] = steps[u][i];
                        point[v] = steps[v][j];
                        index[i][j] = roundedVertex(point, half, round);
                    }
                }
                for (int i = 0; i + 1 < steps[u].length; i++) {
                    for (int j = 0; j + 1 < steps[v].length; j++) {
                        // (u, v, fixed) is a right-handed order, so this winds counter-clockwise seen from outside
                        if (sign > 0) {
                            part.rect(index[i][j], index[i + 1][j], index[i + 1][j + 1], index[i][j + 1]);
                        } else {
                            part.rect(index[i][j], index[i][j + 1], index[i + 1][j + 1], index[i + 1][j]);
                        }
                    }
                }
            }
        }
    }

    private short roundedVertex(float[] point, float[] half, float round) {
        float innerX = MathUtils.clamp(point[0], round - half[0], half[0] - round);
        float innerY = MathUtils.clamp(point[1], round - half[1], half[1] - round);
        float innerZ = MathUtils.clamp(point[2], round - half[2], half[2] - round);
        normal.set(point[0] - innerX, point[1] - innerY, point[2] - innerZ).nor();
        position.set(innerX, innerY, innerZ).mulAdd(normal, round);
        return part.vertex(position, normal, null, null);
    }

    /**
     * Where the grid lines of one face go along one axis: evenly spread angles over each rounded edge,
     * one step across the flat middle. Package-private for the test.
     */
    static float[] rim(float half, float round) {
        float inner = half - round;
        float[] steps = new float[2 * ROUND_STEPS + 2];
        for (int k = 0; k <= ROUND_STEPS; k++) {
            float push = round * (float) Math.tan(Math.PI / 4 * k / ROUND_STEPS);
            steps[ROUND_STEPS - k] = -inner - push;
            steps[ROUND_STEPS + 1 + k] = inner + push;
        }
        return steps;
    }
}
