package com.nangorblast.view.gui;

import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.LineMetrics;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

/**
 * Turns a line of text into a picture with Java's own font renderer (AWT), so the window gets bold, rounded,
 * crisp letters of any size without shipping a font file: it takes a rounded font the computer already has
 * (Arial Rounded MT Bold on Windows and macOS) and otherwise the system's bold sans-serif.
 *
 * <p>Each picture is drawn at twice the reference size and kept, so a label is rendered once and stays sharp
 * in a large window. LibGDX thread only. AWT runs headless (set by {@link GuiLauncher}), so it opens no window.
 */
final class TextImages implements Disposable {

    /** A rendered line. Sizes are reference pixels; {@code pad} is the room left around the letters. */
    record Picture(TextureRegion region, float width, float height, float pad) {
    }

    private record Key(String text, int tenths, int fill, int outline) {
    }

    private static final int DETAIL = 2;
    private static final float OUTLINE_SHARE = 0.13f; // outline width on each side, as a share of the font size
    private static final int KEPT = 400;
    private static final String[][] FONTS = { // family, and whether Java should make it bold
        {"Arial Rounded MT Bold", "as is"}, {"Varela Round", "bold"}, {"Nunito", "bold"}, {"Segoe UI Black", "as is"},
        {"Verdana", "bold"}, {"DejaVu Sans", "bold"}};

    private final Font font = pickFont();
    private final FontRenderContext context = new FontRenderContext(null, true, true);
    private final Map<Integer, Font> sizes = new HashMap<>();
    private final Map<Key, Picture> kept = new LinkedHashMap<>(64, 0.75f, true); // least recently used first

    String fontName() {
        return font.getFontName(Locale.ROOT);
    }

    /** How wide the letters of {@code text} are at this size, without the outline. */
    float width(String text, float size) {
        return text.isEmpty() ? 0 : (float) sized(size).getStringBounds(text, context).getWidth();
    }

    Picture picture(String text, float size, int fill, int outline) {
        Key key = new Key(text, Math.round(size * 10), fill, outline);
        Picture picture = kept.get(key);
        if (picture == null) {
            picture = draw(text, size, fill, outline);
            kept.put(key, picture);
            if (kept.size() > KEPT) {
                Iterator<Picture> oldest = kept.values().iterator();
                oldest.next().region().getTexture().dispose();
                oldest.remove();
            }
        }
        return picture;
    }

    @Override
    public void dispose() {
        kept.values().forEach(picture -> picture.region().getTexture().dispose());
        kept.clear();
    }

    private Picture draw(String text, float size, int fill, int outline) {
        Font big = sized(size * DETAIL);
        LineMetrics metrics = big.getLineMetrics("Hg", context);
        float stroke = outline == 0 ? 0 : size * OUTLINE_SHARE * DETAIL;
        float pad = stroke + 2;
        TextLayout layout = text.isEmpty() ? null : new TextLayout(text, big, context);
        float advance = layout == null ? 0 : layout.getAdvance();
        int width = Math.max(1, (int) Math.ceil(advance + 2 * pad));
        int height = Math.max(1, (int) Math.ceil(metrics.getAscent() + metrics.getDescent() + 2 * pad));
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        if (layout != null) {
            Graphics2D pen = image.createGraphics();
            pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pen.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            pen.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            pen.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            Shape letters = layout.getOutline(AffineTransform.getTranslateInstance(pad, pad + metrics.getAscent()));
            if (stroke > 0) { // the outline first, so the fill covers its inner half
                pen.setColor(awt(outline));
                pen.setStroke(new BasicStroke(stroke * 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                pen.draw(letters);
            }
            pen.setColor(awt(fill));
            pen.fill(letters);
            pen.dispose();
        }
        Pixmap pixmap = new Pixmap(width, height, Pixmap.Format.RGBA8888);
        int[] argb = image.getRGB(0, 0, width, height, null, 0, width);
        ByteBuffer bytes = pixmap.getPixels();
        for (int i = 0; i < argb.length; i++) {
            bytes.put(4 * i, (byte) (argb[i] >>> 16));
            bytes.put(4 * i + 1, (byte) (argb[i] >>> 8));
            bytes.put(4 * i + 2, (byte) argb[i]);
            bytes.put(4 * i + 3, (byte) (argb[i] >>> 24));
        }
        Texture texture = new Texture(pixmap, true);
        texture.setFilter(TextureFilter.MipMapLinearLinear, TextureFilter.Linear);
        pixmap.dispose();
        TextureRegion region = new TextureRegion(texture);
        region.flip(false, true); // because y grows downwards in the window's 2D layer
        return new Picture(region, width / (float) DETAIL, height / (float) DETAIL, pad / DETAIL);
    }

    private Font sized(float size) {
        return sizes.computeIfAbsent(Math.round(size * 10), tenths -> font.deriveFont(tenths / 10f));
    }

    private static java.awt.Color awt(int rgba) {
        return new java.awt.Color((rgba >>> 24) & 0xFF, (rgba >>> 16) & 0xFF, (rgba >>> 8) & 0xFF, rgba & 0xFF);
    }

    private static Font pickFont() {
        Set<String> installed = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames(Locale.ROOT)));
        for (String[] choice : FONTS) {
            if (installed.contains(choice[0])) {
                return new Font(choice[0], choice[1].equals("bold") ? Font.BOLD : Font.PLAIN, 24);
            }
        }
        return new Font(Font.SANS_SERIF, Font.BOLD, 24);
    }
}
