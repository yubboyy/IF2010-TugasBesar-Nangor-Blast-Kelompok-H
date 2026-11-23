package com.nangorblast.view.gui;

import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;

/**
 * Aims the 3D camera at the board. It looks down from the south at a fixed angle and comes as close as it
 * can while every tile, wall tops included, stays between the HUD bars, centred between them. Only
 * camera maths, no OpenGL, so it is tested without a window.
 */
final class BoardCamera {

    /** The highest thing on a tile (a wall with its snow cap) that must stay on screen. */
    static final float TALLEST = 0.85f;
    /** How far to the left and right edge the board may reach, in normalised device coordinates. */
    static final float SIDE = 0.97f;

    private static final int SEARCH_STEPS = 40;
    private static final int CENTRING_PASSES = 4;
    private static final float NUDGE = 0.25f;

    private BoardCamera() {
    }

    /** {@code top} and {@code bottom} are the band the board must fit in, in normalised device coordinates. */
    static void frame(PerspectiveCamera camera, int columns, int rows, float pitchDegrees, float top, float bottom) {
        Vector3 target = new Vector3(columns / 2f, 0, rows / 2f);
        Vector3 back = new Vector3(0, MathUtils.sinDeg(pitchDegrees), MathUtils.cosDeg(pitchDegrees));
        float wanted = (top + bottom) / 2;
        for (int pass = 0; pass < CENTRING_PASSES; pass++) {
            // The near rows look bigger than the far ones, so slide the aim until the board sits in the middle.
            float distance = closest(camera, target, back, columns, rows, top, bottom);
            float now = middle(camera, columns, rows);
            target.z += NUDGE;
            aim(camera, target, back, distance);
            float slope = (middle(camera, columns, rows) - now) / NUDGE;
            target.z -= NUDGE;
            if (Math.abs(slope) > 1e-4f) {
                target.z -= (now - wanted) / slope;
            }
        }
        aim(camera, target, back, closest(camera, target, back, columns, rows, top, bottom));
    }

    /** The smallest x, largest x, smallest y and largest y the board's corners land on, in normalised device coordinates. */
    static float[] span(PerspectiveCamera camera, int columns, int rows) {
        float[] box = {Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE};
        Vector3 corner = new Vector3();
        for (int i = 0; i < 8; i++) {
            corner.set((i & 1) == 0 ? 0 : columns, (i & 2) == 0 ? 0 : TALLEST, (i & 4) == 0 ? 0 : rows)
                    .prj(camera.combined);
            box[0] = Math.min(box[0], corner.x);
            box[1] = Math.max(box[1], corner.x);
            box[2] = Math.min(box[2], corner.y);
            box[3] = Math.max(box[3], corner.y);
        }
        return box;
    }

    /** The shortest distance at which the board still fits, found by halving the search range. */
    private static float closest(PerspectiveCamera camera, Vector3 target, Vector3 back, int columns, int rows,
            float top, float bottom) {
        float near = 1;
        float far = 500;
        for (int step = 0; step < SEARCH_STEPS; step++) {
            float distance = (near + far) / 2;
            aim(camera, target, back, distance);
            float[] box = span(camera, columns, rows);
            boolean fits = box[0] >= -SIDE && box[1] <= SIDE && box[2] >= bottom && box[3] <= top;
            if (fits) {
                far = distance;
            } else {
                near = distance;
            }
        }
        aim(camera, target, back, far);
        return far;
    }

    private static float middle(PerspectiveCamera camera, int columns, int rows) {
        float[] box = span(camera, columns, rows);
        return (box[2] + box[3]) / 2;
    }

    private static void aim(PerspectiveCamera camera, Vector3 target, Vector3 back, float distance) {
        camera.position.set(target).mulAdd(back, distance);
        camera.direction.set(back).scl(-1);
        camera.up.set(0, 1, 0);
        camera.update();
    }
}
