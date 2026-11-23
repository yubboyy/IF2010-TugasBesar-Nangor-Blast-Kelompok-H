package com.nangorblast.view.gui;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.nangorblast.view.BlockLetters;

/**
 * The LibGDX {@link GuiCanvas} (G-01). All art is packed into one texture at start-up, and the
 * 1024 x 576 reference window is scaled as a whole, with black bars where the shape differs.
 *
 * <p>The only class that draws with OpenGL. Use it on the LibGDX thread only.
 */
final class GdxCanvas implements GuiCanvas, Disposable {

    private static final int ATLAS_SIZE = 512;
    private static final int PADDING = 1; // a copy of the edge, so scaling never picks up the neighbour's colour
    private static final int WHITE_PATCH = 8;
    private static final float FRAME_SECONDS = 0.35f;
    private static final int LINE_THICKNESS = 2;
    private static final int TEXT_INSET = 2; // from the top of an 18 pixel line to the top of a capital

    private final SpriteBatch batch;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final FitViewport viewport;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    private final Color colour = new Color();
    private final Texture atlas;
    private final TextureRegion white;
    private final Map<SpriteId, TextureRegion[]> sprites = new EnumMap<>(SpriteId.class);
    private final Map<AvatarId, TextureRegion> avatars = new EnumMap<>(AvatarId.class);
    private int frameNumber;

    // Where the next picture goes while the atlas is packed.
    private int packX;
    private int packY;
    private int packRowHeight;

    GdxCanvas() {
        batch = new SpriteBatch();
        camera.setToOrtho(true, GuiLayout.WIDTH, GuiLayout.HEIGHT); // y grows downwards, like the terminal's rows
        viewport = new FitViewport(GuiLayout.WIDTH, GuiLayout.HEIGHT, camera);
        font = new BitmapFont(true);
        font.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);

        Pixmap sheet = new Pixmap(ATLAS_SIZE, ATLAS_SIZE, Pixmap.Format.RGBA8888);
        sheet.setBlending(Pixmap.Blending.None);
        sheet.setColor(Color.WHITE);
        sheet.fillRectangle(0, 0, WHITE_PATCH, WHITE_PATCH);
        packX = WHITE_PATCH;
        packRowHeight = WHITE_PATCH;
        Map<SpriteId, int[][]> spriteCorners = new EnumMap<>(SpriteId.class);
        for (SpriteId id : SpriteId.values()) {
            List<int[]> frames = SpriteArt.frames(id);
            spriteCorners.put(id, frames.stream().map(frame -> pack(sheet, frame, SpriteArt.SIZE)).toArray(int[][]::new));
        }
        Map<AvatarId, int[]> avatarCorners = new EnumMap<>(AvatarId.class);
        for (AvatarId id : AvatarId.values()) {
            avatarCorners.put(id, pack(sheet, AvatarArt.pixels(id), AvatarArt.SIZE));
        }
        atlas = new Texture(sheet);
        atlas.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
        sheet.dispose();

        white = new TextureRegion(atlas, WHITE_PATCH / 2, WHITE_PATCH / 2, 1, 1);
        spriteCorners.forEach((id, corners) -> {
            TextureRegion[] regions = new TextureRegion[corners.length];
            for (int i = 0; i < corners.length; i++) {
                regions[i] = region(corners[i], SpriteArt.SIZE);
            }
            sprites.put(id, regions);
        });
        avatarCorners.forEach((id, corner) -> avatars.put(id, region(corner, AvatarArt.SIZE)));
    }

    /** Copies a picture onto the sheet. @return the corner it got */
    private int[] pack(Pixmap sheet, int[] pixels, int size) {
        int cell = size + 2 * PADDING;
        if (packX + cell > ATLAS_SIZE) {
            packX = 0;
            packY += packRowHeight;
            packRowHeight = 0;
        }
        if (packY + cell > ATLAS_SIZE) {
            throw new IllegalStateException("The art no longer fits a " + ATLAS_SIZE + " pixel atlas");
        }
        for (int y = -PADDING; y < size + PADDING; y++) {
            for (int x = -PADDING; x < size + PADDING; x++) {
                int nearestX = Math.max(0, Math.min(size - 1, x));
                int nearestY = Math.max(0, Math.min(size - 1, y));
                sheet.drawPixel(packX + PADDING + x, packY + PADDING + y, pixels[nearestY * size + nearestX]);
            }
        }
        int[] corner = {packX + PADDING, packY + PADDING};
        packX += cell;
        packRowHeight = Math.max(packRowHeight, cell);
        return corner;
    }

    private TextureRegion region(int[] corner, int size) {
        TextureRegion region = new TextureRegion(atlas, corner[0], corner[1], size, size);
        region.flip(false, true); // because y grows downwards
        return region;
    }

    void resize(int width, int height) {
        if (width > 0 && height > 0) { // a minimised window reports 0 x 0
            viewport.update(width, height);
        }
    }

    /** Starts a frame. {@code seconds} is the animation clock, which stands still while paused. */
    void begin(float seconds) {
        frameNumber = (int) (seconds / FRAME_SECONDS);
        ScreenUtils.clear(Color.BLACK);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
    }

    void end() {
        batch.end();
    }

    @Override
    public void fill(int x, int y, int width, int height, Tint tint) {
        Color.rgba8888ToColor(colour, GuiPalette.rgba(tint));
        batch.setColor(colour);
        batch.draw(white, x, y, width, height);
        batch.setColor(Color.WHITE);
    }

    @Override
    public void scrim(float opacity) {
        batch.setColor(0, 0, 0, opacity);
        batch.draw(white, 0, 0, GuiLayout.WIDTH, GuiLayout.HEIGHT);
        batch.setColor(Color.WHITE);
    }

    @Override
    public void frame(int x, int y, int width, int height, Tint tint) {
        fill(x, y, width, LINE_THICKNESS, tint);
        fill(x, y + height - LINE_THICKNESS, width, LINE_THICKNESS, tint);
        fill(x, y, LINE_THICKNESS, height, tint);
        fill(x + width - LINE_THICKNESS, y, LINE_THICKNESS, height, tint);
    }

    @Override
    public void sprite(SpriteId id, int x, int y, int size) {
        TextureRegion[] frames = sprites.get(id);
        batch.draw(frames[frameNumber % frames.length], x, y, size, size);
    }

    @Override
    public void avatar(AvatarId id, int x, int y, int size) {
        batch.draw(avatars.get(id), x, y, size, size);
    }

    @Override
    public void text(String text, int x, int y, Tint tint) {
        Color.rgba8888ToColor(colour, GuiPalette.rgba(tint));
        font.setColor(colour);
        font.draw(batch, text, x, y + TEXT_INSET);
    }

    @Override
    public void textCentered(String text, int centerX, int y, Tint tint) {
        text(text, centerX - textWidth(text) / 2, y, tint);
    }

    @Override
    public void blockText(String text, int centerX, int y, int cell, Tint tint) {
        List<String> rows = BlockLetters.render(text);
        int left = centerX - rows.get(0).length() * cell / 2;
        Color.rgba8888ToColor(colour, GuiPalette.rgba(tint));
        batch.setColor(colour);
        for (int row = 0; row < rows.size(); row++) {
            for (int column = 0; column < rows.get(row).length(); column++) {
                if (rows.get(row).charAt(column) == '#') {
                    batch.draw(white, left + column * cell, y + row * cell, cell, cell);
                }
            }
        }
        batch.setColor(Color.WHITE);
    }

    @Override
    public int textWidth(String text) {
        layout.setText(font, text);
        return (int) Math.ceil(layout.width);
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
        atlas.dispose();
    }
}
