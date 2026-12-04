package com.nangorblast.view.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.nangorblast.view.gui.GuiCanvas.Look;

/** Pieces several screens share: 3D menu buttons, white cards, key badges, hint pills, and wrapped text. */
final class Widgets {

    static final float SMALL = 14;
    static final float BODY = 17;
    static final float LABEL = 21;
    static final float TITLE = 26;

    private static final float ENTRANCE_SECONDS = 0.3f;
    private static final float ENTRANCE_DROP = 22;

    private Widgets() {
    }

    /** Where the top of a line of text goes so the line sits on {@code centreY}. */
    static float middle(float centreY, float size) {
        return centreY - size * 0.6f;
    }

    /**
     * How far below its place a panel is drawn, {@code age} seconds after its screen appeared: it springs up
     * into place and overshoots a little (the menus of the Delver engine slide in the same way).
     */
    static float entrance(float age) {
        float done = MathUtils.clamp(age / ENTRANCE_SECONDS, 0, 1);
        return (1 - Interpolation.swingOut.apply(done)) * ENTRANCE_DROP;
    }

    /**
     * A menu button: a coloured 3D key with its number on a white badge, an icon when the label has one, and
     * the label in white with a dark outline. A lit button stands up, glows and shines.
     */
    static void button(GuiCanvas canvas, float x, float y, float width, float height, int number, String label,
            int colour, boolean lit) {
        canvas.block(x, y, width, height, height * 0.42f, colour, height * 0.15f, lit ? Look.LIT : Look.RESTING);
        float centreY = (lit ? y - GuiCanvas.LIFT : y) + height / 2;
        float badgeX = x + height * 0.52f;
        float numberSize = height * 0.42f;
        canvas.disc(badgeX, centreY, height * 0.33f, GuiPalette.WHITE);
        canvas.centred(String.valueOf(number), badgeX, middle(centreY, numberSize),
                GuiPalette.mix(colour, 0x000000FF, 0.35f), numberSize);
        float textX = x + height * 1.0f;
        Optional<Icon> icon = iconFor(label);
        if (icon.isPresent()) {
            float size = height * 0.6f;
            canvas.icon(icon.get(), textX, centreY - size / 2, size);
            textX += size + 8;
        }
        float labelSize = height * 0.4f;
        canvas.outlined(label, textX, middle(centreY, labelSize), GuiPalette.WHITE, GuiPalette.OUTLINE, labelSize);
    }

    /** Buttons for every option of a menu, one under the other; {@code lit} is the one the arrows point at. */
    static void buttons(GuiCanvas canvas, List<String> options, float x, float y, float width, float height, float step,
            int lit) {
        for (int i = 0; i < options.size(); i++) {
            button(canvas, x, y + i * step, width, height, i + 1, options.get(i),
                    GuiPalette.BUTTONS[i % GuiPalette.BUTTONS.length], i == lit);
        }
    }

    /** A picture for a menu choice, read from its words; a label nobody knows gets none. */
    static Optional<Icon> iconFor(String label) {
        String words = label.toLowerCase(Locale.ROOT);
        if (words.startsWith("start from")) {
            return Optional.of(Icon.STAR);
        }
        if (words.startsWith("start") || words.startsWith("play") || words.startsWith("resume")) {
            return Optional.of(Icon.PLAY);
        }
        if (words.startsWith("2 players")) { // B04
            return Optional.of(Icon.TWO_PLAYERS);
        }
        if (words.startsWith("how to")) {
            return Optional.of(Icon.BOOK);
        }
        if (words.startsWith("map maker")) {
            return Optional.of(Icon.PENCIL);
        }
        if (words.startsWith("exit")) {
            return Optional.of(Icon.DOOR);
        }
        if (words.startsWith("restart")) {
            return Optional.of(Icon.RESTART);
        }
        if (words.startsWith("back")) {
            return Optional.of(Icon.HOME);
        }
        if (words.startsWith("save")) {
            return Optional.of(Icon.SAVE);
        }
        if (words.startsWith("load")) {
            return Optional.of(Icon.LOAD);
        }
        if (words.startsWith("new")) {
            return Optional.of(Icon.NEW);
        }
        if (words.startsWith("yes")) {
            return Optional.of(Icon.CHECK);
        }
        if (words.startsWith("no")) {
            return Optional.of(Icon.CROSS);
        }
        return Optional.empty();
    }

    /** A white card with a 3D edge, for HUD values and side panels. */
    static void card(GuiCanvas canvas, float x, float y, float width, float height) {
        canvas.block(x, y, width, height, Math.min(22, height / 2), GuiPalette.CARD, 6, Look.RESTING);
    }

    /** A round dark badge with a white letter: the key to press. */
    static void key(GuiCanvas canvas, float centreX, float centreY, String key, boolean off) {
        canvas.disc(centreX, centreY, 12, off ? GuiPalette.LOCKED : GuiPalette.INK);
        canvas.centred(key, centreX, middle(centreY, 15), GuiPalette.WHITE, 15);
    }

    /**
     * A smaller key badge for the two-row co-op HUD (B04). {@code colour} tells whose key it is: a player's
     * coat colour when that player has picked this, otherwise ink, or grey when the key does nothing yet.
     */
    static void smallKey(GuiCanvas canvas, float centreX, float centreY, String key, int colour) {
        canvas.disc(centreX, centreY, 10, colour);
        canvas.centred(key, centreX, middle(centreY, 13), GuiPalette.WHITE, 13);
    }

    /** One sentence on a coloured 3D pill, centred on {@code centreX}; returns the pill's height. */
    static float pill(GuiCanvas canvas, String text, float centreX, float y, float size, int colour, int ink) {
        float width = canvas.width(text, size) + 44;
        float height = size * 1.9f;
        canvas.block(centreX - width / 2, y, width, height, height / 2, colour, 5, Look.RESTING);
        canvas.centred(text, centreX, middle(y + height / 2, size), ink, size);
        return height;
    }

    /** Splits text into lines no wider than {@code maxWidth}, breaking between words. */
    static List<String> wrap(GuiCanvas canvas, String text, float size, float maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = current.length() == 0 ? word : current + " " + word;
            if (current.length() > 0 && canvas.width(candidate, size) > maxWidth) {
                lines.add(current.toString());
                current.setLength(0);
                current.append(word);
            } else {
                current.setLength(0);
                current.append(candidate);
            }
        }
        lines.add(current.toString());
        return lines;
    }

    /** The window's own keys, in words so the sound's state is clear without colour. */
    static String windowKeys(boolean soundOn) {
        return "M sound: " + (soundOn ? "on" : "off") + "   F11 fullscreen";
    }
}
