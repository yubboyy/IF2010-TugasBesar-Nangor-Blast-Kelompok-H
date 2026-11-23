package com.nangorblast.view.gui;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.FloatAttribute;
import com.badlogic.gdx.graphics.g3d.utils.MeshPartBuilder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;

/**
 * The 3D keys under the menu buttons and HUD panels: a rounded rectangle pushed back into the screen, with a
 * softly rounded front edge that catches the light. One mesh is built for each size that is drawn and kept for
 * later frames. In the window's 2D layer y grows downwards and z goes into the screen: the front face is at
 * z = 0 and the key reaches back to z = {@link #DEPTH}. LibGDX thread only.
 */
final class Keycaps implements Disposable {

    static final float DEPTH = 16;

    private static final int CORNER_STEPS = 6;
    private static final int BEVEL_STEPS = 3;
    private static final float BEVEL = 5;
    private static final int KEPT = 160;

    private record Size(int width, int height, int radius) {
    }

    private final ModelBuilder builder = new ModelBuilder();
    private final Map<Size, ModelInstance> kept = new LinkedHashMap<>(32, 0.75f, true); // least recently used first
    private final Vector3 edge = new Vector3();
    private final Vector3 diagonal = new Vector3();

    /** A key whose front face is {@code width} x {@code height} with corners of {@code radius}. */
    ModelInstance key(float width, float height, float radius) {
        int w = Math.max(4, Math.round(width));
        int h = Math.max(4, Math.round(height));
        Size size = new Size(w, h, Math.max(2, Math.min(Math.round(radius), Math.min(w, h) / 2)));
        ModelInstance key = kept.get(size);
        if (key == null) {
            key = new ModelInstance(build(size));
            kept.put(size, key);
            if (kept.size() > KEPT) {
                Iterator<ModelInstance> oldest = kept.values().iterator();
                oldest.next().model.dispose();
                oldest.remove();
            }
        }
        return key;
    }

    @Override
    public void dispose() {
        kept.values().forEach(key -> key.model.dispose());
        kept.clear();
    }

    /**
     * Rings of points around the outline, from the front face's edge round the bevel to the side, then one ring
     * at the back; the front face is a fan from its middle. Every face is wound to point outwards.
     */
    private Model build(Size size) {
        float halfWidth = size.width() / 2f;
        float halfHeight = size.height() / 2f;
        float radius = size.radius();
        float bevel = Math.max(0.5f, Math.min(BEVEL, radius * 0.6f));
        int around = 4 * (CORNER_STEPS + 1);
        int rings = BEVEL_STEPS + 2;

        builder.begin();
        MeshPartBuilder part = builder.part("key", GL20.GL_TRIANGLES, Usage.Position | Usage.Normal,
                new Material(ColorAttribute.createDiffuse(Color.WHITE),
                        ColorAttribute.createSpecular(0.22f, 0.22f, 0.22f, 1f), FloatAttribute.createShininess(14f)));
        short[][] index = new short[rings][around];
        Vector3[][] point = new Vector3[rings][around];
        Vector3[][] facing = new Vector3[rings][around];
        for (int ring = 0; ring < rings; ring++) {
            float tilt = ring <= BEVEL_STEPS ? MathUtils.HALF_PI * ring / BEVEL_STEPS : MathUtils.HALF_PI;
            float inset = bevel * (1 - MathUtils.sin(tilt));
            float z = ring <= BEVEL_STEPS ? bevel * (1 - MathUtils.cos(tilt)) : DEPTH;
            for (int i = 0; i < around; i++) {
                int corner = i / (CORNER_STEPS + 1); // 0 bottom right, 1 bottom left, 2 top left, 3 top right
                float angle = (corner + (i % (CORNER_STEPS + 1)) / (float) CORNER_STEPS) * MathUtils.HALF_PI;
                float cos = MathUtils.cos(angle);
                float sin = MathUtils.sin(angle);
                float centreX = corner == 0 || corner == 3 ? halfWidth - radius : radius - halfWidth;
                float centreY = corner < 2 ? halfHeight - radius : radius - halfHeight;
                point[ring][i] = new Vector3(centreX + (radius - inset) * cos, centreY + (radius - inset) * sin, z);
                facing[ring][i] = new Vector3(cos * MathUtils.sin(tilt), sin * MathUtils.sin(tilt), -MathUtils.cos(tilt)).nor();
                index[ring][i] = part.vertex(point[ring][i], facing[ring][i], null, null);
            }
        }
        Vector3 front = new Vector3(0, 0, -1);
        Vector3 middle = new Vector3();
        short centre = part.vertex(middle, front, null, null);
        for (int i = 0; i < around; i++) {
            int next = (i + 1) % around;
            if (outwards(middle, point[0][i], point[0][next], front)) {
                part.triangle(centre, index[0][i], index[0][next]);
            } else {
                part.triangle(centre, index[0][next], index[0][i]);
            }
        }
        for (int ring = 0; ring + 1 < rings; ring++) {
            for (int i = 0; i < around; i++) {
                int next = (i + 1) % around;
                Vector3 out = facing[ring][i].cpy().add(facing[ring + 1][next]);
                if (outwards(point[ring][i], point[ring][next], point[ring + 1][next], out)) {
                    part.rect(index[ring][i], index[ring][next], index[ring + 1][next], index[ring + 1][i]);
                } else {
                    part.rect(index[ring][i], index[ring + 1][i], index[ring + 1][next], index[ring][next]);
                }
            }
        }
        return builder.end();
    }

    /** Whether a, b, c turn counter-clockwise seen from where {@code out} points, which makes the face visible. */
    private boolean outwards(Vector3 a, Vector3 b, Vector3 c, Vector3 out) {
        return edge.set(b).sub(a).crs(diagonal.set(c).sub(a)).dot(out) > 0;
    }
}
