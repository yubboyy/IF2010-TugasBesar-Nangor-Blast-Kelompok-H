package com.nangorblast.view.gui;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.math.MathUtils;

/**
 * Paints every {@link Icon} from simple shapes (circles, boxes, triangles, polygons), so there is no image
 * file. Each icon is 64 x 64 pixels with y growing downwards; every pixel averages 16 samples, which gives
 * smooth edges. Menu icons are white with a dark outline, like the text on the buttons.
 */
final class IconArt {

    static final int SIZE = 64;

    private static final int SAMPLES = 4; // per side of a pixel
    private static final int OUTLINE = 0x14213DFF;
    private static final int WHITE = 0xFFFFFFFF;

    @FunctionalInterface
    private interface Shape {
        boolean contains(float x, float y);
    }

    private record Layer(Shape shape, int rgba) {
    }

    private IconArt() {
    }

    /** One icon on its own, for the window's icon. */
    static Pixmap pixmap(Icon icon) {
        Pixmap pixmap = new Pixmap(SIZE, SIZE, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);
        paint(pixmap, 0, 0, icon);
        return pixmap;
    }

    static void paint(Pixmap sheet, int left, int top, Icon icon) {
        List<Layer> layers = layers(icon);
        float samples = SAMPLES * SAMPLES;
        for (int py = 0; py < SIZE; py++) {
            for (int px = 0; px < SIZE; px++) {
                float red = 0;
                float green = 0;
                float blue = 0;
                float alpha = 0;
                for (int sy = 0; sy < SAMPLES; sy++) {
                    for (int sx = 0; sx < SAMPLES; sx++) {
                        float x = px + (sx + 0.5f) / SAMPLES;
                        float y = py + (sy + 0.5f) / SAMPLES;
                        for (int i = layers.size() - 1; i >= 0; i--) { // the top layer wins
                            int rgba = layers.get(i).rgba();
                            if (layers.get(i).shape().contains(x, y)) {
                                float a = (rgba & 0xFF) / 255f;
                                red += ((rgba >>> 24) & 0xFF) / 255f * a;
                                green += ((rgba >>> 16) & 0xFF) / 255f * a;
                                blue += ((rgba >>> 8) & 0xFF) / 255f * a;
                                alpha += a;
                                break;
                            }
                        }
                    }
                }
                int pixel = alpha == 0 ? 0 : Color.rgba8888(red / alpha, green / alpha, blue / alpha, alpha / samples);
                sheet.drawPixel(left + px, top + py, pixel);
            }
        }
    }

    /** Bottom layer first. */
    private static List<Layer> layers(Icon icon) {
        return switch (icon) {
            case HEART -> List.of(new Layer(heart(3), 0xB3203CFF), new Layer(heart(0), 0xFF4D6DFF),
                    new Layer(circle(19, 21, 4), 0xFFFFFFB0));
            case HEART_EMPTY -> List.of(new Layer(heart(3), 0x8A94A6FF), new Layer(heart(0), 0xE3E8F0FF));
            case BOMB -> List.of(new Layer(circle(29, 37, 22), 0x111827FF), new Layer(circle(29, 37, 19), 0x2E3354FF),
                    new Layer(circle(22, 30, 5), 0xFFFFFFC0), new Layer(rect(24, 12, 34, 19), 0x9AA5B8FF),
                    new Layer(rect(31, 6, 35, 13), 0xC9A27EFF), new Layer(circle(40, 8, 7), 0xFFD23FFF),
                    new Layer(circle(40, 8, 3), WHITE));
            case FLAME -> List.of(new Layer(any(circle(32, 42, 18), triangle(14, 40, 50, 40, 32, 3)), 0xC2410CFF),
                    new Layer(any(circle(32, 42, 15), triangle(17, 40, 47, 40, 32, 8)), 0xFF7F11FF),
                    new Layer(any(circle(32, 46, 8), triangle(24, 44, 40, 44, 32, 25)), 0xFFD23FFF));
            case CLOCK -> List.of(new Layer(rect(27, 3, 37, 9), OUTLINE), new Layer(circle(32, 34, 26), OUTLINE),
                    new Layer(circle(32, 34, 21), WHITE), new Layer(rect(30.5f, 18, 33.5f, 35), OUTLINE),
                    new Layer(rect(31, 32.5f, 45, 35.5f), 0xFF5A5FFF), new Layer(circle(32, 34, 3.5f), OUTLINE));
            case STAR -> List.of(new Layer(polygon(star(32, 34, 31, 14)), 0xE09A00FF),
                    new Layer(polygon(star(32, 34, 26, 11.5f)), 0xFFD23FFF), new Layer(circle(26, 27, 3.5f), 0xFFFFFFC0));
            case LOCK -> List.of(new Layer((x, y) -> y <= 30 && ring(32, 28, 10, 16).contains(x, y), 0x8A94A6FF),
                    new Layer(rect(12, 27, 52, 61), 0xB7791FFF), new Layer(rect(15, 30, 49, 58), 0xFFC93CFF),
                    new Layer(any(circle(32, 41, 4.5f), rect(30.5f, 41, 33.5f, 51)), 0x7A4E00FF));
            case BLOB -> List.of(new Layer(triangle(12, 21, 24, 13, 14, 4), 0xFFE66DFF),
                    new Layer(triangle(52, 21, 40, 13, 50, 4), 0xFFE66DFF), new Layer(circle(32, 37, 26), 0x9B1C1CFF),
                    new Layer(circle(32, 37, 23), 0xFF6B6BFF), new Layer(any(circle(23, 33, 7), circle(41, 33, 7)), WHITE),
                    new Layer(any(circle(24, 34, 3.5f), circle(42, 34, 3.5f)), 0x1F2A44FF),
                    new Layer(rect(25, 46, 39, 50), 0x7A1F2BFF));
            case CROWN -> List.of(new Layer(polygon(7, 54, 7, 22, 20, 36, 32, 13, 44, 36, 57, 22, 57, 54), 0xE09A00FF),
                    new Layer(polygon(10, 51, 10, 28, 20, 40, 32, 19, 44, 40, 54, 28, 54, 51), 0xFFC83DFF),
                    new Layer(any(circle(7, 20, 5), circle(32, 11, 5), circle(57, 20, 5)), 0xFFC83DFF),
                    new Layer(circle(32, 42, 5), 0xFF3B5CFF),
                    new Layer(any(circle(19, 44, 3.5f), circle(45, 44, 3.5f)), 0x3FA9F5FF));
            case DOOR -> List.of(new Layer(any(rect(15, 26, 49, 61), circle(32, 26, 17)), 0x5C3D2EFF),
                    new Layer(any(rect(18, 27, 46, 58), circle(32, 27, 14)), 0x9C6B3CFF),
                    new Layer(circle(40, 44, 3.5f), 0xFFD23FFF));
            case DOOR_OPEN -> List.of(new Layer(any(rect(15, 26, 49, 61), circle(32, 26, 17)), 0x15803DFF),
                    new Layer(any(rect(18, 27, 46, 58), circle(32, 27, 14)), 0x2EE88AFF),
                    new Layer(polygon(star(32, 38, 12, 5)), WHITE));
            case ARROW_LEFT -> List.of(new Layer(triangle(10, 32, 46, 10, 46, 54), 0x1F2A44FF));
            case ARROW_RIGHT -> List.of(new Layer(triangle(54, 32, 18, 10, 18, 54), 0x1F2A44FF));
            case PLAY -> List.of(new Layer(polygon(14, 6, 14, 58, 59, 32), OUTLINE),
                    new Layer(polygon(20, 15, 20, 49, 48, 32), WHITE));
            case TWO_PLAYERS -> List.of( // B04: two players side by side, the front one a little bigger
                    new Layer(any(circle(43, 16, 10), halfDisc(43, 50, 18)), OUTLINE),
                    new Layer(any(circle(43, 16, 6), halfDisc(43, 47, 12)), 0x3FA9F5FF),
                    new Layer(any(circle(22, 21, 12), halfDisc(22, 60, 20)), OUTLINE),
                    new Layer(any(circle(22, 21, 7.5f), halfDisc(22, 57, 14)), WHITE));
            case BOOK -> List.of(new Layer(rect(6, 10, 58, 56), OUTLINE), new Layer(rect(11, 15, 30, 51), WHITE),
                    new Layer(rect(34, 15, 53, 51), WHITE),
                    new Layer(any(rect(15, 23, 27, 26), rect(15, 31, 27, 34), rect(15, 39, 24, 42),
                            rect(38, 23, 50, 26), rect(38, 31, 50, 34), rect(38, 39, 47, 42)), 0x3FA9F5FF));
            case PENCIL -> List.of(new Layer(polygon(8, 56, 13, 37, 44, 6, 58, 20, 27, 51), OUTLINE),
                    new Layer(polygon(14, 50, 17, 39, 44, 12, 52, 20, 25, 47), 0xFFC93CFF),
                    new Layer(polygon(40, 16, 44, 12, 52, 20, 48, 24), 0xFF5A5FFF),
                    new Layer(polygon(10, 54, 13, 43, 21, 51), OUTLINE));
            case HOME -> List.of(new Layer(polygon(32, 4, 60, 31, 51, 31, 51, 58, 13, 58, 13, 31, 4, 31), OUTLINE),
                    new Layer(polygon(32, 11, 52, 30, 46, 30, 46, 53, 18, 53, 18, 30, 12, 30), WHITE),
                    new Layer(rect(27, 38, 37, 53), 0x3FA9F5FF));
            case RESTART -> List.of(new Layer(any(arc(32, 34, 12, 25, -40, 260), polygon(42, 4, 60, 22, 38, 26)), OUTLINE),
                    new Layer(any(arc(32, 34, 16, 21, -30, 255), polygon(44, 11, 53, 21, 42, 22)), WHITE));
            case SAVE -> List.of(new Layer(rect(8, 8, 56, 56), OUTLINE), new Layer(rect(13, 13, 51, 51), 0x3FA9F5FF),
                    new Layer(rect(20, 13, 44, 27), WHITE), new Layer(rect(19, 36, 45, 51), WHITE),
                    new Layer(rect(36, 16, 41, 24), OUTLINE));
            case LOAD -> List.of(new Layer(polygon(6, 14, 27, 14, 32, 21, 58, 21, 58, 54, 6, 54), OUTLINE),
                    new Layer(polygon(11, 19, 25, 19, 30, 26, 53, 26, 53, 49, 11, 49), 0xFFC93CFF),
                    new Layer(rect(11, 31, 53, 49), 0xFFD978FF));
            case NEW -> List.of(new Layer(polygon(star(32, 33, 30, 13)), OUTLINE),
                    new Layer(polygon(star(32, 33, 24, 10.5f)), WHITE));
            case CHECK -> List.of(new Layer(polygon(5, 34, 16, 23, 26, 33, 49, 8, 60, 19, 26, 55), OUTLINE),
                    new Layer(polygon(11, 34, 16, 29, 26, 39, 49, 14, 54, 19, 26, 49), 0x2ED47AFF));
            case CROSS -> List.of(new Layer(any(bar(32, 32, 62, 15, 45), bar(32, 32, 62, 15, -45)), OUTLINE),
                    new Layer(any(bar(32, 32, 54, 8, 45), bar(32, 32, 54, 8, -45)), 0xFF5A5FFF));
        };
    }

    /** Two circles and a triangle; {@code grow} makes the darker outline behind the fill. */
    private static Shape heart(float grow) {
        return any(circle(21, 25, 12 + grow), circle(43, 25, 12 + grow),
                triangle(10.5f - grow, 29, 53.5f + grow, 29, 32, 54 + grow * 1.4f));
    }

    private static Shape circle(float centreX, float centreY, float radius) {
        return (x, y) -> (x - centreX) * (x - centreX) + (y - centreY) * (y - centreY) <= radius * radius;
    }

    private static Shape ring(float centreX, float centreY, float inner, float outer) {
        return (x, y) -> {
            float squared = (x - centreX) * (x - centreX) + (y - centreY) * (y - centreY);
            return squared >= inner * inner && squared <= outer * outer;
        };
    }

    /** Part of a ring, from {@code fromDegrees} to {@code toDegrees} clockwise, 0 pointing right. */
    private static Shape arc(float centreX, float centreY, float inner, float outer, float fromDegrees, float toDegrees) {
        Shape ring = ring(centreX, centreY, inner, outer);
        return (x, y) -> {
            if (!ring.contains(x, y)) {
                return false;
            }
            float angle = MathUtils.atan2(y - centreY, x - centreX) * MathUtils.radiansToDegrees;
            float from = ((angle - fromDegrees) % 360 + 360) % 360;
            return from <= toDegrees - fromDegrees;
        };
    }

    /** A rounded bar of the given length and thickness, turned by {@code degrees} around its middle. */
    private static Shape bar(float centreX, float centreY, float length, float thickness, float degrees) {
        float cos = MathUtils.cosDeg(degrees);
        float sin = MathUtils.sinDeg(degrees);
        return (x, y) -> {
            float along = (x - centreX) * cos + (y - centreY) * sin;
            float across = -(x - centreX) * sin + (y - centreY) * cos;
            float overhang = Math.max(0, Math.abs(along) - (length - thickness) / 2);
            return overhang * overhang + across * across <= thickness * thickness / 4;
        };
    }

    /** The top half of a disc whose flat side lies on {@code baseY}: a person's shoulders. */
    private static Shape halfDisc(float centreX, float baseY, float radius) {
        Shape disc = circle(centreX, baseY, radius);
        return (x, y) -> y <= baseY && disc.contains(x, y);
    }

    private static Shape rect(float left, float top, float right, float bottom) {
        return (x, y) -> x >= left && x <= right && y >= top && y <= bottom;
    }

    private static Shape triangle(float ax, float ay, float bx, float by, float cx, float cy) {
        return polygon(ax, ay, bx, by, cx, cy);
    }

    /** Points given as x, y pairs; inside means an odd number of edge crossings. */
    private static Shape polygon(float... points) {
        return (x, y) -> {
            boolean inside = false;
            for (int i = 0, j = points.length - 2; i < points.length; j = i, i += 2) {
                float xi = points[i];
                float yi = points[i + 1];
                float xj = points[j];
                float yj = points[j + 1];
                if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (yj - yi) + xi) {
                    inside = !inside;
                }
            }
            return inside;
        };
    }

    private static float[] star(float centreX, float centreY, float outer, float inner) {
        float[] points = new float[20];
        for (int i = 0; i < 10; i++) {
            float radius = i % 2 == 0 ? outer : inner;
            float angle = -MathUtils.HALF_PI + i * MathUtils.PI / 5;
            points[2 * i] = centreX + MathUtils.cos(angle) * radius;
            points[2 * i + 1] = centreY + MathUtils.sin(angle) * radius;
        }
        return points;
    }

    private static Shape any(Shape... shapes) {
        return (x, y) -> {
            for (Shape shape : shapes) {
                if (shape.contains(x, y)) {
                    return true;
                }
            }
            return false;
        };
    }
}
