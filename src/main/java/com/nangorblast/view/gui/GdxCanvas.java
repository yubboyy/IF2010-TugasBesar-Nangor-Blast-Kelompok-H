package com.nangorblast.view.gui;

import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

/**
 * The window's 2D layer on top of {@link Scene3d} (G-06). Buttons and panels are real 3D keys from
 * {@link Keycaps}, drawn with an orthographic camera that matches the 2D coordinates, so their front face lies
 * exactly on the rectangle the painter asked for and text drawn after it lines up. Each key is slanted so its
 * side shows below the face as a lip, and lit from the top left, so its rounded edge shines.
 *
 * <p>Everything else is flat: the sky, soft shadows and gloss, icons from {@link IconArt}, text from
 * {@link TextImages}, and bubble letters. All of it is made in code at start-up. LibGDX thread only.
 */
final class GdxCanvas implements GuiCanvas, Disposable {

    private static final int SHEET = 512;
    private static final int DISC = 128;
    private static final int CORNER = 24;
    private static final int PATCH = 64;
    private static final int ICONS_PER_ROW = SHEET / IconArt.SIZE;
    private static final float[] RADII = {4, 8, 12, 16, 20, 24};
    private static final float OUTLINE = 2.5f;
    private static final float FIRST_DEPTH = 900;
    private static final float DEPTH_STEP = Keycaps.DEPTH + 2; // every key lies wholly in front of the ones before it
    private static final float SHINE_PERIOD = 2.6f;

    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport;
    private final SpriteBatch batch = new SpriteBatch();
    private final ModelBatch models = new ModelBatch();
    private final Environment light = new Environment();
    private final Keycaps keycaps = new Keycaps();
    private final TextImages texts = new TextImages();
    private final Texture sheet;
    private final TextureRegion disc;
    private final TextureRegion white;
    private final NinePatch[] rounded = new NinePatch[RADII.length];
    private final Map<Icon, TextureRegion> icons = new EnumMap<>(Icon.class);
    private final Color colour = new Color();
    private final Matrix4 slant = new Matrix4();
    private final Matrix4 windowProjection = new Matrix4();
    private final Rectangle area = new Rectangle();
    private final Rectangle scissor = new Rectangle();
    private final float[] gradient = new float[20];
    private int windowWidth = GuiLayout.WIDTH;
    private int windowHeight = GuiLayout.HEIGHT;
    private float depth;
    private float time;

    GdxCanvas() {
        camera.setToOrtho(true, GuiLayout.WIDTH, GuiLayout.HEIGHT);
        camera.near = -2000; // the keys sit between z = 0 and z = 1000, in front of nothing else
        camera.far = 2000;
        camera.update();
        viewport = new FitViewport(GuiLayout.WIDTH, GuiLayout.HEIGHT, camera);
        light.set(ColorAttribute.createAmbientLight(0.6f, 0.6f, 0.64f, 1f));
        light.add(new DirectionalLight().set(0.55f, 0.55f, 0.5f, 0.35f, 0.55f, 0.76f)); // from the top left, in front

        Pixmap art = new Pixmap(SHEET, SHEET, Pixmap.Format.RGBA8888);
        art.setBlending(Pixmap.Blending.None);
        drawDisc(art);
        drawRoundedSquare(art, DISC, 0);
        art.setColor(Color.WHITE);
        art.fillRectangle(DISC + PATCH, 0, 8, 8);
        Icon[] all = Icon.values();
        for (int i = 0; i < all.length; i++) {
            IconArt.paint(art, i % ICONS_PER_ROW * IconArt.SIZE, DISC + i / ICONS_PER_ROW * IconArt.SIZE, all[i]);
        }
        sheet = new Texture(art, true);
        sheet.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        art.dispose();

        disc = new TextureRegion(sheet, 0, 0, DISC, DISC);
        white = new TextureRegion(sheet, DISC + PATCH + 2, 2, 2, 2);
        TextureRegion square = new TextureRegion(sheet, DISC, 0, PATCH, PATCH);
        for (int i = 0; i < RADII.length; i++) {
            rounded[i] = new NinePatch(square, CORNER, CORNER, CORNER, CORNER);
            rounded[i].scale(RADII[i] / CORNER, RADII[i] / CORNER);
        }
        for (int i = 0; i < all.length; i++) {
            TextureRegion region = new TextureRegion(sheet, i % ICONS_PER_ROW * IconArt.SIZE,
                    DISC + i / ICONS_PER_ROW * IconArt.SIZE, IconArt.SIZE, IconArt.SIZE);
            region.flip(false, true); // because y grows downwards
            icons.put(all[i], region);
        }
        Gdx.app.log("GdxCanvas", "Text font: " + texts.fontName());
    }

    void resize(int width, int height) {
        if (width > 0 && height > 0) { // a minimised window reports 0 x 0
            windowWidth = width;
            windowHeight = height;
            viewport.update(width, height);
        }
    }

    /** Where the 16:9 picture sits in the window, in window pixels with y up; the 3D scene uses the same area. */
    int areaX() {
        return viewport.getScreenX();
    }

    int areaY() {
        return viewport.getScreenY();
    }

    int areaWidth() {
        return viewport.getScreenWidth();
    }

    int areaHeight() {
        return viewport.getScreenHeight();
    }

    /** Clears the whole window, bars included, to a sky that fades from {@code top} to {@code bottom}. */
    void sky(int top, int bottom) {
        ScreenUtils.clear(colour.set(bottom), true);
        HdpiUtils.glViewport(0, 0, windowWidth, windowHeight);
        windowProjection.setToOrtho2D(0, 0, windowWidth, windowHeight);
        batch.setProjectionMatrix(windowProjection);
        batch.begin();
        float topBits = colour.set(top).toFloatBits();
        float bottomBits = colour.set(bottom).toFloatBits();
        corner(0, 0, 0, bottomBits, white.getU(), white.getV2());
        corner(5, 0, windowHeight, topBits, white.getU(), white.getV());
        corner(10, windowWidth, windowHeight, topBits, white.getU2(), white.getV());
        corner(15, windowWidth, 0, bottomBits, white.getU2(), white.getV2());
        batch.draw(sheet, gradient, 0, gradient.length);
        batch.end();
    }

    private void corner(int at, float x, float y, float packedColour, float u, float v) {
        gradient[at] = x;
        gradient[at + 1] = y;
        gradient[at + 2] = packedColour;
        gradient[at + 3] = u;
        gradient[at + 4] = v;
    }

    /** Starts the 2D layer, in front of the 3D scene; {@code uiTime} drives the shine on lit buttons. */
    void begin(float uiTime) {
        time = uiTime;
        depth = FIRST_DEPTH;
        viewport.apply();
        Gdx.gl.glClear(GL20.GL_DEPTH_BUFFER_BIT); // the board is behind every panel
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
    }

    void end() {
        batch.end();
    }

    @Override
    public void block(float x, float y, float width, float height, float radius, int colour, float lip, Look look) {
        float rise = look == Look.LIT ? LIFT : 0;
        float top = y - rise;
        float side = Math.max(1, lip + rise);
        int face = switch (look) {
            case LIT -> GuiPalette.mix(colour, GuiPalette.WHITE, 0.14f);
            case OFF -> GuiPalette.mix(colour, GuiPalette.LOCKED, 0.7f);
            case RESTING -> colour;
        };
        patch(radius, x + 3, top + side + 4, width - 6, height, 0x0B122038); // soft shadow under the key
        if (look == Look.LIT) {
            for (int ring = 3; ring >= 1; ring--) {
                float grow = ring * 4f;
                patch(radius + grow, x - grow, top - grow, width + 2 * grow, height + side + 2 * grow,
                        GuiPalette.alpha(GuiPalette.SUNNY, 34));
            }
        }
        batch.end();
        float z = depth;
        depth -= DEPTH_STEP;
        drawKey(keycaps.key(width + 2 * OUTLINE, height + 2 * OUTLINE, radius + OUTLINE), x + width / 2, top + height / 2,
                side, GuiPalette.OUTLINE, z + 1);
        drawKey(keycaps.key(width, height, radius), x + width / 2, top + height / 2, side, face, z);
        batch.begin();
        if (look != Look.OFF) { // the plastic's gloss on the upper part of the face
            patch(radius - 4, x + 6, top + 4, width - 12, Math.max(4, height * 0.4f), 0xFFFFFF3A);
        }
        if (look == Look.LIT) {
            shine(x, top, width, height);
        }
    }

    /** The face stays on its rectangle; points further back slide down, so the key's side shows as a lip. */
    private void drawKey(ModelInstance key, float centreX, float centreY, float side, int rgba, float z) {
        slant.idt();
        slant.val[Matrix4.M12] = side / Keycaps.DEPTH;
        key.transform.setToTranslation(centreX, centreY, z).mul(slant);
        ColorAttribute diffuse = (ColorAttribute) key.materials.first().get(ColorAttribute.Diffuse);
        diffuse.color.set(rgba);
        models.begin(camera);
        models.render(key, light);
        models.end();
    }

    /** A band of light that sweeps across a lit button now and then, clipped to its face. */
    private void shine(float x, float top, float width, float height) {
        float cycle = (time % SHINE_PERIOD) / SHINE_PERIOD;
        if (cycle > 0.45f) {
            return;
        }
        batch.flush();
        area.set(x, top, width, height);
        ScissorStack.calculateScissors(camera, viewport.getScreenX(), viewport.getScreenY(), viewport.getScreenWidth(),
                viewport.getScreenHeight(), batch.getTransformMatrix(), area, scissor);
        if (ScissorStack.pushScissors(scissor)) {
            float sweep = x - 40 + (width + 80) * cycle / 0.45f;
            batch.setColor(1, 1, 1, 0.38f);
            batch.draw(white, sweep, top - 20, 0, 0, 22, height + 40, 1, 1, -20);
            batch.setColor(1, 1, 1, 0.22f);
            batch.draw(white, sweep + 30, top - 20, 0, 0, 9, height + 40, 1, 1, -20);
            batch.setColor(Color.WHITE);
            batch.flush();
            ScissorStack.popScissors();
        }
    }

    @Override
    public void disc(float centreX, float centreY, float radius, int rgba) {
        batch.setColor(colour.set(rgba));
        batch.draw(disc, centreX - radius, centreY - radius, radius * 2, radius * 2);
        batch.setColor(Color.WHITE);
    }

    @Override
    public void icon(Icon icon, float x, float y, float size) {
        batch.draw(icons.get(icon), x, y, size, size);
    }

    @Override
    public void text(String text, float x, float y, int rgba, float size) {
        draw(texts.picture(text, size, rgba, 0), x, y);
    }

    @Override
    public void outlined(String text, float x, float y, int fill, int outline, float size) {
        draw(texts.picture(text, size, fill, outline), x, y);
    }

    private void draw(TextImages.Picture picture, float x, float y) {
        batch.draw(picture.region(), x - picture.pad(), y - picture.pad(), picture.width(), picture.height());
    }

    @Override
    public float width(String text, float size) {
        return texts.width(text, size);
    }

    @Override
    public void bubbleText(String text, float centreX, float top, float cell, int[] colours, float time, float bounce) {
        letters(text, centreX, top, cell, colours, time, bounce, true);
    }

    @Override
    public void roundText(String text, float centreX, float top, float cell, int rgba) {
        letters(text, centreX, top, cell, new int[] {rgba}, 0, 0, false);
    }

    @Override
    public void scrim(float opacity) {
        batch.setColor(0.04f, 0.07f, 0.16f, opacity);
        batch.draw(white, 0, 0, GuiLayout.WIDTH, GuiLayout.HEIGHT);
        batch.setColor(Color.WHITE);
    }

    @Override
    public void dispose() {
        batch.dispose();
        models.dispose();
        keycaps.dispose();
        texts.dispose();
        sheet.dispose();
    }

    // ---------------------------------------------------------------- drawing helpers

    /** A soft rounded rectangle, for shadows, gloss and glow. */
    private void patch(float radius, float x, float y, float width, float height, int rgba) {
        if (width <= 0 || height <= 0) {
            return;
        }
        int pick = 0;
        for (int i = 0; i < RADII.length; i++) {
            if (RADII[i] <= Math.min(radius, Math.min(width, height) / 2)) {
                pick = i;
            }
        }
        rounded[pick].setColor(colour.set(rgba));
        rounded[pick].draw(batch, x, y, width, height);
    }

    private void letters(String text, float centreX, float top, float cell, int[] colours, float clock, float bounce,
            boolean glossy) {
        String upper = text.toUpperCase(Locale.ROOT);
        float left = centreX - GuiCanvas.bubbleWidth(upper, cell) / 2;
        int letter = 0;
        for (int i = 0; i < upper.length(); i++) {
            List<String> rows = GuiCanvas.glyph(upper.charAt(i));
            if (upper.charAt(i) != ' ') {
                int rgba = colours[letter % colours.length];
                float y = top - bounce * cell * MathUtils.sin(clock * 4 + letter * 0.7f);
                strokes(rows, left, y + cell * (glossy ? 0.45f : 0.3f), cell, cell * 1.1f,
                        GuiPalette.mix(rgba, 0x000000FF, 0.35f));
                strokes(rows, left, y, cell, cell * 1.1f, rgba);
                if (glossy) {
                    strokes(rows, left - cell * 0.12f, y - cell * 0.2f, cell, cell * 0.3f,
                            GuiPalette.mix(rgba, GuiPalette.WHITE, 0.6f));
                }
                letter++;
            }
            left += (rows.get(0).length() + 1) * cell;
        }
    }

    /**
     * Joins the '#' cells of a glyph into rounded strokes: a dot on every cell, a bar to each neighbour on the
     * right and below, and a slanted bar to a diagonal neighbour that has no other way to connect.
     */
    private void strokes(List<String> rows, float left, float top, float cell, float thickness, int rgba) {
        batch.setColor(colour.set(rgba));
        float half = thickness / 2;
        float diagonal = cell * (float) Math.sqrt(2);
        for (int row = 0; row < rows.size(); row++) {
            for (int column = 0; column < rows.get(row).length(); column++) {
                if (!filled(rows, row, column)) {
                    continue;
                }
                float x = left + column * cell + cell / 2;
                float y = top + row * cell + cell / 2;
                batch.draw(disc, x - half, y - half, thickness, thickness);
                if (filled(rows, row, column + 1)) {
                    batch.draw(white, x, y - half, cell, thickness);
                }
                if (filled(rows, row + 1, column)) {
                    batch.draw(white, x - half, y, thickness, cell);
                }
                if (filled(rows, row + 1, column + 1) && !filled(rows, row, column + 1) && !filled(rows, row + 1, column)) {
                    batch.draw(white, x, y - half, 0, half, diagonal, thickness, 1, 1, 45);
                }
                if (filled(rows, row + 1, column - 1) && !filled(rows, row, column - 1) && !filled(rows, row + 1, column)) {
                    batch.draw(white, x, y - half, 0, half, diagonal, thickness, 1, 1, 135);
                }
            }
        }
        batch.setColor(Color.WHITE);
    }

    private static boolean filled(List<String> rows, int row, int column) {
        return row >= 0 && row < rows.size() && column >= 0 && column < rows.get(row).length()
                && rows.get(row).charAt(column) == '#';
    }

    private static void drawDisc(Pixmap art) {
        float centre = DISC / 2f;
        float radius = centre - 2;
        for (int y = 0; y < DISC; y++) {
            for (int x = 0; x < DISC; x++) {
                float distance = (float) Math.hypot(x + 0.5f - centre, y + 0.5f - centre);
                art.drawPixel(x, y, Color.rgba8888(1, 1, 1, MathUtils.clamp(radius - distance + 0.5f, 0, 1)));
            }
        }
    }

    /** A white square with round corners for the soft patches; its edge is smoothed by its distance. */
    private static void drawRoundedSquare(Pixmap art, int left, int top) {
        float half = PATCH / 2f;
        float inner = half - CORNER;
        for (int y = 0; y < PATCH; y++) {
            for (int x = 0; x < PATCH; x++) {
                float qx = Math.abs(x + 0.5f - half) - inner;
                float qy = Math.abs(y + 0.5f - half) - inner;
                float outside = (float) Math.hypot(Math.max(qx, 0), Math.max(qy, 0)) + Math.min(Math.max(qx, qy), 0) - CORNER;
                art.drawPixel(left + x, top + y, Color.rgba8888(1, 1, 1, MathUtils.clamp(0.5f - outside, 0, 1)));
            }
        }
    }
}
